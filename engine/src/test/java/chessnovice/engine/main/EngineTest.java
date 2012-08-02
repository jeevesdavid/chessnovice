package chessnovice.engine.main;

import junit.framework.TestCase;

public class EngineTest extends TestCase{
	
	
	public void testBasicSearch(){
		Engine.setPly(5);
		//Engine.setBoard("3k4/3pp3/8/8/8/8/3PP3/4K3 w - - 0 1");
		//Engine.setBoard("8/P6k/8/5pp1/8/8/1P6/4K3 w - - 0 1");
		
		Engine.setBoard("5k2/1p6/P7/8/8/3p4/2PP4/5K2 w - - 0 1");
		
		Engine.go();
		
		//K+Q end game
		//3q3k/4ppp1/8/P7/8/8/2PP4/2QK4 w - - 0 1
		
		// king in check
		//8/8/1K6/4R3/6b1/8/3p1p2/3rkr2 b - - 27 1
		
		
		
	}
	
	public void testMate()
	{
		Engine.setPly(5);
		Engine.setBoard("8/8/8/8/8/5K2/1Q6/7k w - - 0 1");
		Engine.go();
		
	}
	
	public void testSpeed()
	{
		Engine.setPly(5);
		Engine.newGame();
		Engine.go();
		Engine.go();
		//Engine.go();
		//Engine.go();
	}
	
	
	

}
