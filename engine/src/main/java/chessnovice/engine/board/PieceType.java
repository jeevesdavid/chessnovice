package chessnovice.engine.board;

public enum PieceType {
	
	PAWN(1),KNIGHT(3),BISHOP(3),ROOK(5),QUEEN(9),KING(1000);
	
	private int pieceValue;
	
	public static final int WHITE=0;
	public static final int BLACK=1;
	
	PieceType(int pieceValue){
		
		this.pieceValue=pieceValue;
	}
	
	
	
	public int getPieceValue() {
		return pieceValue;
	}

	

}
