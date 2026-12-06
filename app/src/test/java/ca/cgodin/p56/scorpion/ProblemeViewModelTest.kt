package ca.cgodin.p56.scorpion

import ca.cgodin.p56.scorpion.data.probleme.ProblemeDuJour
import ca.cgodin.p56.scorpion.ui.probleme.EtapeProbleme
import ca.cgodin.p56.scorpion.ui.probleme.ProblemeUiState
import ca.cgodin.p56.scorpion.ui.probleme.ProblemeViewModel
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProblemeViewModelTest {

    // La pause avant la réponse de l'adversaire, dans les tests.
    private val pause = 1000L

    // Un vrai problème de Lichess : les Blancs jouent Tf4, la dame noire fuit en c2, puis Txd4.
    private val probleme = ProblemeDuJour(
        id = "xSeW5",
        fen = "r3r1k1/ppp2p2/3p1Pp1/7p/2Pbq2Q/8/PP1B2PP/R4R1K w - - 0 1",
        solution = listOf("f1f4", "e4c2", "f4d4"),
        classement = 1778,
    )

    @Before
    fun avant() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun apres() = Dispatchers.resetMain()

    private fun nouveauViewModel() = ProblemeViewModel(FauxDepotProblemes(probleme), delaiReponse = pause)

    private fun pretDe(viewModel: ProblemeViewModel): ProblemeUiState.Pret =
        viewModel.uiState.value as ProblemeUiState.Pret

    // Jouer un coup, comme le joueur : on touche la case de départ, puis la case d'arrivée.
    private fun jouer(viewModel: ProblemeViewModel, depart: Square, arrivee: Square) {
        viewModel.surCaseTouchee(depart)
        viewModel.surCaseTouchee(arrivee)
    }

    @Test
    fun leProblemeSeChargeAuDemarrage() {
        val viewModel = nouveauViewModel()

        val etat = pretDe(viewModel)
        assertEquals(Side.WHITE, etat.couleurJoueur)
        assertEquals(1778, etat.classement)
        assertEquals(Piece.WHITE_QUEEN, etat.pieces[Square.H4])
        assertEquals(EtapeProbleme.A_TOI, etat.etape)
    }

    @Test
    fun sansReseauOnAfficheLErreurPuisOnPeutReessayer() {
        val depot = FauxDepotProblemes(probleme)
        depot.panne = true
        val viewModel = ProblemeViewModel(depot, delaiReponse = pause)

        assertEquals(ProblemeUiState.Erreur, viewModel.uiState.value)

        depot.panne = false
        viewModel.charger()

        assertTrue(viewModel.uiState.value is ProblemeUiState.Pret)
    }

    @Test
    fun unBonCoupFaitRepondreLAdversaire() = runTest {
        val viewModel = nouveauViewModel()

        jouer(viewModel, Square.F1, Square.F4)

        assertEquals(EtapeProbleme.BON_COUP, pretDe(viewModel).etape)
        assertTrue(pretDe(viewModel).adversaireJoue)

        // On fait passer la petite pause sur l'horloge du test : la dame noire va en c2.
        advanceTimeBy(pause)
        runCurrent()

        assertFalse(pretDe(viewModel).adversaireJoue)
        assertEquals(EtapeProbleme.A_TOI, pretDe(viewModel).etape)
        assertEquals(Piece.BLACK_QUEEN, pretDe(viewModel).pieces[Square.C2])
        assertNull(pretDe(viewModel).pieces[Square.E4])
    }

    @Test
    fun onNePeutPasJouerPendantLaReponseDeLAdversaire() = runTest {
        val viewModel = nouveauViewModel()
        jouer(viewModel, Square.F1, Square.F4)

        viewModel.surCaseTouchee(Square.F4)

        assertNull(pretDe(viewModel).caseChoisie)
    }

    @Test
    fun unMauvaisCoupEstAnnule() {
        val viewModel = nouveauViewModel()

        jouer(viewModel, Square.H4, Square.H5)

        val etat = pretDe(viewModel)
        assertEquals(EtapeProbleme.MAUVAIS_COUP, etat.etape)
        assertEquals(Piece.WHITE_QUEEN, etat.pieces[Square.H4])
        assertEquals(Piece.BLACK_PAWN, etat.pieces[Square.H5])

        // Le mauvais coup a vraiment été retiré du plateau de chesslib : le bon coup est encore possible.
        jouer(viewModel, Square.F1, Square.F4)
        assertEquals(EtapeProbleme.BON_COUP, pretDe(viewModel).etape)
    }

    // Comme sur Lichess : un autre coup qui fait mat est accepté, même s'il n'est pas celui de la solution.
    @Test
    fun unAutreMatQueCeluiDeLaSolutionEstAccepte() {
        val mat = ProblemeDuJour(id = "mat", fen = "k7/8/1K6/8/8/8/8/4Q2R w - - 0 1", solution = listOf("h1h8"), classement = 1000)
        val viewModel = ProblemeViewModel(FauxDepotProblemes(mat), delaiReponse = pause)

        jouer(viewModel, Square.E1, Square.E8)

        assertEquals(EtapeProbleme.RESOLU, pretDe(viewModel).etape)
    }

    // La solution demande de promouvoir le pion en cavalier ("e7e8n") : c'est bien un cavalier qui apparaît.
    @Test
    fun unePromotionEnCavalierDeLaSolutionEstJouee() {
        val promotion = ProblemeDuJour(id = "cavalier", fen = "6k1/4P3/8/8/8/8/8/K7 w - - 0 1", solution = listOf("e7e8n"), classement = 1000)
        val viewModel = ProblemeViewModel(FauxDepotProblemes(promotion), delaiReponse = pause)

        jouer(viewModel, Square.E7, Square.E8)

        assertEquals(EtapeProbleme.RESOLU, pretDe(viewModel).etape)
        assertEquals(Piece.WHITE_KNIGHT, pretDe(viewModel).pieces[Square.E8])
    }

    @Test
    fun toutelaSolutionResoutLeProbleme() = runTest {
        val viewModel = nouveauViewModel()

        jouer(viewModel, Square.F1, Square.F4)
        advanceTimeBy(pause)
        runCurrent()
        jouer(viewModel, Square.F4, Square.D4)

        assertEquals(EtapeProbleme.RESOLU, pretDe(viewModel).etape)
        assertEquals(Piece.WHITE_ROOK, pretDe(viewModel).pieces[Square.D4])
    }

    @Test
    fun recommencerRemetLaPositionDeDepart() = runTest {
        val viewModel = nouveauViewModel()
        jouer(viewModel, Square.F1, Square.F4)
        advanceTimeBy(pause)
        runCurrent()

        viewModel.recommencer()

        assertEquals(Piece.WHITE_ROOK, pretDe(viewModel).pieces[Square.F1])
        assertEquals(EtapeProbleme.A_TOI, pretDe(viewModel).etape)
    }

    @Test
    fun recommencerPendantLaPauseAnnuleLaReponse() = runTest {
        val viewModel = nouveauViewModel()
        jouer(viewModel, Square.F1, Square.F4)

        viewModel.recommencer()
        advanceTimeBy(pause)
        runCurrent()

        // La réponse prévue avant de recommencer n'a pas été jouée : la dame noire est toujours en e4.
        assertEquals(Piece.BLACK_QUEEN, pretDe(viewModel).pieces[Square.E4])
        assertEquals(Piece.WHITE_ROOK, pretDe(viewModel).pieces[Square.F1])
        assertFalse(pretDe(viewModel).adversaireJoue)
    }

    @Test
    fun quandLesNoirsJouentLeJoueurALesNoirs() {
        val problemeNoir = ProblemeDuJour(
            id = "noir",
            fen = "r5k1/p4ppp/1p2r1n1/3p2q1/P2P4/1Q2P2K/1B1NBP1P/2R3R1 b - - 1 1",
            solution = listOf("g6f4", "e3f4", "e6h6"),
            classement = 2064,
        )

        val viewModel = ProblemeViewModel(FauxDepotProblemes(problemeNoir), delaiReponse = pause)

        assertEquals(Side.BLACK, pretDe(viewModel).couleurJoueur)
    }
}
