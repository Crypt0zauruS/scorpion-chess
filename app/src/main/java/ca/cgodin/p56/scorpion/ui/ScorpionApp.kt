package ca.cgodin.p56.scorpion.ui

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ca.cgodin.p56.scorpion.R
import ca.cgodin.p56.scorpion.ui.joueurs.FormulaireJoueurEcran
import ca.cgodin.p56.scorpion.ui.joueurs.JoueursViewModel
import ca.cgodin.p56.scorpion.ui.joueurs.ListeJoueurs
import ca.cgodin.p56.scorpion.ui.partie.PartieScreen
import ca.cgodin.p56.scorpion.ui.probleme.ProblemeScreen
import ca.cgodin.p56.scorpion.ui.theme.ScorpionTheme

// Le formulaire n'est pas un onglet : il a sa propre route, ouverte depuis la liste.
const val ROUTE_FORMULAIRE = "formulaire"

enum class Destination(@StringRes val titre: Int, val icone: ImageVector) {
    PARTIE(R.string.nav_partie, Icons.Filled.SportsEsports),
    PROBLEME(R.string.nav_probleme, Icons.Filled.Extension),
    JOUEURS(R.string.nav_joueurs, Icons.Filled.People),
}

@Composable
fun ScorpionApp(navController: NavHostController = rememberNavController()) {
    // Créé  au-dessus du NavHost pour que la liste et le formulaire partagent le même ViewModel.
    val joueursViewModel: JoueursViewModel = viewModel(factory = JoueursViewModel.Factory)

    val entree by navController.currentBackStackEntryAsState()
    val routeActuelle = entree?.destination?.route
    // Sur la route du formulaire, c'est l'onglet Joueurs qui reste allumé.
    val ongletActif = if (routeActuelle == ROUTE_FORMULAIRE) {
        Destination.JOUEURS.name
    } else {
        routeActuelle
    }

    // Changer d'onglet : on revient à la Partie (point de départ) puis on va à l'onglet voulu.
    // Retire de la pile tout ce qui est au-dessus de l'écran de départ (la Partie), en mémorisant leur état
    // saveState et restoreState gardent ce qu'on avait à l'écran, par exemple une partie en cours.
    // launchSingleTop : ne pas rouvrir l'onglet si c'est celui affiché
    val allerA: (Destination) -> Unit = { destination ->
        navController.navigate(destination.name) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            BarreNavigation(ongletActif = ongletActif, surChoisir = allerA)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Destination.PARTIE.name,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Destination.PARTIE.name) {
                PartieScreen(surAllerAuxJoueurs = { allerA(Destination.JOUEURS) })
            }
            composable(Destination.PROBLEME.name) {
                ProblemeScreen()
            }
            composable(Destination.JOUEURS.name) {
                val joueurs by joueursViewModel.joueurs.collectAsState()
                ListeJoueurs(
                    joueurs = joueurs,
                    surAjouter = {
                        joueursViewModel.nouveauJoueur()
                        navController.navigate(ROUTE_FORMULAIRE)
                    },
                    surModifier = { joueur ->
                        joueursViewModel.modifierJoueur(joueur)
                        navController.navigate(ROUTE_FORMULAIRE)
                    },
                    surSupprimer = { joueur ->
                        joueursViewModel.supprimer(joueur)
                    },
                )
            }
            composable(ROUTE_FORMULAIRE) {
                val formulaire by joueursViewModel.formulaire.collectAsState()
                FormulaireJoueurEcran(
                    formulaire = formulaire,
                    surNom = { nom -> joueursViewModel.changerNom(nom) },
                    surRole = { role -> joueursViewModel.changerRole(role) },
                    surPhoto = { photo -> joueursViewModel.changerPhoto(photo) },
                    surEnregistrer = {
                        joueursViewModel.enregistrer()
                        navController.popBackStack()
                    },
                    surAnnuler = {
                        joueursViewModel.nouveauJoueur()
                        navController.popBackStack()
                    },
                )
            }
        }
    }
}

// La barre du bas. Elle reçoit l'onglet allumé et prévient quand on en touche un.
// Elle ne connaît ni le NavController ni les ViewModel : c'est ce qui permet de la prévisualiser.
@Composable
private fun BarreNavigation(
    ongletActif: String?,
    surChoisir: (Destination) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(modifier = modifier) {
        Destination.entries.forEach { destination ->
            NavigationBarItem(
                selected = ongletActif == destination.name,
                onClick = { surChoisir(destination) },
                icon = { Icon(destination.icone, contentDescription = null) },
                label = { Text(stringResource(destination.titre)) },
            )
        }
    }
}

// Preview de la barre de navigation seule
@Preview(showBackground = true)
@Composable
private fun BarreNavigationPreview() {
    ScorpionTheme {
        BarreNavigation(ongletActif = Destination.JOUEURS.name, surChoisir = {})
    }
}

// Même barre en mode sombre pour vérifier le thème.
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BarreNavigationSombrePreview() {
    ScorpionTheme {
        BarreNavigation(ongletActif = Destination.PARTIE.name, surChoisir = {})
    }
}