package chessnovice.engine.main;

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
	public static final int INVALID=999999;
	
	private static int commandsInProgress = 0;
	private static boolean forceMode = false;
	private static Board board =  new Board();
	private static int ply=3;
	private static Move bestMove = null;
	private static float positionEval = -999999999;
	private static List<Move> globalPvMoves = new ArrayList<>();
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
		forceMode = false;
	}
	
	public static final void move(String moveString){
		if(Move.isValidMove(moveString)){
			Move move = new Move(moveString);
			board.move(move);
			if(!forceMode){
				bestMove = null;
				Engine.positionEval = search(ply,-INFINITY,INFINITY);
				sendBestMove();
			}
			
		}
	}
	
	public static void setBoard(String fenString)
	{
		logger.info("setBoard() - "+fenString);
		Engine.board.newGame(fenString);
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
	
	public static final void go(){
		
		forceMode = false;
		bestMove = null;
		Engine.positionEval = search(ply,-INFINITY,INFINITY);
		sendBestMove();		
	}
	
	public static float eval(){
		float eval = 0;
		Piece[][] array = board.getBoard();
		int whiteSquares = 0;
		MoveGenerator mgw = new MoveGenerator(board);
		MoveGenerator mgb = new MoveGenerator(board);
		mgb.setWhiteMove(false);
		mgw.setWhiteMove(true);
		if(board.isWhiteMove()){
			mgb.setEnpassant(false);
		}
		else{
			mgw.setEnpassant(false);
		}
		for(int rank=0;rank<array.length;rank++){
			for(int col=0;col<array[0].length;col++){
				Piece piece = array[rank][col];
				if(piece!=null){
					if(piece.isWhite()){
						eval = eval+piece.getPieceType().getPieceValue();
						whiteSquares += mgw.getValidMoves(piece, rank, col).size();
					}
					else{
						eval = eval - piece.getPieceType().getPieceValue();
						whiteSquares -= mgb.getValidMoves(piece, rank, col).size();
					}
/*					if(piece.getPieceType().equals(PieceType.p)){
						if(piece.isWhite()){
							eval = eval+0.01f*rank;
						}
						else{
							eval = eval-0.01f*(R-rank);
						}
					}*/
				}
			}
		}
		eval = eval +0.01f*whiteSquares;		
		eval =  (float)(eval+(new Random().nextFloat())*0.01);
		if(!board.isWhiteMove()){
			eval = -eval;
		}
		return eval;
	}
	
	public static Move getBestMove()
	{
		Engine.positionEval = search(ply,-INFINITY,INFINITY);
		return bestMove;
		
	}
	

	
	public static float search(int ply, float maxCutoff, float minCutoff){
/*		for(int i = 1;i<=ply;i++){
			List<Move> temp = new ArrayList<>();
			Engine.positionEval = search(i, maxCutoff, minCutoff, temp,i);
			globalPvMoves = temp;
			logger.info("best move at ply "+i+" "+Engine.bestMove.toString());
		}*/
		List<Move> temp = new ArrayList<>();
		if(board.isWhiteMove()){
			
			Engine.positionEval = alphaBeta(ply, -INFINITY, +INFINITY, temp, ply);
		}
		else{
			Engine.positionEval = alphaBeta(ply, -INFINITY, +INFINITY, temp, ply);
		}

		return Engine.positionEval;
	
	}
	
	public static float quiescentSearch(float alpha, float beta){
		
		float stand_pat = eval();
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
			board.move(capture);
			float tempEval= 0;
			if(capture.getCapturedPiece().equals(PieceType.k)){
				tempEval = INFINITY;
			}
			else{
				tempEval = -quiescentSearch(-beta, -alpha);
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
	
	public static float search(int ply, float maxCutoff, float minCutoff,List<Move>pvMoves,int maxPly){

		if(ply ==0){
			return eval();

		}
		List<Move> downStreamMoves = null; 
		List<Move> validMoves = board.getValidMoves();
		if(validMoves.size() == 0){
			return eval();
		}
		int losingKing = INFINITY;
		if(board.isWhiteMove()){
			losingKing = -INFINITY ;
		}
		Move bestMove = null;
		float eval = losingKing;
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

		for(Move move:validMoves){
			logger.trace("search - evaluating at ply  ("+ply+") move "+ move.getMoveString());
			List<Move> localPvMoves = new ArrayList<>(); 
			board.move(move);
			float tempEval= 0;
			Piece capturedPiece = move.getCapturedPiece();
			if(capturedPiece!=null && capturedPiece.getPieceType().equals(PieceType.k)){
				tempEval = -losingKing;
			}
			else{
				tempEval = search(ply - 1,maxCutoff,minCutoff,localPvMoves,maxPly);
			}
			board.undoMove();
			
			logger.trace("search - evaluation at ply  ("+ply+") for move "+ move.getMoveString()+" is "+tempEval);


			if(board.isWhiteMove()){
				//tempEval>=eval
				if(tempEval >= minCutoff){
					eval = minCutoff;
					bestMove = move;
					break;
				}
				if(tempEval>maxCutoff){
					eval = tempEval;
					maxCutoff=tempEval;
					bestMove = move;
					downStreamMoves=localPvMoves;
					logger.trace("search - new best move for white ply ("+ply+") "+ bestMove.getMoveString());
					logger.trace("search - new position eval for white ply ("+ply+") "+eval);					
				}
				
				
			}
			else{
				if(tempEval<= maxCutoff){
					bestMove = move;
					eval = maxCutoff;
					break;
				}				
				if(tempEval<minCutoff){
					eval = tempEval;
					minCutoff = tempEval;
					bestMove = move;
					downStreamMoves=localPvMoves;
					logger.trace("search - new best move for black ply ("+ply+") "+ bestMove.getMoveString());
					logger.trace("search - new position eval for black ply ("+ply+") "+eval);										
				}

			
				
			}
		}
		if(bestMove!=null){
			logger.trace("search - final best move at ply ("+ply+") "+bestMove.getMoveString());
			logger.trace("search - final position eval at ply  ("+ply+") "+eval);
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
		return eval;
		
		
	}
	
	public static float alphaBeta(int ply, float alpha, float beta,List<Move>pvMoves,int maxPly){

		if(ply ==0){
			return quiescentSearch(alpha, beta);
		}
		List<Move> downStreamMoves = null; 
		List<Move> validMoves = board.getValidMoves();
		if(validMoves.size() == 0){
			return eval();
		}
		String toMove = "black";
		if(board.isWhiteMove()){
			toMove="white";
		}
		Move bestMove = null;
/*		Move pvMove = null;
		int pvIndex = maxPly-ply;
		if(pvIndex<globalPvMoves.size()){
			pvMove = globalPvMoves.get(pvIndex);
			 if(validMoves.contains(pvMove)){
				 validMoves.remove(pvMove) ;
				 validMoves.add(0, pvMove);
				 //System.out.println("PV move prioritized "+pvMove+" at ply "+ply+" maxPly "+maxPly);
			 }
		}*/

		for(Move move:validMoves){
			logger.trace(toMove+">:search - evaluating at ply  ("+ply+") move "+ move.getMoveString());
			List<Move> localPvMoves = new ArrayList<>(); 
			board.move(move);
			float tempEval= 0;
			Piece capturedPiece = move.getCapturedPiece();
			if(capturedPiece!=null && capturedPiece.getPieceType().equals(PieceType.k)){
				tempEval = INFINITY;
			}
			else{
				tempEval = -alphaBeta(ply - 1,-beta,-alpha,localPvMoves,maxPly);
			}
			board.undoMove();
			
			logger.trace(toMove+">:search - evaluation at ply  ("+ply+") for move "+ move.getMoveString()+" is "+tempEval);

			if(tempEval >= beta){
				bestMove = move;
				logger.trace(toMove+">:search - beta cutoff triggered at ply ("+ply+") "+bestMove.getMoveString()+" beta: "+beta);
				if(ply == maxPly && Engine.bestMove==null){
					Engine.bestMove=bestMove;
				}				
				return beta;				
			}
			if(tempEval > alpha){
				alpha=tempEval;
				bestMove = move;
				downStreamMoves=localPvMoves;
				logger.trace(toMove+">:search - new best move for ply ("+ply+") "+ bestMove.getMoveString());
				logger.trace(toMove+">:search - new position eval for ply ("+ply+") "+alpha);				
			}
		}
		if(bestMove!=null){
			logger.trace(toMove+">:search - final best move at ply ("+ply+") "+bestMove.getMoveString());
			logger.trace(toMove+">:search - final position eval at ply  ("+ply+") "+alpha);
/*			pvMoves.add(bestMove);
			if(downStreamMoves!=null){
				pvMoves.addAll(downStreamMoves);
			}*/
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
		return alpha;
		
		
	}
	
	
	public static final void setPly(int ply){
		logger.info("Ply set to "+ply);
		Engine.ply=ply;
	}
	
	public static List<Move> getGlobalPvMoves() {
		return globalPvMoves;
	}
	
	public static float getPositionEval() {
		return positionEval;
	}
	
	public static Board getBoard() {
		return board;
	}
	
	

}
