package ca.cgodin.p56.scorpion

import ca.cgodin.p56.scorpion.data.probleme.DepotProblemesLichess
import ca.cgodin.p56.scorpion.data.probleme.DepotProblemesSecours
import ca.cgodin.p56.scorpion.data.probleme.LichessApi
import ca.cgodin.p56.scorpion.data.probleme.PuzzleLichess
import ca.cgodin.p56.scorpion.data.probleme.ReponseLichess
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.move.Move
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.io.IOException

// Un faux service Lichess, comme le faux service de Bookshelf : il renvoie une réponse fixe, sans internet.
// reponse = null : il imite une panne de réseau.
class FauxLichessApi(private val reponse: ReponseLichess?) : LichessApi {
    override suspend fun problemeDuJour(): ReponseLichess = reponse ?: throw IOException("pas de réseau")
}

class DepotProblemesTest {

    // Le vrai fichier de secours de l'appli.
    private val secours = DepotProblemesSecours(File("src/main/assets/probleme_secours.json").readText())

    @Test
    fun leDepotTraduitLaReponseDeLichess() = runTest {
        val puzzle = PuzzleLichess(
            id = "xSeW5",
            fen = "r3r1k1/ppp2p2/3p1Pp1/7p/2Pbq2Q/8/PP1B2PP/R4R1K w - - 0 1",
            solution = listOf("f1f4", "e4c2", "f4d4"),
            rating = 1778,
        )
        val depot = DepotProblemesLichess(FauxLichessApi(ReponseLichess(puzzle)), secours)

        val probleme = depot.problemeDuJour()

        assertEquals("xSeW5", probleme.id)
        assertEquals(puzzle.fen, probleme.fen)
        assertEquals(listOf("f1f4", "e4c2", "f4d4"), probleme.solution)
        assertEquals(1778, probleme.classement)
        assertFalse(probleme.deSecours)
    }

    @Test
    fun sansInternetOnPrendLeProblemeDeSecours() = runTest {
        val depot = DepotProblemesLichess(FauxLichessApi(null), secours)

        val probleme = depot.problemeDuJour()

        assertEquals("HminM", probleme.id)
        assertTrue(probleme.deSecours)
    }

    @Test
    fun unProblemeSansPositionEstRemplaceParLeSecours() = runTest {
        val puzzle = PuzzleLichess(id = "abc", fen = null, solution = listOf("e2e4"), rating = 1500)
        val depot = DepotProblemesLichess(FauxLichessApi(ReponseLichess(puzzle)), secours)

        assertEquals("HminM", depot.problemeDuJour().id)
    }

    // On joue toute la solution du fichier : chaque coup doit être légal, et le dernier doit faire mat.
    @Test
    fun laSolutionDuProblemeDeSecoursFaitMat() = runTest {
        val probleme = secours.problemeDuJour()
        val plateau = Board()
        plateau.loadFromFen(probleme.fen)

        for (texte in probleme.solution) {
            val coup = Move(texte, plateau.sideToMove)
            assertTrue(coup in plateau.legalMoves())
            plateau.doMove(coup)
        }

        assertTrue(plateau.isMated)
    }
}
