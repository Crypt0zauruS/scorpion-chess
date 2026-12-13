package ca.cgodin.p56.scorpion

import ca.cgodin.p56.scorpion.data.joueurs.DepotJoueursEnMemoire
import ca.cgodin.p56.scorpion.data.joueurs.Joueur
import ca.cgodin.p56.scorpion.data.joueurs.Role
import ca.cgodin.p56.scorpion.data.scorpion.Evenement
import ca.cgodin.p56.scorpion.ui.partie.PartieUiState
import ca.cgodin.p56.scorpion.ui.partie.PartieViewModel
import ca.cgodin.p56.scorpion.ui.partie.StatutPartie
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
class PartieViewModelTest {

    // Le temps que le faux moteur passe à "réfléchir" dans les tests où l'ordinateur doit prendre son temps.
    private val reflexion = 1000L

    private val maxence = Joueur(id = 1, nom = "Maxence")
    private val magalie = Joueur(id = 2, nom = "Magalie", role = Role.MAITRE)
    private val moteur = FauxMoteur()
    private val chambreur = FauxChambreur()

    // Comme dans Mars Photos : le "fil principal" des tests remplace celui de l'écran.
    // Unconfined : les coroutines du ViewModel s'exécutent tout de suite.
    @Before
    fun avant() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun apres() = Dispatchers.resetMain()

    private fun enPreparation(
        fen: String? = null,
        depot: DepotJoueursEnMemoire = DepotJoueursEnMemoire(listOf(maxence, magalie)),
        moteurDuTest: FauxMoteur = moteur,
    ) = PartieViewModel(depot, moteurDuTest, chambreur, fen)

    // Une partie à deux joueurs humains, déjà commencée.
    private fun lancee(fen: String? = null): PartieViewModel {
        val viewModel = enPreparation(fen)
        viewModel.choisirBlancs(maxence)
        viewModel.choisirNoirs(magalie)
        viewModel.commencer()
        return viewModel
    }

    // Une partie contre l'ordinateur, déjà commencée. Maxence a les Blancs.
    private fun contreOrdinateur(moteurDuTest: FauxMoteur = moteur): PartieViewModel {
        val viewModel = enPreparation(moteurDuTest = moteurDuTest)
        viewModel.choisirBlancs(maxence)
        viewModel.choisirOrdinateur()
        viewModel.commencer()
        return viewModel
    }

    private fun etatDe(viewModel: PartieViewModel): PartieUiState = viewModel.uiState.value

    // Jouer un coup, comme le joueur : on touche la case de départ, puis la case d'arrivée.
    private fun jouer(viewModel: PartieViewModel, depart: Square, arrivee: Square) {
        viewModel.surCaseTouchee(depart)
        viewModel.surCaseTouchee(arrivee)
    }

    // Choix des joueurs

    @Test
    fun laPartieCommenceParLeChoixDesJoueurs() {
        val viewModel = enPreparation()

        assertEquals(StatutPartie.PREPARATION, etatDe(viewModel).statut)
        assertEquals(listOf("Maxence", "Magalie"), etatDe(viewModel).joueurs.map { it.nom })

        viewModel.surCaseTouchee(Square.E2)
        assertNull(etatDe(viewModel).caseChoisie)
    }

    @Test
    fun onNePeutPasCommencerAvecDeuxFoisLeMemeJoueur() {
        val viewModel = enPreparation()

        viewModel.choisirBlancs(maxence)
        viewModel.choisirNoirs(maxence)
        viewModel.commencer()

        assertFalse(etatDe(viewModel).peutCommencer)
        assertEquals(StatutPartie.PREPARATION, etatDe(viewModel).statut)
    }

    @Test
    fun commencerLanceLaPartieAvecLesBlancsAuTrait() {
        val etat = etatDe(lancee())

        assertEquals(StatutPartie.EN_COURS, etat.statut)
        assertEquals(maxence, etat.joueurDe(Side.WHITE))
        assertEquals(magalie, etat.joueurDe(Side.BLACK))
        assertEquals(32, etat.pieces.size)
        assertEquals(Side.WHITE, etat.trait)
    }

    @Test
    fun unJoueurAjouteDansLeDepotApparaitDansLeChoix() = runTest {
        val depot = DepotJoueursEnMemoire(listOf(maxence, magalie))
        val viewModel = enPreparation(depot = depot)

        depot.ajouter(Joueur(nom = "Invite"))

        assertEquals(3, etatDe(viewModel).joueurs.size)
    }

    @Test
    fun unJoueurSupprimeNEstPlusChoisi() = runTest {
        val depot = DepotJoueursEnMemoire(listOf(maxence, magalie))
        val viewModel = enPreparation(depot = depot)
        viewModel.choisirBlancs(maxence)

        depot.supprimer(maxence)

        assertNull(etatDe(viewModel).blancs)
        assertFalse(etatDe(viewModel).peutCommencer)
    }

