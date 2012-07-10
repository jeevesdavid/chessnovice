package chessnovice.engine.main;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class GUIThread implements Runnable {

	public void run() {
        InputStreamReader reader = new InputStreamReader(System.in);
        BufferedReader br = new BufferedReader(reader);
        while(true){
        	
        	try {
				String commmand = br.readLine();
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
        	
        }		

	}

}
