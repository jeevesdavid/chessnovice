package chessnovice.engine.board;

public class PiecePosition {
	
	private int rank;
	private int col;
	private Piece piece;
	PiecePosition(Piece piece, int rank,int col){
		this.piece=piece;
		this.rank=rank;
		this.col=col;
	}
	
	public int getRank() {
		return rank;
	}
	public int getCol() {
		return col;
	}
	public Piece getPiece() {
		return piece;
	}
	
	@Override
	public boolean equals(Object obj) {
		if(!(obj instanceof PiecePosition)){
			return false;
		}
		PiecePosition temp = (PiecePosition)obj;
		if(temp.col==col && temp.rank==rank){
			
			//&& piece.equals(temp.piece)
			return true;
		}
		else{
			return false;
		}
				
	}

}