    // Pendant une partie, on supprime un joueur dans l'onglet Joueurs. À la nouvelle partie, il n'est plus choisi.
    @Test
    fun unJoueurSupprimePendantLaPartieNEstPlusChoisiApres() = runTest {
        val depot = DepotJoueursEnMemoire(listOf(maxence, magalie))
        val viewModel = enPreparation(depot = depot)
        viewModel.choisirBlancs(maxence)
        viewModel.choisirNoirs(magalie)
        viewModel.commencer()

        depot.supprimer(magalie)
        viewModel.abandonner()
        viewModel.nouvellePartie()

        assertNull(etatDe(viewModel).noirs)
        assertFalse(etatDe(viewModel).peutCommencer)
    }

    @Test
    fun unJoueurRenommeGardeSonNouveauNomDansLeChoix() = runTest {
        val depot = DepotJoueursEnMemoire(listOf(maxence, magalie))
        val viewModel = enPreparation(depot = depot)
        viewModel.choisirBlancs(maxence)

        depot.modifier(maxence.copy(nom = "Max"))

        assertEquals("Max", etatDe(viewModel).blancs?.nom)
    }

    // Pendant la partie

    @Test
    fun toucherUnPionMontreSesCoupsLegaux() {
        val viewModel = lancee()

        viewModel.surCaseTouchee(Square.E2)

        assertEquals(Square.E2, etatDe(viewModel).caseChoisie)
        assertEquals(setOf(Square.E3, Square.E4), etatDe(viewModel).cibles)
    }

    @Test
    fun onNePeutPasChoisirUnePieceAdverse() {
        val viewModel = lancee()

        viewModel.surCaseTouchee(Square.E7)

        assertNull(etatDe(viewModel).caseChoisie)
    }

    @Test
    fun unCoupLegalDeplaceLaPieceEtPasseLeTrait() {
        val viewModel = lancee()

        jouer(viewModel, Square.E2, Square.E4)

        val etat = etatDe(viewModel)
        assertEquals(Piece.WHITE_PAWN, etat.pieces[Square.E4])
        assertNull(etat.pieces[Square.E2])
        assertEquals(Side.BLACK, etat.trait)
        assertNull(etat.caseChoisie)
    }

    @Test
    fun uneCaseNonLegaleRetireLaSelectionSansJouer() {
        val viewModel = lancee()

        jouer(viewModel, Square.E2, Square.E5)

        val etat = etatDe(viewModel)
        assertEquals(Piece.WHITE_PAWN, etat.pieces[Square.E2])
        assertEquals(Side.WHITE, etat.trait)
        assertNull(etat.caseChoisie)
    }

    @Test
    fun toucherUneAutrePieceChangeLaSelection() {
        val viewModel = lancee()

        viewModel.surCaseTouchee(Square.E2)
        viewModel.surCaseTouchee(Square.G1)

        assertEquals(Square.G1, etatDe(viewModel).caseChoisie)
        assertEquals(setOf(Square.F3, Square.H3), etatDe(viewModel).cibles)
    }

    @Test
    fun leRoiAttaqueEstSignale() {
        val viewModel = lancee("4k3/8/8/8/8/8/8/R3K3 w - - 0 1")

        jouer(viewModel, Square.A1, Square.A8)

        assertTrue(etatDe(viewModel).echec)
    }

    @Test
    fun unPionAuBoutDevientUneDame() {
        val viewModel = lancee("8/P7/8/8/8/8/8/k6K w - - 0 1")

        jouer(viewModel, Square.A7, Square.A8)

        assertEquals(Piece.WHITE_QUEEN, etatDe(viewModel).pieces[Square.A8])
    }

    // Fins de partie

    @Test
    fun leMatDuBergerTermineLaPartie() {
        val viewModel = lancee()

        jouer(viewModel, Square.E2, Square.E4)
        jouer(viewModel, Square.E7, Square.E5)
        jouer(viewModel, Square.F1, Square.C4)
        jouer(viewModel, Square.B8, Square.C6)
        jouer(viewModel, Square.D1, Square.H5)
        jouer(viewModel, Square.G8, Square.F6)
        jouer(viewModel, Square.H5, Square.F7)

        val etat = etatDe(viewModel)
        assertEquals(StatutPartie.MAT, etat.statut)
        assertEquals(Side.BLACK, etat.trait)

        viewModel.surCaseTouchee(Square.E8)
        assertNull(etatDe(viewModel).caseChoisie)
    }

    @Test
    fun uneDameQuiBloqueLeRoiSansEchecDonneUnPat() {
        val viewModel = lancee("7k/8/6K1/8/8/8/8/5Q2 w - - 0 1")

        jouer(viewModel, Square.F1, Square.F7)

        assertEquals(StatutPartie.PAT, etatDe(viewModel).statut)
    }

