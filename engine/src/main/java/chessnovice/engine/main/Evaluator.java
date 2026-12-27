package chessnovice.engine.main;

import chessnovice.engine.board.Board;
import chessnovice.engine.board.Move;
import chessnovice.engine.board.Piece;
import chessnovice.engine.board.PieceType;
import static chessnovice.engine.board.Constants.*;

public class Evaluator {
	
	
	// Piece-Square Tables (row 0 = rank 8 from White's perspective, values in pawns)
	private static final float[][] PAWN_PST = {
		{  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f },
		{  0.50f,  0.50f,  0.50f,  0.50f,  0.50f,  0.50f,  0.50f,  0.50f },
		{  0.10f,  0.10f,  0.20f,  0.30f,  0.30f,  0.20f,  0.10f,  0.10f },
		{  0.05f,  0.05f,  0.10f,  0.25f,  0.25f,  0.10f,  0.05f,  0.05f },
		{  0.00f,  0.00f,  0.00f,  0.20f,  0.20f,  0.00f,  0.00f,  0.00f },
		{  0.05f, -0.05f, -0.10f,  0.00f,  0.00f, -0.10f, -0.05f,  0.05f },
		{  0.05f,  0.10f,  0.10f, -0.20f, -0.20f,  0.10f,  0.10f,  0.05f },
		{  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f }
	};

	private static final float[][] KNIGHT_PST = {
		{ -0.50f, -0.40f, -0.30f, -0.30f, -0.30f, -0.30f, -0.40f, -0.50f },
		{ -0.40f, -0.20f,  0.00f,  0.00f,  0.00f,  0.00f, -0.20f, -0.40f },
		{ -0.30f,  0.00f,  0.10f,  0.15f,  0.15f,  0.10f,  0.00f, -0.30f },
		{ -0.30f,  0.05f,  0.15f,  0.20f,  0.20f,  0.15f,  0.05f, -0.30f },
		{ -0.30f,  0.00f,  0.15f,  0.20f,  0.20f,  0.15f,  0.00f, -0.30f },
		{ -0.30f,  0.05f,  0.10f,  0.15f,  0.15f,  0.10f,  0.05f, -0.30f },
		{ -0.40f, -0.20f,  0.00f,  0.05f,  0.05f,  0.00f, -0.20f, -0.40f },
		{ -0.50f, -0.40f, -0.30f, -0.30f, -0.30f, -0.30f, -0.40f, -0.50f }
	};

	private static final float[][] BISHOP_PST = {
		{ -0.20f, -0.10f, -0.10f, -0.10f, -0.10f, -0.10f, -0.10f, -0.20f },
		{ -0.10f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f, -0.10f },
		{ -0.10f,  0.00f,  0.05f,  0.10f,  0.10f,  0.05f,  0.00f, -0.10f },
		{ -0.10f,  0.05f,  0.05f,  0.10f,  0.10f,  0.05f,  0.05f, -0.10f },
		{ -0.10f,  0.00f,  0.10f,  0.10f,  0.10f,  0.10f,  0.00f, -0.10f },
		{ -0.10f,  0.10f,  0.10f,  0.10f,  0.10f,  0.10f,  0.10f, -0.10f },
		{ -0.10f,  0.05f,  0.00f,  0.00f,  0.00f,  0.00f,  0.05f, -0.10f },
		{ -0.20f, -0.10f, -0.10f, -0.10f, -0.10f, -0.10f, -0.10f, -0.20f }
	};

	private static final float[][] ROOK_PST = {
		{  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f },
		{  0.05f,  0.10f,  0.10f,  0.10f,  0.10f,  0.10f,  0.10f,  0.05f },
		{ -0.05f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f, -0.05f },
		{ -0.05f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f, -0.05f },
		{ -0.05f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f, -0.05f },
		{ -0.05f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f, -0.05f },
		{ -0.05f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f, -0.05f },
		{  0.00f,  0.00f,  0.00f,  0.05f,  0.05f,  0.00f,  0.00f,  0.00f }
	};

	private static final float[][] QUEEN_PST = {
		{ -0.20f, -0.10f, -0.10f, -0.05f, -0.05f, -0.10f, -0.10f, -0.20f },
		{ -0.10f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f,  0.00f, -0.10f },
		{ -0.10f,  0.00f,  0.05f,  0.05f,  0.05f,  0.05f,  0.00f, -0.10f },
		{ -0.05f,  0.00f,  0.05f,  0.05f,  0.05f,  0.05f,  0.00f, -0.05f },
		{  0.00f,  0.00f,  0.05f,  0.05f,  0.05f,  0.05f,  0.00f, -0.05f },
		{ -0.10f,  0.05f,  0.05f,  0.05f,  0.05f,  0.05f,  0.00f, -0.10f },
		{ -0.10f,  0.00f,  0.05f,  0.00f,  0.00f,  0.00f,  0.00f, -0.10f },
		{ -0.20f, -0.10f, -0.10f, -0.05f, -0.05f, -0.10f, -0.10f, -0.20f }
	};

