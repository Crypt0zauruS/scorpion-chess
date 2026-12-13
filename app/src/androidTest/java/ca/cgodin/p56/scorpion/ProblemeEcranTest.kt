package ca.cgodin.p56.scorpion

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import ca.cgodin.p56.scorpion.ui.plateau.piecesDe
import ca.cgodin.p56.scorpion.ui.probleme.EtapeProbleme
import ca.cgodin.p56.scorpion.ui.probleme.ProblemeContenu
import ca.cgodin.p56.scorpion.ui.probleme.ProblemeUiState
import ca.cgodin.p56.scorpion.ui.theme.ScorpionTheme
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Side
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// Tests du contenu de l'écran Problème du jour, pour chacun de ses états.
// Le sens du plateau (retourné pour les Noirs) est testé à part, dans PlateauTest.
class ProblemeEcranTest {

    @get:Rule
    val regle = createAndroidComposeRule<ComponentActivity>()

    private fun texte(id: Int) = regle.activity.getString(id)

    private fun afficher(etat: ProblemeUiState, surReessayer: () -> Unit = {}) {
        regle.setContent {
            ScorpionTheme {
                ProblemeContenu(
                    uiState = etat,
                    surCaseTouchee = {},
                    surReessayer = surReessayer,
                    surRecommencer = {},
                )
            }
        }
    }

    private fun pret(couleur: Side, etape: EtapeProbleme = EtapeProbleme.A_TOI) =
        ProblemeUiState.Pret(pieces = piecesDe(Board()), couleurJoueur = couleur, classement = 1778, etape = etape)

    @Test
    fun pendantLeChargementOnLeDit() {
        afficher(ProblemeUiState.Chargement)

        regle.onNodeWithText(texte(R.string.probleme_chargement)).assertIsDisplayed()
    }

    @Test
    fun enCasDErreurOnPeutReessayer() {
        var reessaye = false
        afficher(ProblemeUiState.Erreur, surReessayer = { reessaye = true })

        regle.onNodeWithText(texte(R.string.probleme_erreur)).assertIsDisplayed()
        regle.onNodeWithText(texte(R.string.reessayer)).performClick()

        assertTrue(reessaye)
    }

    @Test
    fun leProblemeAfficheLeMessageLaDifficulteEtLePlateau() {
        afficher(pret(Side.WHITE))

        regle.onNodeWithText(texte(R.string.probleme_a_toi_blancs)).assertIsDisplayed()
        regle.onNodeWithText(regle.activity.getString(R.string.probleme_classement, 1778)).assertIsDisplayed()
        regle.onNodeWithTag("A1").assertIsDisplayed()
    }

    @Test
    fun avecLesNoirsLeMessageLeDit() {
        afficher(pret(Side.BLACK))

        regle.onNodeWithText(texte(R.string.probleme_a_toi_noirs)).assertIsDisplayed()
    }

    @Test
    fun leProblemeDeSecoursEstAnnonce() {
        afficher(pret(Side.WHITE).copy(deSecours = true))

        regle.onNodeWithText(texte(R.string.probleme_secours)).assertIsDisplayed()
    }

    @Test
    fun unProblemeResoluLeDit() {
        afficher(pret(Side.WHITE, EtapeProbleme.RESOLU))

        regle.onNodeWithText(texte(R.string.probleme_resolu)).assertIsDisplayed()
    }
}
