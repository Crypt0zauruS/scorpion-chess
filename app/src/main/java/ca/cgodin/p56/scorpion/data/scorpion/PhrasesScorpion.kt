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
                "Bravo, {nom} ! Le Scorpion en pince pour ton talent !",
                "Échec et mat ! Tu as de quoi être fier, {nom} !",
            )
            Evenement.ECHEC -> listOf(
                "Échec ! Doucement, {nom}, tu vas faire peur au roi.",
                "Échec ! Bien joué {nom}, le roi adverse tremble !",
                "Échec ! Tu commences à prendre tes marques, {nom} !",
            )
            Evenement.ROQUE -> listOf(
                "Un roque ! Ton roi est bien à l'abri, {nom} !",
                "Bien vu, {nom} ! Le roi rentre dans sa carapace !",
                "Le roque, déjà ? Tu apprends vite, {nom} !",
            )
            Evenement.PRISE -> listOf(
                "Miam, {nom} a mangé une pièce. Continue comme ça !",
                "Une pièce de moins ! Le Scorpion est impressionné !",
                "Bien joué {nom} ! Une pince de plus à ton actif !",
            )
            Evenement.COUP -> listOf(
                "Pas mal, {nom}, pour un début.",
                "Pas à pas, {nom} ! Chaque coup compte !",
                "Le Scorpion voit du potentiel chez toi !",
                "Intéressant ! Tu commences à avoir de la stratégie !",
                "Continue comme ça, petit stratège !",
                "Voilà un coup qui mérite des encouragements !",
                "Le Scorpion approuve ce mouvement !",
                "Tu progresses, {nom} ! Tes adversaires ont du souci à se faire !",
                "Chaque partie est une occasion d'apprendre !",
            )
        }

        Role.JOUEUR -> when (evenement) {
            Evenement.MAT -> listOf(
                "Mat ! {nom} a eu de la chance, et le Scorpion le sait.",
                "Mat ! Pas mal, {nom}... Le Scorpion est presque surpris !",
                "Échec et mat ! Tu as eu ton heure de gloire !",
            )
            Evenement.ECHEC -> listOf(
                "Échec ! {nom} se prend pour un grand maître maintenant ?",
                "Échec ! Tu essaies de m'impressionner, {nom} ?",
                "Échec ! Le roi adverse a perdu son sourire, {nom}.",
            )
            Evenement.ROQUE -> listOf(
                "Un roque ! {nom} met son roi à l'abri. Il sait ce qui l'attend ?",
                "Le roi se cache derrière sa tour. Courageux, {nom} !",
                "Roque ! Le Scorpion aussi aime se cacher sous une pierre.",
            )
            Evenement.PRISE -> listOf(
                "{nom} prend une pièce. Même une horloge arrêtée a raison deux fois par jour.",
                "Une pièce en moins ! Le Scorpion aime ce spectacle !",
                "Belle prise, {nom} ! Tu n'es pas totalement rouillé !",
            )
            Evenement.COUP -> listOf(
                "Intéressant, {nom}... Non, en fait, pas tant que ça.",
                "Ah ! Un coup audacieux... ou totalement improvisé ?",
                "Le Scorpion observe... et se pose des questions.",
                "Tu as un plan, j'espère ?",
                "Pas mal ! Pour une fois, je suis d'accord.",
                "Tu joues aux échecs ou tu improvises un peu ?",
                "Le suspense est insoutenable... pour tes pièces !",
                "Voilà qui est inattendu. Même pour moi !",
                "Je vois que tu réfléchis. C'est déjà ça !",
                "Tu me surprends, {nom}. Je n'aime pas ça !",
                "Un coup de plus au compteur. Toujours pas de génie ?",
            )
        }

        Role.MAITRE -> when (evenement) {
            Evenement.MAT -> listOf(
                "Mat. Bon, {nom}, tu as mérité ton titre aujourd'hui.",
                "Mat ! Enfin un coup digne de ton titre, {nom} !",
                "Échec et mat. Le Scorpion s'incline... à peine.",
            )
            Evenement.ECHEC -> listOf(
                "Un échec, {nom} ? C'est tout ce qu'un Maître sait faire ?",
                "Échec ! C'est tout ? Je m'attendais à mieux !",
                "Le roi tremble. Mais le Scorpion reste de marbre.",
            )
            Evenement.ROQUE -> listOf(
                "Un roque. Même les Maîtres ont peur, {nom} ?",
                "Le roi prend la fuite. Quelle majesté !",
                "Roque. Dans le manuel, c'est à la première page, {nom}.",
            )
            Evenement.PRISE -> listOf(
                "Une prise. Le Scorpion attendait mieux d'un Maître, {nom}.",
                "Une prise. Le minimum syndical pour un Maître !",
                "Une pièce capturée... et pas un merci !",
            )
            Evenement.COUP -> listOf(
                "C'est ça, le coup d'un Maître, {nom} ? Le Scorpion est déçu.",
                "Le titre de Maître ne fait pas tout, {nom} !",
                "J'ai connu des pions plus ambitieux !",
                "Ce coup mérite une seconde réflexion. Au minimum !",
                "Le Scorpion attend toujours le coup de génie.",
                "Tu peux faire mieux. Je le sais, malheureusement !",
                "De l'audace, oui. De la précision, peut-être moins !",
                "Je ne suis pas impressionné. Pas encore.",
                "Un Maître devrait avoir quelques tours dans sa pince !",
                "Voilà un coup... dont nous reparlerons !",
                "La maîtrise se fait attendre, {nom} !",
            )
        }
    }
}
