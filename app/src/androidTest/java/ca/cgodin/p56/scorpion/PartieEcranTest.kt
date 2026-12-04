package ca.cgodin.p56.scorpion

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import ca.cgodin.p56.scorpion.data.joueurs.DepotJoueursEnMemoire
import ca.cgodin.p56.scorpion.data.joueurs.Joueur
import ca.cgodin.p56.scorpion.data.moteur.MoteurMaison
import ca.cgodin.p56.scorpion.data.scorpion.ChambreurHorsLigne
import ca.cgodin.p56.scorpion.ui.partie.PartieScreen
import ca.cgodin.p56.scorpion.ui.partie.PartieViewModel
import ca.cgodin.p56.scorpion.ui.theme.ScorpionTheme
import org.junit.Rule
import org.junit.Test

// Tests du contenu de l'écran Partie : on touche l'écran comme un vrai joueur et on vérifie ce qui s'affiche.
class PartieEcranTest {

    @get:Rule
    val regle = createAndroidComposeRule<ComponentActivity>()

    private val deuxJoueurs = listOf(Joueur(id = 1, nom = "Maxence"), Joueur(id = 2, nom = "Magalie"))

    // Affiche l'écran Partie avec un dépôt en mémoire, pour ne pas dépendre de la vraie base Room.
    private fun afficher(joueurs: List<Joueur> = deuxJoueurs) {
        val viewModel = PartieViewModel(DepotJoueursEnMemoire(joueurs), MoteurMaison(), ChambreurHorsLigne())
        regle.setContent {
            ScorpionTheme {
                PartieScreen(viewModel = viewModel)
            }
        }
    }

    private fun texte(id: Int) = regle.activity.getString(id)

    private fun choisirEtCommencer() {
        regle.onNodeWithTag("blancs_1").performClick()
        regle.onNodeWithTag("noirs_2").performClick()
        regle.onNodeWithText(texte(R.string.commencer)).performClick()
    }

    @Test
    fun sansProfilOnProposeDAllerAuxJoueurs() {
        afficher(joueurs = listOf())

        regle.onNodeWithText(texte(R.string.aucun_profil)).assertIsDisplayed()
        regle.onNodeWithText(texte(R.string.aller_aux_joueurs)).assertIsDisplayed()
    }

    @Test
    fun leChoixDesJoueursVientAvantLePlateau() {
        afficher()
        regle.onNodeWithText(texte(R.string.qui_joue)).assertIsDisplayed()
        regle.onNodeWithText(texte(R.string.commencer)).assertIsNotEnabled()

        regle.onNodeWithTag("blancs_1").performClick()
        regle.onNodeWithTag("noirs_2").performClick()

        // Le bouton est devenu actif : le toucher lance la partie, et le plateau apparaît.
        regle.onNodeWithText(texte(R.string.commencer)).performClick()
        regle.onNodeWithTag("A8").assertIsDisplayed()
    }

    @Test
    fun apresLeChoixLePlateauEtLeTraitApparaissent() {
        afficher()
        choisirEtCommencer()

        regle.onNodeWithTag("A8").assertIsDisplayed()
        regle.onNodeWithText(regle.activity.getString(R.string.trait_a, "Maxence")).assertIsDisplayed()
    }

    @Test
    fun jouerUnCoupPasseLeTraitALAutreJoueur() {
        afficher()
        choisirEtCommencer()

        regle.onNodeWithTag("E2").performClick()
        regle.onNodeWithTag("E4").performClick()

        regle.onNodeWithText(regle.activity.getString(R.string.trait_a, "Magalie")).assertIsDisplayed()
    }

    @Test
    fun leScorpionCommenteLeCoupEnModeMoqueur() {
        afficher()
        choisirEtCommencer()

        regle.onNodeWithTag("E2").performClick()
        regle.onNodeWithTag("E4").performClick()

        regle.onNodeWithTag("vanne").assertIsDisplayed()
    }

    @Test
    fun sansModeMoqueurLeScorpionSeTait() {
        afficher()
        regle.onNodeWithTag("mode_moqueur").performClick()
        choisirEtCommencer()

        regle.onNodeWithTag("E2").performClick()
        regle.onNodeWithTag("E4").performClick()

        regle.onNodeWithTag("vanne").assertDoesNotExist()
    }

    @Test
    fun abandonnerDemandeConfirmationPuisTermineLaPartie() {
        afficher()
        choisirEtCommencer()

        regle.onNodeWithText(texte(R.string.abandonner)).performClick()
        regle.onNodeWithText(texte(R.string.abandon_titre)).assertIsDisplayed()
        regle.onNodeWithTag("confirmer_abandon").performClick()

        regle.onNodeWithText(regle.activity.getString(R.string.abandon, "Maxence", "Magalie")).assertIsDisplayed()
        regle.onNodeWithText(texte(R.string.nouvelle_partie)).assertIsDisplayed()
    }

    @Test
    fun onPeutChoisirLOrdinateurPourLesNoirs() {
        afficher()
        regle.onNodeWithTag("blancs_1").performClick()
        regle.onNodeWithTag("noirs_ordinateur").performClick()
        regle.onNodeWithText(texte(R.string.commencer)).performClick()

        val affiche = regle.activity.getString(R.string.affiche, "Maxence", texte(R.string.nom_ordinateur))
        regle.onNodeWithText(affiche).assertIsDisplayed()
    }
}
