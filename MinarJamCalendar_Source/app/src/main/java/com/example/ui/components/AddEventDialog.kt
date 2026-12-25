package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.calendar.AppLanguage

@Composable
fun AddEventDialog(
    language: AppLanguage,
    onDismiss: () -> Unit,
    onConfirm: (title: String, description: String, isHoliday: Boolean) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isHoliday by remember { mutableStateOf(false) }

    val dialogTitle = when (language) {
        AppLanguage.PERSIAN -> "افزودن یادداشت / رویداد"
        AppLanguage.PASHTO -> "د یادښت یا رویداد زیاتول"
        AppLanguage.ARABIC -> "إضافة ملاحظة / حدث"
        AppLanguage.ENGLISH -> "Add Note / Reminder"
    }

    val titleLabel = when (language) {
        AppLanguage.PERSIAN -> "عنوان"
        AppLanguage.PASHTO -> "عنوان"
        AppLanguage.ARABIC -> "العنوان"
        AppLanguage.ENGLISH -> "Title"
    }

    val descLabel = when (language) {
        AppLanguage.PERSIAN -> "توضیحات (اختیاری)"
        AppLanguage.PASHTO -> "تفصیل (اختیاري)"
        AppLanguage.ARABIC -> "التفاصيل (اختياري)"
        AppLanguage.ENGLISH -> "Description (Optional)"
    }

    val holidayCheckLabel = when (language) {
        AppLanguage.PERSIAN -> "علامت‌گذاری به عنوان روز تعطیل"
        AppLanguage.PASHTO -> "د رخصتۍ په توګه په نښه کول"
        AppLanguage.ARABIC -> "تحديد كعطلة"
        AppLanguage.ENGLISH -> "Mark as Holiday"
    }

    val saveLabel = when (language) {
        AppLanguage.PERSIAN -> "ذخیره"
        AppLanguage.PASHTO -> "خوندي کول"
        AppLanguage.ARABIC -> "حفظ"
        AppLanguage.ENGLISH -> "Save"
    }

    val cancelLabel = when (language) {
        AppLanguage.PERSIAN -> "انصراف"
        AppLanguage.PASHTO -> "لغوه کول"
        AppLanguage.ARABIC -> "إلغاء"
        AppLanguage.ENGLISH -> "Cancel"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = dialogTitle,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(titleLabel) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_title_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(descLabel) },
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_desc_input")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = isHoliday,
                        onCheckedChange = { isHoliday = it },
                        modifier = Modifier.testTag("holiday_checkbox")
                    )
                    Text(
                        text = holidayCheckLabel,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(title.trim(), description.trim(), isHoliday)
                        onDismiss()
                    }
                },
                enabled = title.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("save_note_confirm_button")
            ) {
                Text(saveLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_note_button")
            ) {
                Text(cancelLabel)
            }
        }
    )
}
