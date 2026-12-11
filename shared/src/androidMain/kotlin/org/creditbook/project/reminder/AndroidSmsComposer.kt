package org.creditbook.project.reminder

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri

class AndroidSmsComposer(private val context: Context) : SmsComposer {
    override fun compose(phone: String, body: String, onFailure: () -> Unit) {
        val intent =
            Intent(Intent.ACTION_SENDTO, "smsto:${sanitizePhoneForSms(phone)}".toUri()).apply {
                putExtra("sms_body", body)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            onFailure()
            println(e.message)
        }
    }
}