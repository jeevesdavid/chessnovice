package chessnovice.engine.main;

import static chessnovice.engine.board.Constants.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import chessnovice.engine.board.Board;
import chessnovice.engine.board.Move;
import chessnovice.engine.board.MoveGenerator;
import chessnovice.engine.board.Piece;
import chessnovice.engine.board.PieceType;



public class Engine {
	
	private static Logger logger = LoggerFactory.getLogger(Engine.class);
	
	public static final String NEWLINE=System.lineSeparator();
	public static final String FEATURE="feature";
	public static final String PONG="pong";
	public static final String SEPERATOR=" ";
	public static final int INFINITY=10000;
	public static final float INVALID=999999999;
	
	private static final Random RANDOM = new Random();
	private static final double SOFT_TIME_LIMIT_RATIO = 0.6;
	private static final TranspositionTable TT = new TranspositionTable();
	private static int commandsInProgress = 0;
	private static boolean forceMode = false;
	private static Board board =  new Board();
	private static int ply=11;
	private static int qply=5;
	private static long timePerMove = 1000*45;
	private static Move bestMove = null;
	private static float positionEval = INVALID;
	private static float positionDepth = 0;
	private static List<Move> globalPvMoves = new ArrayList<>();
	private static final Object SLEEP_LOCK = new Object();
	private static volatile boolean stopSearch = false;
	private static boolean iterativeDeepening = true;
	//private static String[] openingMoves = new String[]{"e2e4","e2e4","e2e4","e2e4","e2e4","e2e4","e2e4"};
	private static String[] openingMoves = new String[]{"d2d4","e2e4","c2c4","g1f3","b1c3","e2e3","d2d3"};
	//private  Queue<CECPEngineCommand> commandQueue = ;
	
	
	public static final CECPEngineCommand getPingResponse(CECPCommand command)
	{
		CECPEngineCommand engineCommand;
		if(commandsInProgress<=0){
			engineCommand = new CECPEngineCommand(PONG+SEPERATOR+command.getCommandParam().trim());
		}
		else{
			engineCommand =  new CECPEngineCommand(true);
		}
		return engineCommand;
	}
	public static final CECPEngineCommand getFeaturesCommand()
	{
		CECPEngineCommand engineCommand;
		StringBuffer features = new StringBuffer("feature myname=\"David Jeeves\"");
		features.append(" variants=\"normal\" colors=0 memory=1 done=1 ping=1 setboard=1");
		engineCommand = new CECPEngineCommand(features.toString());
		return engineCommand;
	}
	
	
	public static final void setForceMode(boolean forceMode){
		
		Engine.forceMode = forceMode;
	}
	
	public static final void newGame(){
		Board.initializeStatic();
		board.newGame();
		TT.clear();
		forceMode = false;
	}
	
	public static final void move(String moveString){
		if(Move.isValidMove(moveString)){
			Move move = new Move(moveString);
			board.move(move);
			if(!forceMode){
				
				go();
			}
			
		}
	}
	
	public static void setBoard(String fenString)
	{
		logger.info("setBoard() - "+fenString);
		Engine.board.newGame(fenString);
		TT.clear();
		forceMode = true;
		logger.info("\n"+board.toString());
		
	}
	public static synchronized void sendBestMove()
	{
		if(bestMove!=null){
			System.out.println("move "+bestMove.getMoveString());
			board.move(bestMove);
			logger.info("move "+bestMove.getMoveString()+" :"+Engine.positionEval);
			logger.info("\n"+board.toString());
			logger.info("PV "+globalPvMoves.toString());
		}
		else{
			logger.info("no moves found - resigning");
			System.out.println("resign");
		}
	}
	
