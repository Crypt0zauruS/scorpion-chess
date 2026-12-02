package ca.cgodin.p56.scorpion

import ca.cgodin.p56.scorpion.data.joueurs.DepotJoueursEnMemoire
import ca.cgodin.p56.scorpion.data.joueurs.Joueur
import ca.cgodin.p56.scorpion.data.joueurs.Role
import ca.cgodin.p56.scorpion.ui.joueurs.JoueursViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class JoueursViewModelTest {

    private val maxence = Joueur(id = 1, nom = "Maxence", photo = "photo-maxence")

    @Before
    fun avant() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun apres() = Dispatchers.resetMain()

    @Test
    fun laListeVientDuDepot() = runTest {
        val viewModel = JoueursViewModel(DepotJoueursEnMemoire(listOf(maxence)))
        // stateIn ne lit le dépôt que si quelqu'un écoute la liste : on l'écoute en arrière-plan,
        // comme le ferait l'écran (même ligne que dans l'article "Test des Flows" du module 6).
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.joueurs.collect {} }

        assertEquals(listOf("Maxence"), viewModel.joueurs.value.map { it.nom })
    }

    @Test
    fun unAjoutDansLeDepotArriveDansLeViewModel() = runTest {
        val depot = DepotJoueursEnMemoire()
        val viewModel = JoueursViewModel(depot)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.joueurs.collect {} }

        depot.ajouter(Joueur(nom = "Magalie"))

        assertEquals(listOf("Magalie"), viewModel.joueurs.value.map { it.nom })
    }

    @Test
    fun leFormulaireExigeUnNomEtUnePhoto() {
        val viewModel = JoueursViewModel(DepotJoueursEnMemoire())

        viewModel.changerNom("Léa")
        assertFalse(viewModel.formulaire.value.estValide)

        viewModel.changerPhoto("photo-lea")
        assertTrue(viewModel.formulaire.value.estValide)

        viewModel.changerNom("   ")
        assertFalse(viewModel.formulaire.value.estValide)
    }

    @Test
    fun enregistrerUnNouveauJoueurLAjoute() = runTest {
        val viewModel = JoueursViewModel(DepotJoueursEnMemoire())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.joueurs.collect {} }

        viewModel.nouveauJoueur()
        viewModel.changerNom("Léa")
        viewModel.changerRole(Role.MAITRE)
        viewModel.changerPhoto("photo-lea")
        viewModel.enregistrer()

        val lea = viewModel.joueurs.value.single()
        assertEquals("Léa", lea.nom)
        assertEquals(Role.MAITRE, lea.role)
        assertEquals("photo-lea", lea.photo)
        assertTrue(viewModel.formulaire.value.estNouveau)
        assertEquals("", viewModel.formulaire.value.nom)
    }

    @Test
    fun modifierUnJoueurLeMetAJourSansEnCreerUnAutre() = runTest {
        val viewModel = JoueursViewModel(DepotJoueursEnMemoire(listOf(maxence)))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.joueurs.collect {} }

        viewModel.modifierJoueur(maxence)
        assertEquals("Maxence", viewModel.formulaire.value.nom)
        assertFalse(viewModel.formulaire.value.estNouveau)

        viewModel.changerNom("Max")
        viewModel.changerRole(Role.APPRENTI)
        viewModel.enregistrer()

        val joueur = viewModel.joueurs.value.single()
        assertEquals("Max", joueur.nom)
        assertEquals(Role.APPRENTI, joueur.role)
        assertEquals(1L, joueur.id)
    }

    @Test
    fun supprimerRetireLeJoueur() = runTest {
        val viewModel = JoueursViewModel(DepotJoueursEnMemoire(listOf(maxence)))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.joueurs.collect {} }

        // On était en train de modifier Maxence quand on le supprime : le formulaire doit se vider.
        viewModel.modifierJoueur(maxence)
        viewModel.supprimer(maxence)

        assertTrue(viewModel.joueurs.value.isEmpty())
        assertTrue(viewModel.formulaire.value.estNouveau)
    }

    @Test
    fun unNomTropLongEstCoupe() {
        val viewModel = JoueursViewModel(DepotJoueursEnMemoire())

        viewModel.changerNom("Abcdefghijklmnopqrstuvwxyz Abcdefghijklmnopqrstuvwxyz")

        assertEquals(JoueursViewModel.LONGUEUR_MAX_NOM, viewModel.formulaire.value.nom.length)
    }

    @Test
    fun unFormulaireIncompletNEstPasEnregistre() = runTest {
        val viewModel = JoueursViewModel(DepotJoueursEnMemoire())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.joueurs.collect {} }

        viewModel.changerNom("Sans photo")
        viewModel.enregistrer()

        assertTrue(viewModel.joueurs.value.isEmpty())
    }
}
