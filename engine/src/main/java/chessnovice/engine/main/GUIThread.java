package chessnovice.engine.main;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import chessnovice.engine.board.Board;

public class GUIThread extends Thread  {
	
	private static Logger logger = LoggerFactory.getLogger(GUIThread.class);

	public void run() {
        InputStreamReader reader = new InputStreamReader(System.in);
        BufferedReader br = new BufferedReader(reader);
        boolean quit = false;
        while(!quit){
        	
        	try {
				String command = br.readLine();
				CECPCommand cecpCommand = new CECPCommand(command);
				
				Board.initializeStatic();
				String ply = System.getProperty("chessnovice.ply");
				if(ply !=null){
					Engine.setPly(Integer.parseInt(ply));
				}
				
				logger.info("command received: "+command);
				logger.info("command type received: "+cecpCommand.getCommandType());
				switch(cecpCommand.getCommandType()) {
				
					case QUIT:
						quit = true;
						break;
					default:
						WorkerThread workerThread = new WorkerThread(cecpCommand);
						workerThread.start();
						break;
				}
				
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
        	
        }		

	}
	
	
	private void sendToGUI(String command)
	{
		logger.info("command sent: "+command);
		System.out.println(command);
		
	}

}
