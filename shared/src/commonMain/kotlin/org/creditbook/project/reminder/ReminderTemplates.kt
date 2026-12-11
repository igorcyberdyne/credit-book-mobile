package org.creditbook.project.reminder

import org.creditbook.project.model.Money

enum class ReminderTone(val label: String) {
    FRIENDLY("Amical"),
    NEUTRAL("Neutre"),
    FIRM("Ferme")
}

object ReminderTemplates {
    fun build(tone: ReminderTone, firstname: String, amount: Money, shopName: String): String =
        when (tone) {
            ReminderTone.FRIENDLY ->
                "Salut $firstname, petit rappel amical : tu as une ardoise de ${amount.format()} chez $shopName. Pas d'urgence, à bientôt !"

            ReminderTone.NEUTRAL ->
                "Bonjour $firstname, votre ardoise chez $shopName est de ${amount.format()}. Merci de passer régler quand vous pourrez."

            ReminderTone.FIRM ->
                "Bonjour $firstname, votre ardoise de ${amount.format()} chez $shopName est toujours en attente de règlement. Merci de venir la régulariser rapidement."
        }
}