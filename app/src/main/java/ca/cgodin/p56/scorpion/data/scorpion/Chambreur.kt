package ca.cgodin.p56.scorpion.data.scorpion

import ca.cgodin.p56.scorpion.data.joueurs.Role

// Ce qui vient de se passer sur le plateau, du plus important au moins important.
enum class Evenement { MAT, ECHEC, ROQUE, PRISE, COUP }

// Tout ce que le Scorpion sait du coup qu'il va commenter : qui a joué, son rôle, et ce qui vient de se passer.
data class ContexteVanne(
    val nom: String,
    val role: Role,
    val evenement: Evenement,
)

// Le Scorpion qui se moque des joueurs.
// Une interface : dans les tests, on donne au ViewModel un faux Scorpion, qui répond toujours la même chose.
interface Chambreur {
    fun vanne(contexte: ContexteVanne): String
}

// Le vrai Scorpion : une phrase au hasard parmi celles de PhrasesScorpion (pas besoin d'internet),
// choisie selon le rôle du joueur et ce qui vient de se passer.
class ChambreurHorsLigne : Chambreur {
    override fun vanne(contexte: ContexteVanne): String =
        PhrasesScorpion.phrases(contexte.role, contexte.evenement)
            .random()
            .replace("{nom}", contexte.nom)
}
