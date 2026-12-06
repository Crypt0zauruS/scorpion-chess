package ca.cgodin.p56.scorpion

import ca.cgodin.p56.scorpion.data.probleme.DepotProblemesLichess
import ca.cgodin.p56.scorpion.data.probleme.LichessApi
import ca.cgodin.p56.scorpion.data.probleme.PuzzleLichess
import ca.cgodin.p56.scorpion.data.probleme.ReponseLichess
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

// Un faux service Lichess, comme le faux service de Bookshelf : il renvoie une réponse fixe, sans internet.
class FauxLichessApi(private val reponse: ReponseLichess) : LichessApi {
    override suspend fun problemeDuJour(): ReponseLichess = reponse
}

class DepotProblemesTest {

    @Test
    fun leDepotTraduitLaReponseDeLichess() = runTest {
        val puzzle = PuzzleLichess(
            id = "xSeW5",
            fen = "r3r1k1/ppp2p2/3p1Pp1/7p/2Pbq2Q/8/PP1B2PP/R4R1K w - - 0 1",
            solution = listOf("f1f4", "e4c2", "f4d4"),
            rating = 1778,
        )
        val depot = DepotProblemesLichess(FauxLichessApi(ReponseLichess(puzzle)))

        val probleme = depot.problemeDuJour()

        assertEquals("xSeW5", probleme.id)
        assertEquals(puzzle.fen, probleme.fen)
        assertEquals(listOf("f1f4", "e4c2", "f4d4"), probleme.solution)
        assertEquals(1778, probleme.classement)
    }

    @Test
    fun unProblemeSansPositionDonneUneErreur() = runTest {
        val puzzle = PuzzleLichess(id = "abc", fen = null, solution = listOf("e2e4"), rating = 1500)
        val depot = DepotProblemesLichess(FauxLichessApi(ReponseLichess(puzzle)))

        // Le dépôt doit lancer une IOException : le ViewModel affichera alors l'écran d'erreur.
        var erreur = false
        try {
            depot.problemeDuJour()
        } catch (e: IOException) {
            erreur = true
        }
        assertTrue(erreur)
    }
}
