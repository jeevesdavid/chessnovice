package chessnovice.engine.board;

public enum PieceType {
	
	p(1,0),n(3,1),b(3,2),r(5,3),q(9,4),k(1000,5);
	
	private int pieceValue;
	private int pieceIndex;
	
	public static final int WHITE=0;
	public static final int BLACK=1;
	
	PieceType(int pieceValue,int pieceIndex){
		
		this.pieceValue=pieceValue;
		this.pieceIndex = pieceIndex;
	}
	
	
	
	public int getPieceValue() {
		return pieceValue;
	}
	
	public int getPieceIndex() {
		return pieceIndex;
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
