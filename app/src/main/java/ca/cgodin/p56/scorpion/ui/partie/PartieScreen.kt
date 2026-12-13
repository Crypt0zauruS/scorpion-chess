package ca.cgodin.p56.scorpion.ui.partie

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.cgodin.p56.scorpion.R
import ca.cgodin.p56.scorpion.data.joueurs.Joueur
import ca.cgodin.p56.scorpion.data.joueurs.Role
import ca.cgodin.p56.scorpion.ui.plateau.Plateau
import ca.cgodin.p56.scorpion.ui.plateau.piecesDe
import ca.cgodin.p56.scorpion.ui.theme.ScorpionTheme
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square

// L'écran Partie, branché à son ViewModel.
// surAllerAuxJoueurs : ce que fait le bouton "Aller aux joueurs". L'écran ne navigue pas lui-même, il prévient.
// Par défaut il ne fait rien : c'est la navigation qui donnera la vraie fonction.
@Composable
fun PartieScreen(
    modifier: Modifier = Modifier,
    surAllerAuxJoueurs: () -> Unit = {},
    viewModel: PartieViewModel = viewModel(factory = PartieViewModel.Factory),
) {
    // collectAsState : chaque nouvel état du ViewModel redessine l'écran (la recomposition).
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.statut == StatutPartie.PREPARATION) {
        ChoixDesJoueurs(
            uiState = uiState,
            surChoisirBlancs = viewModel::choisirBlancs,
            surChoisirNoirs = viewModel::choisirNoirs,
            surChoisirOrdinateur = viewModel::choisirOrdinateur,
            surModeMoqueur = viewModel::changerModeMoqueur,
            surCommencer = viewModel::commencer,
            surAllerAuxJoueurs = surAllerAuxJoueurs,
            modifier = modifier,
        )
    } else {
        PartieEnCours(
            uiState = uiState,
            surCaseTouchee = viewModel::surCaseTouchee,
            surAbandonner = viewModel::abandonner,
            surNouvellePartie = viewModel::nouvellePartie,
            modifier = modifier,
        )
    }
}

// Le choix des joueurs. L'état descend en paramètre, les événements remontent par les fonctions.
@Composable
fun ChoixDesJoueurs(
    uiState: PartieUiState,
    surChoisirBlancs: (Joueur) -> Unit,
    surChoisirNoirs: (Joueur) -> Unit,
    surChoisirOrdinateur: () -> Unit,
    surModeMoqueur: (Boolean) -> Unit,
    surCommencer: () -> Unit,
    surAllerAuxJoueurs: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (uiState.joueurs.isEmpty()) {
        // Sans aucun profil, on ne peut pas jouer : on propose d'aller en créer un.
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Text(stringResource(R.string.qui_joue), style = MaterialTheme.typography.headlineSmall)
            Text(stringResource(R.string.aucun_profil))
            Button(onClick = surAllerAuxJoueurs) { Text(stringResource(R.string.aller_aux_joueurs)) }
        }
    } else {
        // Tout l'un sous l'autre, et l'écran défile si la liste est longue.
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Text(stringResource(R.string.qui_joue), style = MaterialTheme.typography.headlineSmall)
            ChoixBlancs(uiState = uiState, surChoisirBlancs = surChoisirBlancs)
            ChoixNoirs(uiState = uiState, surChoisirNoirs = surChoisirNoirs, surChoisirOrdinateur = surChoisirOrdinateur)
            ModeMoqueur(actif = uiState.modeMoqueur, surModeMoqueur = surModeMoqueur)
            BoutonCommencer(uiState = uiState, surCommencer = surCommencer)
        }
    }
}

