package ca.cgodin.p56.scorpion.ui.plateau

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.annotation.VisibleForTesting
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import ca.cgodin.p56.scorpion.R
import ca.cgodin.p56.scorpion.ui.theme.CaseChoisie
import ca.cgodin.p56.scorpion.ui.theme.CaseClaire
import ca.cgodin.p56.scorpion.ui.theme.CaseFoncee
import com.github.bhlangonijr.chesslib.File
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Rank
import com.github.bhlangonijr.chesslib.Square

// Le plateau ne connaît pas les règles : il affiche ce qu'on lui donne et prévient quand on touche une case.
// On s'en sert dans la Partie et dans le Problème du jour.
// retourne : vrai pour mettre les Noirs en bas (quand c'est le joueur qui a les Noirs).
@Composable
fun Plateau(
    pieces: Map<Square, Piece>,
    caseChoisie: Square?,
    cibles: Set<Square>,
    surCaseTouchee: (Square) -> Unit,
    modifier: Modifier = Modifier,
    retourne: Boolean = false,
) {
    // aspectRatio(1f) : le plateau est toujours carré.
    // 8 rangées de 8 cases : deux boucles l'une dans l'autre, comme deux .map imbriqués en JavaScript.
    Column(modifier = modifier.aspectRatio(1f)) {
        repeat(8) { ligne ->
            Row(modifier = Modifier.weight(1f)) {
                repeat(8) { colonne ->
                    val case = caseDe(ligne, colonne, retourne)
                    // Une case sur deux est claire : la somme ligne + colonne est paire.
                    val fond = if (case == caseChoisie) {
                        CaseChoisie
                    } else if ((ligne + colonne) % 2 == 0) {
                        CaseClaire
                    } else {
                        CaseFoncee
                    }
                    CasePlateau(
                        case = case,
                        piece = pieces[case],
                        fond = fond,
                        estCible = case in cibles,
                        surTouche = { surCaseTouchee(case) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun CasePlateau(
    case: Square,
    piece: Piece?,
    fond: Color,
    estCible: Boolean,
    surTouche: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .background(fond)
            // testTag : le nom de la case (par exemple "E2"), pour que les tests puissent la toucher.
            .testTag(case.name)
            .clickable(onClick = surTouche),
    ) {
        // L'image remplit toute la case : elle grandit et rapetisse toute seule avec le plateau.
        if (piece != null) {
            val image = imageDe(piece)
            if (image != null) {
                Image(
                    painter = painterResource(image.dessin),
                    contentDescription = stringResource(image.nom),
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        // Un petit rond foncé sur les cases où la pièce choisie peut aller.
        if (estCible) {
            Image(
                painter = painterResource(R.drawable.cible),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

// Quelle case est dessinée à la ligne et à la colonne données de l'écran.
// Normalement la ligne 0 (en haut) est la rangée 8, celle des pièces noires, et la colonne 0 est la colonne a.
// Plateau retourné : tout est inversé, la rangée 1 en haut et la colonne h à gauche de l'écran.
// internal + @VisibleForTesting : comme calculateTip dans Tip Time, pour pouvoir la tester (PlateauTest).
@VisibleForTesting
internal fun caseDe(ligne: Int, colonne: Int, retourne: Boolean): Square =
    if (retourne) {
        Square.encode(Rank.values()[ligne], File.values()[7 - colonne])
    } else {
        Square.encode(Rank.values()[7 - ligne], File.values()[colonne])
    }

// Le dessin d'une pièce et son nom (lu à voix haute par TalkBack),
// comme l'image et le texte de chaque carte dans l'appli Affirmations.
data class ImagePiece(@DrawableRes val dessin: Int, @StringRes val nom: Int)

// Une image par pièce, choisie avec un when, comme les 6 faces du dé dans Dice Roller.
// Les dessins viennent du jeu de pièces "cburnett" (voir le README).
fun imageDe(piece: Piece): ImagePiece? = when (piece) {
    Piece.WHITE_KING -> ImagePiece(R.drawable.piece_roi_blanc, R.string.roi_blanc)
    Piece.WHITE_QUEEN -> ImagePiece(R.drawable.piece_dame_blanche, R.string.dame_blanche)
    Piece.WHITE_ROOK -> ImagePiece(R.drawable.piece_tour_blanche, R.string.tour_blanche)
    Piece.WHITE_BISHOP -> ImagePiece(R.drawable.piece_fou_blanc, R.string.fou_blanc)
    Piece.WHITE_KNIGHT -> ImagePiece(R.drawable.piece_cavalier_blanc, R.string.cavalier_blanc)
    Piece.WHITE_PAWN -> ImagePiece(R.drawable.piece_pion_blanc, R.string.pion_blanc)
    Piece.BLACK_KING -> ImagePiece(R.drawable.piece_roi_noir, R.string.roi_noir)
    Piece.BLACK_QUEEN -> ImagePiece(R.drawable.piece_dame_noire, R.string.dame_noire)
    Piece.BLACK_ROOK -> ImagePiece(R.drawable.piece_tour_noire, R.string.tour_noire)
    Piece.BLACK_BISHOP -> ImagePiece(R.drawable.piece_fou_noir, R.string.fou_noir)
    Piece.BLACK_KNIGHT -> ImagePiece(R.drawable.piece_cavalier_noir, R.string.cavalier_noir)
    Piece.BLACK_PAWN -> ImagePiece(R.drawable.piece_pion_noir, R.string.pion_noir)
    // Piece.NONE : une case vide, rien à dessiner.
    else -> null
}
