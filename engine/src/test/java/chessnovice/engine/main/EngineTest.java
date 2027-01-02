package chessnovice.engine.main;

import java.util.ArrayList;
import java.util.List;

import chessnovice.engine.board.Move;
import junit.framework.TestCase;

public class EngineTest extends TestCase{
	
	@Override
	protected void setUp() throws Exception {
		
		Engine.setTimePerMove(1000*5);

	}
	
	public void testStalemate()
	{
		//2k5/2P5/8/2K5/8/8/8/8 w - - 6 30 
		Engine.setPly(9);
		Engine.setBoard("2k5/2P5/8/2K5/8/8/8/8 w - - 6 30");
		Engine.go();
		Move move = Engine.getBestMove();
		System.out.println("Best move is "+move);
		assertNotSame("c7c6", move.getMoveString());		
	}
	
	public void testKingInCheck()
	{
		Engine.setPly(5);
		Engine.setBoard("4k2K/5qP1/8/8/8/8/8/8 w - - 0 1");
		Engine.go(-1);
		Move move = Engine.getBestMove();
		System.out.println("Best move is "+move);
		assertEquals("g7g8q", move.getMoveString());
		
	}
	public void testBasicSearch(){
		Engine.setPly(5);
		//Engine.setBoard("3k4/3pp3/8/8/8/8/3PP3/4K3 w - - 0 1");
		//Engine.setBoard("8/P6k/8/5pp1/8/8/1P6/4K3 w - - 0 1");
		
		Engine.setBoard("5k2/1p6/P7/8/8/3p4/2PP4/5K2 w - - 0 1");
		
		Engine.go();
		System.out.println("Best move is "+Engine.getBestMove());
		
		//K+Q end game
		//3q3k/4ppp1/8/P7/8/8/2PP4/2QK4 w - - 0 1
		
		// king in check
		//8/8/1K6/4R3/6b1/8/3p1p2/3rkr2 b - - 27 1
		
		
		
	}
	
	public void testMate()
	{
		Engine.setPly(5);
		Engine.setBoard("rr6/3R1Q2/5pk1/P3p1p1/1B5p/4PP1N/P6P/5K2 b - - 4 36");
		Engine.go(-1);
		System.out.println("Best move is "+Engine.getBestMove());
		
	}
	
	public void testMateSearch()
	{
		// Only legal move for White is h7h8 (gets mated later, should not resign with null)
		Engine.setPly(6);
		Engine.setBoard("8/4k2K/8/6q1/8/8/8/8 w - - 35 37");
		Engine.go(-1);
		Move move = Engine.getBestMove();
		assertNotNull("White has a legal move (h7h8) and should not return null", move);
		assertEquals("h7h8", move.getMoveString());
		assertTrue("Expected forced-loss mate score",
				Engine.getPositionEval() < -(Engine.INFINITY - 1000));
	}
	
/*	public void testTwinBishopMate()
	{
		
		Engine.setPly(12);
		Engine.setBoard("8/5b1K/8/4b3/6k1/8/8/8 b - - 62 36");
		System.out.println(System.lineSeparator()+Engine.getBoard().toString());		
		System.out.println(Engine.getBoard().getValidMoves());
		Engine.go(-1);
		System.out.println("Best move is "+Engine.getBestMove());
		assertEquals(null, Engine.getBestMove());		
		
	}*/
	
	
	public void testPV()
	{
		Engine.setPly(3);
		Engine.newGame();
		Engine.getEngineMove(1000*5);
		System.out.println("Evaluation "+Engine.getPositionEval());
		System.out.println(Engine.getGlobalPvMoves());
		Engine.setForceMode(true);
		for(Move move:Engine.getGlobalPvMoves()){
			Engine.move(move.getMoveString());
			System.out.println(System.lineSeparator()+Engine.getBoard().toString());			
		}

	}
	
/*	public void testEval()
	{
		Engine.setPly(5);
		Engine.newGame();
		Engine.setIterativeDeepening(true);
	
		
		Engine.go(-1);
		Engine.go(-1);

		Engine.go(-1);
		
		Engine.go(-1);
		
		Engine.go(-1);
		Engine.go(-1);

		Engine.go(-1);
		
		System.out.println(Engine.getBoard().toString());

		Engine.go(-1);
		
		Engine.go(-1);
		System.out.println(Engine.getBoard().toString());		
		Engine.go(-1);
		Engine.go(-1);

		Engine.go(-1);
		
		System.out.println(Engine.getBoard().toString());
		
		Engine.go(-1);
		Engine.go(-1);

		Engine.go(-1);
		
		System.out.println(Engine.getBoard().toString());		
		
		
	}
*/
    public void testCastlingInSearch()
    {
    	String fen ="b3k2r/1ppppppp/8/8/8/8/1PPPPPPP/R3K2R b KQk - 0 30";
    	Engine.setBoard(fen);
    	Engine.setPly(7);
    	Engine.go(-1);
    	Move move = Engine.getBestMove();
    	assertEquals("e8g8", move.getMoveString());
    	
    }	
     
