package chessnovice.engine.main;

import chessnovice.engine.board.Board;
import chessnovice.engine.board.Move;
import junit.framework.TestCase;

public class OpeningBookTest extends TestCase {

	@Override
	protected void setUp() throws Exception {
		Board.initializeStatic();
	}

	public void testReturnsBookMoveFromStartingPosition() {
		Board board = new Board();
		board.newGame();
		Move move = OpeningBook.getRandomBookMove(board);
		assertNotNull("Expected a book move from starting position", move);
	}

	public void testReturnsBookReplyForKnownOpeningLine() {
		Board board = new Board();
		board.newGame();
		board.move(new Move("e2e4"));
		board.move(new Move("e7e5"));
		Move move = OpeningBook.getRandomBookMove(board);
		assertNotNull("Expected a book reply after 1.e4 e5", move);
	}

	public void testReturnsNullForCustomFenPosition() {
		Board board = new Board();
		board.newGame("4k2K/5qP1/8/8/8/8/8/8 w - - 0 1");
		Move move = OpeningBook.getRandomBookMove(board);
		assertNull("Expected null for custom FEN with empty move history", move);
	}

	public void testReturnsNullWhenOutOfBook() {
		Board board = new Board();
		board.newGame();
		board.move(new Move("h2h4"));
		board.move(new Move("a7a5"));
		Move move = OpeningBook.getRandomBookMove(board);
		assertNull("Expected null when out of book", move);
	}
}
