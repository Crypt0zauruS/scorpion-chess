package ca.cgodin.p56.scorpion.ui.probleme

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.cgodin.p56.scorpion.R
import ca.cgodin.p56.scorpion.ui.plateau.Plateau
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square

// L'écran du problème du jour (l'API de Lichess), branché à son ViewModel.
@Composable
fun ProblemeScreen(
    modifier: Modifier = Modifier,
    viewModel: ProblemeViewModel = viewModel(factory = ProblemeViewModel.Factory),
) {
    val uiState by viewModel.uiState.collectAsState()
    ProblemeContenu(
        uiState = uiState,
        surCaseTouchee = viewModel::surCaseTouchee,
        surReessayer = viewModel::charger,
        surRecommencer = viewModel::recommencer,
        modifier = modifier,
    )
}

// Un écran différent pour chacun des 3 états, comme dans Mars Photos et Bookshelf.
@Composable
fun ProblemeContenu(
    uiState: ProblemeUiState,
    surCaseTouchee: (Square) -> Unit,
    surReessayer: () -> Unit,
    surRecommencer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (uiState) {
        is ProblemeUiState.Chargement -> Centre(modifier) {
            Text(stringResource(R.string.probleme_chargement), style = MaterialTheme.typography.titleMedium)
        }
        is ProblemeUiState.Erreur -> Centre(modifier) {
            Text(stringResource(R.string.probleme_erreur), style = MaterialTheme.typography.titleMedium)
            Button(onClick = surReessayer) { Text(stringResource(R.string.reessayer)) }
        }
        is ProblemeUiState.Pret -> ProblemePret(uiState, surCaseTouchee, surRecommencer, modifier)
    }
}

@Composable
private fun Centre(modifier: Modifier, contenu: @Composable () -> Unit) {
    Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxSize().padding(16.dp)) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            contenu()
        }
    }
}

@Composable
private fun ProblemePret(
    uiState: ProblemeUiState.Pret,
    surCaseTouchee: (Square) -> Unit,
    surRecommencer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // Si le joueur a les Noirs, on retourne le plateau pour qu'il ait ses pièces en bas.
    val retourne = uiState.couleurJoueur == Side.BLACK

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize().padding(16.dp),
    ) {
        InfosProbleme(uiState)
        // La Box prend la hauteur qui reste entre le message et le bouton.
        // Le plateau se met en bas de la Box, juste au-dessus du bouton, comme dans la Partie.
        Box(contentAlignment = Alignment.BottomCenter, modifier = Modifier.weight(1f)) {
            Plateau(
                pieces = uiState.pieces,
                caseChoisie = uiState.caseChoisie,
                cibles = uiState.cibles,
                surCaseTouchee = surCaseTouchee,
                retourne = retourne,
            )
        }
        OutlinedButton(onClick = surRecommencer) { Text(stringResource(R.string.recommencer)) }
    }
}

@Composable
private fun InfosProbleme(uiState: ProblemeUiState.Pret) {
    val message = when (uiState.etape) {
        EtapeProbleme.A_TOI ->
            if (uiState.couleurJoueur == Side.WHITE) R.string.probleme_a_toi_blancs else R.string.probleme_a_toi_noirs
        EtapeProbleme.BON_COUP -> R.string.probleme_bon_coup
        EtapeProbleme.MAUVAIS_COUP -> R.string.probleme_mauvais_coup
        EtapeProbleme.RESOLU -> R.string.probleme_resolu
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(message),
            style = MaterialTheme.typography.titleLarge,
        )
        Text(
            text = stringResource(R.string.probleme_classement, uiState.classement),
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