    public void testCastlingInSearch2()
    {
    	String fen ="r6r/pb1p3p/1ppb1kp1/4p3/N1PnB3/P2P1N2/1P3PPP/R3K2R w KQ - 2 18";
    	Engine.setBoard(fen);
    	Engine.setPly(6);
    	Engine.go(-1);
    	Move move = Engine.getBestMove();
    	
    }    
    
    public void testSearchPosition()
    {
    	String fen ="r2qk2r/1ppbbppp/p4n2/3p2N1/4p2Q/2NnP3/PPPP1PPP/R1B1K2R w KQkq - 0 11 ";
    	Engine.setBoard(fen);
    	Engine.setIterativeDeepening(false);
    	Engine.setPly(2);

    	
    	List<Move> pv = new ArrayList<>();
		//pv.add(new Move("a2a3"));
		//pv.add(new Move("b4d3"));
		pv.add(new Move("c2d3"));
		pv.add(new Move("e4f3"));   
		Engine.setGlobalPvMoves(pv);
    	//Engine.getBoard().move(new Move("f3g5"));
    	//Engine.getBoard().move(new Move("b4d3"));
    	Engine.go(-1);
    	assertNotNull(Engine.getBestMove());

    	
    }   
    

    /**
     * To test bug caused by move.equals method ignoring allowsEnpassant flag
     */
    public void testSearchPosition2()
    {
    	
    	String fen ="7r/p2k1p2/2p1p3/2Bb4/5P2/1P2K3/P7/2R5 w - - 1 36";
    	Engine.setBoard(fen);
    	Engine.setPly(7);
    	Engine.go(-1);
    	assertNotNull(Engine.getBestMove());

    	
    }

    public void testSingleLegalMoveStopsImmediately()
    {
    	// Black king on a8 has only one legal move: a8a7
    	String fen = "k7/8/1R6/8/8/8/8/7K b - - 0 1";
    	Engine.setBoard(fen);
    	Engine.setIterativeDeepening(true);
    	Engine.search(7, 5000);
    	assertNotNull(Engine.getBestMove());
    	assertEquals("a8a7", Engine.getBestMove().getMoveString());
    	assertEquals(0f, Engine.getPositionDepth());
    }

    public void testWinningMateStopsEarly()
    {
    	// White has mate in 1 (e.g. f7g7#)
    	String fen = "6k1/5Q2/6K1/8/8/8/8/8 w - - 0 1";
    	Engine.setBoard(fen);
    	Engine.setIterativeDeepening(true);
    	Engine.search(7, 0);
    	assertNotNull(Engine.getBestMove());
    	assertTrue("Expected winning mate eval, got " + Engine.getPositionEval(), Engine.getPositionEval() >= Engine.INFINITY - 7);
    	assertTrue("Expected search to stop before ply 7, stopped at " + Engine.getPositionDepth(), Engine.getPositionDepth() < 7);
    }

    public void testSoftTimeLimitStopsEarly()
    {
    	Engine.newGame();
    	Engine.setIterativeDeepening(true);
    	Engine.search(11, 1);
    	assertNotNull(Engine.getBestMove());
    	assertTrue("Expected soft time limit to stop before ply 11, stopped at " + Engine.getPositionDepth(), Engine.getPositionDepth() < 11);
    }   

    
     
	
    
    
    
    
    
    
	
		
	
	
	
	

}
