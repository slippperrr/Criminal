package com.example.criminal

import java.util.Date

data class Crime(
    var title: String = "",
    var date: Date = Date(),
    var isSolved: Boolean = false,
    var suspect: String = "",
    var phone: String = "",
    var category: String = "Административные"
)
