package chessnovice.engine.board;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Board {
	
	private boolean whiteMove = true;
	private List<Move> moveHistory = new ArrayList<>();
	private List<Piece> whitePieces;
	private List<Piece> blackPieces;
	private int historyIndex=-1;
	private boolean whiteLongCastle = true;
	private boolean whiteShortCastle = true;
	private boolean blackLongCastle = true;
	private boolean blackShortCastle = true;
	
	
	
	
	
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
		
		
		newGame();
		
	}
	
	public void newGame()
	{
		board = new Piece[8][8];
		CopyWork  copyWork = new CopyWork(board);
		visitArray(initPosition, copyWork);
		
		whitePieces = new ArrayList<>();
		blackPieces = new ArrayList<>();
		
		PieceListWork pieceListWork = new PieceListWork();
		
		visitArray(initPosition, pieceListWork);
		whitePieces = pieceListWork.getWhitePieces();
		blackPieces = pieceListWork.getBlackPieces();		
		
		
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
		Piece capturedPiece = board[move.toRank][move.toCol];
		move.setCapturedPiece(capturedPiece);
		board[move.toRank][move.toCol] = board[move.fromRank][move.fromCol];
		board[move.fromRank][move.fromCol]=null;
		moveHistory.add(move);
		historyIndex++;
		if(capturedPiece!=null){
			if(capturedPiece.isWhite()){
				whitePieces.remove(capturedPiece);
			}
			else{
				blackPieces.remove(capturedPiece);
			}
		}
		
		//white castling
		if(whiteMove && whiteLongCastle){
		
			if(move.fromCol == 0 && move.fromRank == 0){
				whiteLongCastle = false;
				move.setLoosesLongCastling(true);
			}
			if(move.fromCol == 4 && move.fromRank == 0){
				whiteLongCastle = false;
				move.setLoosesLongCastling(true);
			}			
		}
		
		if(whiteMove && whiteShortCastle){
			
			if(move.fromCol == 7 && move.fromRank == 0){
				whiteShortCastle = false;
				move.setLoosesShortCastling(true);
			}
			if(move.fromCol == 4 && move.fromRank == 0){
				whiteShortCastle = false;
				move.setLoosesShortCastling(true);
			}			
		}		
		//black castling
		if(!whiteMove && blackLongCastle){
			
			if(move.fromCol == 0 && move.fromRank == 7){
				blackLongCastle = false;
				move.setLoosesLongCastling(true);
			}
			if(move.fromCol == 4 && move.fromRank == 7){
				blackLongCastle = false;
				move.setLoosesLongCastling(true);
			}			
		}
		
		if(!whiteMove && blackShortCastle){
			
			if(move.fromCol == 7 && move.fromRank == 7){
				blackShortCastle = false;
				move.setLoosesShortCastling(true);
			}
			if(move.fromCol == 4 && move.fromRank == 7){
				blackShortCastle = false;
				move.setLoosesShortCastling(true);
			}			
		}		
		// end castling code
		
		
		
		whiteMove=!whiteMove;
	}
	
	public void  undoMove(){
		whiteMove=!whiteMove;
		
		Move move = moveHistory.get(historyIndex);
		moveHistory.remove(historyIndex);
		historyIndex--;
		board[move.fromRank][move.fromCol] = board[move.toRank][move.toCol];
		Piece capturedPiece = move.getCapturedPiece();
		board[move.toRank][move.toCol]=move.getCapturedPiece();
		if(capturedPiece!=null){
			if(capturedPiece.isWhite()){
				whitePieces.add(capturedPiece);
			}
			else{
				blackPieces.add(capturedPiece);
			}			
		}
		//castling code
		if(move.isLoosesLongCastling()){
			if(whiteMove){
				whiteLongCastle = true;
			}
			else{
				blackLongCastle = true;
			}
		}
		if(move.isLoosesShortCastling()){
			if(whiteMove){
				whiteLongCastle = true;
			}
			else{
				blackLongCastle = true;
			}			
		}
		
	}
	
	public List<Move> getValidMoves()
	{
		
		return new ArrayList<>();
		
	}
	
	public List<Move> getMoveHistory() {
		return moveHistory;
	}
	
	public Piece[][] getBoard() {
		return board;
	}
	
	public List<Piece> getWhitePieces() {
		return whitePieces;
	}
	
	public List<Piece> getBlackPieces() {
		return blackPieces;
	}
	
	public boolean canWhiteCastle()
	{
		return whiteLongCastle | whiteShortCastle;
	}
	
	public boolean canBlackCastle()
	{
		return blackLongCastle | blackShortCastle;
	}	
	
	
/////////////////////////////////////////////////////////////////////////
//  private
//////////////////////////////////////////////////////////////////////
	
	
	private void visitArray(Piece[][] array, ArrayWork arrayWork)
	{
		for(int rank=0;rank<array.length;rank++){
			for(int col=0;col<array[0].length;col++){
				arrayWork.work(array[rank][col], rank, col);
			}
		}

	}
	
	
	public interface ArrayWork{
		
		void work(Piece fromPiece, int rank,int col);
	}
	
	public class CopyWork implements ArrayWork{
		
		private Piece[][] pieceArray;
		
		CopyWork(Piece[][] pieceArray){
			this.pieceArray=pieceArray;
		}


		@Override
		public void work(Piece fromPiece, int rank, int col) {
			pieceArray[rank][col]=fromPiece;
		}
		
	}
	
	public class PieceListWork implements ArrayWork{
		
		private List<Piece> whitePieces = new ArrayList<>();
		private List<Piece> blackPieces =  new ArrayList<>();
		
		PieceListWork(){
		}


		@Override
		public void work(Piece fromPiece, int rank, int col) {
			if(fromPiece!=null){
				if(fromPiece.isWhite()){
					whitePieces.add(fromPiece);
				}
				else{
					blackPieces.add(fromPiece);
				}
			}
		}
		
		public List<Piece> getWhitePieces() {
			return whitePieces;
		}
		
		public List<Piece> getBlackPieces() {
			return blackPieces;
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
