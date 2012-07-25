package chessnovice.engine.board;

public enum PieceType {
	
	p(1),n(3),b(3),r(5),q(9),k(1000);
	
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
		
		case('n'): return PieceType.n;
		case('b'): return PieceType.b;
		case ('q'): return PieceType.q;
		case ('r'): return PieceType.r;
		case ('p'): return PieceType.p;
		case ('k'): return PieceType.k;
		default: return null;
		
		}
	}

	

}
