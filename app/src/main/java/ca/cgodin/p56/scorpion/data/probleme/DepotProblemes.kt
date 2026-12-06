package ca.cgodin.p56.scorpion.data.probleme

import java.io.IOException

// Le problème du jour, avec seulement ce dont l'appli a besoin, en français.
// fen : la position de départ écrite en texte (le format standard des échecs).
// solution : les coups à jouer, chacun écrit case de départ + case d'arrivée, par exemple "g6f4".
// Une promotion a une 5e lettre pour la nouvelle pièce : "e7e8q" (dame), "e7e8n" (cavalier).
// Le joueur joue les coups 0, 2, 4... et l'adversaire répond avec les coups 1, 3, 5...
data class ProblemeDuJour(
    val id: String,
    val fen: String,
    val solution: List<String>,
    val classement: Int,
)

// Comme pour les joueurs : le ViewModel ne connaît que cette interface.
// Dans les tests, on lui donne un faux dépôt qui ne passe pas par internet.
interface DepotProblemes {
    suspend fun problemeDuJour(): ProblemeDuJour
}

class DepotProblemesLichess(private val lichessApi: LichessApi) : DepotProblemes {

    override suspend fun problemeDuJour(): ProblemeDuJour {
        val puzzle = lichessApi.problemeDuJour().puzzle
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
}
