package ca.cgodin.p56.scorpion

import androidx.activity.ComponentActivity
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import ca.cgodin.p56.scorpion.ui.Destination
import ca.cgodin.p56.scorpion.ui.ROUTE_FORMULAIRE
import ca.cgodin.p56.scorpion.ui.ScorpionApp
import ca.cgodin.p56.scorpion.ui.theme.ScorpionTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

// Tests de la navigation : les onglets, le formulaire, le bouton Retour,
// et la différence entre le téléphone (barre en bas) et la tablette (rail + deux colonnes).
// On lance le vrai ScorpionApp avec un TestNavHostController, qui nous dit sur quelle route on est.
class NavigationTest {

    @get:Rule
    val regle = createAndroidComposeRule<ComponentActivity>()

    private lateinit var navController: TestNavHostController

    private fun texte(id: Int) = regle.activity.getString(id)

    // Affiche l'appli avec une largeur de fenêtre donnée (Compact = téléphone, Expanded = grande tablette).
    private fun afficher(taille: WindowWidthSizeClass) {
        regle.setContent {
            val contexte = LocalContext.current
            // remember : le contrôleur n'est créé qu'une fois, même si l'écran se redessine.
            navController = remember {
                TestNavHostController(contexte).apply {
                    navigatorProvider.addNavigator(ComposeNavigator())
                }
            }
            ScorpionTheme {
                ScorpionApp(tailleFenetre = taille, navController = navController)
            }
        }
        regle.waitForIdle()
    }

    private fun routeActuelle(): String? = navController.currentBackStackEntry?.destination?.route

    private fun toucherOnglet(destination: Destination) {
        regle.onNodeWithTag("onglet_${destination.name}").performClick()
        regle.waitForIdle()
    }

    private fun appuyerSurRetour() {
        regle.activityRule.scenario.onActivity { activite ->
            activite.onBackPressedDispatcher.onBackPressed()
        }
        regle.waitForIdle()
    }

    // ---------- Les onglets ----------

    @Test
    fun l_appli_demarre_sur_la_partie() {
        afficher(WindowWidthSizeClass.Compact)

        assertEquals(Destination.PARTIE.name, routeActuelle())
        regle.onNodeWithText(texte(R.string.qui_joue)).assertIsDisplayed()
    }

    @Test
    fun toucher_un_onglet_change_d_ecran() {
        afficher(WindowWidthSizeClass.Compact)

        toucherOnglet(Destination.PROBLEME)
        assertEquals(Destination.PROBLEME.name, routeActuelle())

        toucherOnglet(Destination.JOUEURS)
        assertEquals(Destination.JOUEURS.name, routeActuelle())
        regle.onNodeWithText(texte(R.string.ajouter_joueur)).assertIsDisplayed()

        toucherOnglet(Destination.PARTIE)
        assertEquals(Destination.PARTIE.name, routeActuelle())
    }

    @Test
    fun seul_l_onglet_actif_est_allume() {
        afficher(WindowWidthSizeClass.Compact)

        toucherOnglet(Destination.JOUEURS)

        regle.onNodeWithTag("onglet_JOUEURS").assertIsSelected()
        regle.onNodeWithTag("onglet_PARTIE").assertIsNotSelected()
        regle.onNodeWithTag("onglet_PROBLEME").assertIsNotSelected()
    }

    // Le bouton Retour de Joueurs ramène à la Partie (le point de départ), pas hors de l'appli.
    @Test
    fun retour_depuis_joueurs_revient_a_la_partie() {
        afficher(WindowWidthSizeClass.Compact)
        toucherOnglet(Destination.JOUEURS)

        appuyerSurRetour()

        assertEquals(Destination.PARTIE.name, routeActuelle())
    }

    // ---------- Le formulaire ----------

    @Test
    fun ajouter_un_joueur_ouvre_le_formulaire() {
        afficher(WindowWidthSizeClass.Compact)
        toucherOnglet(Destination.JOUEURS)

        regle.onNodeWithText(texte(R.string.ajouter_joueur)).performClick()
        regle.waitForIdle()

        assertEquals(ROUTE_FORMULAIRE, routeActuelle())
        regle.onNodeWithTag("champ_nom").assertIsDisplayed()
        // Le formulaire n'est pas un onglet : c'est Joueurs qui reste allumé.
        regle.onNodeWithTag("onglet_JOUEURS").assertIsSelected()
    }

    @Test
    fun annuler_le_formulaire_revient_a_la_liste() {
        afficher(WindowWidthSizeClass.Compact)
        toucherOnglet(Destination.JOUEURS)
        regle.onNodeWithText(texte(R.string.ajouter_joueur)).performClick()
        regle.waitForIdle()

        regle.onNodeWithText(texte(R.string.annuler)).performClick()
        regle.waitForIdle()

        assertEquals(Destination.JOUEURS.name, routeActuelle())
        regle.onNodeWithText(texte(R.string.ajouter_joueur)).assertIsDisplayed()
    }

    // ---------- Téléphone et tablette ----------

    @Test
    fun sur_telephone_on_voit_la_barre_du_bas_et_pas_le_rail() {
        afficher(WindowWidthSizeClass.Compact)

        regle.onNodeWithTag("barre_navigation").assertIsDisplayed()
        regle.onNodeWithTag("rail_navigation").assertDoesNotExist()
    }

    @Test
    fun sur_tablette_on_voit_le_rail_et_pas_la_barre() {
        afficher(WindowWidthSizeClass.Medium)

        regle.onNodeWithTag("rail_navigation").assertIsDisplayed()
        regle.onNodeWithTag("barre_navigation").assertDoesNotExist()
    }

    // Sur téléphone, le formulaire prend la place de la liste.
    @Test
    fun sur_telephone_le_formulaire_remplace_la_liste() {
        afficher(WindowWidthSizeClass.Compact)
        toucherOnglet(Destination.JOUEURS)

        regle.onNodeWithText(texte(R.string.ajouter_joueur)).performClick()
        regle.waitForIdle()

        regle.onNodeWithTag("champ_nom").assertIsDisplayed()
        regle.onNodeWithText(texte(R.string.ajouter_joueur)).assertDoesNotExist()
    }

    // Sur grande tablette, la liste reste à gauche pendant que le formulaire est à droite.
    @Test
    fun sur_grande_tablette_la_liste_et_le_formulaire_sont_cote_a_cote() {
        afficher(WindowWidthSizeClass.Expanded)
        toucherOnglet(Destination.JOUEURS)

        regle.onNodeWithText(texte(R.string.ajouter_joueur)).performClick()
        regle.waitForIdle()

        regle.onNodeWithTag("champ_nom").assertIsDisplayed()
        regle.onNodeWithText(texte(R.string.ajouter_joueur)).assertIsDisplayed()
    }
}