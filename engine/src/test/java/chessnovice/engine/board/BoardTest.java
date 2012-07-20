package chessnovice.engine.board;

import java.util.ArrayList;
import java.util.List;

import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;

/**
 * Unit test for simple App.
 */
public class BoardTest 
    extends TestCase
{
    /**
     * Create the test case
     *
     * @param testName name of the test case
     */
    public BoardTest( String testName )
    {
        super( testName );
    }

    /**
     * @return the suite of tests being tested
     */
    public static Test suite()
    {
        return new TestSuite( BoardTest.class );
    }

    /**
     * Rigourous Test :-)
     */
    public void testMakeUnMake()
    {
    	Board.initializeStatic();
		Board b = new Board();
		Move move = new Move("e2e4");
		b.move(move);
		System.out.println(b.toString()+System.lineSeparator());
		move = new Move("d7d5");
		b.move(move);
		System.out.println(b.toString()+System.lineSeparator());
		move = new Move("e4d5");
		b.move(move);
		System.out.println(b.toString()+System.lineSeparator());
		move = new Move("b8c6");
		b.move(move);		
		System.out.println(b.toString()+System.lineSeparator());
		
		b.undoMove();
		System.out.println(b.toString()+System.lineSeparator());
		
		b.undoMove();
		System.out.println(b.toString()+System.lineSeparator());
		
		b.undoMove();
		System.out.println(b.toString()+System.lineSeparator());
		
		b.undoMove();
		System.out.println(b.toString()+System.lineSeparator());
		
		Piece[][] boardArray = b.getBoard();
		for(int rank=0;rank<boardArray.length;rank++){
			for(int col=0;col<boardArray[0].length;col++){
				System.out.println(boardArray[rank][col]+"==??"+Board.initPosition[rank][col]);
				assertEquals(boardArray[rank][col],Board.initPosition[rank][col]);
			}
		}

    }
    
    
    
    public void testCapturedPieceList()
    {
    	
    	Board.initializeStatic();
		Board b = new Board();
		List<Move> moveList = new ArrayList<>();
		Move move = new Move("e2e4");
		b.move(move);
		
		move = new Move("d7d5");
		b.move(move);
	
		move = new Move("e4d5");
		b.move(move);
				
		move = new Move("g8f6");
		b.move(move);
				
		move = new Move("d5d6");
		b.move(move);
		
		move = new Move("c7d6");
		b.move(move);		
		
		System.out.println(b.toString()+System.lineSeparator());
		
		System.out.println("White Pieces "+b.getWhitePieces());
		System.out.println("Black Pieces "+b.getBlackPieces());

		assertEquals(15,b.getWhitePieces().size());
		
		assertEquals(15,b.getBlackPieces().size());		
		
		for(Move m: new ArrayList<Move>(b.getMoveHistory())){
			b.undoMove();
		}
		
		assertEquals(16,b.getWhitePieces().size());
		assertEquals(16,b.getBlackPieces().size());
		System.out.println("White Pieces "+b.getWhitePieces());
		System.out.println("Black Pieces "+b.getBlackPieces());		
    	
    }
    
    
    public void testCastlingRules(){
    	
    	Board.initializeStatic();
		Board b = new Board();
		List<Move> moveList = new ArrayList<>();
		//moveList.add(new Move())
    	
    	
    }
    
}
