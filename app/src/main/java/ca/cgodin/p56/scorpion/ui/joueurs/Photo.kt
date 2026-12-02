package ca.cgodin.p56.scorpion.ui.joueurs

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import java.io.ByteArrayOutputStream

// Ces deux fonctions reprennent l'exemple Room du prof : la photo est rangée dans Room sous forme de texte (Base64).
// Une String se range très simplement dans une colonne. (On pourrait aussi ranger les octets dans un ByteArray.)

// Image -> texte : on compresse en JPEG, puis on écrit les octets en Base64.
fun bitmapEnBase64(bitmap: Bitmap): String {
    val sortie = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, sortie)
    return Base64.encodeToString(sortie.toByteArray(), Base64.NO_WRAP)
}

// Texte -> image. null si le texte n'est pas une image valide.
fun base64EnBitmap(texte: String): Bitmap? {
    return try {
        val octets = Base64.decode(texte, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(octets, 0, octets.size)
    } catch (e: IllegalArgumentException) {
        null
    }
}

// La photo ronde d'un joueur, ou un petit bonhomme s'il n'en a pas encore.
// La taille vient du modifier, par exemple Modifier.size(56.dp) dans la liste.
@Composable
fun PhotoJoueur(
    photo: String?,
    description: String,
    modifier: Modifier = Modifier,
) {
    // On décode la photo à chaque affichage, comme dans l'exemple Room du prof :
    // c'est une petite image prise par TakePicturePreview, ça va vite.
    val image = if (photo != null) base64EnBitmap(photo) else null

    if (image != null) {
        Image(
            bitmap = image.asImageBitmap(),
            contentDescription = description,
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(CircleShape),
        )
    } else {
        Box(
            contentAlignment = Alignment.Center,
            modifier = modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = description,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}
