package ca.cgodin.p56.scorpion.data

import android.content.Context
import ca.cgodin.p56.scorpion.data.joueurs.DepotJoueurs
import ca.cgodin.p56.scorpion.data.joueurs.DepotJoueursRoom
import ca.cgodin.p56.scorpion.data.joueurs.ScorpionDatabase
import ca.cgodin.p56.scorpion.data.moteur.Moteur
import ca.cgodin.p56.scorpion.data.moteur.MoteurMaison
import ca.cgodin.p56.scorpion.data.probleme.DepotProblemes
import ca.cgodin.p56.scorpion.data.probleme.DepotProblemesLichess
import ca.cgodin.p56.scorpion.data.probleme.LichessApi
import ca.cgodin.p56.scorpion.data.scorpion.Chambreur
import ca.cgodin.p56.scorpion.data.scorpion.ChambreurHorsLigne
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Le conteneur : l'endroit unique où on fabrique les dépôts et les outils de l'appli.
// Les ViewModel les demandent ici (par leur fabrique) au lieu de les créer eux-mêmes.
// C'est l'injection de dépendances "à la main" du module 5.
interface AppContainer {
    val depotJoueurs: DepotJoueurs
    val depotProblemes: DepotProblemes
    val moteur: Moteur
    val chambreur: Chambreur
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    // by lazy : l'objet est créé la première fois qu'on en a besoin, puis réutilisé.

    // Les joueurs sont rangés dans la base Room du téléphone.
    override val depotJoueurs: DepotJoueurs by lazy {
        DepotJoueursRoom(ScorpionDatabase.getDatabase(context).joueurDao())
    }

    // Le problème du jour vient de Lichess. Retrofit fait l'appel, Gson traduit le JSON en objets Kotlin.
    override val depotProblemes: DepotProblemes by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://lichess.org/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        DepotProblemesLichess(retrofit.create(LichessApi::class.java))
    }

    // L'ordinateur qui joue les Noirs, et le Scorpion qui commente.
    override val moteur: Moteur = MoteurMaison()
    override val chambreur: Chambreur = ChambreurHorsLigne()
}
