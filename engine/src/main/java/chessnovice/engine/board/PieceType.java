package chessnovice.engine.board;

public enum PieceType {
	
	PN(1),KT(3),BP(3),RK(5),QN(9),KG(1000);
	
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
