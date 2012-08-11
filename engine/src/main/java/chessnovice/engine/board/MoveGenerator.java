package chessnovice.engine.board;

import java.util.ArrayList;
import java.util.List;
import static chessnovice.engine.board.Constants.*;

public class MoveGenerator {
	
	private Board board;
	private Piece[][] boardArray;
	private Move lastMove;
	boolean enpassant = false;	
	boolean whiteMove = false;
	
	public MoveGenerator(Board board){
		this.board=board;
		this.whiteMove = board.isWhiteMove();
		this.boardArray = board.getBoard();
		this.lastMove = board.getLastMove();
		if(lastMove!=null && lastMove.isAllowsEnpassant()){
			enpassant = true;
		}				
	}

	
	public List<Move> getValidCaptures(){
		return getValidMoves(true);
	}
	
	public List<Move> getValidMoves(){
		return getValidMoves(false);
	}	
	public List<Move> getValidMoves(boolean capturesOnly)
	{
		Piece[][] array = board.getBoard();
		List<Move> validMoves = new ArrayList<>();
		for(int rank=0;rank<array.length;rank++){
			for(int col=0;col<array[0].length;col++){
				if(array[rank][col]!=null){
					Piece piece = array[rank][col];
					validMoves.addAll(getValidMoves(piece, rank, col));
				}
			}
		}		
		//List<Move> veryHigh = new ArrayList<>();
		//basic sorting
		List<Move> high = new ArrayList<>();
		List<Move> low = new ArrayList<>();
		for(Move move:validMoves){
			move = Board.populateMoveDetails(move, boardArray, whiteMove);
			if(move.getCapturedPiece()!=null){
				high.add(move);
			}
			else{
				low.add(move);
			}
		}
		if(capturesOnly){
			return high;
		}
		high.addAll(low);
		return high;
		
	}
	
	public List<Move> getValidMoves(Piece piece, int rank,int col){
		List<Move> validMoves = new ArrayList<>();
			if(!(whiteMove ^ piece.isWhite())){
				
				switch(piece.getPieceType()){
					case p:validMoves.addAll(getPawnMoves(rank,col));
					break;
					case q:validMoves.addAll(getQueenMoves(rank, col));
					break;
					case k:validMoves.addAll(getKingMoves(rank, col));
					break;
					case r:validMoves.addAll(getRookMoves(rank, col));
					break;
					case b:validMoves.addAll(getBishopMoves(rank, col));
					break;
					case n:validMoves.addAll(getKnightMoves(rank, col));
					break;
					default:
						
				}
				
			}		
			return validMoves;
		
	}
	
	
	
	public List<Move> getKnightMoves(int fromRank, int fromCol){
		
		List<Move> moves= new ArrayList<>();
		if(fromRank > 1){
			if(fromCol!=7){
				addIfValid(moves, fromRank, fromCol, fromRank-2, fromCol+1);
			}
			if(fromCol!=0){
				addIfValid(moves, fromRank, fromCol, fromRank-2, fromCol-1);
			}			
		}
		
		if(fromRank < 6){
			if(fromCol!=7){
				addIfValid(moves, fromRank, fromCol, fromRank+2, fromCol+1);
			}
			if(fromCol!=0){
				addIfValid(moves, fromRank, fromCol, fromRank+2, fromCol-1);
			}			
		}		
		
		if(fromCol<6){
			if(fromRank!=0){
				addIfValid(moves, fromRank, fromCol, fromRank-1, fromCol+2);
			}
			if(fromRank!=7){
				addIfValid(moves, fromRank, fromCol, fromRank+1, fromCol+2);
			}
			
		}
		
		if(fromCol>1){
			if(fromRank!=0){
				addIfValid(moves, fromRank, fromCol, fromRank-1, fromCol-2);
			}
			if(fromRank!=7){
				addIfValid(moves, fromRank, fromCol, fromRank+1, fromCol-2);
			}
			
		}		
		
		return moves;
		
	}
	public List<Move> getKingMoves(int rank, int col){
		
		List<Move> moves= new ArrayList<>();
		if(rank!=0){
			addIfValid(moves,rank, col, rank-1, col);
			if(col!=0){
				addIfValid(moves,rank, col, rank-1, col-1);
			}
			if(col!=7){
				addIfValid(moves,rank, col, rank-1, col+1);
			}			
		}
		if(rank!=7){
			addIfValid(moves,rank, col, rank+1, col);
			if(col!=0){
				addIfValid(moves,rank, col, rank+1, col-1);
			}
			if(col!=7){
				addIfValid(moves,rank, col, rank+1, col+1);
			}			
		}
		if(col!=7){
			addIfValid(moves,rank, col, rank, col+1);
		}
		if(col!=0){
			addIfValid(moves,rank, col, rank, col-1);
		}				
		return moves;
		
	}
	public List<Move> getQueenMoves(int rank, int col)
	{
		
		List<Move> moves= new ArrayList<>();

		//S
		moves.addAll(getNorthernMoves(rank, col, -1, 0));
		//N
		moves.addAll(getNorthernMoves(rank, col, 1, R));
		//E
		moves.addAll(getEasternMoves(rank, col, 1, C));
		//W
		moves.addAll(getEasternMoves(rank, col, -1, 0));
		//NE
		moves.addAll(getDiagonalMoves(rank, col, 1, 1, R, C));
		//SW
		moves.addAll(getDiagonalMoves(rank, col, -1, -1, 0, 0));
		//NW
		moves.addAll(getDiagonalMoves(rank, col, 1, -1, R, 0));
		//SE
		moves.addAll(getDiagonalMoves(rank, col, -1, 1, 0, C));
		
		return moves;
		
	}

