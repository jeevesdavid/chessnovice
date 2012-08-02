package chessnovice.engine.main;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import chessnovice.engine.board.Board;
import chessnovice.engine.board.Move;
import chessnovice.engine.board.Piece;
import chessnovice.engine.board.PieceType;



public class CopyOfEngine {
	
	private static Logger logger = LoggerFactory.getLogger(CopyOfEngine.class);
	
	public static final String NEWLINE=System.lineSeparator();
	public static final String FEATURE="feature";
	public static final String PONG="pong";
	public static final String SEPERATOR=" ";
	public static final int INFINIY=10000;
	public static final int INVALID=999999;
	
	private static int commandsInProgress = 0;
	private static boolean forceMode = false;
	private static Board board =  new Board();
	private static int ply=5;
	private static Move bestMove = null;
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
		
		CopyOfEngine.forceMode = forceMode;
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
				search(ply,-INFINIY,INFINIY);
				sendBestMove();
			}
			
		}
	}
	
	public static void setBoard(String fenString)
	{
		logger.info("setBoard() - "+fenString);
		CopyOfEngine.board.newGame(fenString);
		forceMode = true;
		logger.info("\n"+board.toString());
		
	}
	public static synchronized void sendBestMove()
	{
		if(bestMove!=null){
			System.out.println("move "+bestMove.getMoveString());
			board.move(bestMove);
			logger.info("move "+bestMove.getMoveString());
			logger.info("\n"+board.toString());
			bestMove = null;
		}
	}
	
	public static final void go(){
		
		forceMode = false;
		search(ply,-INFINIY,INFINIY);
		sendBestMove();		
	}
	
	public static int eval(boolean white){
		int eval = 0;
		Piece[][] array = board.getBoard();
		for(int rank=0;rank<array.length;rank++){
			for(int col=0;col<array[0].length;col++){
				Piece piece = array[rank][col];
				if(piece!=null){
					if(piece.isWhite()){
						eval = eval+piece.getPieceType().getPieceValue();
					}
					else{
						eval = eval - piece.getPieceType().getPieceValue();
					}
				}
			}
		}
		if(white){
			return eval;
		}
		else{
			return -eval;
		}
	}
	
	public static Move getBestMove()
	{
		search(ply,-INFINIY,INFINIY);
		return bestMove;
		
	}
	
	public static int search(int ply, int maxCutoff, int minCutoff){

		if(ply ==0){
			return eval(true);

		}
		List<Move> validMoves = board.getValidMoves();
		if(validMoves.size() == 0){
			return eval(true);
		}
		int eval = INFINIY;
		if(board.isWhiteMove()){
			eval = -INFINIY ;
		}
		Move bestMove = null;

		for(Move move:validMoves){
			logger.trace("search - evaluating at ply  ("+ply+") move "+ move.getMoveString());
			board.move(move);
			int tempEval= 0;
			Piece capturedPiece = move.getCapturedPiece();
			if(capturedPiece!=null && capturedPiece.getPieceType().equals(PieceType.k)){
				eval = INVALID;
				bestMove = null;
				board.undoMove();
				break;
			}
			else{
				tempEval = search(ply - 1,maxCutoff,minCutoff);
			}
			board.undoMove();
			if(tempEval == INVALID){
				//ignore this move
				continue;
			}	
			
			logger.trace("search - evaluation at ply  ("+ply+") for move "+ move.getMoveString()+" is "+tempEval);

			if(tempEval == INVALID){
				//ignore this move
				continue;
			}			
			if(board.isWhiteMove()){
				//tempEval>=eval
				if(tempEval > minCutoff){
					eval = minCutoff;
					bestMove = move;
					break;
				}
				if(tempEval>=maxCutoff){
					eval = tempEval;
					maxCutoff=tempEval;
					bestMove = move;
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
				if(tempEval<=minCutoff){
					eval = tempEval;
					minCutoff = tempEval;
					bestMove = move;
					logger.trace("search - new best move for black ply ("+ply+") "+ bestMove.getMoveString());
					logger.trace("search - new position eval for black ply ("+ply+") "+eval);										
				}

				
			}
		}
		if(bestMove!=null){
			logger.trace("search - final best move at ply ("+ply+") "+bestMove.getMoveString());
			logger.trace("search - final position eval at ply  ("+ply+") "+eval);
			CopyOfEngine.bestMove=bestMove;
		}
		else{
			logger.trace("search - no moves at ply ("+ply+") ");
		}

		//this code is to make engine prefer the shortest mate.
		if(eval > (INFINIY -1000) && eval <=INFINIY){
			eval--;
		}
		else if(eval < -(INFINIY-1000) && eval >= -INFINIY){
			eval++;
		}
		return eval;
		
		
	}
	
	public static final void setPly(int ply){
		
		CopyOfEngine.ply=ply;
	}
	
	

}
