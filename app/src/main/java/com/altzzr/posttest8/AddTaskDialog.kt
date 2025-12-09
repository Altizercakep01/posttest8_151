package com.altzzr.posttest8

import android.app.DatePickerDialog
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.widget.Toast
import com.altzzr.posttest8.databinding.UploadTaskBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTaskDialog(
    private val context: Context,
    private val tasksRef: DatabaseReference,
    private val task: Task? = null
) {

    fun show() {
        val dialogBinding = UploadTaskBinding.inflate(LayoutInflater.from(context))

        val isUpdate = task != null
        val title = if (isUpdate) "Ubah Tugas" else "Tambah Tugas"
        val buttonText = if (isUpdate) "Ubah" else "Tambah"

        if (isUpdate) {
            dialogBinding.editTextTitle.setText(task?.title)
            dialogBinding.editTextDescription.setText(task?.description)
            dialogBinding.editTextDeadline.setText(task?.dueDate)
        }

        dialogBinding.editTextDeadline.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(
                context,
                { _, selectedYear, selectedMonth, selectedDay ->
                    val selectedCalendar = Calendar.getInstance()
                    selectedCalendar.set(selectedYear, selectedMonth, selectedDay)
                    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

                    dialogBinding.editTextDeadline.setText(dateFormat.format(selectedCalendar.time))
                },
                year, month, day
            )
            datePickerDialog.show()
        }

        val dialog = MaterialAlertDialogBuilder(context)
            .setTitle(title)
            .setView(dialogBinding.root)
            .setPositiveButton(buttonText, null)
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE)
            positiveButton.setOnClickListener {
                val title = dialogBinding.editTextTitle.text.toString()
                val description = dialogBinding.editTextDescription.text.toString()
                val dueDate = dialogBinding.editTextDeadline.text.toString()

                if (title.isEmpty() || dueDate.isEmpty()) {
                    Toast.makeText(context, "Isi semua data!", Toast.LENGTH_SHORT).show()
                } else {
                    saveTask(title, description, dueDate, isUpdate) {
                        dialog.dismiss()
                    }
                }
            }
        }
        dialog.show()
    }

    private fun saveTask(
        title: String,
        description: String,
        dueDate: String,
        isUpdate: Boolean,
        onSuccess: () -> Unit
    ) {
        if (isUpdate) {
            val taskMap = mapOf(
                "id" to task?.id,
                "title" to title,
                "description" to description,
                "dueDate" to dueDate,
                "isCompleted" to (task?.isCompleted ?: false)
            )
            task?.id?.let {
                tasksRef.child(it).setValue(taskMap)
                    .addOnCompleteListener { taskResult ->
                        if (taskResult.isSuccessful) {
                            Toast.makeText(context, "Data berhasil diubah!", Toast.LENGTH_SHORT).show()
                            onSuccess()
                        } else {
                            val errorMessage = taskResult.exception?.message ?: "Gagal mengubah data."
                            Log.e("AddTaskDialog", "Error updating data: $errorMessage")
                            Toast.makeText(context, "Error: $errorMessage", Toast.LENGTH_LONG).show()
                        }
                    }
            }
        } else {
            val newTaskRef = tasksRef.push()
            val taskMap = mapOf(
                "id" to newTaskRef.key,
                "title" to title,
                "description" to description,
                "dueDate" to dueDate,
                "isCompleted" to false
            )

            Log.d("AddTaskDialog", "Mencoba menyimpan tugas baru: $taskMap")
            newTaskRef.setValue(taskMap)
                .addOnCompleteListener { taskResult ->
                    if (taskResult.isSuccessful) {
                        Log.d("AddTaskDialog", "Tugas baru berhasil disimpan.")
                        Toast.makeText(context, "Data berhasil ditambah!", Toast.LENGTH_SHORT).show()
                        onSuccess()
                    } else {
                        val errorMessage = taskResult.exception?.message ?: "Gagal menyimpan data."
                        Log.e("AddTaskDialog", "Gagal menyimpan tugas baru: $errorMessage")
                        Toast.makeText(context, "Error: $errorMessage", Toast.LENGTH_LONG).show()
                    }
                }
        }
    }
}
