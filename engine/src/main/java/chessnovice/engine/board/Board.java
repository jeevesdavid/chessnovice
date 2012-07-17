package chessnovice.engine.board;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Board {
	
	private boolean whiteMove = true;
	List<Move> moveHistory = new ArrayList<>();
	int historyIndex=-1;
	
	
	public static final Piece[][] initPosition = new Piece[8][8];
	
	public static final void initializeStatic(){
		
		initPosition[0][0] = Piece.W_RK;
		initPosition[0][1] = Piece.W_KT;
		initPosition[0][2] = Piece.W_BP;
		initPosition[0][3] = Piece.W_QN;
		initPosition[0][4] = Piece.W_KG;
		initPosition[0][5] = Piece.W_BP;
		initPosition[0][6] = Piece.W_KT;
		initPosition[0][7] = Piece.W_RK;
		
		initPosition[7][0] = Piece.B_RK;
		initPosition[7][1] = Piece.B_KT;
		initPosition[7][2] = Piece.B_BP;
		initPosition[7][3] = Piece.B_QN;
		initPosition[7][4] = Piece.B_KG;
		initPosition[7][5] = Piece.B_BP;
		initPosition[7][6] = Piece.B_KT;
		initPosition[7][7] = Piece.B_RK;		
		
		for(int col = 0; col<8;col++){
			initPosition[1][col] = Piece.W_PN;
			initPosition[6][col] = Piece.B_PN;
		}
		
		
	}
	
	private Piece[][] board = null;
	
	
	Board(){
		
		board = Arrays.copyOf(initPosition, initPosition.length);
		
	}
	
	
	
	@Override
	public String toString() {
		StringBuffer sbuf = new StringBuffer();
		for(int rank=board.length-1;rank>=0;rank--){
			for(int col=0;col<board[0].length;col++){
				if(board[rank][col]!=null){
					sbuf.append(board[rank][col]+"  ");
				}
				else{
					sbuf.append("____  ");
				}
			}
			sbuf.append(System.lineSeparator()+System.lineSeparator());
			
		}
		
		return sbuf.toString();
	}
	
	
	public void  move(Move move){
		move.setCapturedPiece(board[move.toRank][move.toCol]);
		board[move.toRank][move.toCol] = board[move.fromRank][move.fromCol];
		board[move.fromRank][move.fromCol]=null;
		moveHistory.add(move);
		historyIndex++;
		whiteMove=!whiteMove;
	}
	
	public void  undoMove(){
		
		Move move = moveHistory.get(historyIndex);
		moveHistory.remove(historyIndex);
		historyIndex--;
		board[move.fromRank][move.fromCol] = board[move.toRank][move.toCol]; 
		board[move.toRank][move.toCol]=move.getCapturedPiece();
		whiteMove=!whiteMove;
		
	}	
	
	
/////////////////////////////////////////////////////////////////////////
//  private
//////////////////////////////////////////////////////////////////////
	
	
	class Square{
		
		private int rank;
		private int col;
		Square(int rank,int col){
			this.rank=rank;
			this.col=col;
			
		}
		
		public int getRank() {
			return rank;
		}
		
		public int getCol() {
			return col;
		}
	}
	
	public static void main(String[] args) {
		Board b = new Board();
		Board.initializeStatic();
		Move move = new Move("e2e4");
		b.move(move);
		System.out.println(b.toString()+System.lineSeparator());
		move = new Move("d7d5");
		b.move(move);
		System.out.println(b.toString()+System.lineSeparator());
		move = new Move("e4d5");
		b.move(move);
		System.out.println(b.toString()+System.lineSeparator());
		move = new Move("b8c6");
		b.move(move);		
		System.out.println(b.toString()+System.lineSeparator());
		
		b.undoMove();
		System.out.println(b.toString()+System.lineSeparator());
		
		b.undoMove();
		System.out.println(b.toString()+System.lineSeparator());
		
		b.undoMove();
		System.out.println(b.toString()+System.lineSeparator());
		
		b.undoMove();
		System.out.println(b.toString()+System.lineSeparator());		
	}
	
	
	
	
	

}