// Les Blancs : toujours un joueur humain.
@Composable
private fun ChoixBlancs(uiState: PartieUiState, surChoisirBlancs: (Joueur) -> Unit, modifier: Modifier = Modifier) {
    GroupeDeChoix(titre = R.string.blancs, modifier = modifier) {
        uiState.joueurs.forEach { joueur ->
            OptionRadio(
                texte = joueur.nom,
                choisi = uiState.blancs?.id == joueur.id,
                surChoix = { surChoisirBlancs(joueur) },
                tag = "blancs_${joueur.id}",
            )
        }
    }
}

// Les Noirs : un joueur humain, ou l'ordinateur.
@Composable
private fun ChoixNoirs(
    uiState: PartieUiState,
    surChoisirNoirs: (Joueur) -> Unit,
    surChoisirOrdinateur: () -> Unit,
    modifier: Modifier = Modifier,
) {
    GroupeDeChoix(titre = R.string.noirs, modifier = modifier) {
        uiState.joueurs.forEach { joueur ->
            OptionRadio(
                texte = joueur.nom,
                choisi = !uiState.contreOrdinateur && uiState.noirs?.id == joueur.id,
                surChoix = { surChoisirNoirs(joueur) },
                tag = "noirs_${joueur.id}",
            )
        }
        OptionRadio(
            texte = stringResource(R.string.ordinateur),
            choisi = uiState.contreOrdinateur,
            surChoix = surChoisirOrdinateur,
            tag = "noirs_ordinateur",
        )
    }
}

// Le mode moqueur, avec un Switch comme l'arrondi du pourboire dans Tip Time.
@Composable
private fun ModeMoqueur(actif: Boolean, surModeMoqueur: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.mode_moqueur), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(R.string.mode_moqueur_detail), style = MaterialTheme.typography.bodyMedium)
        }
        Switch(
            checked = actif,
            onCheckedChange = surModeMoqueur,
            modifier = Modifier.testTag("mode_moqueur"),
        )
    }
}

// Le bouton Commencer, gris tant que le choix n'est pas complet.
// Au-dessus, un message si on a choisi deux fois le même joueur.
@Composable
private fun BoutonCommencer(uiState: PartieUiState, surCommencer: () -> Unit) {
    val memeJoueur = !uiState.contreOrdinateur && uiState.blancs != null && uiState.blancs.id == uiState.noirs?.id
    if (memeJoueur) {
        Text(stringResource(R.string.joueurs_differents), color = MaterialTheme.colorScheme.error)
    }
    Button(onClick = surCommencer, enabled = uiState.peutCommencer) {
        Text(stringResource(R.string.commencer))
    }
}

// Un titre et une liste de boutons radio en dessous.
// contenu : les boutons à afficher, passés comme un bloc de code (comme le contenu d'une Column).
@Composable
private fun GroupeDeChoix(@StringRes titre: Int, modifier: Modifier = Modifier, contenu: @Composable () -> Unit) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(stringResource(titre), style = MaterialTheme.typography.titleMedium)
        contenu()
    }
}

// Une ligne touchable avec un bouton radio, comme les options de Cupcake.
// clickable sur toute la ligne : on peut toucher le nom, pas seulement le petit rond.
@Composable
private fun OptionRadio(texte: String, choisi: Boolean, surChoix: () -> Unit, tag: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = surChoix)
            .testTag(tag),
    ) {
        RadioButton(selected = choisi, onClick = surChoix)
        Text(texte)
    }
}

