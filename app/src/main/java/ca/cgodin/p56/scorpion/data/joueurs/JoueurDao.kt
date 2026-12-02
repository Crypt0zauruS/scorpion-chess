package ca.cgodin.p56.scorpion.data.joueurs

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

// Le DAO (Data Access Object) : la liste des questions qu'on a le droit de poser à la table joueurs.
// On écrit juste les fonctions, Room écrit le vrai code SQL derrière (avec KSP, à la compilation).
@Dao
interface JoueurDao {

    // Pour lire, on renvoie un Flow : Room renvoie une nouvelle liste à chaque changement dans la table.
    // L'écran se met donc à jour tout seul après un ajout, une modification ou une suppression.
    // COLLATE NOCASE : le tri ne tient pas compte des majuscules ("adam" passe avant "Zoé").
    // Attention : NOCASE ne connaît pas les accents, "Émile" reste rangé après "Z".
    @Query("SELECT * FROM joueurs ORDER BY nom COLLATE NOCASE ASC")
    fun tous(): Flow<List<Joueur>>

    // Un seul joueur, retrouvé par son numéro (comme getItem dans Inventory). Le test du DAO s'en sert.
    @Query("SELECT * FROM joueurs WHERE id = :id")
    fun parId(id: Long): Flow<Joueur?>

    // Pour écrire, des fonctions suspend : écrire sur le disque prend du temps,
    // donc on le fait dans une coroutine pour ne pas bloquer l'écran.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun ajouter(joueur: Joueur)

    @Update
    suspend fun modifier(joueur: Joueur)

    @Delete
    suspend fun supprimer(joueur: Joueur)
}
