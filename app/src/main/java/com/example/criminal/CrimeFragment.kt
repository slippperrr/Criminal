package com.example.criminal

import android.Manifest
import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import androidx.fragment.app.Fragment
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class CrimeFragment : Fragment(R.layout.activity_crime_fragment) {

    private lateinit var titleField: EditText
    private lateinit var dateButton: Button
    private lateinit var solvedCheckBox: CheckBox
    private lateinit var suspectButton: Button
    private lateinit var callButton: Button
    private lateinit var categorySpinner: Spinner
    private lateinit var recipientField: EditText
    private lateinit var saveButton: Button
    private lateinit var reportButton: Button
    private lateinit var listButton: Button

    private var selectedPhone = ""
    private var selectedDate = Date()

    private val categories = arrayOf(
        "Административные",
        "Уголовные",
        "Особо тяжкие",
        "Другие"
    )

    private val pickContact =
        registerForActivityResult(ActivityResultContracts.PickContact()) { uri ->

            if (uri != null) {
                try {
                    val contactUri = ContactsContract.Contacts.lookupContact(
                        requireContext().contentResolver,
                        uri
                    )

                    if (contactUri != null) {
                        val cursor = requireContext().contentResolver.query(
                            contactUri,
                            arrayOf(
                                ContactsContract.Contacts._ID,
                                ContactsContract.Contacts.DISPLAY_NAME
                            ),
                            null,
                            null,
                            null
                        )

                        cursor?.use {
                            if (it.moveToFirst()) {
                                val contactId = it.getString(
                                    it.getColumnIndexOrThrow(
                                        ContactsContract.Contacts._ID
                                    )
                                )

                                val contactName = it.getString(
                                    it.getColumnIndexOrThrow(
                                        ContactsContract.Contacts.DISPLAY_NAME
                                    )
                                )

                                suspectButton.text = contactName
                                selectedPhone = ""

                                val phoneCursor = requireContext().contentResolver.query(
                                    ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                                    arrayOf(
                                        ContactsContract.CommonDataKinds.Phone.NUMBER
                                    ),
                                    "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?",
                                    arrayOf(contactId),
                                    null
                                )

                                phoneCursor?.use { phone ->
                                    if (phone.moveToFirst()) {
                                        selectedPhone = phone.getString(0).trim()
                                    }
                                }

                                if (selectedPhone.isNotEmpty()) {
                                    Toast.makeText(
                                        requireContext(),
                                        "Номер сохранён: $selectedPhone",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } else {
                                    Toast.makeText(
                                        requireContext(),
                                        "У выбранного контакта не найден номер",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Toast.makeText(
                        requireContext(),
                        "Ошибка получения контакта: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

    private val requestContactPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                pickContact.launch(null)
            } else {
                Toast.makeText(
                    requireContext(),
                    "Разрешите доступ к контактам",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        titleField = view.findViewById(R.id.crime_title)
        dateButton = view.findViewById(R.id.crime_date)
        solvedCheckBox = view.findViewById(R.id.crime_solved)
        suspectButton = view.findViewById(R.id.crime_suspect)
        callButton = view.findViewById(R.id.crime_call)
        categorySpinner = view.findViewById(R.id.crime_category)
        recipientField = view.findViewById(R.id.crime_recipient)
        saveButton = view.findViewById(R.id.crime_save)
        reportButton = view.findViewById(R.id.crime_report)
        listButton = view.findViewById(R.id.crime_list)

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            categories
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        categorySpinner.adapter = adapter

        dateButton.text = SimpleDateFormat(
            "dd.MM.yyyy",
            Locale.getDefault()
        ).format(selectedDate)

        dateButton.setOnClickListener {
            val calendar = Calendar.getInstance()
            calendar.time = selectedDate

            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    calendar.set(year, month, day)
                    selectedDate = calendar.time

                    dateButton.text = SimpleDateFormat(
                        "dd.MM.yyyy",
                        Locale.getDefault()
                    ).format(selectedDate)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        suspectButton.setOnClickListener {
            if (ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.READ_CONTACTS
                ) == PackageManager.PERMISSION_GRANTED
            ) {
                pickContact.launch(null)
            } else {
                requestContactPermission.launch(
                    Manifest.permission.READ_CONTACTS
                )
            }
        }

        callButton.setOnClickListener {
            if (selectedPhone.isNotEmpty()) {
                val intent = Intent(
                    Intent.ACTION_DIAL,
                    Uri.parse("tel:$selectedPhone")
                )
                startActivity(intent)
            } else {
                Toast.makeText(
                    requireContext(),
                    "Сначала выберите подозреваемого",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        saveButton.setOnClickListener {
            saveCrime()
        }

        reportButton.setOnClickListener {
            val crime = Crime(
                title = titleField.text.toString(),
                date = selectedDate,
                isSolved = solvedCheckBox.isChecked,
                suspect = suspectButton.text.toString(),
                phone = selectedPhone,
                category = categorySpinner.selectedItem.toString()
            )

            val report = """
                Сообщение о происшествии

                Название: ${crime.title}
                Дата: ${dateButton.text}
                Категория: ${crime.category}
                Контакт: ${crime.suspect}
                Телефон: ${crime.phone}
                Статус: ${if (crime.isSolved) "Раскрыто" else "Не раскрыто"}
            """.trimIndent()

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, report)
            }

            startActivity(
                Intent.createChooser(intent, "Отправить отчет")
            )
        }

        listButton.setOnClickListener {
            (activity as? MainActivity)?.showRecipientList()
        }
    }

    private fun saveCrime() {
        val title = titleField.text.toString().trim()
        val recipient = recipientField.text.toString().trim()
        val suspect = suspectButton.text.toString()

        if (title.isEmpty()) {
            titleField.error = "Введите название преступления"
            return
        }

        if (recipient.isEmpty()) {
            recipientField.error = "Введите получателя"
            return
        }

        if (suspect.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Выберите контакт",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val record = RecipientRecord(
            recipientName = recipient,
            crimeTitle = title,
            category = categorySpinner.selectedItem.toString(),
            crimeDate = dateButton.text.toString(),
            suspect = suspect,
            phone = selectedPhone,
            responsiblePerson = "Турчанова"
        )

        RecipientListFragment.saveRecord(requireContext(), record)

        Toast.makeText(
            requireContext(),
            "Запись сохранена",
            Toast.LENGTH_SHORT
        ).show()

        (activity as? MainActivity)?.showRecipientList()
    }
}
