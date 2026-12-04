package ca.cgodin.p56.scorpion.data.scorpion

import ca.cgodin.p56.scorpion.data.joueurs.Role

// Les phrases du Scorpion, écrites d'avance : elles marchent sans internet.
// {nom} sera remplacé par le nom du joueur qui vient de jouer.
// Le ton dépend du rôle : gentil avec un Apprenti, moqueur avec un Joueur, sans pitié avec un Maître.
// Pour en ajouter : une phrase de plus dans la bonne liste, entre guillemets, suivie d'une virgule.
object PhrasesScorpion {

    fun phrases(role: Role, evenement: Evenement): List<String> = when (role) {
        Role.APPRENTI -> when (evenement) {
            Evenement.MAT -> listOf(
                "Échec et mat ! Bravo, {nom}, même le Scorpion applaudit avec ses pinces.",
            )
            Evenement.ECHEC -> listOf(
                "Échec ! Doucement, {nom}, tu vas faire peur au roi.",
            )
            Evenement.PRISE -> listOf(
                "Miam, {nom} a mangé une pièce. Continue comme ça !",
            )
            Evenement.COUP -> listOf(
                "Pas mal, {nom}, pour un début.",
            )
        }

        Role.JOUEUR -> when (evenement) {
            Evenement.MAT -> listOf(
                "Mat ! {nom} a eu de la chance, et le Scorpion le sait.",
            )
            Evenement.ECHEC -> listOf(
                "Échec ! {nom} se prend pour un grand maître maintenant ?",
            )
            Evenement.PRISE -> listOf(
                "{nom} prend une pièce. Même une horloge arrêtée a raison deux fois par jour.",
            )
            Evenement.COUP -> listOf(
                "Intéressant, {nom}... Non, en fait, pas tant que ça.",
            )
        }

        Role.MAITRE -> when (evenement) {
            Evenement.MAT -> listOf(
                "Mat. Bon, {nom}, tu as mérité ton titre aujourd'hui.",
            )
            Evenement.ECHEC -> listOf(
                "Un échec, {nom} ? C'est tout ce qu'un Maître sait faire ?",
            )
            Evenement.PRISE -> listOf(
                "Une prise. Le Scorpion attendait mieux d'un Maître, {nom}.",
            )
            Evenement.COUP -> listOf(
                "C'est ça, le coup d'un Maître, {nom} ? Le Scorpion est déçu.",
            )
        }
    }
}
