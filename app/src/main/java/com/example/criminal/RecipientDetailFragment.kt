package com.example.criminal

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment

class RecipientDetailFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val args = requireArguments()

        val recipientName = args.getString("recipientName", "")
        val crimeTitle = args.getString("crimeTitle", "")
        val category = args.getString("category", "")
        val crimeDate = args.getString("crimeDate", "")
        val suspect = args.getString("suspect", "")
        val phone = args.getString("phone", "")
        val responsible = args.getString("responsiblePerson", "")

        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        val title = TextView(requireContext()).apply {
            text = "Информация для получателя"
            textSize = 24f
        }

        layout.addView(title)

        val details = TextView(requireContext()).apply {
            textSize = 18f
            setPadding(0, 32, 0, 32)

            text = """
                Получатель: $recipientName

                Категория преступления: $category

                Информация о преступлении: $crimeTitle

                Дата преступления: $crimeDate

                Подозреваемый: $suspect

                Телефон подозреваемого: $phone

                Ответственное лицо: $responsible
            """.trimIndent()
        }

        layout.addView(details)

        val backButton = Button(requireContext()).apply {
            text = "Вернуться к списку"

            setOnClickListener {
                parentFragmentManager.popBackStack()
            }
        }

        layout.addView(backButton)

        return layout
    }
}