    @Test
    fun leJoueurAuTraitPeutAbandonner() {
        val viewModel = lancee()
        jouer(viewModel, Square.E2, Square.E4)

        viewModel.abandonner()

        val etat = etatDe(viewModel)
        assertEquals(StatutPartie.ABANDON, etat.statut)
        assertEquals(Side.BLACK, etat.perdant)
    }

    @Test
    fun onNePeutPasAbandonnerAvantLeDebut() {
        val viewModel = enPreparation()

        viewModel.abandonner()

        assertEquals(StatutPartie.PREPARATION, etatDe(viewModel).statut)
    }

    @Test
    fun uneNouvellePartieRevientAuChoixEnGardantLesJoueurs() {
        val viewModel = lancee()
        jouer(viewModel, Square.E2, Square.E4)
        viewModel.abandonner()

        viewModel.nouvellePartie()

        val etat = etatDe(viewModel)
        assertEquals(StatutPartie.PREPARATION, etat.statut)
        assertEquals(maxence, etat.blancs)
        assertEquals(magalie, etat.noirs)
        assertEquals(Piece.WHITE_PAWN, etat.pieces[Square.E2])
        assertNull(etat.vanne)
        assertTrue(etat.peutCommencer)
    }

    // Contre l'ordinateur

    @Test
    fun lOrdinateurRepondApresLeCoupDuJoueur() {
        val viewModel = contreOrdinateur()

        jouer(viewModel, Square.E2, Square.E4)

        val etat = etatDe(viewModel)
        assertEquals(1, moteur.appels)
        assertEquals(Side.WHITE, etat.trait)
        assertFalse(etat.ordinateurReflechit)
        assertNull(etat.joueurDe(Side.BLACK))
    }

    @Test
    fun laForceDeLOrdinateurDependDuRoleDuJoueur() {
        val viewModel = enPreparation()
        viewModel.choisirBlancs(magalie)
        viewModel.choisirOrdinateur()
        viewModel.commencer()

        jouer(viewModel, Square.E2, Square.E4)

        assertEquals(3, moteur.derniereProfondeur)
    }

    @Test
    fun onNePeutPasJouerPendantQueLOrdinateurReflechit() = runTest {
        val viewModel = contreOrdinateur(FauxMoteur(delai = reflexion))
        jouer(viewModel, Square.E2, Square.E4)

        assertTrue(etatDe(viewModel).ordinateurReflechit)
        // C'est aux Noirs de jouer : on essaie de toucher un pion noir à la place de l'ordinateur. Refusé.
        viewModel.surCaseTouchee(Square.E7)
        assertNull(etatDe(viewModel).caseChoisie)

        // On fait avancer l'horloge du test, comme dans les tests de Race Tracker :
        // la seconde de réflexion passe sans qu'on l'attende pour de vrai.
        advanceTimeBy(reflexion)
        runCurrent()

        assertFalse(etatDe(viewModel).ordinateurReflechit)
        assertEquals(Side.WHITE, etatDe(viewModel).trait)
    }

    @Test
    fun uneReponseEnRetardEstIgnoreeApresUneNouvellePartie() = runTest {
        val viewModel = contreOrdinateur(FauxMoteur(delai = reflexion))
        jouer(viewModel, Square.E2, Square.E4)

        viewModel.nouvellePartie()
        advanceTimeBy(reflexion)
        runCurrent()

        val etat = etatDe(viewModel)
        assertEquals(StatutPartie.PREPARATION, etat.statut)
        assertEquals(32, etat.pieces.size)
        assertEquals(Piece.WHITE_PAWN, etat.pieces[Square.E2])
    }

    // Le cas que numeroPartie protège : on recommence une partie pendant que l'ordinateur réfléchit encore.
    // Sa réponse, calculée pour l'ancienne partie, arrive pendant la nouvelle : elle doit être ignorée.
    @Test
    fun laReponseDUneAnciennePartieNEstPasJoueeDansLaNouvelle() = runTest {
        val viewModel = contreOrdinateur(FauxMoteur(delai = reflexion))
        jouer(viewModel, Square.E2, Square.E4)

        viewModel.nouvellePartie()
        viewModel.commencer()
        viewModel.surCaseTouchee(Square.E2)
        advanceTimeBy(reflexion)
        runCurrent()

        val etat = etatDe(viewModel)
        assertEquals(Side.WHITE, etat.trait)
        assertEquals(32, etat.pieces.size)
        assertEquals(Square.E2, etat.caseChoisie)
    }

