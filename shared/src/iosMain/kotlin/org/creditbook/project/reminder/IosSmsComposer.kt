package org.creditbook.project.reminder

import platform.Foundation.NSURL
import platform.UIKit.UIApplication

class IosSmsComposer : SmsComposer {
    override fun compose(phone: String, body: String, onFailure: () -> Unit) {
        val url =
            NSURL.URLWithString("sms:${sanitizePhoneForSms(phone)}&body=${percentEncode(body)}")
        if (url == null) {
            onFailure()
            return
        }
        UIApplication.sharedApplication.openURL(url, options = emptyMap<Any?, Any>()) { success ->
            if (!success) onFailure()
        }
    }
}