package ca.cgodin.p56.scorpion.ui.partie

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
import ca.cgodin.p56.scorpion.data.moteur.Moteur
import ca.cgodin.p56.scorpion.data.scorpion.Chambreur
import ca.cgodin.p56.scorpion.data.scorpion.ContexteVanne
import ca.cgodin.p56.scorpion.data.scorpion.Evenement
import ca.cgodin.p56.scorpion.ui.plateau.ciblesDe
import ca.cgodin.p56.scorpion.ui.plateau.coupLegal
import ca.cgodin.p56.scorpion.ui.plateau.descriptionDe
import ca.cgodin.p56.scorpion.ui.plateau.materielPour
import ca.cgodin.p56.scorpion.ui.plateau.piecesDe
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.PieceType
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Les étapes d'une partie, comme dans le diagramme d'états : on choisit les joueurs, on joue, c'est fini.
enum class StatutPartie { PREPARATION, EN_COURS, MAT, PAT, NULLE, ABANDON }

// Tout ce que l'écran Partie doit afficher. Une data class qu'on remplace par une copie à chaque changement.
data class PartieUiState(
    // Préparation
    val joueurs: List<Joueur> = emptyList(),
    val blancs: Joueur? = null,
    val noirs: Joueur? = null,
    val contreOrdinateur: Boolean = false,
    val modeMoqueur: Boolean = true,
    // Pendant la partie
    val pieces: Map<Square, Piece> = emptyMap(),
    val trait: Side = Side.WHITE,
    val echec: Boolean = false,
    val caseChoisie: Square? = null,
    val cibles: Set<Square> = emptySet(),
    val statut: StatutPartie = StatutPartie.PREPARATION,
    val ordinateurReflechit: Boolean = false,
    val vanne: String? = null,
    // Le camp qui a abandonné (seulement quand statut vaut ABANDON).
    val perdant: Side? = null,
) {
    val peutCommencer: Boolean
        get() = blancs != null && (contreOrdinateur || (noirs != null && noirs.id != blancs.id))

    // Le joueur humain d'un camp. null pour les Noirs quand c'est l'ordinateur qui les joue.
    fun joueurDe(camp: Side): Joueur? =
        if (camp == Side.WHITE) {
            blancs
        } else if (contreOrdinateur) {
            null
        } else {
            noirs
        }

    val auTourDeLOrdinateur: Boolean
        get() = contreOrdinateur && trait == Side.BLACK

    // Contre l'ordinateur, c'est toujours l'humain (les Blancs) qui peut abandonner.
    val campQuiAbandonne: Side
        get() = if (contreOrdinateur) Side.WHITE else trait
}

