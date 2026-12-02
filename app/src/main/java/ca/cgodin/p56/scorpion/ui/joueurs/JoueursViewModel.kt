package ca.cgodin.p56.scorpion.ui.joueurs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ca.cgodin.p56.scorpion.ScorpionApplication
import ca.cgodin.p56.scorpion.data.joueurs.DepotJoueurs
import ca.cgodin.p56.scorpion.data.joueurs.Joueur
import ca.cgodin.p56.scorpion.data.joueurs.Role
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Ce que la personne est en train de taper dans le formulaire.
// id = 0 : c'est un nouveau joueur. Sinon c'est le numéro du joueur qu'on modifie.
data class FormulaireJoueur(
    val id: Long = 0,
    val nom: String = "",
    val role: Role = Role.JOUEUR,
    val photo: String? = null,
) {
    val estNouveau: Boolean
        get() = id == 0L

    // Le bouton Enregistrer reste gris tant qu'il manque le nom ou la photo (comme dans l'exemple du prof).
    val estValide: Boolean
        get() = nom.isNotBlank() && photo != null

    fun enJoueur(): Joueur = Joueur(id = id, nom = nom.trim(), photo = photo, role = role)
}

// Un seul ViewModel pour la liste ET le formulaire, partagé par les deux écrans,
// comme le OrderViewModel de Cupcake partagé par toutes les étapes de la commande.
class JoueursViewModel(private val depotJoueurs: DepotJoueurs) : ViewModel() {

    // La liste vient de Room sous forme de Flow. stateIn la transforme en StateFlow que l'écran peut lire.
    // WhileSubscribed(5_000) : on garde la connexion 5 secondes après que l'écran a disparu
    // (par exemple pendant une rotation), comme dans l'appli Inventory.
    val joueurs: StateFlow<List<Joueur>> = depotJoueurs.tous().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    private val _formulaire = MutableStateFlow(FormulaireJoueur())
    val formulaire: StateFlow<FormulaireJoueur> = _formulaire.asStateFlow()

    // Un formulaire vide, pour créer un joueur.
    fun nouveauJoueur() {
        _formulaire.value = FormulaireJoueur()
    }

    // Le formulaire rempli avec un joueur existant, pour le modifier.
    fun modifierJoueur(joueur: Joueur) {
        _formulaire.value = FormulaireJoueur(id = joueur.id, nom = joueur.nom, role = joueur.role, photo = joueur.photo)
    }

    // On garde les 30 premiers caractères : un nom trop long écraserait le plateau et les messages de la partie.
    fun changerNom(nom: String) {
        _formulaire.update { it.copy(nom = nom.take(LONGUEUR_MAX_NOM)) }
    }

    fun changerRole(role: Role) {
        _formulaire.update { it.copy(role = role) }
    }

    fun changerPhoto(photo: String) {
        _formulaire.update { it.copy(photo = photo) }
    }

    // Créer (Create) ou modifier (Update) selon que le joueur existe déjà.
    // L'écriture dans Room est suspend : on la lance dans une coroutine du ViewModel.
    fun enregistrer() {
        val formulaire = _formulaire.value
        if (!formulaire.estValide) return
        viewModelScope.launch {
            if (formulaire.estNouveau) {
                depotJoueurs.ajouter(formulaire.enJoueur())
            } else {
                depotJoueurs.modifier(formulaire.enJoueur())
            }
        }
        _formulaire.value = FormulaireJoueur()
    }

    // Supprimer (Delete). Si on était en train de modifier ce joueur, on vide aussi le formulaire.
    fun supprimer(joueur: Joueur) {
        viewModelScope.launch {
            depotJoueurs.supprimer(joueur)
        }
        if (_formulaire.value.id == joueur.id) _formulaire.value = FormulaireJoueur()
    }

    companion object {
        const val LONGUEUR_MAX_NOM = 30

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as ScorpionApplication
                JoueursViewModel(application.container.depotJoueurs)
            }
        }
    }
}
