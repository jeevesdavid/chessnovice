package chessnovice.engine.main;

import chessnovice.engine.board.Board;
import chessnovice.engine.board.Move;
import chessnovice.engine.board.Piece;
import chessnovice.engine.board.PieceType;
import static chessnovice.engine.board.Constants.*;

public class Evaluator {
	
	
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
		int eval = 0;
		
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
	
	public static float getOpeningMoveEval(Move move, Board board, int openingCutOff){
		
		int moves = board.getMoves();
		if(moves > openingCutOff){
			return 0;
		}
		Piece[][] boardArray = board.getBoard();
		float eval = 0;
		if(move.getMovingPiece().getPieceType().equals(PieceType.q)){
			eval-=0.5f*(1-moves/openingCutOff);
		}
		if(move.isLongCastling() || move.isShortCastling()){
			eval +=0.2f;
		}
		boolean color = move.getMovingPiece().isWhite();
		int knightRank = 5;
		//int baseRank = R;
		
		if(color){
			knightRank = 2;
			//baseRank = 0;
		}
		
		Piece piece = boardArray[knightRank][2];
		if(piece!=null && piece.isColor(color) && piece.getPieceType().equals(PieceType.n)){
			eval +=0.2f;
		}
		piece = boardArray[knightRank][5];
		if(piece!=null && piece.isColor(color) && piece.getPieceType().equals(PieceType.n)){
			eval +=0.2f;
		}		
		
		
		
		
/*		if(move.getMovingPiece().getPieceType().equals(PieceType.k)){
			eval-=0.2f;
		}
		if(move.getMovingPiece().getPieceType().equals(PieceType.n)){
			eval+=0.25f;
		}
		if(move.getMovingPiece().getPieceType().equals(PieceType.b)){
			eval+=0.2f;
		}*/						
		return eval;
	}

}
