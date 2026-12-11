package ca.cgodin.p56.scorpion

import ca.cgodin.p56.scorpion.data.joueurs.Role
import ca.cgodin.p56.scorpion.data.scorpion.ChambreurHorsLigne
import ca.cgodin.p56.scorpion.data.scorpion.ChoixChat
import ca.cgodin.p56.scorpion.data.scorpion.ContexteVanne
import ca.cgodin.p56.scorpion.data.scorpion.Evenement
import ca.cgodin.p56.scorpion.data.scorpion.MessageChat
import ca.cgodin.p56.scorpion.data.scorpion.OpenRouterApi
import ca.cgodin.p56.scorpion.data.scorpion.OpenRouterChambreur
import ca.cgodin.p56.scorpion.data.scorpion.PhrasesScorpion
import ca.cgodin.p56.scorpion.data.scorpion.ReponseChat
import ca.cgodin.p56.scorpion.data.scorpion.RequeteChat
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

// Un faux OpenRouter : il ne va pas sur internet. Il renvoie la réponse qu'on lui donne,
// ou lance une IOException pour imiter une panne de réseau. Il garde aussi la dernière requête reçue.
class FauxOpenRouterApi(
    private val reponse: String?,
    private val panne: Boolean = false,
) : OpenRouterApi {
    var derniereRequete: RequeteChat? = null

    override suspend fun completer(requete: RequeteChat): ReponseChat {
        derniereRequete = requete
        if (panne) throw IOException("pas de réseau")
        return ReponseChat(listOf(ChoixChat(MessageChat("assistant", reponse ?: ""))))
    }
}

class ChambreurTest {

    private val contexte = ContexteVanne(
        nom = "Magalie",
        role = Role.MAITRE,
        description = "la dame de d1 en d5",
        evenement = Evenement.PRISE,
        avantage = 9,
    )

    // On ne vérifie pas une phrase exacte : on peut changer les phrases sans casser ce test.
    // On vérifie que {nom} a été remplacé et que la phrase vient de la bonne liste (Maître, prise).
    @Test
    fun laVersionHorsLigneUtiliseLeNomEtLaBonneListe() = runTest {
        val vanne = ChambreurHorsLigne().vanne(contexte)

        assertFalse(vanne.contains("{nom}"))
        val modeles = PhrasesScorpion.phrases(Role.MAITRE, Evenement.PRISE).map { it.replace("{nom}", "Magalie") }
        assertTrue(vanne in modeles)
    }

    @Test
    fun chaqueRoleEtChaqueEvenementOntDesPhrases() {
        for (role in Role.values()) {
            for (evenement in Evenement.values()) {
                assertTrue(PhrasesScorpion.phrases(role, evenement).isNotEmpty())
            }
        }
    }

    @Test
    fun avecOpenRouterOnRecoitLaPhraseDeLIA() = runTest {
        val api = FauxOpenRouterApi("  Une vanne de l'IA.  ")
        val chambreur = OpenRouterChambreur(api, "modele-test", ChambreurHorsLigne())

        val vanne = chambreur.vanne(contexte)

        assertEquals("Une vanne de l'IA.", vanne)
        assertEquals("modele-test", api.derniereRequete?.model)
        assertTrue(api.derniereRequete!!.messages.last().content.contains("Magalie"))
    }

    @Test
    fun sansReseauOnRevientAuxPhrasesHorsLigne() = runTest {
        val api = FauxOpenRouterApi("jamais lue", panne = true)
        val chambreur = OpenRouterChambreur(api, "modele-test", ChambreurHorsLigne())

        val vanne = chambreur.vanne(contexte)

        val modeles = PhrasesScorpion.phrases(Role.MAITRE, Evenement.PRISE).map { it.replace("{nom}", "Magalie") }
        assertTrue(vanne in modeles)
    }

    @Test
    fun uneReponseVideDeLIAEstRemplacee() = runTest {
        val chambreur = OpenRouterChambreur(FauxOpenRouterApi("   "), "modele-test", ChambreurHorsLigne())

        val modeles = PhrasesScorpion.phrases(Role.MAITRE, Evenement.PRISE).map { it.replace("{nom}", "Magalie") }
        assertTrue(chambreur.vanne(contexte) in modeles)
    }
}