	public List<Move> getBishopMoves(int rank, int col)
	{
		
		List<Move> moves= new ArrayList<>();
		//NE
		moves.addAll(getDiagonalMoves(rank, col, 1, 1, R, C));
		//SW
		moves.addAll(getDiagonalMoves(rank, col, -1, -1, 0, 0));
		//NW
		moves.addAll(getDiagonalMoves(rank, col, 1, -1, R, 0));
		//SE
		moves.addAll(getDiagonalMoves(rank, col, -1, 1, 0, C));
		
		return moves;
		
	}
	
	public List<Move> getRookMoves(int rank, int col)
	{
		
		List<Move> moves= new ArrayList<>();

		//S
		moves.addAll(getNorthernMoves(rank, col, -1, 0));
		//N
		moves.addAll(getNorthernMoves(rank, col, 1, R));
		//E
		moves.addAll(getEasternMoves(rank, col, 1, C));
		//W
		moves.addAll(getEasternMoves(rank, col, -1, 0));
	
		return moves;
		
	}
	
	public List<Move> getNorthernMoves(int rank, int col, int direction, int limit)
	{
		List<Move> moves = new ArrayList<>();
		for(int i =rank+direction; i*direction<= limit;i=i+direction ){
			Piece piece = boardArray[i][col];
			if(piece == null || (piece.isWhite() ^ whiteMove) ){
				Move move = new Move(rank, col, i, col);
				moves.add(move);
				
			}
			if(piece!=null){
				break;
			}
			
		}
		return moves;
		
	}
	
	public List<Move> getEasternMoves(int rank, int col, int direction, int limit)
	{
		List<Move> moves = new ArrayList<>();
		for(int i =col+direction; direction*i<= limit;i=i+direction ){
			Piece piece = boardArray[rank][i];
			if(piece == null || (piece.isWhite() ^ whiteMove) ){
				Move move = new Move(rank, col, rank, i);
				moves.add(move);
				
			}
			if(piece!=null){
				break;
			}
			
		}
		return moves;
		
	}	
	
	public List<Move> getDiagonalMoves(int rank, int col, int rankDirection, int colDirection, int rankLimit, int colLimit)
	{
		List<Move> moves = new ArrayList<>();
		for(int i=rank+rankDirection,j =col+colDirection; i*rankDirection<= rankLimit && colDirection*j<=colLimit ;i=i+rankDirection,j=j+colDirection ){
			Piece piece = boardArray[i][j];
			if(piece == null || (piece.isWhite() ^ whiteMove) ){
				Move move = new Move(rank, col, i, j);
				moves.add(move);
				
			}
			if(piece!=null){
				break;
			}
			
		}
		return moves;
		
	}	
	
	public void addIfValid(List<Move> moves, int fromRank, int fromCol, int toRank, int toCol){
		Piece piece = boardArray[toRank][toCol];
		if(piece == null || (piece.isWhite() ^ whiteMove) ){
			moves.add(new Move(fromRank, fromCol, toRank, toCol));
		}
	}

	public List<Move> getPawnMoves(int rank, int col)
	{
		List<Move> moves= new ArrayList<>();
		int direction = 1;
		int distance = 1;
		boolean whiteMove   = this.whiteMove;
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
	
	
	public void setWhiteMove(boolean whiteMove) {
		this.whiteMove = whiteMove;
	}
	
	public void setEnpassant(boolean enpassant) {
		this.enpassant = enpassant;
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
