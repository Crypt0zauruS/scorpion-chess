package ca.cgodin.p56.scorpion

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ca.cgodin.p56.scorpion.data.joueurs.Joueur
import ca.cgodin.p56.scorpion.data.joueurs.JoueurDao
import ca.cgodin.p56.scorpion.data.joueurs.Role
import ca.cgodin.p56.scorpion.data.joueurs.ScorpionDatabase
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

// Test du DAO, comme le test d'Inventory au module 6.
// La base est créée en mémoire (inMemoryDatabaseBuilder) : elle disparaît à la fin de chaque test,
// donc les tests ne touchent jamais aux vrais joueurs de l'appli.
@RunWith(AndroidJUnit4::class)
class JoueurDaoTest {

    private lateinit var base: ScorpionDatabase
    private lateinit var joueurDao: JoueurDao

    @Before
    fun creerLaBase() {
        val context: Context = ApplicationProvider.getApplicationContext()
        base = Room.inMemoryDatabaseBuilder(context, ScorpionDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        joueurDao = base.joueurDao()
    }

    @After
    fun fermerLaBase() {
        base.close()
    }

    @Test
    fun ajouterPuisLireUnJoueur() = runBlocking {
        joueurDao.ajouter(Joueur(nom = "Léa", photo = "photo", role = Role.MAITRE))

        val lea = joueurDao.tous().first().single()
        assertEquals("Léa", lea.nom)
        assertEquals(Role.MAITRE, lea.role)
        assertEquals("photo", lea.photo)
        assertTrue(lea.id > 0)
    }

    // Tri sans tenir compte des majuscules : "adam" (minuscule) passe avant "Zoé".
    @Test
    fun lesJoueursSontTriesParNom() = runBlocking {
        joueurDao.ajouter(Joueur(nom = "Zoé"))
        joueurDao.ajouter(Joueur(nom = "adam"))
        joueurDao.ajouter(Joueur(nom = "Max"))

        assertEquals(listOf("adam", "Max", "Zoé"), joueurDao.tous().first().map { it.nom })
    }

    @Test
    fun modifierUnJoueur() = runBlocking {
        joueurDao.ajouter(Joueur(nom = "Max", role = Role.APPRENTI))
        // Room a choisi le numéro du joueur : on le relit dans la table.
        val id = joueurDao.tous().first().single().id

        joueurDao.modifier(Joueur(id = id, nom = "Maxence", role = Role.JOUEUR))

        val joueur = joueurDao.parId(id).first()
        assertEquals("Maxence", joueur?.nom)
        assertEquals(Role.JOUEUR, joueur?.role)
    }

    @Test
    fun supprimerUnJoueur() = runBlocking {
        joueurDao.ajouter(Joueur(nom = "Temporaire"))
        val joueur = joueurDao.tous().first().single()

        joueurDao.supprimer(joueur)

        assertNull(joueurDao.parId(joueur.id).first())
        assertTrue(joueurDao.tous().first().isEmpty())
    }
}
