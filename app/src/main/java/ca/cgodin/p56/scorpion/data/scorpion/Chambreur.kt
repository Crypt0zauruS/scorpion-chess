package ca.cgodin.p56.scorpion.data.scorpion

import ca.cgodin.p56.scorpion.data.joueurs.Role

// Ce qui vient de se passer sur le plateau, du plus important au moins important.
enum class Evenement { MAT, ECHEC, PRISE, COUP }

// Tout ce que le Scorpion sait du coup qu'il va commenter.
// description : le coup en mots, par exemple "le cavalier de g1 en f3".
// avantage : la différence de matériel en pions pour celui qui vient de jouer (négatif s'il est derrière).
data class ContexteVanne(
    val nom: String,
    val role: Role,
    val description: String,
    val evenement: Evenement,
    val avantage: Int,
)

// Le Scorpion qui se moque des joueurs.
// Une interface : le ViewModel appelle vanne() sans savoir d'où vient la phrase.
// suspend : pour qu'une autre version puisse un jour attendre une réponse d'internet sans bloquer l'écran.
interface Chambreur {
    suspend fun vanne(contexte: ContexteVanne): String
}

// La version sans internet : une phrase au hasard parmi celles de PhrasesScorpion,
// choisie selon le rôle du joueur et ce qui vient de se passer.
class ChambreurHorsLigne : Chambreur {
    override suspend fun vanne(contexte: ContexteVanne): String =
        PhrasesScorpion.phrases(contexte.role, contexte.evenement)
            .random()
            .replace("{nom}", contexte.nom)
}
