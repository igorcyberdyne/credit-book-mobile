package org.creditbook.project.reminder

fun sanitizePhoneForSms(phone: String): String = phone.filter { it.isDigit() || it == '+' }

// Encodage manuel : évite toute dépendance aux API Foundation côté iOS
fun percentEncode(text: String): String = buildString {
    for (byte in text.encodeToByteArray()) {
        val code = byte.toInt() and 0xFF
        val ch = code.toChar()
        if (ch in 'A'..'Z' || ch in 'a'..'z' || ch in '0'..'9' || ch == '-' || ch == '.' || ch == '_' || ch == '~') {
            append(ch)
        } else {
            append('%')
            append(code.toString(16).uppercase().padStart(2, '0'))
        }
    }
}