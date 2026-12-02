package ca.cgodin.p56.scorpion.data

import android.content.Context
import ca.cgodin.p56.scorpion.data.joueurs.DepotJoueurs
import ca.cgodin.p56.scorpion.data.joueurs.DepotJoueursRoom
import ca.cgodin.p56.scorpion.data.joueurs.ScorpionDatabase

// Le conteneur : l'endroit unique où on fabrique les dépôts de l'appli.
// Les ViewModel les demandent ici (par leur fabrique) au lieu de les créer eux-mêmes.
// C'est l'injection de dépendances "à la main" du module 5.
interface AppContainer {
    val depotJoueurs: DepotJoueurs
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    // by lazy : l'objet est créé la première fois qu'on en a besoin, puis réutilisé.
    // Les joueurs sont rangés dans la base Room du téléphone.
    override val depotJoueurs: DepotJoueurs by lazy {
        DepotJoueursRoom(ScorpionDatabase.getDatabase(context).joueurDao())
    }
}
