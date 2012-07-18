package chessnovice.engine.board;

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
}