// Le ViewModel de la partie. Il survit à la rotation de l'écran, donc la partie n'est pas perdue.
// Il reçoit tout ce dont il a besoin par son constructeur (les dépôts, le moteur, le Scorpion) :
// dans les tests, on lui donne des faux à la place.
// fenDepart : une position de départ, utile pour les tests. Par défaut, la position normale.
class PartieViewModel(
    depotJoueurs: DepotJoueurs,
    private val moteur: Moteur,
    private val chambreur: Chambreur,
    private val fenDepart: String? = null,
) : ViewModel() {

    // La source de vérité : chesslib connaît les règles. L'écran ne reçoit qu'une copie de l'état.
    private var plateau = nouveauPlateau()

    // Augmente à chaque nouvelle partie. Si une réponse (du moteur ou du Scorpion) arrive
    // après qu'on a recommencé, on la reconnaît à son vieux numéro et on l'ignore.
    private var numeroPartie = 0

    // Même idée pour les vannes : augmente à chaque vanne demandée.
    // Seule la réponse à la dernière demande a le droit de s'afficher (une réponse lente arrive parfois après la suivante).
    private var numeroVanne = 0

    // _uiState est privé et modifiable, uiState est public et en lecture seule : seul le ViewModel modifie l'état.
    private val _uiState = MutableStateFlow(PartieUiState(pieces = piecesDe(plateau)))
    val uiState: StateFlow<PartieUiState> = _uiState.asStateFlow()

    init {
        // La liste des joueurs vient de Room et se met à jour toute seule (c'est un Flow).
        // Pendant la préparation, on rafraîchit aussi les joueurs choisis (un nom a pu changer, un joueur a pu être supprimé).
        viewModelScope.launch {
            depotJoueurs.tous().collect { liste ->
                _uiState.update { etat ->
                    if (etat.statut == StatutPartie.PREPARATION) {
                        etat.copy(
                            joueurs = liste,
                            blancs = chercherJoueur(liste, etat.blancs),
                            noirs = chercherJoueur(liste, etat.noirs),
                        )
                    } else {
                        etat.copy(joueurs = liste)
                    }
                }
            }
        }
    }

    fun choisirBlancs(joueur: Joueur) {
        if (_uiState.value.statut == StatutPartie.PREPARATION) _uiState.update { it.copy(blancs = joueur) }
    }

    fun choisirNoirs(joueur: Joueur) {
        if (_uiState.value.statut == StatutPartie.PREPARATION) {
            _uiState.update { it.copy(noirs = joueur, contreOrdinateur = false) }
        }
    }

    fun choisirOrdinateur() {
        if (_uiState.value.statut == StatutPartie.PREPARATION) _uiState.update { it.copy(contreOrdinateur = true) }
    }

    fun changerModeMoqueur(actif: Boolean) {
        _uiState.update { it.copy(modeMoqueur = actif) }
    }

    fun commencer() {
        val etat = _uiState.value
        if (etat.statut != StatutPartie.PREPARATION || !etat.peutCommencer) return
        numeroPartie++
        plateau = nouveauPlateau()
        _uiState.update { avecPlateau(it).copy(vanne = null, perdant = null) }
        if (_uiState.value.auTourDeLOrdinateur) faireJouerOrdinateur()
    }

    // Une seule entrée pour tous les touchers : on joue, on choisit une pièce, ou on annule.
    fun surCaseTouchee(case: Square) {
        val etat = _uiState.value
        if (etat.statut != StatutPartie.EN_COURS || etat.ordinateurReflechit || etat.auTourDeLOrdinateur) return

        val choisie = etat.caseChoisie
        val piece = etat.pieces[case]

        if (choisie != null && case in etat.cibles) {
            jouer(choisie, case)
        } else if (piece != null && piece.pieceSide == etat.trait && case != choisie) {
            _uiState.update { it.copy(caseChoisie = case, cibles = ciblesDe(plateau, case)) }
        } else {
            _uiState.update { it.copy(caseChoisie = null, cibles = emptySet()) }
        }
    }

    // ordinateurReflechit repasse à false : si l'ordinateur réfléchissait, sa réponse sera ignorée.
    fun abandonner() {
        val etat = _uiState.value
        if (etat.statut != StatutPartie.EN_COURS) return
        _uiState.update {
            it.copy(
                statut = StatutPartie.ABANDON,
                perdant = etat.campQuiAbandonne,
                caseChoisie = null,
                cibles = emptySet(),
                ordinateurReflechit = false,
            )
        }
    }

    // Retour au choix des joueurs, en gardant les derniers choix.
    // On reprend les joueurs choisis dans la liste à jour : l'un d'eux a pu être supprimé ou modifié pendant la partie.
    fun nouvellePartie() {
        numeroPartie++
        plateau = nouveauPlateau()
        _uiState.update {
            it.copy(
                blancs = chercherJoueur(it.joueurs, it.blancs),
                noirs = chercherJoueur(it.joueurs, it.noirs),
                statut = StatutPartie.PREPARATION,
                pieces = piecesDe(plateau),
                trait = Side.WHITE,
                echec = false,
                caseChoisie = null,
                cibles = emptySet(),
                ordinateurReflechit = false,
                vanne = null,
                perdant = null,
            )
        }
    }

    private fun jouer(depart: Square, arrivee: Square) {
        val coup = coupLegal(plateau, depart, arrivee)
        if (coup == null) return
        // On note qui joue et ce qui se passe AVANT de jouer, pour pouvoir le raconter au Scorpion.
        val camp = plateau.sideToMove
        val auteur = _uiState.value.joueurDe(camp)
        val piece = plateau.getPiece(depart)
        // Une prise : la case d'arrivée est occupée, ou un pion change de colonne (la prise "en passant",
        // où la case d'arrivée est vide).
        val prise = plateau.getPiece(arrivee) != Piece.NONE ||
            (piece.pieceType == PieceType.PAWN && depart.file != arrivee.file)

        plateau.doMove(coup)
        _uiState.update { avecPlateau(it) }

        val etat = _uiState.value
        if (etat.modeMoqueur && auteur != null) lancerVanne(auteur, camp, piece, coup, prise)
        if (etat.statut == StatutPartie.EN_COURS && etat.auTourDeLOrdinateur) faireJouerOrdinateur()
    }

    // L'ordinateur cherche son coup. C'est long : le moteur travaille dans une coroutine,
    // pendant que l'écran reste fluide et affiche "Le Scorpion réfléchit".
    private fun faireJouerOrdinateur() {
        val partie = numeroPartie
        val fen = plateau.fen
        val profondeur = profondeurPour(_uiState.value.blancs?.role)
        _uiState.update { it.copy(ordinateurReflechit = true) }

        viewModelScope.launch {
            val coup = moteur.meilleurCoup(fen, profondeur)
            // On joue sa réponse seulement si c'est toujours la même partie et qu'elle continue :
            // on a pu recommencer ou abandonner pendant qu'il réfléchissait.
            if (partie == numeroPartie && _uiState.value.statut == StatutPartie.EN_COURS) {
                if (coup != null) plateau.doMove(coup)
                _uiState.update { avecPlateau(it).copy(ordinateurReflechit = false) }
            }
        }
    }

    // Le Scorpion commente le coup qui vient d'être joué. Sa réponse peut prendre une seconde
    // (internet), donc elle arrive dans une coroutine, sans bloquer la partie.
    private fun lancerVanne(auteur: Joueur, camp: Side, piece: Piece, coup: Move, prise: Boolean) {
        val etat = _uiState.value
        val evenement = if (etat.statut == StatutPartie.MAT) {
            Evenement.MAT
        } else if (etat.echec) {
            Evenement.ECHEC
        } else if (prise) {
            Evenement.PRISE
        } else {
            Evenement.COUP
        }
        val contexte = ContexteVanne(
            nom = auteur.nom,
            role = auteur.role,
            description = descriptionDe(piece, coup),
            evenement = evenement,
            avantage = materielPour(plateau, camp),
        )
        val partie = numeroPartie
        numeroVanne++
        val vanneDemandee = numeroVanne
        viewModelScope.launch {
            val texte = chambreur.vanne(contexte)
            if (partie == numeroPartie && vanneDemandee == numeroVanne) _uiState.update { it.copy(vanne = texte) }
        }
    }

    private fun nouveauPlateau(): Board {
        val nouveau = Board()
        if (fenDepart != null) nouveau.loadFromFen(fenDepart)
        return nouveau
    }

    // Recopie dans l'état tout ce que l'écran doit savoir du plateau, et regarde si la partie est finie.
    private fun avecPlateau(etat: PartieUiState): PartieUiState {
        val statut = if (plateau.isMated) {
            StatutPartie.MAT
        } else if (plateau.isStaleMate) {
            StatutPartie.PAT
        } else if (plateau.isDraw) {
            StatutPartie.NULLE
        } else {
            StatutPartie.EN_COURS
        }
        return etat.copy(
            pieces = piecesDe(plateau),
            trait = plateau.sideToMove,
            echec = plateau.isKingAttacked,
            caseChoisie = null,
            cibles = emptySet(),
            statut = statut,
        )
    }

    // Le joueur de la liste qui a le même id que `choisi`, ou null s'il n'y est plus (supprimé).
    // On reprend celui de la liste pour avoir sa version à jour (son nom a pu changer).
    private fun chercherJoueur(liste: List<Joueur>, choisi: Joueur?): Joueur? {
        if (choisi == null) return null
        for (joueur in liste) {
            if (joueur.id == choisi.id) return joueur
        }
        return null
    }

    companion object {
        // Plus le joueur humain est fort, plus l'ordinateur regarde loin.
        fun profondeurPour(role: Role?): Int = when (role) {
            Role.APPRENTI -> 1
            Role.MAITRE -> 3
            else -> 2
        }

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as ScorpionApplication
                val container = application.container
                PartieViewModel(container.depotJoueurs, container.moteur, container.chambreur)
            }
        }
    }
}
