package ca.cgodin.p56.scorpion.data.probleme

import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import retrofit2.HttpException
import java.io.IOException

// Le problème du jour, avec seulement ce dont l'appli a besoin, en français.
// fen : la position de départ écrite en texte (le format standard des échecs).
// solution : les coups à jouer, chacun écrit case de départ + case d'arrivée, par exemple "g6f4".
// Une promotion a une 5e lettre pour la nouvelle pièce : "e7e8q" (dame), "e7e8n" (cavalier).
// Le joueur joue les coups 0, 2, 4... et l'adversaire répond avec les coups 1, 3, 5...
// deSecours : vrai si le problème vient du fichier de l'appli et pas de Lichess. L'écran le dit au joueur.
data class ProblemeDuJour(
    val id: String,
    val fen: String,
    val solution: List<String>,
    val classement: Int,
    val deSecours: Boolean = false,
)

// Comme pour les joueurs : le ViewModel ne connaît que cette interface.
// Dans les tests, on lui donne un faux dépôt qui ne passe pas par internet.
interface DepotProblemes {
    suspend fun problemeDuJour(): ProblemeDuJour
}

// Le problème du jour de Lichess. Si Lichess ne répond pas, on prend le problème de secours :
// l'appli marche même sans internet, ou sur un réseau qui bloque les sites de jeu.
class DepotProblemesLichess(
    private val lichessApi: LichessApi,
    private val secours: DepotProblemes,
) : DepotProblemes {

    override suspend fun problemeDuJour(): ProblemeDuJour =
        try {
            traduire(lichessApi.problemeDuJour())
        } catch (e: IOException) {
            // Pas d'internet, Lichess trop lent, ou un problème incomplet (voir traduire).
            secours.problemeDuJour()
        } catch (e: HttpException) {
            // Le serveur a répondu avec un code d'erreur (403, 404, 429...).
            secours.problemeDuJour()
        } catch (e: JsonSyntaxException) {
            // On a reçu autre chose que le JSON attendu, par exemple la page "site bloqué" d'un réseau.
            secours.problemeDuJour()
        }
}

// Le problème de secours. json : le texte du fichier assets/probleme_secours.json.
// Il a le même format que la réponse de Lichess, donc Gson le lit avec les mêmes data class.
class DepotProblemesSecours(private val json: String) : DepotProblemes {
    override suspend fun problemeDuJour(): ProblemeDuJour =
        traduire(Gson().fromJson(json, ReponseLichess::class.java)).copy(deSecours = true)
}

// Passe de la réponse de Lichess à notre ProblemeDuJour. Les deux dépôts s'en servent.
private fun traduire(reponse: ReponseLichess): ProblemeDuJour {
    val puzzle = reponse.puzzle
    val fen = puzzle?.fen
    val solution = puzzle?.solution
    // Sans position ou sans solution, impossible de jouer : on le traite comme une erreur réseau.
    // Après ce if, Kotlin sait que puzzle, fen et solution ne sont pas null.
    if (puzzle == null || fen == null || solution == null || solution.isEmpty()) {
        throw IOException("Problème du jour incomplet")
    }
    return ProblemeDuJour(
        id = puzzle.id ?: "",
        fen = fen,
        solution = solution,
        classement = puzzle.rating,
    )
}
