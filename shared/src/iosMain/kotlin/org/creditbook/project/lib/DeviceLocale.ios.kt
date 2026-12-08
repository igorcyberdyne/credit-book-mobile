package org.creditbook.project.lib

import platform.Foundation.NSLocale
import platform.Foundation.countryCode
import platform.Foundation.currentLocale


actual fun detectDeviceCountry(): String? {
    val isoCode = NSLocale.currentLocale.countryCode // ex. "FR", "CI", "US"
    return isoCodeToCountryName(isoCode)
}