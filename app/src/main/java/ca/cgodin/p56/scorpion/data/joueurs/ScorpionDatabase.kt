package ca.cgodin.p56.scorpion.data.joueurs

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// La base de données de l'appli. Pour l'instant une seule table : les joueurs.
// version = 1 : si on change un jour la table, on monte ce numéro.
@Database(entities = [Joueur::class], version = 1, exportSchema = false)
abstract class ScorpionDatabase : RoomDatabase() {

    abstract fun joueurDao(): JoueurDao

    // Même recette que l'appli Inventory du module 6 : on ne veut qu'UNE seule base ouverte dans toute l'appli.
    companion object {
        // @Volatile : tous les fils d'exécution voient tout de suite la même valeur.
        @Volatile
        private var Instance: ScorpionDatabase? = null

        fun getDatabase(context: Context): ScorpionDatabase {
            // Si la base existe déjà on la rend, sinon on la crée.
            // synchronized : deux morceaux de code ne peuvent pas la créer en même temps.
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, ScorpionDatabase::class.java, "scorpion_database")
                    // Si on change la version sans migration, on repart d'une base vide au lieu de planter.
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { Instance = it }
            }
        }
    }
}
