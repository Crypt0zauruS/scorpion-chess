package ca.cgodin.p56.scorpion.ui.joueurs

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.cgodin.p56.scorpion.R
import ca.cgodin.p56.scorpion.data.joueurs.Joueur
import ca.cgodin.p56.scorpion.data.joueurs.Role
import ca.cgodin.p56.scorpion.ui.theme.ScorpionTheme

// L'écran Joueurs au complet : il prend le ViewModel et choisit quoi afficher.
// Pour l'instant, il n'y a pas encore de navigation : un simple état choisit entre la liste et le formulaire.
// rememberSaveable : si on tourne le téléphone, on reste sur le même affichage.
@Composable
fun JoueursScreen(
    modifier: Modifier = Modifier,
    viewModel: JoueursViewModel = viewModel(factory = JoueursViewModel.Factory),
) {
    val joueurs by viewModel.joueurs.collectAsState()
    val formulaire by viewModel.formulaire.collectAsState()
    var formulaireOuvert by rememberSaveable { mutableStateOf(false) }

    if (formulaireOuvert) {
        FormulaireJoueurEcran(
            formulaire = formulaire,
            surNom = viewModel::changerNom,
            surRole = viewModel::changerRole,
            surPhoto = viewModel::changerPhoto,
            surEnregistrer = {
                viewModel.enregistrer()
                formulaireOuvert = false
            },
            surAnnuler = {
                // On vide le formulaire : ce qu'on a annulé ne doit pas revenir plus tard.
                viewModel.nouveauJoueur()
                formulaireOuvert = false
            },
            modifier = modifier,
        )
    } else {
        ListeJoueurs(
            joueurs = joueurs,
            surAjouter = {
                viewModel.nouveauJoueur()
                formulaireOuvert = true
            },
            surModifier = { joueur ->
                viewModel.modifierJoueur(joueur)
                formulaireOuvert = true
            },
            surSupprimer = viewModel::supprimer,
            modifier = modifier,
        )
    }
}

// La liste des joueurs (le "Read" du CRUD), avec les boutons pour ajouter, modifier et supprimer.
// Cet écran ne connaît pas le ViewModel : il reçoit la liste et prévient quand on touche un bouton.
// C'est ce qui le rend facile à tester et à prévisualiser.
@Composable
fun ListeJoueurs(
    joueurs: List<Joueur>,
    surAjouter: () -> Unit,
    surModifier: (Joueur) -> Unit,
    surSupprimer: (Joueur) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Le joueur qu'on s'apprête à supprimer. Tant qu'il n'est pas null, la fenêtre de confirmation est affichée.
    // C'est un état qui ne concerne que l'écran, donc un simple remember suffit.
    var aSupprimer by remember { mutableStateOf<Joueur?>(null) }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Button(onClick = surAjouter, modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.ajouter_joueur))
        }
        if (joueurs.isEmpty()) {
            Text(stringResource(R.string.aucun_joueur), style = MaterialTheme.typography.bodyLarge)
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // key : Compose reconnaît chaque carte par l'id du joueur, même si la liste change d'ordre.
            items(joueurs, key = { it.id }) { joueur ->
                CarteJoueur(
                    joueur = joueur,
                    surModifier = { surModifier(joueur) },
                    surSupprimer = { aSupprimer = joueur },
                )
            }
        }
    }

    // La fenêtre "Supprimer ?" : on ne supprime vraiment qu'après confirmation.
    val joueurASupprimer = aSupprimer
    if (joueurASupprimer != null) {
        AlertDialog(
            onDismissRequest = { aSupprimer = null },
            title = { Text(stringResource(R.string.supprimer_titre, joueurASupprimer.nom)) },
            text = { Text(stringResource(R.string.supprimer_texte)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        surSupprimer(joueurASupprimer)
                        aSupprimer = null
                    },
                    modifier = Modifier.testTag("confirmer_suppression"),
                ) { Text(stringResource(R.string.supprimer)) }
            },
            dismissButton = {
                TextButton(onClick = { aSupprimer = null }) { Text(stringResource(R.string.annuler)) }
            },
        )
    }
}

// Une carte par joueur : sa photo, son nom, son rôle, et deux petits boutons.
@Composable
private fun CarteJoueur(
    joueur: Joueur,
    surModifier: () -> Unit,
    surSupprimer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        colors = couleursSelonLeRole(joueur.role),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(12.dp),
        ) {
            PhotoJoueur(
                photo = joueur.photo,
                description = stringResource(R.string.photo_de, joueur.nom),
                modifier = Modifier.size(56.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(joueur.nom, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(joueur.role.titre), style = MaterialTheme.typography.bodyMedium)
            }
            IconButton(onClick = surModifier, modifier = Modifier.testTag("modifier_${joueur.id}")) {
                Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.modifier))
            }
            IconButton(onClick = surSupprimer, modifier = Modifier.testTag("supprimer_${joueur.id}")) {
                Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.supprimer))
            }
        }
    }
}

// La couleur de la carte dépend du rôle : olive pour l'Apprenti, beige pour le Joueur, roux pour le Maître.
// On reprend les couleurs du thème (Color.kt) : elles changent toutes seules en mode sombre,
// et le contraste entre le texte et le fond a déjà été vérifié.
// On donne aussi contentColor : c'est la couleur du texte et des icônes posés sur la carte.
@Composable
private fun couleursSelonLeRole(role: Role): CardColors {
    val couleurs = MaterialTheme.colorScheme
    return when (role) {
        Role.APPRENTI -> CardDefaults.cardColors(
            containerColor = couleurs.tertiaryContainer,
            contentColor = couleurs.onTertiaryContainer,
        )
        Role.JOUEUR -> CardDefaults.cardColors(
            containerColor = couleurs.surfaceVariant,
            contentColor = couleurs.onSurfaceVariant,
        )
        Role.MAITRE -> CardDefaults.cardColors(
            containerColor = couleurs.primaryContainer,
            contentColor = couleurs.onPrimaryContainer,
        )
    }
}

// Un joueur de chaque rôle, pour voir les trois couleurs dans les previews.
private val joueursExemple = listOf(
    Joueur(id = 1, nom = "Léa", role = Role.APPRENTI),
    Joueur(id = 2, nom = "Maxence", role = Role.JOUEUR),
    Joueur(id = 3, nom = "Magalie", role = Role.MAITRE),
)

@Preview(showBackground = true)
@Composable
private fun ListeJoueursPreview() {
    ScorpionTheme {
        ListeJoueurs(
            joueurs = joueursExemple,
            surAjouter = {},
            surModifier = {},
            surSupprimer = {},
        )
    }
}

// Même liste en mode sombre.
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ListeJoueursSombrePreview() {
    ScorpionTheme {
        ListeJoueurs(
            joueurs = joueursExemple,
            surAjouter = {},
            surModifier = {},
            surSupprimer = {},
        )
    }
}
