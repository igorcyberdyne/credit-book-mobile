package org.creditbook.project.lib

import java.util.Locale

actual fun detectDeviceCountry(): String? {
    val isoCode = Locale.getDefault().country // ex. "FR", "CI", "US"
    return isoCodeToCountryName(isoCode)
}