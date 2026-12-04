package ca.cgodin.p56.scorpion

import ca.cgodin.p56.scorpion.data.moteur.MoteurMaison
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.move.Move
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// meilleurCoup est une fonction suspend : chaque test tourne dans runTest, comme les tests de coroutines du module 5.
class MoteurMaisonTest {

    private val moteur = MoteurMaison()

    // Le mat du berger : les Blancs peuvent faire mat en un coup avec la dame en f7.
    @Test
    fun leMoteurTrouveUnMatEnUnCoup() = runTest {
        val fen = "r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4"

        val coup = moteur.meilleurCoup(fen, 1)

        assertEquals(Move("h5f7", Side.WHITE), coup)
    }

    // Une dame noire laissée sans protection : même à la profondeur 1, il la prend.
    @Test
    fun leMoteurPrendUneDameOfferte() = runTest {
        val fen = "4k3/8/8/3q4/8/8/8/3QK3 w - - 0 1"

        assertEquals(Move("d1d5", Side.WHITE), moteur.meilleurCoup(fen, 1))
    }

    // Le pion d5 est protégé par le pion c6. À la profondeur 1, la dame le prend (elle ne voit pas la suite).
    // À la profondeur 2, elle voit qu'elle se ferait reprendre : elle ne le prend plus.
    @Test
    fun plusDeProfondeurEviteUnPiege() = runTest {
        val fen = "4k3/8/2p5/3p4/8/8/8/3QK3 w - - 0 1"

        assertEquals(Move("d1d5", Side.WHITE), moteur.meilleurCoup(fen, 1))
        assertNotEquals(Move("d1d5", Side.WHITE), moteur.meilleurCoup(fen, 2))
    }

    // Les Blancs sont déjà mats (le mat du lion) : aucun coup possible.
    @Test
    fun aucunCoupQuandLaPartieEstFinie() = runTest {
        val fen = "rnb1kbnr/pppp1ppp/8/4p3/6Pq/5P2/PPPPP2P/RNBQKBNR w KQkq - 1 3"

        assertNull(moteur.meilleurCoup(fen, 2))
    }

    @Test
    fun leCoupProposeEstToujoursLegal() = runTest {
        val plateau = Board()

        val coup = moteur.meilleurCoup(plateau.fen, 3)

        assertTrue(coup in plateau.legalMoves())
    }
}
