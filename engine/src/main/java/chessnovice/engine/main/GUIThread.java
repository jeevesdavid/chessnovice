package chessnovice.engine.main;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GUIThread extends Thread  {
	
	private static Logger logger = LoggerFactory.getLogger(GUIThread.class);

	public void run() {
        InputStreamReader reader = new InputStreamReader(System.in);
        BufferedReader br = new BufferedReader(reader);
        boolean quit = false;
        while(!quit){
        	
        	try {
				String command = br.readLine();
				WinboardCommand winboardCommand = new WinboardCommand(command);
				
				logger.info("command received: "+command);
				switch(winboardCommand.commandType) {
				
					case QUIT:
						quit = true;
						break;
					case PROTOVER:
						sendToGUI(WinboardEngineCommand.getFeaturesCommand());
					default:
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
