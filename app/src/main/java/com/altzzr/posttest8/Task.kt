package com.altzzr.posttest8

data class Task(
    var id: String? = null,
    var title: String = "",
    var description: String = "",
    var dueDate: String = "",
    var isCompleted: Boolean = false
)
