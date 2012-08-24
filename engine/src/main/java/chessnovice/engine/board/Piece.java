package chessnovice.engine.board;

public enum Piece {
	
	
	W_PN(PieceType.p,true),
	W_KT(PieceType.n,true),
	W_BP(PieceType.b,true),
	W_RK(PieceType.r,true),
	W_QN(PieceType.q,true),
	W_KG(PieceType.k,true),
	
	B_PN(PieceType.p,false),
	B_KT(PieceType.n,false),
	B_BP(PieceType.b,false),
	B_RK(PieceType.r,false),
	B_QN(PieceType.q,false),
	B_KG(PieceType.k,false);	
	
	private PieceType pieceType;
	private boolean white;
	
	
	Piece(PieceType pieceType, boolean white)
	{
		this.pieceType=pieceType;
		this.white=white;
		
	}
	
	public boolean isWhite() {
		return white;
	}
	
	public boolean isColor(boolean color){
		return (white==color);
	}
	
	public PieceType getPieceType() {
		return pieceType;
	}
	
	public static Piece getPiece(PieceType pieceType, boolean color){
		
		for(Piece piece: values()){
			if(piece.pieceType.equals(pieceType) && piece.white==color){
				return piece;
			}
		}
		
		return null;
		
	}

}