// La partie elle-même : le plateau, les messages et les boutons.
@Composable
fun PartieEnCours(
    uiState: PartieUiState,
    surCaseTouchee: (Square) -> Unit,
    surAbandonner: () -> Unit,
    surNouvellePartie: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Le nom à afficher pour l'ordinateur, lu une fois ici et donné aux fonctions qui en ont besoin.
    val nomOrdinateur = stringResource(R.string.nom_ordinateur)

    // La fenêtre "Abandonner la partie ?" est-elle ouverte ? Un état qui ne concerne que l'écran.
    // Il est déclaré ici et pas dans le bouton, puis il descend en paramètre :
    // c'est le hissage d'état (state hoisting) de Tip Time.
    var confirmerAbandon by rememberSaveable { mutableStateOf(false) }

    // BoxWithConstraints donne la largeur et la hauteur disponibles.
    // Plus large que haut (téléphone couché, tablette en paysage) : le plateau passe à côté des infos.
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val paysage = maxWidth > maxHeight

        // Les trois morceaux de l'écran, décrits une seule fois puis placés selon l'orientation.
        val infos: @Composable () -> Unit = {
            InfosPartie(uiState, nomOrdinateur)
        }
        val plateau: @Composable () -> Unit = {
            Plateau(
                pieces = uiState.pieces,
                caseChoisie = uiState.caseChoisie,
                cibles = uiState.cibles,
                surCaseTouchee = surCaseTouchee,
            )
        }
        val boutons: @Composable () -> Unit = {
            BoutonsPartie(
                uiState = uiState,
                nomOrdinateur = nomOrdinateur,
                confirmerAbandon = confirmerAbandon,
                surConfirmerAbandon = { confirmerAbandon = it },
                surAbandonner = surAbandonner,
                surNouvellePartie = surNouvellePartie,
            )
        }

        if (paysage) {
            // Paysage : le plateau à gauche, les infos et les boutons à droite.
            // La colonne de droite défile si l'écran est trop bas pour tout montrer.
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(1f).fillMaxHeight()) {
                    plateau()
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                ) {
                    infos()
                    boutons()
                }
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
            ) {
                infos()
                // La Box prend toute la hauteur qui reste entre les messages et les boutons.
                // Le plateau carré se met en bas de la Box, juste au-dessus des boutons :
                // il ne bouge pas quand le message du haut change de taille (une vanne d'une ou trois lignes).
                Box(contentAlignment = Alignment.BottomCenter, modifier = Modifier.weight(1f)) {
                    plateau()
                }
                boutons()
            }
        }
    }
}

// Le message principal, qui joue contre qui, et la vanne du Scorpion s'il en a une.
@Composable
private fun InfosPartie(uiState: PartieUiState, nomOrdinateur: String) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        MessagePartie(uiState, nomOrdinateur)
        Text(
            text = stringResource(
                R.string.affiche,
                nomDe(uiState, Side.WHITE, nomOrdinateur),
                nomDe(uiState, Side.BLACK, nomOrdinateur),
            ),
            style = MaterialTheme.typography.bodyMedium,
        )
        if (uiState.ordinateurReflechit) {
            Text(stringResource(R.string.ordinateur_reflechit), style = MaterialTheme.typography.bodyMedium)
        }
        val vanne = uiState.vanne
        if (vanne != null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = nomOrdinateur, style = MaterialTheme.typography.labelLarge)
                    // 3 lignes au plus, comme les titres de livres dans Bookshelf : une longue vanne ne pousse pas le plateau.
                    Text(
                        text = vanne,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("vanne"),
                    )
                }
            }
        }
    }
}

// Le grand message en haut : à qui le tour, échec, mat, pat, nulle ou abandon.
@Composable
private fun MessagePartie(uiState: PartieUiState, nomOrdinateur: String) {
    val auTrait = nomDe(uiState, uiState.trait, nomOrdinateur)
    val adversaire = nomDe(uiState, uiState.trait.flip(), nomOrdinateur)
    val message = when (uiState.statut) {
        // Au mat, c'est le camp qui a le trait qui est mat : l'autre gagne.
        StatutPartie.MAT -> stringResource(R.string.mat, adversaire)
        StatutPartie.ABANDON -> {
            val perdant = uiState.perdant ?: uiState.trait
            stringResource(
                R.string.abandon,
                nomDe(uiState, perdant, nomOrdinateur),
                nomDe(uiState, perdant.flip(), nomOrdinateur),
            )
        }
        StatutPartie.PAT -> stringResource(R.string.pat)
        StatutPartie.NULLE -> stringResource(R.string.nulle)
        StatutPartie.EN_COURS, StatutPartie.PREPARATION ->
            stringResource(if (uiState.echec) R.string.echec_a else R.string.trait_a, auTrait)
    }
    Text(text = message, style = MaterialTheme.typography.titleLarge)
}

