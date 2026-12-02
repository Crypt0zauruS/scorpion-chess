package ca.cgodin.p56.scorpion.data.joueurs

import androidx.annotation.StringRes
import androidx.room.Entity
import androidx.room.PrimaryKey
import ca.cgodin.p56.scorpion.R

// Les rôles possibles. Chaque joueur en a un seul, mais les joueurs n'ont pas tous le même.
// Le rôle change deux choses dans le jeu : le ton du Scorpion et la force de l'ordinateur.
// titre : le nom à afficher, rangé dans strings.xml comme dans l'appli Affirmations.
enum class Role(@StringRes val titre: Int) {
    APPRENTI(R.string.role_apprenti),
    JOUEUR(R.string.role_joueur),
    MAITRE(R.string.role_maitre),
}

// Un profil de joueur. @Entity dit à Room d'en faire une table : chaque propriété devient une colonne.
// Room sait ranger une enum tout seul (il écrit son nom, par exemple "MAITRE"), pas besoin de convertisseur.
// photo : l'image prise avec la caméra, transformée en texte Base64 comme dans l'exemple du prof.
@Entity(tableName = "joueurs")
data class Joueur(
    // autoGenerate : c'est Room qui choisit le numéro quand on ajoute un joueur (on laisse 0).
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nom: String,
    val photo: String? = null,
    val role: Role = Role.JOUEUR,
)
