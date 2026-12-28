package chessnovice.engine.main;

import chessnovice.engine.board.Move;
import junit.framework.TestCase;

public class TranspositionTableTest extends TestCase {

	public void testStoreAndProbe() {
		TranspositionTable tt = new TranspositionTable(1024);
		long hash = 123456789L;
		Move move = new Move("e2e4");

		assertNull(tt.probe(hash));
		tt.store(hash, 4, 0.5f, TranspositionTable.EXACT, move);

		TranspositionTable.Entry entry = tt.probe(hash);
		assertNotNull(entry);
		assertEquals(4, entry.depth);
		assertEquals(0.5f, entry.score, 0.001f);
		assertEquals(TranspositionTable.EXACT, entry.flag);
		assertEquals("e2e4", entry.bestMove.getMoveString());
	}

	public void testPrefersDeeperEntryForSameHash() {
		TranspositionTable tt = new TranspositionTable(1024);
		long hash = 42L;
		tt.store(hash, 5, 1.0f, TranspositionTable.EXACT, new Move("d2d4"));
		tt.store(hash, 3, 0.2f, TranspositionTable.LOWERBOUND, new Move("e2e4"));

		TranspositionTable.Entry entry = tt.probe(hash);
		assertEquals(5, entry.depth);
		assertEquals(1.0f, entry.score, 0.001f);
	}

	public void testClearRemovesEntries() {
		TranspositionTable tt = new TranspositionTable(1024);
		tt.store(99L, 2, 0.0f, TranspositionTable.EXACT, null);
		assertNotNull(tt.probe(99L));
		tt.clear();
		assertNull(tt.probe(99L));
	}
}
