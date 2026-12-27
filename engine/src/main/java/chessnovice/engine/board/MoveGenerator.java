package chessnovice.engine.board;

import static chessnovice.engine.board.Constants.C;
import static chessnovice.engine.board.Constants.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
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

	
	private static final Comparator<Move> MVV_LVA_COMPARATOR = new Comparator<Move>() {
		@Override
		public int compare(Move a, Move b) {
			float scoreA = a.getCapturedPiece().getPieceType().getPieceValue() * 10f
					- a.getMovingPiece().getPieceType().getPieceValue();
			float scoreB = b.getCapturedPiece().getPieceType().getPieceValue() * 10f
					- b.getMovingPiece().getPieceType().getPieceValue();
			return Float.compare(scoreB, scoreA);
		}
	};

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
				Piece piece = array[rank][col];
				if(piece!=null){
					validMoves.addAll(getValidMoves(piece, rank, col,whiteMove,includeCastling,enpassant));
				}
			}
		}		
		// MVV-LVA move ordering: captures sorted by victim value desc, attacker value asc
		List<Move> captures = new ArrayList<>();
		List<Move> quietMoves = new ArrayList<>();
		for(Move move:validMoves){
			move = Board.populateMoveDetails(move, boardArray, whiteMove);
			if(move.getCapturedPiece()!=null){
				captures.add(move);
			}
			else{
				quietMoves.add(move);
			}
		}
		Collections.sort(captures, MVV_LVA_COMPARATOR);
		if(capturesOnly){
			return captures;
		}
		captures.addAll(quietMoves);
		return captures;
		
	}
	
	public int countValidMoves(Piece piece, int rank, int col, boolean whiteMove, boolean includeCastling, boolean enpassant) {
		if (whiteMove ^ piece.isWhite()) {
			return 0;
		}
		switch (piece.getPieceType()) {
			case p: return countPawnMoves(rank, col, enpassant, whiteMove);
			case q: return countRayMoves(rank, col, -1, 0, 0, C, whiteMove)
					+ countRayMoves(rank, col, 1, 0, R, C, whiteMove)
					+ countRayMoves(rank, col, 0, 1, R, C, whiteMove)
					+ countRayMoves(rank, col, 0, -1, R, 0, whiteMove)
					+ countRayMoves(rank, col, 1, 1, R, C, whiteMove)
					+ countRayMoves(rank, col, -1, -1, 0, 0, whiteMove)
					+ countRayMoves(rank, col, 1, -1, R, 0, whiteMove)
					+ countRayMoves(rank, col, -1, 1, 0, C, whiteMove);
			case r: return countRayMoves(rank, col, -1, 0, 0, C, whiteMove)
					+ countRayMoves(rank, col, 1, 0, R, C, whiteMove)
					+ countRayMoves(rank, col, 0, 1, R, C, whiteMove)
					+ countRayMoves(rank, col, 0, -1, R, 0, whiteMove);
			case b: return countRayMoves(rank, col, 1, 1, R, C, whiteMove)
					+ countRayMoves(rank, col, -1, -1, 0, 0, whiteMove)
					+ countRayMoves(rank, col, 1, -1, R, 0, whiteMove)
					+ countRayMoves(rank, col, -1, 1, 0, C, whiteMove);
			case n: return countKnightMoves(rank, col, whiteMove);
			case k:
				if (includeCastling && col == 4) {
					int castleRank = whiteMove ? 0 : R;
					boolean hasCastle = whiteMove
							? (board.isWhiteLongCastle() || board.isWhiteShortCastle())
							: (board.isBlackLongCastle() || board.isBlackShortCastle());
					if (rank == castleRank && hasCastle) {
						return getKingMoves(rank, col, true, whiteMove).size();
					}
				}
				return countKingMoves(rank, col, whiteMove);
			default: return 0;
		}
	}

	private int countRayMoves(int rank, int col, int rankDir, int colDir, int rankLimit, int colLimit, boolean whiteMove) {
		int count = 0;
		for (int i = rank + rankDir, j = col + colDir;
				i >= 0 && i <= R && j >= 0 && j <= C && i * rankDir <= rankLimit && j * colDir <= colLimit;
				i += rankDir, j += colDir) {
			Piece piece = boardArray[i][j];
			if (piece == null || (piece.isWhite() ^ whiteMove)) {
				count++;
			}
			if (piece != null) {
				break;
			}
		}
		return count;
	}

	private int countIfValid(int toRank, int toCol, boolean whiteMove) {
		Piece piece = boardArray[toRank][toCol];
		return (piece == null || (piece.isWhite() ^ whiteMove)) ? 1 : 0;
	}

	private int countKnightMoves(int fromRank, int fromCol, boolean whiteMove) {
		int count = 0;
		if (fromRank > 1) {
			if (fromCol != 7) count += countIfValid(fromRank - 2, fromCol + 1, whiteMove);
			if (fromCol != 0) count += countIfValid(fromRank - 2, fromCol - 1, whiteMove);
		}
		if (fromRank < 6) {
			if (fromCol != 7) count += countIfValid(fromRank + 2, fromCol + 1, whiteMove);
			if (fromCol != 0) count += countIfValid(fromRank + 2, fromCol - 1, whiteMove);
		}
		if (fromCol < 6) {
			if (fromRank != 0) count += countIfValid(fromRank - 1, fromCol + 2, whiteMove);
			if (fromRank != 7) count += countIfValid(fromRank + 1, fromCol + 2, whiteMove);
		}
		if (fromCol > 1) {
			if (fromRank != 0) count += countIfValid(fromRank - 1, fromCol - 2, whiteMove);
			if (fromRank != 7) count += countIfValid(fromRank + 1, fromCol - 2, whiteMove);
		}
		return count;
	}

	private int countKingMoves(int rank, int col, boolean whiteMove) {
		int count = 0;
		if (rank != 0) {
			count += countIfValid(rank - 1, col, whiteMove);
			if (col != 0) count += countIfValid(rank - 1, col - 1, whiteMove);
			if (col != 7) count += countIfValid(rank - 1, col + 1, whiteMove);
		}
		if (rank != 7) {
			count += countIfValid(rank + 1, col, whiteMove);
			if (col != 0) count += countIfValid(rank + 1, col - 1, whiteMove);
			if (col != 7) count += countIfValid(rank + 1, col + 1, whiteMove);
		}
		if (col != 7) count += countIfValid(rank, col + 1, whiteMove);
		if (col != 0) count += countIfValid(rank, col - 1, whiteMove);
		return count;
	}

	private int countPawnMoves(int rank, int col, boolean enpassant, boolean whiteMove) {
		int count = 0;
		int direction = whiteMove ? 1 : -1;
		int distance = ((whiteMove && rank == 1) || (!whiteMove && rank == 6)) ? 2 : 1;
		for (int i = 1; i <= distance; i++) {
			int toRank = rank + i * direction;
			if (boardArray[toRank][col] == null) {
				count += (toRank == 7 || toRank == 0) ? 4 : 1;
			} else {
				break;
			}
		}
		int captureRank = rank + direction;
		if (col < 7) {
			Piece piece = boardArray[captureRank][col + 1];
			if (piece != null && (piece.isWhite() ^ whiteMove)) {
				count += (captureRank == 7 || captureRank == 0) ? 4 : 1;
			}
		}
		if (col > 0) {
			Piece piece = boardArray[captureRank][col - 1];
			if (piece != null && (piece.isWhite() ^ whiteMove)) {
				count += (captureRank == 7 || captureRank == 0) ? 4 : 1;
			}
		}
		if (enpassant && this.enpassant && lastMove.toRank == rank) {
			if (lastMove.toCol - col == 1 || lastMove.toCol - col == -1) {
				count++;
			}
		}
		return count;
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
