package ca.cgodin.p56.scorpion

import ca.cgodin.p56.scorpion.data.moteur.Moteur
import ca.cgodin.p56.scorpion.data.probleme.DepotProblemes
import ca.cgodin.p56.scorpion.data.probleme.ProblemeDuJour
import ca.cgodin.p56.scorpion.data.scorpion.Chambreur
import ca.cgodin.p56.scorpion.data.scorpion.ContexteVanne
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.move.Move
import kotlinx.coroutines.delay
import java.io.IOException

// Les faux objets des tests. Ils remplacent le vrai moteur, le vrai Scorpion et internet,
// pour que les tests soient rapides et donnent toujours le même résultat.

// Un faux moteur : il joue le premier coup légal et retient ce qu'on lui a demandé.
// delai : le temps qu'il fait semblant de réfléchir. Par défaut 0, il répond tout de suite.
// Avec un délai, le test fait avancer l'horloge lui-même (advanceTimeBy), comme dans les tests de Race Tracker.
class FauxMoteur(private val delai: Long = 0) : Moteur {
    var appels = 0
    var derniereProfondeur = 0

    override suspend fun meilleurCoup(fen: String, profondeur: Int): Move? {
        appels++
        derniereProfondeur = profondeur
        delay(delai)
        val plateau = Board()
        plateau.loadFromFen(fen)
        val coups = plateau.legalMoves()
        return if (coups.isEmpty()) null else coups[0]
    }
}

// Un faux Scorpion : il répond tout de suite, avec le nom du joueur, et retient le dernier contexte.
class FauxChambreur : Chambreur {
    var dernierContexte: ContexteVanne? = null

    override suspend fun vanne(contexte: ContexteVanne): String {
        dernierContexte = contexte
        return "Vanne pour ${contexte.nom}"
    }
}

// Un faux Scorpion lent, comme une IA sur internet : la 1re vanne met delais[0] millisecondes à arriver,
// la 2e met delais[1], et ainsi de suite.
class FauxChambreurLent(private val delais: List<Long>) : Chambreur {
    private var appels = 0

    override suspend fun vanne(contexte: ContexteVanne): String {
        val attente = delais[appels]
        appels++
        delay(attente)
        return "Vanne pour ${contexte.nom}"
    }
}

// Un faux dépôt de problèmes : il renvoie toujours le même problème, ou une panne si on le demande.
class FauxDepotProblemes(private val probleme: ProblemeDuJour) : DepotProblemes {
    var panne = false

    override suspend fun problemeDuJour(): ProblemeDuJour {
        if (panne) throw IOException("pas de réseau")
        return probleme
    }
}