@Composable
private fun BoutonsPartie(
    uiState: PartieUiState,
    nomOrdinateur: String,
    confirmerAbandon: Boolean,
    surConfirmerAbandon: (Boolean) -> Unit,
    surAbandonner: () -> Unit,
    surNouvellePartie: () -> Unit,
) {
    if (uiState.statut == StatutPartie.EN_COURS) {
        BoutonAbandon(uiState, nomOrdinateur, confirmerAbandon, surConfirmerAbandon, surAbandonner)
    } else {
        Button(onClick = surNouvellePartie) { Text(stringResource(R.string.nouvelle_partie)) }
    }
}

// Le bouton Abandonner et sa fenêtre de confirmation.
// confirmer : la fenêtre est-elle ouverte (l'état vient de PartieEnCours, il descend en paramètre).
// surConfirmer : pour l'ouvrir ou la fermer (l'événement remonte).
@Composable
private fun BoutonAbandon(
    uiState: PartieUiState,
    nomOrdinateur: String,
    confirmer: Boolean,
    surConfirmer: (Boolean) -> Unit,
    surAbandonner: () -> Unit,
) {
    OutlinedButton(onClick = { surConfirmer(true) }) { Text(stringResource(R.string.abandonner)) }

    if (confirmer) {
        val perdant = uiState.campQuiAbandonne
        AlertDialog(
            onDismissRequest = { surConfirmer(false) },
            title = { Text(stringResource(R.string.abandon_titre)) },
            text = {
                Text(
                    stringResource(
                        R.string.abandon_question,
                        nomDe(uiState, perdant, nomOrdinateur),
                        nomDe(uiState, perdant.flip(), nomOrdinateur),
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        surConfirmer(false)
                        surAbandonner()
                    },
                    modifier = Modifier.testTag("confirmer_abandon"),
                ) { Text(stringResource(R.string.abandonner)) }
            },
            dismissButton = {
                TextButton(onClick = { surConfirmer(false) }) { Text(stringResource(R.string.annuler)) }
            },
        )
    }
}

// Le nom à afficher pour un camp : le joueur humain, ou "Scorpion" pour l'ordinateur.
// Une fonction ordinaire (pas @Composable) : le nom de l'ordinateur lui est donné en paramètre.
private fun nomDe(uiState: PartieUiState, camp: Side, nomOrdinateur: String): String =
    uiState.joueurDe(camp)?.nom ?: nomOrdinateur

// Un état de partie pour les previews : les deux joueurs, la position de départ et une vanne du Scorpion.
// Une fonction et pas une val : l'exemple n'est construit que dans les previews, jamais au lancement de l'appli.
private fun partieExemple() = PartieUiState(
    blancs = Joueur(id = 1, nom = "Magalie", role = Role.MAITRE),
    noirs = Joueur(id = 2, nom = "Maxence", role = Role.JOUEUR),
    pieces = piecesDe(Board()),
    statut = StatutPartie.EN_COURS,
    vanne = "Intéressant, Magalie... Non, en fait, pas tant que ça.",
)

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun PartieEnCoursPortraitPreview() {
    ScorpionTheme {
        PartieEnCours(uiState = partieExemple(), surCaseTouchee = {}, surAbandonner = {}, surNouvellePartie = {})
    }
}

// Le téléphone couché : le plateau est à côté des infos.
@Preview(showBackground = true, widthDp = 800, heightDp = 360)
@Composable
private fun PartieEnCoursPaysagePreview() {
    ScorpionTheme {
        PartieEnCours(uiState = partieExemple(), surCaseTouchee = {}, surAbandonner = {}, surNouvellePartie = {})
    }
}
