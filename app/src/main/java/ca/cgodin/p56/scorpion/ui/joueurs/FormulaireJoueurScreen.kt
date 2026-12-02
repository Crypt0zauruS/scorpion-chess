package ca.cgodin.p56.scorpion.ui.joueurs

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ca.cgodin.p56.scorpion.R
import ca.cgodin.p56.scorpion.data.joueurs.Role
import ca.cgodin.p56.scorpion.ui.theme.ScorpionTheme

// Le formulaire pour créer (Create) ou modifier (Update) un joueur : photo, nom, rôle.
@Composable
fun FormulaireJoueurEcran(
    formulaire: FormulaireJoueur,
    surNom: (String) -> Unit,
    surRole: (Role) -> Unit,
    surPhoto: (String) -> Unit,
    surEnregistrer: () -> Unit,
    surAnnuler: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // La caméra, comme dans l'exemple du prof : on demande à l'appli Appareil photo de prendre une photo.
    // TakePicturePreview renvoie une petite image (Bitmap), ou null si on a annulé.
    // On la transforme tout de suite en texte Base64, le format rangé dans Room.
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { image ->
        if (image != null) surPhoto(bitmapEnBase64(image))
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text(
            text = stringResource(if (formulaire.estNouveau) R.string.formulaire_nouveau else R.string.formulaire_modifier),
            style = MaterialTheme.typography.headlineSmall,
        )

        PhotoJoueur(
            photo = formulaire.photo,
            description = stringResource(R.string.photo_du_formulaire),
            modifier = Modifier.size(120.dp),
        )
        Button(onClick = { camera.launch() }, modifier = Modifier.testTag("prendre_photo")) {
            Icon(Icons.Filled.PhotoCamera, contentDescription = null)
            Text(
                text = stringResource(if (formulaire.photo == null) R.string.prendre_photo else R.string.reprendre_photo),
                modifier = Modifier.padding(start = 8.dp),
            )
        }

        OutlinedTextField(
            value = formulaire.nom,
            onValueChange = surNom,
            label = { Text(stringResource(R.string.nom)) },
            singleLine = true,
            // La touche "Terminé" du clavier, comme le champ de réponse d'Unscramble.
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("champ_nom"),
        )

        // Le rôle, avec des boutons radio comme pour le choix de la saveur dans Cupcake.
        // clickable sur toute la ligne : on peut toucher le mot, pas seulement le petit rond.
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.role), style = MaterialTheme.typography.titleMedium)
            Role.values().forEach { role ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = { surRole(role) })
                        .testTag("role_${role.name}"),
                ) {
                    RadioButton(selected = formulaire.role == role, onClick = { surRole(role) })
                    Text(stringResource(role.titre))
                }
            }
        }

        if (!formulaire.estValide) {
            Text(stringResource(R.string.formulaire_incomplet), style = MaterialTheme.typography.bodyMedium)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            OutlinedButton(onClick = surAnnuler) { Text(stringResource(R.string.annuler)) }
            Button(onClick = surEnregistrer, enabled = formulaire.estValide) {
                Text(stringResource(R.string.enregistrer))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FormulaireJoueurPreview() {
    ScorpionTheme {
        FormulaireJoueurEcran(
            formulaire = FormulaireJoueur(nom = "Magalie", role = Role.MAITRE),
            surNom = {},
            surRole = {},
            surPhoto = {},
            surEnregistrer = {},
            surAnnuler = {},
        )
    }
}