	public static final void go(long millis){
		
		forceMode = false;
		Move bookMove = OpeningBook.getRandomBookMove(board);
		if(bookMove != null){
			Engine.bestMove = bookMove;
			Engine.positionEval = 0f;
			Engine.positionDepth = 0f;
			logger.info("Playing opening book move: "+bookMove.getMoveString());
		}
		else{
			getEngineMove(millis);
		}
		sendBestMove();		
	}	
	
	public static final void go(){
		
		go(timePerMove);
	}
	
	public static float eval(float offset){
		float eval = 0;
		Piece[][] array = board.getBoard();
		int whiteSquares = 0;
		MoveGenerator mg = new MoveGenerator(board);
		int pieceCount = board.getWhitePieces().size()+board.getBlackPieces().size();
		int moves = board.getMoves();
		boolean endGame = pieceCount < 10 || moves > 25;
		boolean whiteMove = board.isWhiteMove();
		
		// opening
		if(board.getMoves()<10){
			
			//incentive for castling
			if(board.isWhiteCastled()){
				eval = eval + 0.2f;
			}
			if(board.isBlackCastled()){
				eval = eval - 0.2f;
			}			
		}

		for(int rank=0;rank<array.length;rank++){
			for(int col=0;col<array[0].length;col++){
				Piece piece = array[rank][col];
				if(piece!=null){
					if(piece.isWhite()){
						eval = eval+piece.getPieceType().getPieceValue();
						whiteSquares += mg.countValidMoves(piece, rank, col,true,true,whiteMove);
					}
					else{
						eval = eval - piece.getPieceType().getPieceValue();
						whiteSquares -= mg.countValidMoves(piece, rank, col,false,true,!whiteMove);
					}
					eval += Evaluator.getPieceSquareValue(piece, rank, col, endGame);
					if( endGame && piece.getPieceType().equals(PieceType.p)){
						if(piece.isWhite()){
							eval = eval+0.01f*rank;
							if(rank == 5){
								eval +=0.1f;
							}
							else if(rank == 6){
								eval +=1f;
							}
							
						}
						else{
							eval = eval-0.01f*(R-rank);
							if(rank == 2){
								eval -=0.1f;
							}
							else if(rank == 1){
								eval -=0.5f;
							}							
						}
						
					}
					// penalize queen moves and promote knight before bishop
					//if(moves <= 15){
						//eval += Evaluator.getOpeningPositionEval(piece, rank, col);						
					//}
				
				}
			}
		}
		

		eval = eval +0.03f*whiteSquares;		
		eval =  (float)(eval+(RANDOM.nextFloat())*0.0001);
		if(!board.isWhiteMove()){
			eval = -eval;
		}
		
		return eval+offset;
	}
	
	public static Move getBestMove()
	{
		return bestMove;
		
	}
	

	
	private static List<Move> getLegalMoves() {
		List<Move> pseudoLegal = board.getValidMoves();
		List<Move> legal = new ArrayList<>();
		for (Move move : pseudoLegal) {
			board.move(move);
			boolean leavesKingInCheck = false;
			for (Move reply : board.getCaptures()) {
				if (reply.getCapturedPiece() != null && reply.getCapturedPiece().getPieceType().equals(PieceType.k)) {
					leavesKingInCheck = true;
					break;
				}
			}
			if (!leavesKingInCheck) {
				legal.add(move);
			}
			board.undoMove();
		}
		return legal;
	}

	public static float search(int ply){
		return search(ply, 0);
	}

