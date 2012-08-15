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
    
    
    public void testShortCastle(){
    	
    	Board.initializeStatic();
		Board b = new Board();
		List<Move> moveList = new ArrayList<>();
		moveList.add(new Move("e2e4"));
		moveList.add(new Move("e7e5"));
		moveList.add(new Move("g1f3"));
		moveList.add(new Move("g8f6"));
		moveList.add(new Move("f1c4"));
		moveList.add(new Move("f8c5"));
		moveList.add(new Move("e1g1"));
		moveList.add(new Move("e8g8"));
		for(Move m: moveList){
			b.move(m);
		}
		System.out.println(b.toString()+System.lineSeparator());
		assertEquals(Piece.W_RK,b.getBoard()[0][5]);
		assertEquals(Piece.B_RK,b.getBoard()[7][5]);
		assertEquals(false, b.canWhiteCastle());
		assertEquals(false, b.canBlackCastle());
		assertEquals(false, b.isWhiteLongCastle());
		assertEquals(false, b.isBlackLongCastle());
		assertEquals(false, b.isWhiteShortCastle());
		assertEquals(false, b.isBlackShortCastle());
		
		for(Move m: moveList){
			b.undoMove();
		}
		System.out.println(b.toString()+System.lineSeparator());
		assertEquals(true, b.canWhiteCastle());
		assertEquals(true, b.canBlackCastle());
		assertEquals(true, b.isWhiteLongCastle());
		assertEquals(true, b.isBlackLongCastle());
		assertEquals(true, b.isWhiteShortCastle());
		assertEquals(true, b.isBlackShortCastle());
		assertEquals(Piece.W_RK,b.getBoard()[0][7]);
		assertEquals(Piece.B_RK,b.getBoard()[7][7]);		
    	
    }
    
    public void testLongCastle(){
    	
    	Board.initializeStatic();
		Board b = new Board();
		List<Move> moveList = new ArrayList<>();
		moveList.add(new Move("d2d4"));
		moveList.add(new Move("d7d5"));
		moveList.add(new Move("b1c3"));
		moveList.add(new Move("b8c6"));
		moveList.add(new Move("c1f4"));
		moveList.add(new Move("c8f5"));
		moveList.add(new Move("d1d3"));
		moveList.add(new Move("d8d6"));
		
		
		for(Move m: moveList){
			b.move(m);
		}
		
		Move whiteLong = new Move("e1c1");
		Move blackLong = new Move("e8c8");
		b.move(whiteLong);
		b.move(blackLong);
		System.out.println(b.toString()+System.lineSeparator());
		assertEquals(Piece.W_RK,b.getBoard()[0][3]);
		assertEquals(Piece.B_RK,b.getBoard()[7][3]);
		assertEquals(false, b.canWhiteCastle());
		assertEquals(false, b.canBlackCastle());
		assertEquals(false, b.isWhiteLongCastle());
		assertEquals(false, b.isBlackLongCastle());
		assertEquals(false, b.isWhiteShortCastle());
		assertEquals(false, b.isBlackShortCastle());
		
		b.undoMove();
		b.undoMove();
		System.out.println(b.toString()+System.lineSeparator());		
		assertEquals(true, b.canWhiteCastle());
		assertEquals(true, b.canBlackCastle());
		assertEquals(true, b.isWhiteLongCastle());
		assertEquals(true, b.isBlackLongCastle());
		assertEquals(true, b.isWhiteShortCastle());
		assertEquals(true, b.isBlackShortCastle());
		assertEquals(Piece.W_RK,b.getBoard()[0][0]);
		assertEquals(Piece.B_RK,b.getBoard()[7][0]);
		
		for(Move m: moveList){
			b.undoMove();
		}
		System.out.println(b.toString()+System.lineSeparator());
		
   	
    }
    
    public void testEnpassant()
    {
    	Board.initializeStatic();
		Board b = new Board();
		Move move = new Move("d2d4");
		b.move(move);
		assertEquals(true, move.isAllowsEnpassant());
		assertFalse(move.isEnpassantCapture());
		move = new Move("d7d6");
		b.move(move);
		assertEquals(false, move.isAllowsEnpassant());
		
		List<Move> moveList = new ArrayList<>();
		moveList.add(new Move("c2c4"));
		moveList.add(new Move("d6d5"));
		moveList.add(new Move("c4c5"));
		moveList.add(new Move("b7b5"));

		for(Move m: moveList){
			b.move(m);
		}
		System.out.println(b.toString()+System.lineSeparator());
		
		move = new Move("c5b6");
		assertEquals(Piece.B_PN, b.getBoard()[4][1]);
		b.move(move);
		assertTrue(move.isEnpassantCapture());
		assertEquals(null, b.getBoard()[4][1]);
		System.out.println(b.toString()+System.lineSeparator());
		
		b.undoMove();
		assertEquals(Piece.B_PN, b.getBoard()[4][1]);
		System.out.println(b.toString()+System.lineSeparator());
		
		List<Move> moveList2 = new ArrayList<>();
		moveList2.add(new Move("d1d3"));
		moveList2.add(new Move("b5b4"));
		moveList2.add(new Move("a2a4"));
		for(Move m: moveList2){
			b.move(m);
		}
		move = new Move("b4a3");
		b.move(move);
		System.out.println(b.toString()+System.lineSeparator());
		assertTrue(move.isEnpassantCapture());
		assertEquals(null, b.getBoard()[3][0]);
		b.undoMove();
		assertEquals(Piece.W_PN, b.getBoard()[3][0]);
		System.out.println(b.toString()+System.lineSeparator());
		
		
    }
    
    public void testPawnPromotion()
    {
    	
    	String fen = "5knr/PP1ppp2/8/2p5/4P3/5N2/2PP1Ppp/RNBKQB2 w KQkq - 1 2";
    	Board.initializeStatic();
		Board b = new Board();
		b.newGame(fen);
		System.out.println(b.toString()+System.lineSeparator());
		List<Move> moveList = new ArrayList<>();
		moveList.add(new Move("a7a8n"));
		moveList.add(new Move("h2h1b"));
		moveList.add(new Move("b7b8q"));
		moveList.add(new Move("g2f1r"));
		for(Move m: moveList){
			b.move(m);
		}		
		System.out.println(b.toString()+System.lineSeparator());
		
		assertEquals(Piece.W_KT, b.getBoard()[7][0]);
		assertEquals(Piece.B_BP, b.getBoard()[0][7]);
		assertEquals(Piece.W_QN, b.getBoard()[7][1]);
		assertEquals(Piece.B_RK, b.getBoard()[0][5]);
		for(Move m: moveList){
			b.undoMove();
		}				
		assertEquals(null, b.getBoard()[7][0]);
		assertEquals(Piece.W_PN, b.getBoard()[6][0]);
		assertEquals(null, b.getBoard()[0][7]);
		assertEquals(null, b.getBoard()[7][1]);
		assertEquals(Piece.W_BP, b.getBoard()[0][5]);		
		assertEquals(Piece.B_PN, b.getBoard()[1][6]);
		System.out.println(b.toString()+System.lineSeparator());
		

    	
    }
    
    public void testQueenMoveGeneration()
    {
    	
    	String fen = "8/8/8/2Q5/8/8/88 w - - 1 2";
    	Board.initializeStatic();
		Board b = new Board();
		b.newGame(fen);
		System.out.println(b.toString()+System.lineSeparator());
		MoveGenerator mg = new MoveGenerator(b);
		printMoves(mg.getValidMoves());
		    	
    	
    }
    public void testKingMoveGeneration()
    {
    	
    	String fen = "8/8/8/2k5/8/8/8/8 b - - 1 2";
    	Board.initializeStatic();
		Board b = new Board();
		b.newGame(fen);
		System.out.println(b.toString()+System.lineSeparator());
		MoveGenerator mg = new MoveGenerator(b);
		printMoves(mg.getValidMoves());
		    	
    	
    }
    
    public void testKnightMoveGeneration()
    {
    	
    	String fen = "8/8/8/2n5/8/8/8/8 b - - 1 2";
    	Board.initializeStatic();
		Board b = new Board();
		b.newGame(fen);
		System.out.println(b.toString()+System.lineSeparator());
		MoveGenerator mg = new MoveGenerator(b);
		printMoves(mg.getValidMoves());
		System.out.println("");
		
		fen = "8/2n5/8/8/8/8/2n5/8 b - - 1 2";
		b.newGame(fen);
		mg = new MoveGenerator(b);
		printMoves(mg.getValidMoves());
		System.out.println("");

		
		fen = "2n5/8/8/8/8/8/8/2n5 b - - 1 2";
		b.newGame(fen);
		mg = new MoveGenerator(b);
		printMoves(mg.getValidMoves());
		System.out.println("");
		    	
    	
    }    
    
    
    public void testMoveGeneration()
    {
    	
    	String fen = "5knr/PP1ppp2/8/2p5/4P3/5N2/2PP1Ppp/RNBKQB2 b KQkq - 1 2";
    	Board.initializeStatic();
		Board b = new Board();
		b.newGame(fen);
		System.out.println(b.toString()+System.lineSeparator());
		MoveGenerator mg = new MoveGenerator(b);
		System.out.println(mg.getValidMoves());
		    	
    	
    }  
    
    

    public void testCastlingMoveGeneration()
    {
    	
    	String fen = "r3k2r/8/8/8/8/8/8/R3K2R w KQkq - 14 30";
    	Board.initializeStatic();
		Board b = new Board();
		b.newGame(fen);
		System.out.println(b.toString()+System.lineSeparator());
		MoveGenerator mg = new MoveGenerator(b);
		System.out.println(mg.getValidMoves());  
		List<Move> moves =  mg.getValidMoves();
		Move longCastleWhite = new Move("e1c1");
		Move shortCastleWhite = new Move("e1g1");
		Move longCastleBlack = new Move("e8c8");
		Move shortCastleBlack = new Move("e8g8");		
		
		//no castling white move
		assertFalse(moves.contains(shortCastleWhite));
		assertFalse(moves.contains(longCastleWhite));
		assertFalse(moves.contains(shortCastleBlack));
		assertFalse(moves.contains(longCastleBlack));		
		
		
		//no castling black move
		b.newGame("r3k2r/8/8/8/8/8/8/R3K2R b KQkq - 14 30");
		System.out.println(b.toString()+System.lineSeparator());
		mg = new MoveGenerator(b);
		moves =  mg.getValidMoves();
		assertFalse(moves.contains(shortCastleWhite));
		assertFalse(moves.contains(longCastleWhite));
		assertFalse(moves.contains(shortCastleBlack));
		assertFalse(moves.contains(longCastleBlack));
		
		
		//only black short
		b.newGame("r3k2r/7p/8/8/8/8/8/R3K2R b KQkq - 14 30");
		System.out.println(b.toString()+System.lineSeparator());
		mg = new MoveGenerator(b);	
		moves =  mg.getValidMoves();
		assertFalse(moves.contains(shortCastleWhite));
		assertFalse(moves.contains(longCastleWhite));
		assertTrue(moves.contains(shortCastleBlack));
		assertFalse(moves.contains(longCastleBlack));
		
		//black short and long
		b.newGame("r3k2r/p6p/8/8/8/8/8/R3K2R b KQkq - 14 30");
		System.out.println(b.toString()+System.lineSeparator());
		mg = new MoveGenerator(b);	
		moves =  mg.getValidMoves();
		assertFalse(moves.contains(shortCastleWhite));
		assertFalse(moves.contains(longCastleWhite));
		assertTrue(moves.contains(shortCastleBlack));
		assertTrue(moves.contains(longCastleBlack));
		
		//white short
		b.newGame("r3k2r/7p/8/8/8/8/8/R3K2R w KQkq - 14 30");
		System.out.println(b.toString()+System.lineSeparator());
		mg = new MoveGenerator(b);	
		moves =  mg.getValidMoves();
		assertTrue(moves.contains(shortCastleWhite));
		assertFalse(moves.contains(longCastleWhite));
		assertFalse(moves.contains(shortCastleBlack));
		assertFalse(moves.contains(longCastleBlack));
		
		//white short and long
		b.newGame("r3k2r/p6p/8/8/8/8/8/R3K2R w KQkq - 14 30");
		System.out.println(b.toString()+System.lineSeparator());
		mg = new MoveGenerator(b);	
		moves =  mg.getValidMoves();
		assertTrue(moves.contains(shortCastleWhite));
		assertTrue(moves.contains(longCastleWhite));
		assertFalse(moves.contains(shortCastleBlack));
		assertFalse(moves.contains(longCastleBlack));		

		//black long
		b.newGame("r3kb1r/p6p/8/8/8/8/8/R3K2R b KQkq - 14 30");
		System.out.println(b.toString()+System.lineSeparator());
		mg = new MoveGenerator(b);	
		moves =  mg.getValidMoves();
		assertFalse(moves.contains(shortCastleWhite));
		assertFalse(moves.contains(longCastleWhite));
		assertFalse(moves.contains(shortCastleBlack));
		assertTrue(moves.contains(longCastleBlack));
		
		//black none
		b.newGame("rn2kb1r/p6p/8/8/8/8/8/R3K2R b KQkq - 14 30");
		System.out.println(b.toString()+System.lineSeparator());
		mg = new MoveGenerator(b);	
		moves =  mg.getValidMoves();
		assertFalse(moves.contains(shortCastleWhite));
		assertFalse(moves.contains(longCastleWhite));
		assertFalse(moves.contains(shortCastleBlack));
		assertFalse(moves.contains(longCastleBlack));
		
		// white long
		b.newGame("rn2kb1r/p6p/8/8/8/8/8/R3K1nR w KQkq - 14 30");
		System.out.println(b.toString()+System.lineSeparator());
		mg = new MoveGenerator(b);	
		moves =  mg.getValidMoves();
		assertFalse(moves.contains(shortCastleWhite));
		assertTrue(moves.contains(longCastleWhite));
		assertFalse(moves.contains(shortCastleBlack));
		assertFalse(moves.contains(longCastleBlack));
		
		//white none
		
		b.newGame("rn2kb1r/p6p/8/8/8/8/8/R1B1K1NR w KQkq - 14 30");
		System.out.println(b.toString()+System.lineSeparator());
		mg = new MoveGenerator(b);	
		moves =  mg.getValidMoves();
		assertFalse(moves.contains(shortCastleWhite));
		assertFalse(moves.contains(longCastleWhite));
		assertFalse(moves.contains(shortCastleBlack));
		assertFalse(moves.contains(longCastleBlack));		
		
		//white long and short rook missing
		b.newGame("rn2kb1r/p6p/8/8/8/8/8/4K3 w KQkq - 14 30");
		System.out.println(b.toString()+System.lineSeparator());
		mg = new MoveGenerator(b);	
		moves =  mg.getValidMoves();
		assertFalse(moves.contains(shortCastleWhite));
		assertFalse(moves.contains(longCastleWhite));
		assertFalse(moves.contains(shortCastleBlack));
		assertFalse(moves.contains(longCastleBlack));
		
		//black long and short rook missing
		b.newGame("4k3/p6p/8/8/8/8/8/4K3 b KQkq - 14 30");
		System.out.println(b.toString()+System.lineSeparator());
		mg = new MoveGenerator(b);	
		moves =  mg.getValidMoves();
		assertFalse(moves.contains(shortCastleWhite));
		assertFalse(moves.contains(longCastleWhite));
		assertFalse(moves.contains(shortCastleBlack));
		assertFalse(moves.contains(longCastleBlack));		
    	 
    }
    public void testFENString()
    {
    	String fen = "rnbqkbnr/pp1ppppp/8/2p5/4P3/5N2/PPPP1PPP/RNBQKB1R b KQkq - 1 2";
    	Board.initializeStatic();
		Board b = new Board();
		b.newGame(fen);
		System.out.println(b.toString()+System.lineSeparator());
		assertEquals(Piece.B_RK, b.getBoard()[7][0]);
		assertEquals(null, b.getBoard()[6][2]);
		assertEquals(Piece.B_PN, b.getBoard()[4][2]);
		assertEquals(Piece.W_PN, b.getBoard()[3][4]);
		
		fen = "r7/7p/8/8/8/8/7P/7K b KQkq - 1 2";
		b.newGame(fen);
		
		System.out.println(b.getBlackPieces());
		System.out.println(b.getWhitePieces());
		
		assertEquals(2, b.getBlackPieces().size());
		assertEquals(2, b.getWhitePieces().size());
		
		//test white can capture enpassant
		fen="5k2/8/2p5/2Pp4/8/8/8/3K4 w - d6 1 2";
		b.newGame(fen);
		System.out.println(b.toString()+System.lineSeparator());
		Move lm = b.getLastMove();
		System.out.println(lm);
		System.out.println(lm.isAllowsEnpassant());
		assertEquals("d7d5", lm.getMoveString());
		
		
		//test black can capture enpassant
		fen="8/5k2/8/6p1/P5Pp/7P/3K4/8 b - g3 0 2";
		b.newGame(fen);
		System.out.println(b.toString()+System.lineSeparator());
		lm = b.getLastMove();
		System.out.println(lm);
		System.out.println(lm.isAllowsEnpassant());
		assertEquals("g2g4", lm.getMoveString());		
    	
    	
    }
    
    
    public void testKingInCheck()
    {
    	Board.initializeStatic();
    	Board b = new Board();
    	b.newGame("3KR3/8/2k5/8/3p3q/8/8/8 w - - 7 30 ");
    	System.out.println(b.toString()+System.lineSeparator());
    	assertTrue(b.isInCheck());
    	
    }
    
//////////////////////////////////////////////////
// private methods
////////////////////////////////////////////////
    
    private void printMoves(List<Move> moves){
		for(int rank=Constants.R;rank>=0;rank--){
			for(int col=0;col<Constants.C;col++){
				boolean print = false;
				for(Move move: moves){
					if(move.toRank==rank && move.toCol == col ){
						print = true;
					}
				}
				if(print){
					System.out.print("*");
				}
				else{
					System.out.print("-");
				}
				
			}
			System.out.println("");
		}
    	
    	
    }
    
    
    
}
