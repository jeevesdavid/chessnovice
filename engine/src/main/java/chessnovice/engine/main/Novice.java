package chessnovice.engine.main;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * Hello world!
 *
 */
public class Novice 
{
	private static Logger logger = LoggerFactory.getLogger(Novice.class);
    public static void main( String[] args )
    {
    	logger.info("main - Loading novice!!");
        System.out.println( "Loading novice!!" );
        GUIThread guiThread = new GUIThread();
        guiThread.start();
        try {
			//guiThread.join();
		} catch (Exception e) {
			e.printStackTrace();
		}
        
    }
    
    
   
}
