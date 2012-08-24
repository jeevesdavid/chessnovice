package chessnovice.engine.board;

import static chessnovice.engine.board.Constants.C;
import static chessnovice.engine.board.Constants.R;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MoveGenerator {
	
	private static Logger log = LoggerFactory.getLogger(MoveGenerator.class);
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
		return getValidMoves(true,whiteMove,false,enpassant);
	}
	
	public List<Move> getValidMoves(boolean whiteMove){
		return getValidMoves(false,whiteMove,false,false);
	}		
	
	public List<Move> getValidMoves(){
		List<Move> moves =  getValidMoves(false,whiteMove,true,enpassant);
/*		log.info("generated moves for position "+System.lineSeparator()+board.toString());
		if(lastMove!=null && lastMove.getMoveString().equals("a7a5")){
			for(Move move:moves){
				log.info("generated move "+move.toBigString());
			}			
		}
*/
		return moves;
	}	
	public List<Move> getValidMoves(boolean capturesOnly, boolean whiteMove, boolean includeCastling,boolean enpassant)
	{
		Piece[][] array = board.getBoard();
		List<Move> validMoves = new ArrayList<>();
		for(int rank=0;rank<array.length;rank++){
			for(int col=0;col<array[0].length;col++){
				if(array[rank][col]!=null){
					Piece piece = array[rank][col];
					validMoves.addAll(getValidMoves(piece, rank, col,whiteMove,includeCastling,enpassant));
				}
			}
		}		
		//List<Move> veryHigh = new ArrayList<>();
		//basic sorting
		List<Move> high = new ArrayList<>();
		List<Move> low = new ArrayList<>();
		List<Move> veryHigh = new ArrayList<>();
		List<Move> superHigh = new ArrayList<>();
		for(Move move:validMoves){
			move = Board.populateMoveDetails(move, boardArray, whiteMove);
			if(move.getCapturedPiece()!=null){
				switch(move.getMovingPiece().getPieceType()){
					case p:superHigh.add(move);break;
					case n:veryHigh.add(move);break;
					case b:veryHigh.add(move);break;
					default:high.add(move);break;
				}
			}
			else{
				low.add(move);
			}
		}
		superHigh.addAll(veryHigh);
		superHigh.addAll(high);
		if(capturesOnly){
			
			return superHigh;
		}
		superHigh.addAll(low);
		return superHigh;
		
	}
	
	public List<Move> getValidMoves(Piece piece, int rank,int col, boolean whiteMove,boolean includeCastling,boolean enpassant){
		List<Move> validMoves = new ArrayList<>();
			if(!(whiteMove ^ piece.isWhite())){
				
				switch(piece.getPieceType()){
					case p:validMoves.addAll(getPawnMoves(rank,col,enpassant,whiteMove));
					break;
					case q:validMoves.addAll(getQueenMoves(rank, col,whiteMove));
					break;
					case k:validMoves.addAll(getKingMoves(rank, col,includeCastling,whiteMove));
					break;
					case r:validMoves.addAll(getRookMoves(rank, col,whiteMove));
					break;
					case b:validMoves.addAll(getBishopMoves(rank, col,whiteMove));
					break;
					case n:validMoves.addAll(getKnightMoves(rank, col,whiteMove));
					break;
					default:
						
				}
				
			}		
			return validMoves;
		
	}
	
	
	
	public List<Move> getKnightMoves(int fromRank, int fromCol,boolean whiteMove){
		
		List<Move> moves= new ArrayList<>();
		if(fromRank > 1){
			if(fromCol!=7){
				addIfValid(moves, fromRank, fromCol, fromRank-2, fromCol+1,whiteMove);
			}
			if(fromCol!=0){
				addIfValid(moves, fromRank, fromCol, fromRank-2, fromCol-1,whiteMove);
			}			
		}
		
		if(fromRank < 6){
			if(fromCol!=7){
				addIfValid(moves, fromRank, fromCol, fromRank+2, fromCol+1,whiteMove);
			}
			if(fromCol!=0){
				addIfValid(moves, fromRank, fromCol, fromRank+2, fromCol-1,whiteMove);
			}			
		}		
		
		if(fromCol<6){
			if(fromRank!=0){
				addIfValid(moves, fromRank, fromCol, fromRank-1, fromCol+2,whiteMove);
			}
			if(fromRank!=7){
				addIfValid(moves, fromRank, fromCol, fromRank+1, fromCol+2,whiteMove);
			}
			
		}
		
		if(fromCol>1){
			if(fromRank!=0){
				addIfValid(moves, fromRank, fromCol, fromRank-1, fromCol-2,whiteMove);
			}
			if(fromRank!=7){
				addIfValid(moves, fromRank, fromCol, fromRank+1, fromCol-2,whiteMove);
			}
			
		}		
		
		return moves;
		
	}
	public List<Move> getKingMoves(int rank, int col,boolean includeCastling,boolean whiteMove){
		
		List<Move> moves= new ArrayList<>();
		if(rank!=0){
			addIfValid(moves,rank, col, rank-1, col,whiteMove);
			if(col!=0){
				addIfValid(moves,rank, col, rank-1, col-1,whiteMove);
			}
			if(col!=7){
				addIfValid(moves,rank, col, rank-1, col+1,whiteMove);
			}			
		}
		if(rank!=7){
			addIfValid(moves,rank, col, rank+1, col,whiteMove);
			if(col!=0){
				addIfValid(moves,rank, col, rank+1, col-1,whiteMove);
			}
			if(col!=7){
				addIfValid(moves,rank, col, rank+1, col+1,whiteMove);
			}			
		}
		if(col!=7){
			addIfValid(moves,rank, col, rank, col+1,whiteMove);
		}
		if(col!=0){
			addIfValid(moves,rank, col, rank, col-1,whiteMove);
		}	
		
		if(includeCastling){
			boolean shortCastle = false;
			boolean longCastle = false;
			int castleRank = 0;
			if(whiteMove && board.isWhiteLongCastle()){
				longCastle = true;
			}
			if(!whiteMove && board.isBlackLongCastle()){
				longCastle = true;
				castleRank = R;
			}
			if(whiteMove && board.isWhiteShortCastle()){
				shortCastle = true;
			}		
			
			if(!whiteMove && board.isBlackShortCastle()){
				shortCastle = true;
				castleRank = R;
			}
			
			if(rank != castleRank || col !=4){
				longCastle = false;
				shortCastle = false;
			}
			
			//check for existence of rook
			if(longCastle){
				Piece piece = boardArray[castleRank][0];
				if(piece ==null || !piece.getPieceType().equals(PieceType.r)){
					longCastle = false;
				}
			}
			
			if(shortCastle){
				Piece piece = boardArray[castleRank][C];
				if(piece == null || !piece.getPieceType().equals(PieceType.r)){
					shortCastle = false;
				}				
			}
			
			if(longCastle){
				for(int i = 3;i>=1;i--){
					if(boardArray[castleRank][i]!=null){
						longCastle = false;
						break;
					}
				}
			}
			
			if(shortCastle){
				for(int i = 5;i<=6;i++){
					if(boardArray[castleRank][i]!=null){
						shortCastle = false;
						break;
					}
				}
			}
			
			if(shortCastle || longCastle){
				List<Move> opponentMoves = getValidMoves(!whiteMove);
				for(Move move: opponentMoves){
					if(longCastle){
						for(int i = 4;i>=0;i--){
							if(move.toCol == i && move.toRank==castleRank){
								longCastle = false;
							}
						}
					}
					if(shortCastle){
						for(int i = 4;i<=7;i++){
							if(move.toCol == i && move.toRank==castleRank){
								shortCastle = false;
							}
						}					
					}
					
				}
			}
			
			if(longCastle){
				addIfValid(moves,rank, col, rank, col-2	,whiteMove);
			}
			if(shortCastle){
				addIfValid(moves,rank, col, rank, col+2,whiteMove);
			}		
		}
		
		return moves;
		
	}
	public List<Move> getQueenMoves(int rank, int col,boolean whiteMove)
	{
		
		List<Move> moves= new ArrayList<>();

		//S
		moves.addAll(getNorthernMoves(rank, col, -1, 0,whiteMove));
		//N
		moves.addAll(getNorthernMoves(rank, col, 1, R,whiteMove));
		//E
		moves.addAll(getEasternMoves(rank, col, 1, C,whiteMove));
		//W
		moves.addAll(getEasternMoves(rank, col, -1, 0,whiteMove));
		//NE
		moves.addAll(getDiagonalMoves(rank, col, 1, 1, R, C,whiteMove));
		//SW
		moves.addAll(getDiagonalMoves(rank, col, -1, -1, 0, 0,whiteMove));
		//NW
		moves.addAll(getDiagonalMoves(rank, col, 1, -1, R, 0,whiteMove));
		//SE
		moves.addAll(getDiagonalMoves(rank, col, -1, 1, 0, C,whiteMove));
		
		return moves;
		
	}

	public List<Move> getBishopMoves(int rank, int col,boolean whiteMove)
	{
		
		List<Move> moves= new ArrayList<>();
		//NE
		moves.addAll(getDiagonalMoves(rank, col, 1, 1, R, C,whiteMove));
		//SW
		moves.addAll(getDiagonalMoves(rank, col, -1, -1, 0, 0,whiteMove));
		//NW
		moves.addAll(getDiagonalMoves(rank, col, 1, -1, R, 0,whiteMove));
		//SE
		moves.addAll(getDiagonalMoves(rank, col, -1, 1, 0, C,whiteMove));
		
		return moves;
		
	}
	
	public List<Move> getRookMoves(int rank, int col,boolean whiteMove)
	{
		
		List<Move> moves= new ArrayList<>();

		//S
		moves.addAll(getNorthernMoves(rank, col, -1, 0,whiteMove));
		//N
		moves.addAll(getNorthernMoves(rank, col, 1, R,whiteMove));
		//E
		moves.addAll(getEasternMoves(rank, col, 1, C,whiteMove));
		//W
		moves.addAll(getEasternMoves(rank, col, -1, 0,whiteMove));
	
		return moves;
		
	}
	
	public List<Move> getNorthernMoves(int rank, int col, int direction, int limit,boolean whiteMove)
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
	
	public List<Move> getEasternMoves(int rank, int col, int direction, int limit,boolean whiteMove)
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
	
	public List<Move> getDiagonalMoves(int rank, int col, int rankDirection, int colDirection, int rankLimit, int colLimit,boolean whiteMove)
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
	
	public void addIfValid(List<Move> moves, int fromRank, int fromCol, int toRank, int toCol,boolean whiteMove){
		Piece piece = boardArray[toRank][toCol];
		if(piece == null || (piece.isWhite() ^ whiteMove) ){
			moves.add(new Move(fromRank, fromCol, toRank, toCol));
		}
	}

	public List<Move> getPawnMoves(int rank, int col,boolean enpassant,boolean whiteMove)
	{
		List<Move> moves= new ArrayList<>();
		int direction = 1;
		int distance = 1;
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
		if(enpassant && this.enpassant){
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
		System.out.println(true & false);
	}

}
