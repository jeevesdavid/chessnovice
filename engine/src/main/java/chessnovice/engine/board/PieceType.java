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
	
	public static PieceType fromChar(char c){
		switch(c){
		
		case('n'): return PieceType.KT;
		case('b'): return PieceType.BP;
		case ('q'): return PieceType.QN;
		case ('r'): return PieceType.RK;
		case ('p'): return PieceType.PN;
		case ('k'): return PieceType.KG;
		default: return null;
		
		}
	}

	

}
