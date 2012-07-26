package chessnovice.engine.main;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import chessnovice.engine.board.Board;
import chessnovice.engine.board.Move;



public class Engine {
	
	private static Logger logger = LoggerFactory.getLogger(Engine.class);
	
	public static final String NEWLINE=System.lineSeparator();
	public static final String FEATURE="feature";
	public static final String PONG="pong";
	public static final String SEPERATOR=" ";
	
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
		
		Engine.forceMode = forceMode;
	}
	
	public static final void newGame(){
		board.newGame();
		forceMode = false;
	}
	
	public static final void move(String moveString){
		if(Move.isValidMove(moveString)){
			Move move = new Move(moveString);
			board.move(move);
			if(!forceMode){
				Engine.bestMove = board.getValidMoves().get(0);
				sendBestMove();
			}
			
		}
	}
	
	public static void setBoard(String fenString)
	{
		logger.debug("setBoard() - "+fenString);
		Engine.board.newGame(fenString);
		forceMode = true;
		logger.debug("\n"+board.toString());
		
	}
	public static synchronized void sendBestMove()
	{
		if(bestMove!=null){
			System.out.println("move "+bestMove.getMoveString());
			board.move(bestMove);
			logger.debug("\n"+board.toString());
			bestMove = null;
		}
	}
	
	public static final void go(){
		
		forceMode = false;
		Engine.bestMove = board.getValidMoves().get(0);
		sendBestMove();		
	}

}
