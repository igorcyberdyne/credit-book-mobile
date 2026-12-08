package org.creditbook.project.lib

private val isoCodeToName = mapOf(
    "FR" to "France",
    "BE" to "Belgique",
    "LU" to "Luxembourg",
    "CH" to "Suisse",
    "US" to "États-Unis",
    "CD" to "République Démocratique du Congo",
    "SN" to "Sénégal",
    "CI" to "Côte d'Ivoire",
    "ML" to "Mali",
    "BF" to "Burkina Faso",
    "BJ" to "Bénin",
    "TG" to "Togo",
    "NE" to "Niger",
    "GW" to "Guinée-Bissau",
    "CM" to "Cameroun",
    "GA" to "Gabon",
    "TD" to "Tchad",
    "CF" to "République Centrafricaine",
    "CG" to "Congo-Brazzaville",
    "GQ" to "Guinée Équatoriale"
)

fun isoCodeToCountryName(isoCode: String?): String? = isoCodeToName[isoCode?.uppercase()]