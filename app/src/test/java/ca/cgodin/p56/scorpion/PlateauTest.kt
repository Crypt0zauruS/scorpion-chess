package ca.cgodin.p56.scorpion

import ca.cgodin.p56.scorpion.ui.plateau.caseDe
import com.github.bhlangonijr.chesslib.Square
import org.junit.Assert.assertEquals
import org.junit.Test

// Tests de la fonction qui dit quelle case est dessinée à quelle place de l'écran.
// C'est une simple fonction, testée comme calculateTip dans Tip Time (module 2).
class PlateauTest {

    // Plateau normal : les Blancs en bas. En haut à gauche la case a8, en bas à droite la case h1.
    @Test
    fun aLEndroitLaCaseA8EstEnHautAGauche() {
        assertEquals(Square.A8, caseDe(ligne = 0, colonne = 0, retourne = false))
        assertEquals(Square.H8, caseDe(ligne = 0, colonne = 7, retourne = false))
        assertEquals(Square.A1, caseDe(ligne = 7, colonne = 0, retourne = false))
        assertEquals(Square.H1, caseDe(ligne = 7, colonne = 7, retourne = false))
    }

    // Plateau retourné (le joueur a les Noirs) : tout est inversé, la case h1 passe en haut à gauche.
    @Test
    fun retourneLaCaseH1EstEnHautAGauche() {
        assertEquals(Square.H1, caseDe(ligne = 0, colonne = 0, retourne = true))
        assertEquals(Square.A1, caseDe(ligne = 0, colonne = 7, retourne = true))
        assertEquals(Square.H8, caseDe(ligne = 7, colonne = 0, retourne = true))
        assertEquals(Square.A8, caseDe(ligne = 7, colonne = 7, retourne = true))
    }

    // Dans les deux sens, les 64 places de l'écran donnent bien 64 cases différentes.
    @Test
    fun chaqueCaseEstDessineeUneSeuleFois() {
        for (retourne in listOf(false, true)) {
            val cases = mutableSetOf<Square>()
            for (ligne in 0..7) {
                for (colonne in 0..7) {
                    cases.add(caseDe(ligne, colonne, retourne))
                }
            }
            assertEquals(64, cases.size)
        }
    }
}
