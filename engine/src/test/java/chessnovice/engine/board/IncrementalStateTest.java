package chessnovice.engine.board;

import junit.framework.TestCase;

public class IncrementalStateTest extends TestCase {

	@Override
	protected void setUp() throws Exception {
		Board.initializeStatic();
	}

	public void testMoveAndUndoRestoresIncrementalState() {
		Board board = new Board();
		board.newGame();

		long initHash = board.getZobristHash();
		float initMaterial = board.getMaterialScore();
		float initPstMg = board.getPstScore(false);
		float initPstEg = board.getPstScore(true);

		String[] line = { "e2e4", "e7e5", "g1f3", "b8c6", "f1b5", "a7a6", "b5c6", "d7c6", "e1g1" };
		for (String mv : line) {
			board.move(new Move(mv));
		}

		// White king should have castled to g1 (rank 0, col 6)
		assertEquals(0, board.getWhiteKingRank());
		assertEquals(6, board.getWhiteKingCol());
		assertEquals(7, board.getBlackKingRank());
		assertEquals(4, board.getBlackKingCol());

		// Compare incremental state against a full recompute
		long incHash = board.getZobristHash();
		float incMaterial = board.getMaterialScore();
		float incPstMg = board.getPstScore(false);
		float incPstEg = board.getPstScore(true);

		board.recomputeIncrementalState();
		assertEquals(board.getZobristHash(), incHash);
		assertEquals(board.getMaterialScore(), incMaterial, 0.001f);
		assertEquals(board.getPstScore(false), incPstMg, 0.001f);
		assertEquals(board.getPstScore(true), incPstEg, 0.001f);

		// Undo all moves and confirm restoration
		for (int i = 0; i < line.length; i++) {
			board.undoMove();
		}
		assertEquals(initHash, board.getZobristHash());
		assertEquals(initMaterial, board.getMaterialScore(), 0.001f);
		assertEquals(initPstMg, board.getPstScore(false), 0.001f);
		assertEquals(initPstEg, board.getPstScore(true), 0.001f);
		assertEquals(0, board.getWhiteKingRank());
		assertEquals(4, board.getWhiteKingCol());
	}
}
