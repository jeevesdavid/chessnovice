package chessnovice.engine.board;

import junit.framework.TestCase;

public class RepetitionTest extends TestCase {

	@Override
	protected void setUp() throws Exception {
		Board.initializeStatic();
	}

	public void testDetectsThreefoldRepetition() {
		Board board = new Board();
		board.newGame();
		assertFalse(board.isRepetition());

		// 1st return to starting position
		board.move(new Move("g1f3"));
		board.move(new Move("g8f6"));
		board.move(new Move("f3g1"));
		board.move(new Move("f6g8"));
		assertFalse("Two occurrences should not be threefold repetition yet", board.isRepetition());

		// 2nd return (3rd occurrence) to starting position
		board.move(new Move("g1f3"));
		board.move(new Move("g8f6"));
		board.move(new Move("f3g1"));
		board.move(new Move("f6g8"));
		assertTrue("Third occurrence should be detected as repetition", board.isRepetition());
	}

	public void testUndoMoveClearsRepetition() {
		Board board = new Board();
		board.newGame();

		for (int i = 0; i < 2; i++) {
			board.move(new Move("g1f3"));
			board.move(new Move("g8f6"));
			board.move(new Move("f3g1"));
			board.move(new Move("f6g8"));
		}
		assertTrue(board.isRepetition());

		board.undoMove();
		assertFalse("Undo should remove the repeated position", board.isRepetition());
	}
}
