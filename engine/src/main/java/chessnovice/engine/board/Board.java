package chessnovice.engine.board;

import static chessnovice.engine.board.Constants.R;

import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

import chessnovice.engine.main.Evaluator;
import chessnovice.engine.main.ZobristKeyGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Board {
	
	private static Logger log = LoggerFactory.getLogger(Board.class);
	
	private boolean whiteMove = true;
	//private MoveGenerator moveGenerator;
	private List<Move> moveHistory = new ArrayList<>();
	private List<String> positionHistory = new ArrayList<>();
	private List<PiecePosition> piecePositions;
	private List<Piece> whitePieces;
	private List<Piece> blackPieces;
	private int moveListIndex=-1;
	private boolean whiteLongCastle = true;
	private boolean whiteShortCastle = true;
	private boolean blackLongCastle = true;
	private boolean blackShortCastle = true;
	private int moves = 0;
	private int halfMoves =0;
	private boolean debug = false;
	private List<Move> allMoves = new ArrayList<>();
	
	private boolean whiteCastled = false;
	private boolean blackCastled = false;
	private long zobristHash = 0L;
	private int whiteKingRank = 0;
	private int whiteKingCol = 4;
	private int blackKingRank = 7;
	private int blackKingCol = 4;
	private float materialScore = 0f;
	private float pstMgScore = 0f;
	private float pstEgScore = 0f;
	

	
	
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
	
	
	public Board(){

		
		newGame();
		
		
	}
	
	public void newGame()
	{
		
		whiteMove = true;
		moveHistory = new ArrayList<>();
		moveListIndex=-1;
		whiteLongCastle = true;
		whiteShortCastle = true;
		blackLongCastle = true;
		blackShortCastle = true;
		
		board = new Piece[8][8];
		CopyWork  copyWork = new CopyWork(board);
		visitArray(initPosition, copyWork);
		
		whitePieces = new ArrayList<>();
		blackPieces = new ArrayList<>();
		piecePositions = new ArrayList<>();
		
		PieceListWork pieceListWork = new PieceListWork();
		
		visitArray(initPosition, pieceListWork);
		whitePieces = pieceListWork.getWhitePieces();
		blackPieces = pieceListWork.getBlackPieces();
		moves=0;
		halfMoves=0;
		recomputeIncrementalState();
		positionHistory = new ArrayList<>();
		positionHistory.add(getPositionKey());
		//this.moveGenerator = new MoveGenerator(this);
		
		
	}
	
	public void newGame(String fenString){
		whiteMove = true;
		moveHistory = new ArrayList<>();
		moveListIndex=-1;
		whiteLongCastle = false;
		whiteShortCastle = false;
		blackLongCastle = false;
		blackShortCastle = false;
		board = new Piece[8][8];
		whitePieces = new ArrayList<>();
		blackPieces = new ArrayList<>();	
		piecePositions = new ArrayList<>();
		//this.moveGenerator = new MoveGenerator(this);
		
		StringTokenizer st = new StringTokenizer(fenString);
		String pieces = st.nextToken();
		
		if(st.hasMoreTokens()){
			if(st.nextToken().equalsIgnoreCase("b")){
				whiteMove = false;
			}
		}
		if(st.hasMoreTokens()){
			String castlingInfo = st.nextToken();
			if(castlingInfo.contains("K")){
				whiteShortCastle = true;
			}
			if(castlingInfo.contains("k")){
				blackShortCastle = true;
			}
			if(castlingInfo.contains("Q")){
				whiteLongCastle = true;
			}
			if(castlingInfo.contains("q")){
				blackLongCastle = true;
			}			
		}
		
		if(st.hasMoreTokens()){
			String enpassantInfo = st.nextToken();
			if(!enpassantInfo.equals("-")){
				addToHistory(Move.getLongPawnMove(enpassantInfo, !whiteMove));
			}

		}
		
		if(st.hasMoreTokens()){
			halfMoves = Integer.parseInt(st.nextToken());
		}

		if(st.hasMoreTokens()){
			moves = Integer.parseInt(st.nextToken());
		}
		
		int rank = 7;
		int col=0;
		for(int i=0;i<pieces.length();i++){
			Character  c = fenString.charAt(i);
			if(Character.isDigit(c)){
				int n = Integer.parseInt(c+"");
				col = col+n;
			}
			else if(c.equals('/')){
				col=0;
				rank--;
			}
			else if(Character.isLowerCase(c)){
				Piece piece = Piece.getPiece(PieceType.fromChar(c), false);
				board[rank][col] = piece;
				blackPieces.add(piece);
				piecePositions.add(new PiecePosition(piece,rank,col));
				col++;
			}
			else{
				Piece piece = Piece.getPiece(PieceType.fromChar(Character.toLowerCase(c)), true);
				board[rank][col] = piece;
				whitePieces.add(piece);
				piecePositions.add(new PiecePosition(piece,rank,col));
				col++;
			}
			
		}
		recomputeIncrementalState();
		positionHistory = new ArrayList<>();
		positionHistory.add(getPositionKey());
		
		
	}
	
	
	
	public long getZobristHash() {
		return zobristHash;
	}

	public int getWhiteKingRank() {
		return whiteKingRank;
	}

	public int getWhiteKingCol() {
		return whiteKingCol;
	}

	public int getBlackKingRank() {
		return blackKingRank;
	}

	public int getBlackKingCol() {
		return blackKingCol;
	}

	public float getMaterialScore() {
		return materialScore;
	}

	public float getPstScore(boolean endGame) {
		return endGame ? pstEgScore : pstMgScore;
	}

	private long castleHash() {
		long h = 0L;
		if (whiteLongCastle) h ^= ZobristKeyGenerator.getWhiteLongCastleKey();
		if (whiteShortCastle) h ^= ZobristKeyGenerator.getWhiteShortCastleKey();
		if (blackLongCastle) h ^= ZobristKeyGenerator.getBlackLongCastleKey();
		if (blackShortCastle) h ^= ZobristKeyGenerator.getBlackShortCastleKey();
		return h;
	}

	private void addPieceState(Piece piece, int rank, int col) {
		zobristHash ^= ZobristKeyGenerator.getPieceKey(piece, rank, col);
		float value = piece.getPieceType().getPieceValue();
		if (piece.isWhite()) {
			materialScore += value;
			if (piece == Piece.W_KG) {
				whiteKingRank = rank;
				whiteKingCol = col;
			}
		} else {
			materialScore -= value;
			if (piece == Piece.B_KG) {
				blackKingRank = rank;
				blackKingCol = col;
			}
		}
		pstMgScore += Evaluator.getPieceSquareValue(piece, rank, col, false);
		pstEgScore += Evaluator.getPieceSquareValue(piece, rank, col, true);
	}

	private void removePieceState(Piece piece, int rank, int col) {
		zobristHash ^= ZobristKeyGenerator.getPieceKey(piece, rank, col);
		float value = piece.getPieceType().getPieceValue();
		if (piece.isWhite()) {
			materialScore -= value;
		} else {
			materialScore += value;
		}
		pstMgScore -= Evaluator.getPieceSquareValue(piece, rank, col, false);
		pstEgScore -= Evaluator.getPieceSquareValue(piece, rank, col, true);
	}

	public void recomputeIncrementalState() {
		zobristHash = castleHash();
		if (whiteMove) {
			zobristHash ^= ZobristKeyGenerator.getWhiteMoveKey();
		}
		materialScore = 0f;
		pstMgScore = 0f;
		pstEgScore = 0f;
		for (int rank = 0; rank < 8; rank++) {
			for (int col = 0; col < 8; col++) {
				Piece piece = board[rank][col];
				if (piece != null) {
					addPieceState(piece, rank, col);
				}
			}
		}
	}

	public String getPositionKey() {
		StringBuilder sb = new StringBuilder(80);
		for (int rank = 0; rank < 8; rank++) {
			for (int col = 0; col < 8; col++) {
				Piece piece = board[rank][col];
				if (piece == null) {
					sb.append('.');
				} else {
					char ch = piece.getPieceType().name().charAt(0);
					sb.append(piece.isWhite() ? Character.toUpperCase(ch) : ch);
				}
			}
		}
		sb.append(whiteMove ? 'w' : 'b');
		if (whiteShortCastle) sb.append('K');
		if (whiteLongCastle) sb.append('Q');
		if (blackShortCastle) sb.append('k');
		if (blackLongCastle) sb.append('q');
		return sb.toString();
	}

	public boolean isRepetition() {
		String current = getPositionKey();
		int count = 0;
		for (int i = positionHistory.size() - 1; i >= 0; i--) {
			if (positionHistory.get(i).equals(current)) {
				count++;
				if (count >= 3) {
					return true;
				}
			}
		}
		return false;
	}

	@Override
	public String toString() {
		String sideToMove ="black";
		if(isWhiteMove()){
			sideToMove ="white";
		}
		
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
		sbuf.append(System.lineSeparator()+"Moves: "+moves);
		sbuf.append(System.lineSeparator()+"Move History: "+moveHistory);
		sbuf.append(System.lineSeparator()+"Side To Move: "+sideToMove);		
		sbuf.append(System.lineSeparator()+"White Long: "+isWhiteLongCastle());
		sbuf.append(System.lineSeparator()+"White Short: "+isWhiteLongCastle());
		sbuf.append(System.lineSeparator()+"Black Long: "+isBlackLongCastle());
		sbuf.append(System.lineSeparator()+"White piece list: "+getWhitePieces());
		sbuf.append(System.lineSeparator()+"Black piece list: "+getBlackPieces());
		if(debug){
			sbuf.append(System.lineSeparator()+"All Search Moves: "+allMoves);
		}
		return sbuf.toString();
	}
	
	
	public static Move populateMoveDetails(Move move, Piece[][] board, boolean whiteMove)
	{
		int toRank = move.getToRank();
		int fromRank = move.getFromRank();
		int toCol = move.getToCol();
		int fromCol = move.getFromCol();		
		
		Piece capturedPiece = board[toRank][toCol];
		Piece movingPiece = board[fromRank][fromCol];		
		move.setMovingPiece(movingPiece);
		if(movingPiece.getPieceType().equals(PieceType.p) && fromCol!=toCol && capturedPiece==null){
			if(whiteMove){
				capturedPiece = board[toRank-1][toCol];
			}
			else{
				capturedPiece = board[toRank+1][toCol];
			}
			move.setEnpassantCapture(true);
			if(capturedPiece == null || !capturedPiece.getPieceType().equals(PieceType.p)){
				throw new RuntimeException("Invalid enpassant capture "+capturedPiece+", Move: "+move.toBigString());
				
			}			
		}
		move.setCapturedPiece(capturedPiece);
		return move;
	}

	public void checkBoardState(Move move, String  when, Piece movingPiece){
		

		boolean mismatch = false;
		for(int rank=0;rank<board.length;rank++){
			for(int col=0;col<board[0].length;col++){
				Piece piece = board[rank][col];
				if(piece!=null){
					if(piece.isWhite()){
						if(!whitePieces.contains(piece)){
							mismatch = true;
							break;
						}
					}
					if(!piece.isWhite()){
						if(!blackPieces.contains(piece)){
							mismatch = true;
							break;
						}
					}
				}
			}
		}
		boolean print = false;
		
		if(mismatch){
			print = true;
			log.info("Inconsistency detected "+when+"move "+move.toBigString());
		}
		if(isWhiteLongCastle() || isWhiteShortCastle()){
			Piece piece = board[0][4];
			if(piece == null || !piece.equals(Piece.W_KG)){
				print = true;
				log.info("wrong white castling status detected "+when+"move "+move.toBigString());				
			}
		}
		
		if(isBlackLongCastle() || isBlackShortCastle()){
			Piece piece = board[R][4];
			if(piece == null || !piece.equals(Piece.B_KG)){
				print = true;
				log.info("wrong black castling status detected "+when+"move "+move.toBigString());				
			}
		}		
		
		if(print){
			log.info("moving piece: "+movingPiece);
			log.info(System.lineSeparator()+""+toString());
			try {
				throw new RuntimeException("board status warning info!");
			} catch (Exception e) {
				log.info("For Info ",e);
			}
		}
		
	}
	
	public void checkBoardStateOld(Move move, String  when){
		
		int wpCount = 0;
		int wkCount = 0;
		int wqCount = 0;
		int wbCount = 0;
		int wnCount = 0;
		int wrCount = 0;
		int bpCount = 0;
		int bkCount = 0;
		int bqCount = 0;
		int bbCount = 0;
		int bnCount = 0;
		int brCount = 0;
		for(int rank=0;rank<board.length;rank++){
			for(int col=0;col<board[0].length;col++){
				Piece piece = board[rank][col];
				if(piece!=null){
					switch(piece){
					case W_PN: wpCount++; break;
					case B_PN: bpCount++; break;
					case W_KT: wnCount++; break;
					case B_KT: bnCount++; break;
					case W_BP: wbCount++; break;
					case B_BP: bbCount++;break;
					case W_RK: wrCount++;break;
					case B_RK: brCount++;break;
					case W_QN: wqCount++;break;
					case B_QN: bqCount++;break;
					case W_KG: wkCount++;break;
					case B_KG: bkCount++;break;
					}					
				}
			}
		}
		
		if(bpCount > 8 || wpCount > 8 || wrCount > 2 || brCount > 2 
				|| wnCount > 2 || bnCount > 2 || wbCount > 2 || bbCount > 2
				|| wqCount > 1 || bqCount > 1 || wkCount > 1 || bkCount > 1){
			

			log.info("Extra piece detected "+when+"move "+move.toBigString());

			log.info(System.lineSeparator()+""+toString());
			
		}	
	}
	
	public void  move(Move move){
		
		
		try {

			int toRank = move.getToRank();
			int fromRank = move.getFromRank();
			int toCol = move.getToCol();
			int fromCol = move.getFromCol();
			
			//log.trace("move()- WHITE? "+whiteMove+": "+move.toString());
			
			
			if(move.isEnpassantCapture() && !move.getCapturedPiece().getPieceType().equals(PieceType.p)){
				throw new RuntimeException("Invalid enpassant capture");
			}
			
			Piece capturedPiece = board[toRank][toCol];
			Piece movingPiece = board[fromRank][fromCol];
			if(debug){
				checkBoardState(move,"before",movingPiece);
			}					
			if(whiteMove != movingPiece.isWhite()){
				log.error("move() - Invalid move. only white should move on white's turn "+movingPiece+" move "+move.toString());
				System.out.println("Invalid move. only white should move on white's turn");
				log.error(System.lineSeparator()+toString());
				throw new RuntimeException("Invalid move. only white should move on white's turn");
			}
			if(debug){
				allMoves.add(move);
			}
			if(!whiteMove){
				moves++;
			}
			halfMoves++;
			
			//check if move is enpassant and remove the pawn
			long oldCastleHash = castleHash();
			if(movingPiece.getPieceType().equals(PieceType.p) && fromCol!=toCol && capturedPiece==null){
				if(whiteMove){
					capturedPiece = board[toRank-1][toCol];
					board[toRank-1][toCol] = null;
					removePieceState(capturedPiece, toRank-1, toCol);
				}
				else{
					capturedPiece = board[toRank+1][toCol];
					board[toRank+1][toCol] = null;
					removePieceState(capturedPiece, toRank+1, toCol);
				}
				move.setEnpassantCapture(true);
			}
			else if(capturedPiece!=null){
				removePieceState(capturedPiece, toRank, toCol);
			}
			move.setMovingPiece(movingPiece);
			move.setCapturedPiece(capturedPiece);
			removePieceState(movingPiece, fromRank, fromCol);
			Piece placedPiece;
			if(move.isPawnPromoted()){
				placedPiece = Piece.getPiece(move.getPromotedPieceType(),whiteMove);
			}
			else{
				placedPiece = board[fromRank][fromCol];
			}
			board[toRank][toCol] = placedPiece;
			addPieceState(placedPiece, toRank, toCol);
			
			board[fromRank][fromCol]=null;
			moveHistory.add(move);
			moveListIndex++;
			if(capturedPiece!=null){
				if(capturedPiece.isWhite()){
					whitePieces.remove(capturedPiece);
				}
				else{
					blackPieces.remove(capturedPiece);
				}
			}
			

			//check if move is  a castle and move the rook.
			
			if(fromRank == 0 && fromCol==4 && toCol==6 && movingPiece.equals(Piece.W_KG) ){
				move.setShortCastling(true);
				removePieceState(Piece.W_RK, 0, 7);
				addPieceState(Piece.W_RK, 0, 5);
				board[0][7] = null;
				board[0][5] = Piece.W_RK;
			}
			
			if(fromRank == 0 && fromCol==4 && toCol==2 && movingPiece.equals(Piece.W_KG) ){
				move.setLongCastling(true);
				removePieceState(Piece.W_RK, 0, 0);
				addPieceState(Piece.W_RK, 0, 3);
				board[0][0] = null;
				board[0][3] = Piece.W_RK;
			}		
			
			if(fromRank == 7 && fromCol==4 && toCol==6 && movingPiece.equals(Piece.B_KG) ){
				move.setShortCastling(true);
				removePieceState(Piece.B_RK, 7, 7);
				addPieceState(Piece.B_RK, 7, 5);
				board[7][7] = null;
				board[7][5] = Piece.B_RK;
			}
			
			if(fromRank == 7 && fromCol==4 && toCol==2 && movingPiece.equals(Piece.B_KG) ){
				move.setLongCastling(true);
				removePieceState(Piece.B_RK, 7, 0);
				addPieceState(Piece.B_RK, 7, 3);
				board[7][0] = null;
				board[7][3] = Piece.B_RK;
			}		
			
			// castling has happened
			if(move.isLongCastling() || move.isShortCastling()){
				if(isWhiteMove()){
					whiteCastled = true;
				}
				else{
					blackCastled = true;
				}
			}
			

			
			
			
			//white castling status
			if(whiteLongCastle){
				if(whiteMove){			
					if(fromCol == 0 && fromRank == 0){
						whiteLongCastle = false;
						move.setLoosesLongCastling(true);
					}
					if(fromCol == 4 && fromRank == 0){
						whiteLongCastle = false;
						move.setLoosesLongCastling(true);
					}
					//hack to ensure we do not castle when
					//castling right is lost by opponent capturing a rook
					if(toCol == 0 && toRank == 0){
						whiteLongCastle = false;
						move.setLoosesLongCastling(true);
					}				
				}
			}
			
			if(whiteMove && whiteShortCastle){
				
				if(fromCol == 7 && fromRank == 0){
					whiteShortCastle = false;
					move.setLoosesShortCastling(true);
				}
				if(fromCol == 4 && fromRank == 0){
					whiteShortCastle = false;
					move.setLoosesShortCastling(true);
				}			
				if(toCol == 7 && toRank == 0){
					whiteShortCastle = false;
					move.setLoosesShortCastling(true);
				}			
			}		
			//black castling status
			if(!whiteMove && blackLongCastle){
				
				if(fromCol == 0 && fromRank == 7){
					blackLongCastle = false;
					move.setLoosesLongCastling(true);
				}
				if(fromCol == 4 && fromRank == 7){
					blackLongCastle = false;
					move.setLoosesLongCastling(true);
				}			
				if(toCol == 0 && toRank == 7){
					blackLongCastle = false;
					move.setLoosesLongCastling(true);
				}			
			}
			
			if(!whiteMove && blackShortCastle){
				
				if(fromCol == 7 && fromRank == 7){
					blackShortCastle = false;
					move.setLoosesShortCastling(true);
				}
				if(fromCol == 4 && fromRank == 7){
					blackShortCastle = false;
					move.setLoosesShortCastling(true);
				}			
				if(toCol == 7 && toRank == 7){
					blackShortCastle = false;
					move.setLoosesShortCastling(true);
				}			
			}		
			// end castling code
			
			//check for enpassant possibility
			boolean enpassant = false;
			if(movingPiece.equals(Piece.W_PN)){
				if((fromRank - toRank)==-2){
					enpassant = true;
					
				}
			}
			if(movingPiece.equals(Piece.B_PN)){
				if((fromRank - toRank)== 2){
					enpassant=true;
				}
			}
			if(enpassant){
				move.setAllowsEnpassant(true);
			}
			
			whiteMove=!whiteMove;
			zobristHash ^= oldCastleHash ^ castleHash() ^ ZobristKeyGenerator.getWhiteMoveKey();
			positionHistory.add(getPositionKey());
			if(debug){
				checkBoardState(move,"after",movingPiece);
			}
			
			if(move.isEnpassantCapture() && !move.getCapturedPiece().getPieceType().equals(PieceType.p)){
				throw new RuntimeException("Invalid  enpassant capture detected");
			}
			
			
		} catch (Exception e) {
			log.error("Failed to make move "+move.toBigString(),e);
			throw e;
		}
	}
	
	
	public void  undoMove(){
		Move move = null;
		try {
			if(moveListIndex==-1){
				return;
			}
			if(!positionHistory.isEmpty()){
				positionHistory.remove(positionHistory.size()-1);
			}
			move = moveHistory.get(moveListIndex);
			if(debug){
				checkBoardState(move,"before undo of",board[move.toRank][move.toCol]);
				//allMoves.add(new Move(true,move));
				allMoves.remove(move);				
			}		
			int toRank = move.getToRank();
			int fromRank = move.getFromRank();
			int toCol = move.getToCol();
			int fromCol = move.getFromCol();
			
			whiteMove=!whiteMove;
			if(!whiteMove){
				moves--;
			}
			halfMoves--;		
			long oldCastleHash = castleHash();
			Piece currentAtTo = board[toRank][toCol];
			removePieceState(currentAtTo, toRank, toCol);
			Piece restoredMoving;
			if(move.isPawnPromoted()){
				restoredMoving = Piece.getPiece(PieceType.p, whiteMove);
			}
			else{
				restoredMoving = currentAtTo;
			}
			board[fromRank][fromCol] = restoredMoving;
			addPieceState(restoredMoving, fromRank, fromCol);
			
			Piece capturedPiece = move.getCapturedPiece();
			if(move.isEnpassantCapture()){
				if(whiteMove){
					board[toRank-1][toCol]=capturedPiece;
					addPieceState(capturedPiece, toRank-1, toCol);
				}else{
					board[toRank+1][toCol]=capturedPiece;
					addPieceState(capturedPiece, toRank+1, toCol);
				}
				board[toRank][toCol]=null;
			}
			else{
				board[toRank][toCol]=capturedPiece;
				if(capturedPiece!=null){
					addPieceState(capturedPiece, toRank, toCol);
				}
			}
			if(capturedPiece!=null){
				if(capturedPiece.isWhite()){
					whitePieces.add(capturedPiece);
				}
				else{
					blackPieces.add(capturedPiece);
				}			
			}
			
			//If it was a castle move the rook back to base.
			if(move.isShortCastling()){
				if(whiteMove){
					removePieceState(Piece.W_RK, 0, 5);
					addPieceState(Piece.W_RK, 0, 7);
					board[0][7] = Piece.W_RK;
					board[0][5] = null;				
					
				}
				else{
					removePieceState(Piece.B_RK, 7, 5);
					addPieceState(Piece.B_RK, 7, 7);
					board[7][7] = Piece.B_RK;
					board[7][5] = null;						
					
				}
			}
			if(move.isLongCastling()){
				if(whiteMove){
					removePieceState(Piece.W_RK, 0, 3);
					addPieceState(Piece.W_RK, 0, 0);
					board[0][0] = Piece.W_RK;
					board[0][3] = null;				
				}
				else{
					removePieceState(Piece.B_RK, 7, 3);
					addPieceState(Piece.B_RK, 7, 0);
					board[7][0] = Piece.B_RK;
					board[7][3] = null;						
				}
			}
			
			// castling undone
			if(move.isLongCastling() || move.isShortCastling()){
				if(isWhiteMove()){
					whiteCastled = false;
				}
				else{
					blackCastled = false;
				}
			}			
			
			//castling status code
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
					whiteShortCastle = true;
				}
				else{
					blackShortCastle = true;
				}			
			}
			zobristHash ^= oldCastleHash ^ castleHash() ^ ZobristKeyGenerator.getWhiteMoveKey();
			moveHistory.remove(moveListIndex);
			moveListIndex--;
			

			if(debug){
				checkBoardState(move,"after undo of",board[move.fromRank][move.fromCol]);		
			}

		} 
		catch (Exception e) {

			log.error("Failed to undo move "+move.toBigString(),e);
			throw e;

		}
		
	}
	
	/**
	 * 
	 * @return true if the side to move is in check
	 */
	public boolean isInCheck()
	{
		MoveGenerator mg = new MoveGenerator(this);
		// we need the moves of the side which is not moving
		for(Move move: mg.getValidMoves(!whiteMove)){
			Piece piece = move.getCapturedPiece();
			if(piece!=null && piece.getPieceType().equals(PieceType.k)){
				return true;
			}
		}
		return false;
	}
	
	public boolean isWhiteCastled() {
		return whiteCastled;
	}
	
	public boolean isBlackCastled() {
		return blackCastled;
	}
	
	public List<Move> getValidMoves()
	{
		MoveGenerator moveGenerator = new MoveGenerator(this);
		return moveGenerator.getValidMoves();
	
	}
	public List<Move> getCaptures()
	{
		MoveGenerator moveGenerator = new MoveGenerator(this);
		return moveGenerator.getValidCaptures();
	
	}	
	public List<Move> getMoveHistory() {
		return moveHistory;
	}
	
	public Move getLastMove()
	{
		if(moveListIndex>=0){
			return moveHistory.get(moveListIndex);
		}
		else{
			return null;
		}
	}
	
	public List<Move> getAllMoves() {
		return allMoves;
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
	
	public boolean isWhiteLongCastle() {
		return whiteLongCastle;
	}
	
	public boolean isWhiteShortCastle() {
		return whiteShortCastle;
	}
	
	public boolean isBlackLongCastle() {
		return blackLongCastle;
	}
	
	public boolean isBlackShortCastle() {
		return blackShortCastle;
	}
	
	public boolean isWhiteMove() {
		return whiteMove;
	}
	
	public int getMoves() {
		return moves;
	}
	
	public int getMoveListIndex() {
		return moveListIndex;
	}
	
	
/////////////////////////////////////////////////////////////////////////
//  private
//////////////////////////////////////////////////////////////////////
	
	
	private void addToHistory(Move move)
	{
		moveHistory.add(move);
		moveListIndex++;		
	}
	
	private void removeLastMoveFromHistory()
	{
		moveHistory.remove(moveListIndex);
		moveListIndex--;		
	}
	
	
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
		private List<PiecePosition> piecePositions =  new ArrayList<>();
		
		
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
				piecePositions.add(new PiecePosition(fromPiece,rank,col));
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
