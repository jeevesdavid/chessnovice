package chessnovice.engine.main;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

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
			sendToGUI(CECPEngineState.getFeaturesCommand());
			break;
		case PING:
			sendToGUI(CECPEngineState.getPingResponse(command));
			break;
		default:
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
