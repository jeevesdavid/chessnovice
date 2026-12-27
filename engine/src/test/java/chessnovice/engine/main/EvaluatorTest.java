package chessnovice.engine.main;

import chessnovice.engine.board.Board;
import chessnovice.engine.board.Move;
import chessnovice.engine.board.Piece;
import junit.framework.TestCase;

public class EvaluatorTest extends TestCase {

	@Override
	protected void setUp() throws Exception {
		Board.initializeStatic();
	}

	public void testOpeningMoveEvalDecaysForQueen() {
		Board board = new Board();
		board.newGame("4k3/8/8/8/8/8/8/3QK3 w - - 0 5");
		Move move = new Move("d1d3");
		board.populateMoveDetails(move, board.getBoard(), true);

		float eval = Evaluator.getOpeningMoveEval(move, board, 10);
		assertEquals(-0.25f, eval, 0.001f);
	}

	public void testOpeningPositionEvalIsNotTruncatedToZero() {
		float knightOnBaseEval = Evaluator.getOpeningPositionEval(Piece.W_KT, 0, 1);
		assertTrue("Expected negative eval for undeveloped white knight, got " + knightOnBaseEval,
				knightOnBaseEval < 0f);
	}

	public void testBlackAdvancedPawnPenalizesWhiteEval() {
		Engine.setBoard("4k3/8/8/8/8/p7/8/4K3 w - - 0 30");
		float evalWithBlackPawnOnA3 = Engine.eval(0f);

		Engine.setBoard("4k3/8/8/8/8/8/p7/4K3 w - - 0 30");
		float evalWithBlackPawnOnA2 = Engine.eval(0f);

		assertTrue(
				"Black pawn on a2 should be worse for White than on a3, but got a2="
						+ evalWithBlackPawnOnA2 + " vs a3=" + evalWithBlackPawnOnA3,
				evalWithBlackPawnOnA2 < evalWithBlackPawnOnA3);
	}
}
