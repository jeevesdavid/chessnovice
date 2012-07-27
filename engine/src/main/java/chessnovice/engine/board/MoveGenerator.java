package chessnovice.engine.board;

import java.util.ArrayList;
import java.util.List;

public class MoveGenerator {
	
	private Board board;
	private Piece[][] boardArray;
	private Move lastMove;
	boolean enpassant = false;	
	public MoveGenerator(Board board){
		this.board=board;
		this.boardArray = board.getBoard();
		this.lastMove = board.getLastMove();
		if(lastMove!=null && lastMove.isAllowsEnpassant()){
			enpassant = true;
		}				
	}
	
	public List<Move> getValidMoves()
	{
		Piece[][] array = board.getBoard();
		List<Move> validMoves = new ArrayList<>();
		Move lastMove = board.getLastMove();
		boolean enpassant = false;
		if(lastMove!=null && lastMove.isAllowsEnpassant()){
			enpassant = true;
		}		
		for(int rank=0;rank<array.length;rank++){
			for(int col=0;col<array[0].length;col++){
				if(array[rank][col]!=null){
					Piece piece = array[rank][col];
					if(!(board.isWhiteMove() ^ piece.isWhite())){
						
						switch(piece.getPieceType()){
							case p:validMoves.addAll(getPawnMoves(rank,col));
							break;
							default:
								
						}
						
					}
				}
			}
		}		
		return validMoves;
		
	}
	
	
	public List<Move> getPawnMoves(int rank, int col)
	{
		List<Move> moves= new ArrayList<>();
		int direction = 1;
		int distance = 1;
		boolean whiteMove   = board.isWhiteMove();
		if(!whiteMove){
			direction = -1;
		}
		if((whiteMove && rank == 1) || (!whiteMove && rank==6)){
			distance = 2;
		}

		for(int i =1; i<= distance;i++ ){
			if(boardArray[rank+i*direction][col]==null){
				moves.addAll(getAllPawnMoves(rank, col, rank+i*direction, col));
			}
			else{
				//blocked
				break;
			}
			
		}
		if(col<7){
			Piece piece = boardArray[rank+direction][col+1];
			if(piece!=null && piece.isWhite() ^ whiteMove){
				moves.addAll(getAllPawnMoves(rank, col, rank+direction, col+1));
			}
		}
		if(col>0){
			Piece piece = boardArray[rank+direction][col-1];
			if(piece!=null && piece.isWhite() ^ whiteMove){
				moves.addAll(getAllPawnMoves(rank, col, rank+direction, col-1));
			}
			
		}
		if(enpassant){
			if(lastMove.toRank==rank){
				if(lastMove.toCol - col == 1){
					moves.add(new Move(rank,col,rank+direction,col+1));
				}
				else if(lastMove.toCol - col == -1){
					moves.add(new Move(rank,col,rank+direction,col-1));
				}				
				
			}
		}
		
		
		return moves;
		
	}
	
	private List<Move> getAllPawnMoves(int fromRank, int fromCol,int toRank, int toCol )
	{
		List<Move> moves = new ArrayList<>();
		if(toRank == 7 || toRank==0){
			moves.add(new Move(fromRank,fromCol,toRank,toCol,PieceType.q));
			moves.add(new Move(fromRank,fromCol,toRank,toCol,PieceType.n));
			moves.add(new Move(fromRank,fromCol,toRank,toCol,PieceType.r));
			moves.add(new Move(fromRank,fromCol,toRank,toCol,PieceType.b));
		}
		else{
			moves.add(new Move(fromRank,fromCol,toRank,toCol));
		}
		return moves;
		
	}
	
/*	public Move getMoveIfEmpty(int fromRank, int fromCol,int toRank, int toCol){
		
		if(boardArray[toRank][toCol] !=null){
			
			ret
		}
	}*/
	
	public static void main(String[] args) {
		System.out.println(true ^ true);
		System.out.println(false ^ false);
		System.out.println(true ^ false);
		System.out.println(false ^ true);
	}

}
