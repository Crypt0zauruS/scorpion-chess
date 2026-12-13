package ca.cgodin.p56.scorpion.ui.probleme

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ca.cgodin.p56.scorpion.ScorpionApplication
import ca.cgodin.p56.scorpion.data.probleme.DepotProblemes
import ca.cgodin.p56.scorpion.data.probleme.ProblemeDuJour
import ca.cgodin.p56.scorpion.ui.plateau.ciblesDe
import ca.cgodin.p56.scorpion.ui.plateau.coupLegal
import ca.cgodin.p56.scorpion.ui.plateau.piecesDe
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Où en est le joueur dans le problème.
enum class EtapeProbleme { A_TOI, BON_COUP, MAUVAIS_COUP, RESOLU }

// Les 3 états possibles de l'écran, comme dans Mars Photos et Bookshelf (module 5).
// sealed interface : la liste est fermée, le when de l'écran doit traiter les 3 cas sinon ça ne compile pas.
sealed interface ProblemeUiState {
    object Chargement : ProblemeUiState
    object Erreur : ProblemeUiState
    data class Pret(
        val pieces: Map<Square, Piece>,
        // La couleur du joueur : c'est le camp qui a le trait au départ du problème.
        val couleurJoueur: Side,
        val classement: Int,
        val caseChoisie: Square? = null,
        val cibles: Set<Square> = emptySet(),
        val etape: EtapeProbleme = EtapeProbleme.A_TOI,
        // Vrai pendant la petite pause où l'adversaire joue sa réponse.
        val adversaireJoue: Boolean = false,
        // Vrai si Lichess n'a pas répondu : on joue le problème rangé dans l'appli.
        val deSecours: Boolean = false,
    ) : ProblemeUiState
}

// delaiReponse : la pause avant la réponse de l'adversaire, pour que le joueur voie son coup avant la réponse.
// Les tests la gardent et font avancer l'horloge du test (advanceTimeBy) au lieu d'attendre pour de vrai.
class ProblemeViewModel(
    private val depotProblemes: DepotProblemes,
    private val delaiReponse: Long = 700L,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ProblemeUiState>(ProblemeUiState.Chargement)
    val uiState: StateFlow<ProblemeUiState> = _uiState.asStateFlow()

    private var probleme: ProblemeDuJour? = null
    private var plateau = Board()
    // Le numéro du prochain coup de la solution à jouer.
    private var prochainCoup = 0
    // Augmente quand on recommence, pour ignorer une réponse de l'adversaire qui arriverait trop tard.
    private var numeroEssai = 0

    // init : le problème se charge tout seul dès que le ViewModel est créé.
    init {
        charger()
    }

    fun charger() {
        viewModelScope.launch {
            _uiState.value = ProblemeUiState.Chargement
            _uiState.value = try {
                val nouveau = depotProblemes.problemeDuJour()
                probleme = nouveau
                demarrer(nouveau)
            } catch (e: IOException) {
                // Pas d'internet, un JSON coupé, ou un problème incomplet (voir DepotProblemesLichess).
                ProblemeUiState.Erreur
            } catch (e: HttpException) {
                // Le serveur a répondu avec un code d'erreur (404, 429...). Retrofit lance alors une HttpException,
                // qui n'est pas une IOException : sans ce catch, l'appli planterait.
                ProblemeUiState.Erreur
            } catch (e: JsonSyntaxException) {
                // Le JSON se lit, mais il n'a pas la forme de nos data class (un texte à la place d'une liste...).
                // Gson lance alors une JsonSyntaxException, comme dans notre Bookshelf.
                ProblemeUiState.Erreur
            }
        }
    }

    fun recommencer() {
        val actuel = probleme
        if (actuel != null) _uiState.value = demarrer(actuel)
    }

    fun surCaseTouchee(case: Square) {
        val etat = _uiState.value
        // On ne joue que si le problème est chargé (is : comme le when de Mars Photos sur l'état de l'écran).
        if (etat is ProblemeUiState.Pret && etat.etape != EtapeProbleme.RESOLU && !etat.adversaireJoue) {
            val choisie = etat.caseChoisie
            val piece = etat.pieces[case]

            if (choisie != null && case in etat.cibles) {
                essayer(etat, choisie, case)
            } else if (piece != null && piece.pieceSide == etat.couleurJoueur && case != choisie) {
                _uiState.value = etat.copy(caseChoisie = case, cibles = ciblesDe(plateau, case))
            } else {
                _uiState.value = etat.copy(caseChoisie = null, cibles = emptySet())
            }
        }
    }

    private fun demarrer(nouveau: ProblemeDuJour): ProblemeUiState {
        numeroEssai++
        plateau = Board()
        plateau.loadFromFen(nouveau.fen)
        prochainCoup = 0
        return ProblemeUiState.Pret(
            pieces = piecesDe(plateau),
            couleurJoueur = plateau.sideToMove,
            classement = nouveau.classement,
            deSecours = nouveau.deSecours,
        )
    }

    private fun essayer(etat: ProblemeUiState.Pret, depart: Square, arrivee: Square) {
        val actuel = probleme
        if (actuel == null) return

        // Le coup que la solution attend, écrit comme "g6f4". Une promotion a une 5e lettre : "e7e8n" pour un cavalier.
        val attendu = Move(actuel.solution[prochainCoup], plateau.sideToMove)
        // Si la solution attend ce déplacement, on prend son coup à elle : il porte la bonne pièce de promotion.
        // Sinon, le coup légal entre ces deux cases (une promotion se fait alors en dame).
        val coup = if (attendu.from == depart && attendu.to == arrivee) attendu else coupLegal(plateau, depart, arrivee)
        if (coup == null) return
        plateau.doMove(coup)

        // Comme sur Lichess : on accepte le coup de la solution, ou n'importe quel coup qui fait mat.
        val bonCoup = coup == attendu || plateau.isMated
        if (!bonCoup) {
            plateau.undoMove()
            _uiState.value = etat.copy(caseChoisie = null, cibles = emptySet(), etape = EtapeProbleme.MAUVAIS_COUP)
        } else {
            prochainCoup++
            if (prochainCoup >= actuel.solution.size || plateau.isMated) {
                _uiState.value = etat.copy(
                    pieces = piecesDe(plateau),
                    caseChoisie = null,
                    cibles = emptySet(),
                    etape = EtapeProbleme.RESOLU,
                )
            } else {
                _uiState.value = etat.copy(
                    pieces = piecesDe(plateau),
                    caseChoisie = null,
                    cibles = emptySet(),
                    etape = EtapeProbleme.BON_COUP,
                    adversaireJoue = true,
                )
                repondre(actuel)
            }
        }
    }

    // L'adversaire joue tout seul le coup suivant de la solution, après une petite pause.
    private fun repondre(actuel: ProblemeDuJour) {
        val essai = numeroEssai
        viewModelScope.launch {
            delay(delaiReponse)
            // Si on a recommencé pendant la pause, cette réponse ne sert plus à rien.
            if (essai == numeroEssai) {
                plateau.doMove(Move(actuel.solution[prochainCoup], plateau.sideToMove))
                prochainCoup++
                _uiState.update { ancien ->
                    if (ancien is ProblemeUiState.Pret) {
                        ancien.copy(pieces = piecesDe(plateau), adversaireJoue = false, etape = EtapeProbleme.A_TOI)
                    } else {
                        ancien
                    }
                }
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as ScorpionApplication
                ProblemeViewModel(application.container.depotProblemes)
            }
        }
    }
}
