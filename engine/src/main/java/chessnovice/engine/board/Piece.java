package chessnovice.engine.board;

public enum Piece {
	
	
	W_PN(PieceType.PN,true),
	W_KT(PieceType.KT,true),
	W_BP(PieceType.BP,true),
	W_RK(PieceType.RK,true),
	W_QN(PieceType.QN,true),
	W_KG(PieceType.KG,true),
	
	B_PN(PieceType.PN,false),
	B_KT(PieceType.KT,false),
	B_BP(PieceType.BP,false),
	B_RK(PieceType.RK,false),
	B_QN(PieceType.QN,false),
	B_KG(PieceType.KG,false);	
	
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
