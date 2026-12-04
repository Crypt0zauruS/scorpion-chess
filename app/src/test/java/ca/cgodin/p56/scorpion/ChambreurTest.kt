package ca.cgodin.p56.scorpion

import ca.cgodin.p56.scorpion.data.joueurs.Role
import ca.cgodin.p56.scorpion.data.scorpion.ChambreurHorsLigne
import ca.cgodin.p56.scorpion.data.scorpion.ContexteVanne
import ca.cgodin.p56.scorpion.data.scorpion.Evenement
import ca.cgodin.p56.scorpion.data.scorpion.PhrasesScorpion
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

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
}
