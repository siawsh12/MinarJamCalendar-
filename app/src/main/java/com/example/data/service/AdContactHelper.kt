package com.example.data.service

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.calendar.AppLanguage

object AdContactHelper {

    fun normalizeInternationalPhone(rawPhone: String): String {
        val digitsOnly = rawPhone.filter { it.isDigit() || it == '+' }
            .replace("+", "")
            .trim()
        return when {
            digitsOnly.startsWith("00") -> digitsOnly.substring(2)
            digitsOnly.startsWith("0") && digitsOnly.length >= 9 -> "93" + digitsOnly.substring(1)
            else -> digitsOnly
        }
    }

    fun openWhatsAppOrDialer(
        context: Context,
        rawPhone: String,
        message: String,
        language: AppLanguage = AppLanguage.PERSIAN
    ) {
        val cleanPhone = rawPhone.trim()
        val intlPhone = normalizeInternationalPhone(cleanPhone)
        val encodedMsg = Uri.encode(message)
        val whatsappUrl = "https://api.whatsapp.com/send?phone=$intlPhone&text=$encodedMsg"

        val packageCandidates = listOf("com.whatsapp", "com.whatsapp.w4b")
        for (pkg in packageCandidates) {
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(whatsappUrl)).apply {
                    setPackage(pkg)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                return
            } catch (_: Exception) {
                // Try next package
            }
        }

        // Fallback 1: Open WhatsApp web link in any browser
        try {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(whatsappUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(browserIntent)
            return
        } catch (_: Exception) {
            // Try dialer
        }

        // Fallback 2: Open system phone dialer
        try {
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanPhone")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(dialIntent)
            return
        } catch (_: Exception) {
            // Copy to clipboard
        }

        copyToClipboard(context, "Phone", cleanPhone)
        val copiedMsg = when (language) {
            AppLanguage.PERSIAN -> "شماره تماس کپی شد: $cleanPhone"
            AppLanguage.PASHTO -> "د اړیکې شمېره کاپي شوه: $cleanPhone"
            AppLanguage.ARABIC -> "تم نسخ رقم الهاتف: $cleanPhone"
            AppLanguage.ENGLISH -> "Phone number copied: $cleanPhone"
        }
        Toast.makeText(context, copiedMsg, Toast.LENGTH_LONG).show()
    }

    fun openEmailClient(
        context: Context,
        emailAddress: String,
        subject: String,
        language: AppLanguage = AppLanguage.PERSIAN
    ) {
        val cleanEmail = emailAddress.trim()
        try {
            val sendToIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$cleanEmail")
                putExtra(Intent.EXTRA_EMAIL, arrayOf(cleanEmail))
                putExtra(Intent.EXTRA_SUBJECT, subject)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(sendToIntent)
            return
        } catch (_: Exception) {
            // Try generic SEND
        }

        try {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "message/rfc822"
                putExtra(Intent.EXTRA_EMAIL, arrayOf(cleanEmail))
                putExtra(Intent.EXTRA_SUBJECT, subject)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(sendIntent, cleanEmail).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
            return
        } catch (_: Exception) {
            // Copy to clipboard
        }

        copyToClipboard(context, "Email", cleanEmail)
        val copiedMsg = when (language) {
            AppLanguage.PERSIAN -> "ایمیل کپی شد: $cleanEmail"
            AppLanguage.PASHTO -> "برېښنالیک کاپي شو: $cleanEmail"
            AppLanguage.ARABIC -> "تم نسخ البريد الإلكتروني: $cleanEmail"
            AppLanguage.ENGLISH -> "Email copied: $cleanEmail"
        }
        Toast.makeText(context, copiedMsg, Toast.LENGTH_LONG).show()
    }

    private fun copyToClipboard(context: Context, label: String, text: String) {
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        } catch (_: Exception) {}
    }
}
