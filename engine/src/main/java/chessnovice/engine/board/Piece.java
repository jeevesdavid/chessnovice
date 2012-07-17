package chessnovice.engine.board;

public enum Piece {
	
	
	WHITE_PAWN(PieceType.PAWN,true),
	WHITE_KNIGHT(PieceType.KNIGHT,true),
	WHITE_BISHOP(PieceType.BISHOP,true),
	WHITE_ROOK(PieceType.ROOK,true),
	WHITE_QUEEN(PieceType.QUEEN,true),
	WHITE_KING(PieceType.KING,true),
	
	BLACK_PAWN(PieceType.PAWN,true),
	BLACK_KNIGHT(PieceType.KNIGHT,true),
	BLACK_BISHOP(PieceType.BISHOP,true),
	BLACK_ROOK(PieceType.ROOK,true),
	BLACK_QUEEN(PieceType.QUEEN,true),
	BLACK_KING(PieceType.KING,true);	
	
	private PieceType pieceType;
	private boolean white;
	
	
	Piece(PieceType pieceType, boolean white)
	{
		this.pieceType=pieceType;
		this.white=white;
		
	}
	
	private boolean isWhite() {
		return white;
	}

}