	public static float search(int ply, long maxMillis){
		int moveListIndex = board.getMoveListIndex();
		Move lastBestMove = null;
		long startTime = System.currentTimeMillis();
		try {
			setStopSearch(false);
			Engine.positionEval= INVALID;
			Engine.positionDepth = 0;

			List<Move> legalMoves = getLegalMoves();
			if (maxMillis > 0 && legalMoves.size() == 1) {
				Move onlyMove = legalMoves.get(0);
				Engine.bestMove = onlyMove;
				Engine.positionDepth = 0;
				globalPvMoves = new ArrayList<>();
				globalPvMoves.add(onlyMove);
				logger.info("Only one legal move found, playing immediately: " + onlyMove.getMoveString());
				return Engine.positionEval;
			}

			int startply = ply;
			if(iterativeDeepening){
				startply = 1;
			}
			for(int i = startply;i<=ply;i++){
			//for(int i = ply;i<=ply;i++){
				lastBestMove  = Engine.bestMove;
				Engine.bestMove = null;
				List<Move> temp = new ArrayList<>();
				//logger.info("position before search "+System.lineSeparator()+board.toString());
				Engine.positionEval = alphaBeta(i, -INFINITY, +INFINITY, temp, i,0);
				Engine.positionDepth = i;
				String bm ="";
				if(positionEval == -INFINITY && Engine.bestMove!=null ){
					logger.error("Mate detected best move should be null");
				}
				if(Engine.bestMove!=null){
					bm = bestMove.getMoveString();
				}
				globalPvMoves = temp;
				logger.info("PV at ply "+i+" "+bm+" : "+globalPvMoves.toString());
				logger.info("best move at ply "+i+" "+bm+" : "+positionEval);

				if (Engine.bestMove != null && Engine.positionEval >= INFINITY - i) {
					logger.info("search() - winning forced mate found at ply " + i + ", stopping early");
					break;
				}
				long elapsed = System.currentTimeMillis() - startTime;
				if (i < ply && maxMillis > 0 && elapsed >= maxMillis * SOFT_TIME_LIMIT_RATIO) {
					logger.info("search() - soft time limit (60%) reached after ply " + i + " (" + elapsed + " / " + maxMillis + " ms), stopping early");
					break;
				}
			}
			
			logger.info("search() - search ended normally at ply  "+ply);
		} catch (SearchStoppedException e) {
			logger.info("search stopped exception thrown");
			//reset the board
			Engine.bestMove = lastBestMove;
			for(int i = board.getMoveHistory().size()-1;i>moveListIndex;i--){
				board.undoMove();
			}
			
		}
		catch (Exception e) {
			logger.error("search - unexpected error", e);
			logger.error(System.lineSeparator()+board.toString());
		}
/*		List<Move> temp = new ArrayList<>();
		if(board.isWhiteMove()){
			
			Engine.positionEval = alphaBeta(ply, -INFINITY, +INFINITY, temp, ply);
		}
		else{
			Engine.positionEval = alphaBeta(ply, -INFINITY, +INFINITY, temp, ply);
		}*/

		return Engine.positionEval;
	
	}
	public static void setStopSearch(boolean stopSearch) {
		logger.info("stopSearch set to "+stopSearch);
		Engine.stopSearch = stopSearch;
		if(stopSearch){
			synchronized (SLEEP_LOCK) {
				SLEEP_LOCK.notifyAll();
			}
		}
	}
	
	