    @Test
    fun contreLOrdinateurCestLHumainQuiAbandonne() = runTest {
        val viewModel = contreOrdinateur(FauxMoteur(delai = reflexion))
        jouer(viewModel, Square.E2, Square.E4)

        viewModel.abandonner()
        advanceTimeBy(reflexion)
        runCurrent()

        val etat = etatDe(viewModel)
        assertEquals(StatutPartie.ABANDON, etat.statut)
        assertEquals(Side.WHITE, etat.perdant)
        assertFalse(etat.ordinateurReflechit)
        // Le coup de l'ordinateur, arrivé après l'abandon, n'a pas été joué : c'est toujours son tour.
        assertEquals(Side.BLACK, etat.trait)
    }

    // Le Scorpion

    @Test
    fun leModeMoqueurCommenteLeCoupDuJoueur() {
        val viewModel = lancee()

        jouer(viewModel, Square.E2, Square.E4)

        assertEquals("Vanne pour Maxence", etatDe(viewModel).vanne)
        assertEquals(Role.JOUEUR, chambreur.dernierContexte?.role)
        assertEquals(Evenement.COUP, chambreur.dernierContexte?.evenement)
    }

    @Test
    fun unePriseEstRaconteeAuScorpion() {
        val viewModel = lancee()

        jouer(viewModel, Square.E2, Square.E4)
        jouer(viewModel, Square.D7, Square.D5)
        jouer(viewModel, Square.E4, Square.D5)

        assertEquals(Evenement.PRISE, chambreur.dernierContexte?.evenement)
        assertEquals("Maxence", chambreur.dernierContexte?.nom)
    }

    // La prise "en passant" : le pion arrive sur une case vide, mais il prend quand même le pion d'à côté.
    @Test
    fun laPriseEnPassantEstRaconteeCommeUnePrise() {
        val viewModel = lancee()

        jouer(viewModel, Square.E2, Square.E4)
        jouer(viewModel, Square.A7, Square.A6)
        jouer(viewModel, Square.E4, Square.E5)
        jouer(viewModel, Square.D7, Square.D5)
        jouer(viewModel, Square.E5, Square.D6)

        assertEquals(Evenement.PRISE, chambreur.dernierContexte?.evenement)
        assertNull(etatDe(viewModel).pieces[Square.D5])
    }

    // La dame blanche arrive en h5 : plus rien ne la sépare du roi noir.
    @Test
    fun unEchecEstRaconteAuScorpion() {
        val viewModel = lancee()

        jouer(viewModel, Square.E2, Square.E4)
        jouer(viewModel, Square.F7, Square.F5)
        jouer(viewModel, Square.D1, Square.H5)

        assertEquals(Evenement.ECHEC, chambreur.dernierContexte?.evenement)
    }

    // Le roi va de e1 à g1, et la tour passe de l'autre côté, en f1.
    @Test
    fun leRoqueEstRaconteAuScorpion() {
        val viewModel = lancee()

        jouer(viewModel, Square.E2, Square.E4)
        jouer(viewModel, Square.E7, Square.E5)
        jouer(viewModel, Square.G1, Square.F3)
        jouer(viewModel, Square.B8, Square.C6)
        jouer(viewModel, Square.F1, Square.C4)
        jouer(viewModel, Square.F8, Square.C5)
        jouer(viewModel, Square.E1, Square.G1)

        assertEquals(Evenement.ROQUE, chambreur.dernierContexte?.evenement)
        assertEquals(Piece.WHITE_ROOK, etatDe(viewModel).pieces[Square.F1])
    }

    // Un roi qui avance d'une seule case ne roque pas : c'est un coup ordinaire.
    @Test
    fun unPetitCoupDeRoiNEstPasUnRoque() {
        val viewModel = lancee()

        jouer(viewModel, Square.E2, Square.E4)
        jouer(viewModel, Square.E7, Square.E5)
        jouer(viewModel, Square.E1, Square.E2)

        assertEquals(Evenement.COUP, chambreur.dernierContexte?.evenement)
    }

    // Le mat du berger : la dame prend en f7. C'est une prise, un échec et un mat : le Scorpion raconte le mat.
    @Test
    fun leMatPasseAvantLEchecEtLaPrise() {
        val viewModel = lancee("r1bqkb1r/pppp1ppp/2n2n2/4p2Q/2B1P3/8/PPPP1PPP/RNB1K1NR w KQkq - 4 4")

        jouer(viewModel, Square.H5, Square.F7)

        assertEquals(Evenement.MAT, chambreur.dernierContexte?.evenement)
    }

    @Test
    fun sansModeMoqueurLeScorpionSeTait() {
        val viewModel = enPreparation()
        viewModel.changerModeMoqueur(false)
        viewModel.choisirBlancs(maxence)
        viewModel.choisirNoirs(magalie)
        viewModel.commencer()

        jouer(viewModel, Square.E2, Square.E4)

        assertNull(etatDe(viewModel).vanne)
    }
}
