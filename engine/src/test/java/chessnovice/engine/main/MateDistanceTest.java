package chessnovice.engine.main;

import chessnovice.engine.board.Board;
import chessnovice.engine.board.Move;
import junit.framework.TestCase;

public class MateDistanceTest extends TestCase {

	@Override
	protected void setUp() throws Exception {
		Board.initializeStatic();
		Engine.setTimePerMove(1000 * 5);
		Engine.setIterativeDeepening(true);
	}

	public void testPrefersMateInOneOverLongerMate() {
		// White to move: Ra8# (a1a8) is mate-in-1; many other moves are slower mates.
		Engine.setBoard("6k1/5ppp/8/8/8/8/5PPP/R5KQ w - - 0 1");
		Engine.setPly(4);
		Engine.go(-1);
		Move move = Engine.getBestMove();
		assertNotNull("Expected a mating move", move);
		assertEquals("Expected immediate mate-in-1 (a1a8)",
				"a1a8", move.getMoveString());
		assertTrue("Expected mate-in-1 score near INFINITY",
				Engine.getPositionEval() > Engine.INFINITY - 10);
	}
}
