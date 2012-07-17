package chessnovice.engine.board;

import java.util.Arrays;

public class Board {
	
	public static final Piece[][] initPosition = new Piece[8][8];
	
	public static final void initializeStatic(){
		
		initPosition[0][0] = Piece.WHITE_ROOK;
		initPosition[0][1] = Piece.WHITE_KNIGHT;
		initPosition[0][2] = Piece.WHITE_BISHOP;
		initPosition[0][3] = Piece.WHITE_QUEEN;
		initPosition[0][4] = Piece.WHITE_KING;
		initPosition[0][5] = Piece.WHITE_BISHOP;
		initPosition[0][6] = Piece.WHITE_KNIGHT;
		initPosition[0][7] = Piece.WHITE_ROOK;
		
		initPosition[7][0] = Piece.WHITE_ROOK;
		initPosition[7][1] = Piece.WHITE_KNIGHT;
		initPosition[7][2] = Piece.WHITE_BISHOP;
		initPosition[7][3] = Piece.WHITE_QUEEN;
		initPosition[7][4] = Piece.WHITE_KING;
		initPosition[7][5] = Piece.WHITE_BISHOP;
		initPosition[7][6] = Piece.WHITE_KNIGHT;
		initPosition[7][7] = Piece.WHITE_ROOK;		
		
		for(int col = 0; col<8;col++){
			initPosition[1][col] = Piece.WHITE_PAWN;
			initPosition[6][col] = Piece.BLACK_PAWN;
		}
		
		
	}
	
	private Piece[][] board = null;
	
	
	Board(){
		
		board = Arrays.copyOf(initPosition, initPosition.length);
		
	}
	
	
	/*public String move(String move, boolean white){
		
		
		
	}*/
	
	
	
	
	
	
	

}
