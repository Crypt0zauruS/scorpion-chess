package ca.cgodin.p56.scorpion.data.moteur

import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.PieceType
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Ce que l'ordinateur sait faire : trouver un coup à jouer dans une position.
// fen : la position, écrite en texte. profondeur : combien de demi-coups il regarde à l'avance.
// Renvoie null s'il n'a aucun coup possible (mat ou pat).
// suspend : chercher prend du temps, on l'appelle depuis une coroutine (comme les appels réseau du module 5).
interface Moteur {
    suspend fun meilleurCoup(fen: String, profondeur: Int): Move?
}

// Notre petit moteur, écrit en Kotlin, sans programme extérieur.
// L'idée s'appelle le minimax : j'essaie chacun de mes coups, puis chaque réponse de l'adversaire,
// et ainsi de suite jusqu'à la profondeur choisie. Je garde le coup qui me laisse la meilleure position,
// en supposant que l'adversaire choisit toujours ce qui est le pire pour moi.
//
// Alpha-bêta : le raccourci qui évite de calculer pour rien. Je choisis un restaurant, mais c'est mon adversaire
// qui choisit mon plat (donc le pire). Au premier restaurant, je suis sûr d'avoir au moins 7 sur 10.
// Au deuxième, je vois un plat à 4 : il me le donnera. Inutile de lire le reste du menu, je garde le premier.
// On trouve le même coup, mais beaucoup plus vite.
class MoteurMaison : Moteur {

    // withContext(Dispatchers.Default) : le calcul se fait sur un fil d'exécution fait pour les gros calculs,
    // pas sur le fil de l'écran. L'appli reste fluide pendant que l'ordinateur réfléchit.
    override suspend fun meilleurCoup(fen: String, profondeur: Int): Move? = withContext(Dispatchers.Default) {
        chercher(fen, profondeur)
    }

    private fun chercher(fen: String, profondeur: Int): Move? {
        // On travaille sur une copie de la partie, créée à partir de la position.
        val plateau = Board()
        plateau.loadFromFen(fen)

        val coups = trier(plateau, plateau.legalMoves())
        if (coups.isEmpty()) return null

        var meilleurCoup = coups[0]
        var meilleurScore = -INFINI
        for (coup in coups) {
            plateau.doMove(coup)
            // Le score de l'adversaire est l'inverse du mien, d'où le signe moins.
            val score = -negamax(plateau, profondeur - 1, 1, -INFINI, -meilleurScore)
            plateau.undoMove()
            if (score > meilleurScore) {
                meilleurScore = score
                meilleurCoup = coup
            }
        }
        return meilleurCoup
    }

    // negamax : le minimax écrit avec une seule fonction. L'idée : un bon score pour moi est un mauvais score
    // pour l'adversaire. Le score de l'adversaire est donc MOINS le mien, et la même fonction sert aux deux camps.
    // Elle donne le score de la position pour le camp qui doit jouer : plus c'est grand, mieux c'est pour lui.
    // demiCoups : combien de coups on a déjà joués dans la recherche, pour préférer le mat le plus rapide.
    // alpha : le meilleur score que j'ai déjà trouvé (mon restaurant à 7).
    // beta : la limite de l'adversaire. Au-dessus, il ne me laissera pas venir ici, car il a déjà trouvé mieux ailleurs.
    private fun negamax(plateau: Board, profondeur: Int, demiCoups: Int, alphaDepart: Int, beta: Int): Int {
        // Le camp qui doit jouer est mat : c'est le pire score possible pour lui.
        // MAT est plus grand que tout le matériel. On lui enlève demiCoups : un mat rapide vaut plus cher qu'un mat lent.
        if (plateau.isMated) return -(MAT - demiCoups)
        if (plateau.isDraw) return 0
        if (profondeur <= 0) return evaluer(plateau)

        var alpha = alphaDepart
        for (coup in trier(plateau, plateau.legalMoves())) {
            plateau.doMove(coup)
            // C'est au tour de l'adversaire : on échange les rôles, donc alpha et beta échangent leur place.
            // Les signes moins : ce qui est bon pour lui est mauvais pour moi.
            val score = -negamax(plateau, profondeur - 1, demiCoups + 1, -beta, -alpha)
            plateau.undoMove()
            // J'atteins la limite de l'adversaire : il ne me laissera pas venir ici.
            // Inutile de regarder mes autres coups (le reste du menu).
            if (score >= beta) return beta
            // Meilleur que tout ce que j'avais : je le garde.
            if (score > alpha) alpha = score
        }
        return alpha
    }

    // Compte le matériel (et un petit bonus de placement) : positif si les Blancs mènent.
    // Puis on le retourne pour le camp qui doit jouer.
    private fun evaluer(plateau: Board): Int {
        var score = 0
        for (case in TOUTES_LES_CASES) {
            if (case == Square.NONE) continue
            val piece = plateau.getPiece(case)
            if (piece == Piece.NONE) continue
            val valeur = valeurDe(piece.pieceType) + bonusDePlacement(piece, case)
            if (piece.pieceSide == Side.WHITE) score += valeur else score -= valeur
        }
        return if (plateau.sideToMove == Side.WHITE) score else -score
    }

    // Petit bonus : les cavaliers et les fous aiment le centre, les pions aiment avancer.
    // ordinal : le numéro de la valeur dans l'enum (colonne a = 0, ..., h = 7 ; rangée 1 = 0, ..., 8 = 7).
    private fun bonusDePlacement(piece: Piece, case: Square): Int {
        val colonne = case.file.ordinal
        val rangee = case.rank.ordinal
        return when (piece.pieceType) {
            PieceType.KNIGHT, PieceType.BISHOP -> if (colonne in 2..5 && rangee in 2..5) 15 else 0
            PieceType.PAWN -> if (piece.pieceSide == Side.WHITE) rangee * 5 else (7 - rangee) * 5
            else -> 0
        }
    }

    // On regarde d'abord les coups qui prennent une grosse pièce : l'alpha-bêta coupe alors plus tôt.
    // sortedBy trie du plus petit au plus grand : avec le signe moins, les plus grosses prises passent devant.
    private fun trier(plateau: Board, coups: List<Move>): List<Move> =
        coups.sortedBy { -valeurDe(plateau.getPiece(it.to).pieceType) }

    companion object {
        const val INFINI = 1_000_000
        const val MAT = 100_000

        // Les 64 cases (et Square.NONE), lues une seule fois : evaluer() s'en sert des milliers de fois.
        private val TOUTES_LES_CASES = Square.values()

        // La valeur des pièces en centièmes de pion, les chiffres classiques des joueurs d'échecs.
        fun valeurDe(type: PieceType?): Int = when (type) {
            PieceType.PAWN -> 100
            PieceType.KNIGHT -> 320
            PieceType.BISHOP -> 330
            PieceType.ROOK -> 500
            PieceType.QUEEN -> 900
            else -> 0
        }
    }
}