	public static float alphaBeta(int ply, float alpha, float beta,List<Move>pvMoves,int maxPly, float evalOffset){

		if(ply < maxPly && board.isRepetition()){
			return 0;
		}
		if(ply ==0){
			return quiescentSearch(alpha, beta,qply,evalOffset);
		}
		float originalAlpha = alpha;
		long hash = board.getZobristHash();
		Move ttMove = null;
		if (ply < maxPly) {
			TranspositionTable.Entry entry = TT.probe(hash);
			if (entry != null) {
				ttMove = entry.bestMove;
				if (entry.depth >= ply) {
					if (entry.flag == TranspositionTable.EXACT) {
						return entry.score;
					} else if (entry.flag == TranspositionTable.LOWERBOUND && entry.score > alpha) {
						alpha = entry.score;
					} else if (entry.flag == TranspositionTable.UPPERBOUND && entry.score < beta) {
						beta = entry.score;
					}
					if (alpha >= beta) {
						return entry.score;
					}
				}
			}
		}
		List<Move> downStreamMoves = null; 
		List<Move> validMoves = board.getValidMoves();
		if(validMoves.size() == 0){
			return eval(evalOffset);
		}
		String toMove = "black";
		if(board.isWhiteMove()){
			toMove="white";
		}
		Move bestMove = null;
		Move pvMove = null;
		int pvIndex = maxPly-ply;
		if(pvIndex<globalPvMoves.size()){
			pvMove = globalPvMoves.get(pvIndex);
			 if(validMoves.contains(pvMove)){
				 validMoves.remove(pvMove) ;
				 validMoves.add(0, pvMove);
				 //System.out.println("PV move prioritized "+pvMove+" at ply "+ply+" maxPly "+maxPly);
			 }
		}
		if (ttMove != null && !ttMove.equals(pvMove) && validMoves.contains(ttMove)) {
			validMoves.remove(ttMove);
			validMoves.add(pvMove != null ? 1 : 0, ttMove);
		}
		boolean noValidMoves = true;
		int moveIndex = 0;
		int moveCount = validMoves.size();
		List<Move> localPvMoves = new ArrayList<>();
		for(Move move:validMoves){
			if(stopSearch){
				throw new SearchStoppedException();
			}
			moveIndex++;
			logger.trace(toMove+">:search - evaluating at ply  ("+ply+") move "+ move.getMoveString());
			localPvMoves.clear();
			board.move(move);
			float tempEval= 0;
			Piece capturedPiece = move.getCapturedPiece();
			if(capturedPiece!=null && capturedPiece.getPieceType().equals(PieceType.k)){
				tempEval = INVALID;
				board.undoMove();
			}
			else{
				float moveEvalOffset = evalOffset;
				if(ply == maxPly && board.getMoves() <= 10){
					moveEvalOffset = Evaluator.getOpeningMoveEval(move,board,10);
					moveEvalOffset += Evaluator.getkingSafetyEval(move, board);
				}											
				tempEval = -alphaBeta(ply - 1,-beta,-alpha,localPvMoves,maxPly,-moveEvalOffset);

				board.undoMove();
				if(noValidMoves && tempEval != -INVALID){
					// we have atleast one move which does not
					// result in the king being captured.
					noValidMoves = false;
				}
				// this is to differentiate between a illegal and a move which leads to mate
				if(tempEval == -INVALID){
					tempEval = -INFINITY;
				}
				else if(tempEval != INVALID && tempEval > INFINITY - 1000){
					// prefer shorter mates
					tempEval = tempEval - 1;
				}
				else if(tempEval < -(INFINITY - 1000)){
					// delay getting mated as long as possible
					tempEval = tempEval + 1;
				}				
				if(noValidMoves && (moveIndex == moveCount) && !board.isInCheck()){
					// this is the last move and we stil have no valid move
					//  so flag a stalemate if king is not in check
					tempEval = 0;
				}				

			}

			
			
			logger.trace(toMove+">:search - evaluation at ply  ("+ply+") for move "+ move.getMoveString()+" is "+tempEval);
			if(tempEval >= beta){
				bestMove = move;
				logger.trace(toMove+">:search - beta cutoff triggered at ply ("+ply+") "+bestMove.getMoveString()+" beta: "+beta);
				if(ply == maxPly && Engine.bestMove==null){
					Engine.bestMove=bestMove;
				}
				if (tempEval != INVALID && tempEval != -INVALID) {
					TT.store(hash, ply, tempEval, TranspositionTable.LOWERBOUND, bestMove);
				}
				return tempEval;				
			}

			if(tempEval > alpha){
				alpha=tempEval;
				bestMove = move;
				downStreamMoves = new ArrayList<>(localPvMoves);
				logger.trace(toMove+">:search - new best move for ply ("+ply+") "+ bestMove.getMoveString());
				logger.trace(toMove+">:search - new position eval for ply ("+ply+") "+alpha);
				if(ply == maxPly){
					//System.out.println(move.getMoveString()+":"+tempEval+": "+localPvMoves.toString()+" at ply "+ply);
				}							
			}

		}
		if(bestMove!=null){
			logger.trace(toMove+">:search - final best move at ply ("+ply+") "+bestMove.getMoveString());
			logger.trace(toMove+">:search - final position eval at ply  ("+ply+") "+alpha);
			pvMoves.add(bestMove);
			if(downStreamMoves!=null){
				pvMoves.addAll(downStreamMoves);
			}
			if(ply == maxPly){
				Engine.bestMove=bestMove;
			}
		}
		else{
			logger.trace("search - no moves at ply ("+ply+") ");
		}

		//this code is to make engine prefer the shortest mate.
/*		if(eval > (INFINIY -1000) && eval <=INFINIY){
			eval--;
		}
		else if(eval < -(INFINIY-1000) && eval >= -INFINIY){
			eval++;
		}*/
		if (alpha != INVALID && alpha != -INVALID) {
			byte flag = (alpha <= originalAlpha) ? TranspositionTable.UPPERBOUND : TranspositionTable.EXACT;
			TT.store(hash, ply, alpha, flag, bestMove);
		}
		return alpha;
		
		
	}
	public static float quiescentSearch(float alpha, float beta, int qPly,float offset){
		
		float stand_pat = eval(offset);
		if(qPly ==0){
			return stand_pat;
		}
		if(stand_pat >= beta ){
			return beta;
		}
		if(stand_pat > alpha ){
			alpha = stand_pat;
		}
		String toMove = "black";
		if(board.isWhiteMove()){
			toMove="white";
		}
		
		List<Move> captures = board.getCaptures();
		for(Move capture: captures){
			if(stopSearch){
				throw new SearchStoppedException();
			}
			board.move(capture);
			float tempEval= 0;
			if(capture.getCapturedPiece().getPieceType().equals(PieceType.k)){
				tempEval = INFINITY;
			}
			else{
				tempEval = -quiescentSearch(-beta, -alpha,qPly-1,-offset);
			}
			board.undoMove();
			if(tempEval >= beta){
				return beta;
			}
			if(tempEval > alpha){
				alpha = tempEval;
			}
			
		}
		return alpha;
	}
	
