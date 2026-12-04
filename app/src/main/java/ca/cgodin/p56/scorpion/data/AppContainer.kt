package ca.cgodin.p56.scorpion.data

import android.content.Context
import ca.cgodin.p56.scorpion.data.joueurs.DepotJoueurs
import ca.cgodin.p56.scorpion.data.joueurs.DepotJoueursRoom
import ca.cgodin.p56.scorpion.data.joueurs.ScorpionDatabase
import ca.cgodin.p56.scorpion.data.moteur.Moteur
import ca.cgodin.p56.scorpion.data.moteur.MoteurMaison
import ca.cgodin.p56.scorpion.data.scorpion.Chambreur
import ca.cgodin.p56.scorpion.data.scorpion.ChambreurHorsLigne

// Le conteneur : l'endroit unique où on fabrique les dépôts et les outils de l'appli.
// Les ViewModel les demandent ici (par leur fabrique) au lieu de les créer eux-mêmes.
// C'est l'injection de dépendances "à la main" du module 5.
interface AppContainer {
    val depotJoueurs: DepotJoueurs
    val moteur: Moteur
    val chambreur: Chambreur
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    // by lazy : l'objet est créé la première fois qu'on en a besoin, puis réutilisé.
    // Les joueurs sont rangés dans la base Room du téléphone.
    override val depotJoueurs: DepotJoueurs by lazy {
        DepotJoueursRoom(ScorpionDatabase.getDatabase(context).joueurDao())
    }

    // L'ordinateur qui joue les Noirs, et le Scorpion qui commente.
    override val moteur: Moteur = MoteurMaison()
    override val chambreur: Chambreur = ChambreurHorsLigne()
}
