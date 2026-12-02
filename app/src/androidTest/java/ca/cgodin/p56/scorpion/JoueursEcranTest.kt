package ca.cgodin.p56.scorpion

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import ca.cgodin.p56.scorpion.data.joueurs.Joueur
import ca.cgodin.p56.scorpion.data.joueurs.Role
import ca.cgodin.p56.scorpion.ui.joueurs.FormulaireJoueur
import ca.cgodin.p56.scorpion.ui.joueurs.FormulaireJoueurEcran
import ca.cgodin.p56.scorpion.ui.joueurs.ListeJoueurs
import ca.cgodin.p56.scorpion.ui.theme.ScorpionTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

// Tests du contenu des écrans Joueurs : la liste et le formulaire.
class JoueursEcranTest {

    @get:Rule
    val regle = createAndroidComposeRule<ComponentActivity>()

    private fun texte(id: Int) = regle.activity.getString(id)

    private val maxence = Joueur(id = 1, nom = "Maxence", role = Role.JOUEUR)
    private val magalie = Joueur(id = 2, nom = "Magalie", role = Role.MAITRE)

    @Test
    fun laListeAfficheLeNomEtLeRoleDeChaqueJoueur() {
        regle.setContent {
            ScorpionTheme {
                ListeJoueurs(joueurs = listOf(maxence, magalie), surAjouter = {}, surModifier = {}, surSupprimer = {})
            }
        }

        regle.onNodeWithText("Maxence").assertIsDisplayed()
        regle.onNodeWithText("Magalie").assertIsDisplayed()
        regle.onNodeWithText(texte(R.string.role_maitre)).assertIsDisplayed()
    }

    @Test
    fun toucherModifierDonneLeBonJoueur() {
        var aModifier: Joueur? = null
        regle.setContent {
            ScorpionTheme {
                ListeJoueurs(
                    joueurs = listOf(maxence, magalie),
                    surAjouter = {},
                    surModifier = { aModifier = it },
                    surSupprimer = {},
                )
            }
        }

        regle.onNodeWithTag("modifier_2").performClick()

        assertEquals(magalie, aModifier)
    }

    @Test
    fun supprimerDemandeUneConfirmation() {
        var supprime: Joueur? = null
        regle.setContent {
            ScorpionTheme {
                ListeJoueurs(joueurs = listOf(maxence), surAjouter = {}, surModifier = {}, surSupprimer = { supprime = it })
            }
        }

        regle.onNodeWithTag("supprimer_1").performClick()
        regle.onNodeWithText(regle.activity.getString(R.string.supprimer_titre, "Maxence")).assertIsDisplayed()
        assertNull(supprime)

        regle.onNodeWithTag("confirmer_suppression").performClick()
        assertEquals(maxence, supprime)
    }

    @Test
    fun leBoutonEnregistrerResteGrisSansPhoto() {
        regle.setContent {
            ScorpionTheme {
                FormulaireJoueurEcran(
                    formulaire = FormulaireJoueur(nom = "Léa"),
                    surNom = {}, surRole = {}, surPhoto = {}, surEnregistrer = {}, surAnnuler = {},
                )
            }
        }

        regle.onNodeWithText(texte(R.string.enregistrer)).assertIsNotEnabled()
        regle.onNodeWithText(texte(R.string.formulaire_incomplet)).assertIsDisplayed()
        regle.onNodeWithTag("prendre_photo").assertIsDisplayed()
    }

    // Un bouton gris ne réagit pas au toucher : si enregistre devient vrai, c'est que le bouton était actif.
    @Test
    fun avecUnNomEtUnePhotoOnPeutEnregistrer() {
        var enregistre = false
        regle.setContent {
            ScorpionTheme {
                FormulaireJoueurEcran(
                    formulaire = FormulaireJoueur(nom = "Léa", photo = "photo"),
                    surNom = {}, surRole = {}, surPhoto = {}, surEnregistrer = { enregistre = true }, surAnnuler = {},
                )
            }
        }

        regle.onNodeWithText(texte(R.string.enregistrer)).performClick()
        assertEquals(true, enregistre)
    }

    // Comme les tests du prof : on tape du texte dans le champ, et on vérifie ce que l'écran a reçu.
    @Test
    fun taperUnNomLeTransmet() {
        var nomTape = ""
        regle.setContent {
            ScorpionTheme {
                FormulaireJoueurEcran(
                    formulaire = FormulaireJoueur(),
                    surNom = { nomTape = it }, surRole = {}, surPhoto = {}, surEnregistrer = {}, surAnnuler = {},
                )
            }
        }

        regle.onNodeWithTag("champ_nom").performTextInput("Léa")

        assertEquals("Léa", nomTape)
    }

    @Test
    fun toucherUnRoleLeChoisit() {
        var roleChoisi: Role? = null
        regle.setContent {
            ScorpionTheme {
                FormulaireJoueurEcran(
                    formulaire = FormulaireJoueur(),
                    surNom = {}, surRole = { roleChoisi = it }, surPhoto = {}, surEnregistrer = {}, surAnnuler = {},
                )
            }
        }

        regle.onNodeWithTag("role_MAITRE").performClick()
        assertEquals(Role.MAITRE, roleChoisi)
    }
}
