package com.example.andrapost8

data class Task(
    var id: String? = "",
    var title: String? = "",
    var description: String? = "",
    var date: String? = "",
    var deadline: String? = "",
    var isCompleted: Boolean = false
)