	public static Move getEngineMove(final long millis){
		setStopSearch(false);
		Thread thread = new Thread(new Runnable() {
			
			@Override
			public void run() {
				Engine.search(ply, millis);

			}
		});
		thread.start();
		if(millis>0){
			try {
				synchronized (SLEEP_LOCK) {
					if(!stopSearch){
						SLEEP_LOCK.wait(millis);
					}
				}
			} catch (InterruptedException e) {
				logger.error("getEngineMove() - Thread interrupted ",e);
			}
			Engine.setStopSearch(true);
		}
		try {
			thread.join();
		} catch (InterruptedException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			logger.error("getEngineMove() - Thread interrupted ",e);			
		}
		return Engine.getBestMove();
	}
	
	
	
	public static final void setPly(int ply){
		logger.info("Ply set to "+ply);
		Engine.ply=ply;
	}
	
	public static void setTimePerMove(long timePerMove) {
		Engine.timePerMove = timePerMove;
	}

	public static long getTimePerMove() {
		return timePerMove;
	}
	
	public static void setIterativeDeepening(boolean iterativeDeepening) {
		Engine.iterativeDeepening = iterativeDeepening;
	}
	
	public static List<Move> getGlobalPvMoves() {
		return globalPvMoves;
	}
	
	public static void setGlobalPvMoves(List<Move> globalPvMoves) {
		Engine.globalPvMoves = globalPvMoves;
	}
	
	public static float getPositionEval() {
		return positionEval;
	}
	
	public static float getPositionDepth() {
		return positionDepth;
	}
	
	public static Board getBoard() {
		return board;
	}
	
	

}
