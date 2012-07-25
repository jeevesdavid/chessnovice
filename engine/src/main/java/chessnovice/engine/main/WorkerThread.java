package chessnovice.engine.main;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import chessnovice.engine.board.Move;

public class WorkerThread extends Thread {
	
	private static Logger logger = LoggerFactory.getLogger(GUIThread.class);
	
	private CECPCommand command;
	
	WorkerThread(CECPCommand command)
	{
		this.command=command;
		
	}
	
	@Override
	public void run() {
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
			
		default:
			if(Move.isValidMove(command.getCommand())){
				Engine.move(command.getCommand());
			}
			break;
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
