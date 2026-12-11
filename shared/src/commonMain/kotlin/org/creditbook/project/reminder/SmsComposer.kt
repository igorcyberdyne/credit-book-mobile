package org.creditbook.project.reminder

interface SmsComposer {
    fun compose(phone: String, body: String, onFailure: () -> Unit)
}