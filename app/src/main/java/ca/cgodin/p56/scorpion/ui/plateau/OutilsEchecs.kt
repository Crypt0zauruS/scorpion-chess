package ca.cgodin.p56.scorpion.ui.plateau

import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.PieceType
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move

// Petites fonctions partagées par la Partie et le Problème du jour.
// Elles lisent le plateau de chesslib et préparent ce que l'écran doit afficher.

// Toutes les pièces, rangées par case. Une Map, c'est comme un objet JavaScript { "E2": pion blanc, ... }.
fun piecesDe(plateau: Board): Map<Square, Piece> {
    val pieces = mutableMapOf<Square, Piece>()
    for (case in Square.values()) {
        // Square.NONE n'est pas une vraie case, et Piece.NONE veut dire que la case est vide.
        if (case != Square.NONE && plateau.getPiece(case) != Piece.NONE) {
            pieces[case] = plateau.getPiece(case)
        }
    }
    return pieces
}

// Les cases où peut aller la pièce posée sur `case` (chesslib connaît toutes les règles).
// Un Set : chaque case n'y est qu'une fois.
fun ciblesDe(plateau: Board, case: Square): Set<Square> {
    val cibles = mutableSetOf<Square>()
    for (coup in plateau.legalMoves()) {
        if (coup.from == case) cibles.add(coup.to)
    }
    return cibles
}

// Le coup légal qui va de `depart` à `arrivee`, ou null s'il n'existe pas.
// Un pion qui arrive au bout a 4 coups possibles (dame, tour, fou, cavalier) : on prend toujours la dame.
fun coupLegal(plateau: Board, depart: Square, arrivee: Square): Move? {
    for (coup in plateau.legalMoves()) {
        val bonnesCases = coup.from == depart && coup.to == arrivee
        val pasUneSousPromotion = coup.promotion == Piece.NONE || coup.promotion.pieceType == PieceType.QUEEN
        if (bonnesCases && pasUneSousPromotion) return coup
    }
    return null
}
