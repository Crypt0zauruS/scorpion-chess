package ca.cgodin.p56.scorpion

import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.move.Move
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReglesEchecsTest {

    @Test
    fun laPositionDeDepartOffreVingtCoups() {
        assertEquals(20, Board().legalMoves().size)
    }

    // Position fournie par Lichess : c'est le format exact du problème du jour.
    @Test
    fun unePositionLichessSeChargeEtSeJoue() {
        val plateau = Board()
        plateau.loadFromFen("r3r1k1/ppp2p2/3p1Pp1/7p/2Pbq2Q/8/PP1B2PP/R4R1K w - - 0 1")

        assertTrue(Move("f1f4", Side.WHITE) in plateau.legalMoves())
        assertFalse(Move("f1f7", Side.WHITE) in plateau.legalMoves())
    }
}