	private static final float[][] KING_MG_PST = {
		{ -0.30f, -0.40f, -0.40f, -0.50f, -0.50f, -0.40f, -0.40f, -0.30f },
		{ -0.30f, -0.40f, -0.40f, -0.50f, -0.50f, -0.40f, -0.40f, -0.30f },
		{ -0.30f, -0.40f, -0.40f, -0.50f, -0.50f, -0.40f, -0.40f, -0.30f },
		{ -0.30f, -0.40f, -0.40f, -0.50f, -0.50f, -0.40f, -0.40f, -0.30f },
		{ -0.20f, -0.30f, -0.30f, -0.40f, -0.40f, -0.30f, -0.30f, -0.20f },
		{ -0.10f, -0.20f, -0.20f, -0.20f, -0.20f, -0.20f, -0.20f, -0.10f },
		{  0.20f,  0.20f,  0.00f,  0.00f,  0.00f,  0.00f,  0.20f,  0.20f },
		{  0.20f,  0.30f,  0.10f,  0.00f,  0.00f,  0.10f,  0.30f,  0.20f }
	};

	private static final float[][] KING_EG_PST = {
		{ -0.50f, -0.40f, -0.30f, -0.20f, -0.20f, -0.30f, -0.40f, -0.50f },
		{ -0.30f, -0.20f, -0.10f,  0.00f,  0.00f, -0.10f, -0.20f, -0.30f },
		{ -0.30f, -0.10f,  0.20f,  0.30f,  0.30f,  0.20f, -0.10f, -0.30f },
		{ -0.30f, -0.10f,  0.30f,  0.40f,  0.40f,  0.30f, -0.10f, -0.30f },
		{ -0.30f, -0.10f,  0.30f,  0.40f,  0.40f,  0.30f, -0.10f, -0.30f },
		{ -0.30f, -0.10f,  0.20f,  0.30f,  0.30f,  0.20f, -0.10f, -0.30f },
		{ -0.30f, -0.30f,  0.00f,  0.00f,  0.00f,  0.00f, -0.30f, -0.30f },
		{ -0.50f, -0.30f, -0.30f, -0.30f, -0.30f, -0.30f, -0.30f, -0.50f }
	};

	public static float getPieceSquareValue(Piece piece, int rank, int col, boolean endGame) {
		int row = piece.isWhite() ? (R - rank) : rank;
		float value = 0f;
		switch (piece.getPieceType()) {
			case p: value = PAWN_PST[row][col]; break;
			case n: value = KNIGHT_PST[row][col]; break;
			case b: value = BISHOP_PST[row][col]; break;
			case r: value = ROOK_PST[row][col]; break;
			case q: value = QUEEN_PST[row][col]; break;
			case k: value = endGame ? KING_EG_PST[row][col] : KING_MG_PST[row][col]; break;
			default: break;
		}
		return piece.isWhite() ? value : -value;
	}

	public  static float getOpeningPositionEval(Piece piece, int rank, int col){
		int baseRank =R;
		boolean atBase = false;
		int direction = -1;
		if(piece.isWhite()){
			baseRank = 0;
			direction = 1;
		}
		if(rank ==baseRank){
			atBase = true;
		}
		float eval = 0;
		
		switch(piece.getPieceType()){
		case q: 
			if(!atBase){
				eval-= 0.1f;
			}
			break;
		case n: 
			if(atBase){
				eval -= 0.15f;
			}
			if(col == 0 || col == C){
				eval -= 0.1f;
			}
			break;
		case b: 
			if(atBase){
				eval -= 0.1f;
			}
			break;
		default:
		}
		return eval*direction;
		
		
	}
	
	
	public static float getkingSafetyEval(Move move, Board board){
		
		int moves = board.getMoves();
		if(moves > 25){
			return 0;
		}		
		float eval =0;
		boolean color = move.getMovingPiece().isWhite();
		int direction = -1;
		if(color){
			direction = 1;
		}
		Piece[][] array = board.getBoard();
		int kingRank = 0;
		int kingCol = 0;
		if(move.isLongCastling() || move.isShortCastling()){
			eval +=0.5f;
		}		
		if(move.getMovingPiece().getPieceType().equals(PieceType.p)
				&& ((color && board.isWhiteCastled()) || (!color && board.isBlackCastled()))){
			boolean kingFound = false;
			for(int rank=0;rank<array.length && !kingFound;rank++){
				for(int col=0;col<array[0].length;col++){
					Piece piece = array[rank][col];
					if(piece!=null && piece.isColor(color) && piece.getPieceType().equals(PieceType.k)){
						kingRank = rank;
						kingCol = col;
						kingFound = true;
						break;
					}
				}
			}
			if(kingFound && move.getFromRank() == kingRank+direction){
				if(move.getFromCol()>= kingCol-1 && move.getFromCol()<= kingCol+1){
					eval -=0.4f;
				}
			}
		}

		
		
		
		return eval;
		
		
	}
	
	public static float getOpeningMoveEval(Move move, Board board, int openingCutOff){
		
		int moves = board.getMoves();
		if(moves > openingCutOff){
			return 0;
		}
		float eval = 0;
		boolean color = move.getMovingPiece().isWhite();
		int baseRank = R;
		
		if(color){
			baseRank = 0;
		}
		
		if(move.getFromRank() == baseRank && move.getToRank()!=baseRank){
			Piece movingPiece = move.getMovingPiece();
			if(movingPiece.getPieceType().equals(PieceType.q)){
				eval-=0.5f*(1-(float)moves/openingCutOff);
			}
			if(movingPiece.getPieceType().equals(PieceType.n)){
				eval+=0.25f;
			}						
			if(movingPiece.getPieceType().equals(PieceType.b)){
				eval+=0.15f;
			}									
		}
				
						
		return eval;
	}

}
