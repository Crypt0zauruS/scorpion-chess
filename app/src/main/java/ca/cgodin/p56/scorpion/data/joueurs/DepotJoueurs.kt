package ca.cgodin.p56.scorpion.data.joueurs

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

// Le dépôt : le reste de l'appli parle à cette interface, sans savoir où sont rangés les joueurs.
// C'est le même principe que le dépôt de Mars Photos (module 5) et d'Inventory (module 6).
interface DepotJoueurs {
    fun tous(): Flow<List<Joueur>>
    suspend fun ajouter(joueur: Joueur)
    suspend fun modifier(joueur: Joueur)
    suspend fun supprimer(joueur: Joueur)
}

// La vraie version : elle passe simplement chaque demande au DAO de Room.
class DepotJoueursRoom(private val joueurDao: JoueurDao) : DepotJoueurs {
    override fun tous(): Flow<List<Joueur>> = joueurDao.tous()
    override suspend fun ajouter(joueur: Joueur) = joueurDao.ajouter(joueur)
    override suspend fun modifier(joueur: Joueur) = joueurDao.modifier(joueur)
    override suspend fun supprimer(joueur: Joueur) = joueurDao.supprimer(joueur)
}

// Une version en mémoire, sans base de données : on s'en sert comme faux dépôt dans les tests.
// Elle se comporte comme Room : une liste dans un MutableStateFlow, qui prévient quand elle change.
class DepotJoueursEnMemoire(initial: List<Joueur> = emptyList()) : DepotJoueurs {

    private val joueurs = MutableStateFlow(initial)

    // Le prochain numéro libre, comme le autoGenerate de Room : un de plus que le plus grand numéro déjà pris.
    private var prochainId = plusGrandId(initial) + 1

    override fun tous(): Flow<List<Joueur>> = joueurs

    override suspend fun ajouter(joueur: Joueur) {
        val nouveau = joueur.copy(id = prochainId)
        prochainId++
        // liste + nouveau : une nouvelle liste avec le joueur au bout, comme [...liste, nouveau] en JavaScript.
        joueurs.update { liste -> liste + nouveau }
    }

    override suspend fun modifier(joueur: Joueur) {
        joueurs.update { liste -> liste.map { if (it.id == joueur.id) joueur else it } }
    }

    override suspend fun supprimer(joueur: Joueur) {
        joueurs.update { liste -> liste.filter { it.id != joueur.id } }
    }

    private fun plusGrandId(liste: List<Joueur>): Long {
        var plusGrand = 0L
        for (joueur in liste) {
            if (joueur.id > plusGrand) plusGrand = joueur.id
        }
        return plusGrand
    }
}
