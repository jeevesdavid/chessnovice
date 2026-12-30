package chessnovice.engine.main;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import chessnovice.engine.board.Move;

public class WorkerThread extends Thread {
	
	private static Logger logger = LoggerFactory.getLogger(WorkerThread.class);
	
	private CECPCommand command;
	
	WorkerThread(CECPCommand command)
	{
		this.command=command;
		
	}
	
	@Override
	public void run() {
		
		try {
			switch(command.getCommandType()) {
			case PROTOVER:
				sendToGUI(Engine.getFeaturesCommand());
				break;
			case PING:
				sendToGUI(Engine.getPingResponse(command));
				break;
			case NEW:
				Engine.newGame();
				break;
			case FORCE:
				Engine.setForceMode(true);
				break;
			case GO:
				Engine.go();
				break;
			case SETBOARD:
				Engine.setBoard(command.getCommandParam());
				break;
			case ST:
				long seconds = Long.parseLong(command.getCommandParam().trim());
				long millis = Math.max(1000L, (seconds - 2) * 1000L);
				Engine.setTimePerMove(millis);
				logger.info("timePerMove set to " + millis + " ms from st " + seconds);
				break;
			case MOVENOW:
				Engine.setStopSearch(true);
				break;
			default:
				if(Move.isValidMove(command.getCommand())){
					Engine.move(command.getCommand());
				}
				break;
			}
		} catch (Exception e) {
			logger.error("Unexpected error", e);
		}
	}
	
	
	private void sendToGUI(CECPEngineCommand command)
	{
		while(command.isWait()){
			try {
				Thread.sleep(1000);
			} catch (InterruptedException e) {
				e.printStackTrace();
			}
		}
		logger.info("command sent: "+command.getCommand());
		System.out.println(command.getCommand());
		
	}

}
