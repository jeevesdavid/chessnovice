package chessnovice.engine.main;

import chessnovice.engine.board.Move;

/**
 * Simple fixed-size transposition table indexed by Zobrist hash.
 */
public class TranspositionTable {

	public static final byte EXACT = 0;
	public static final byte LOWERBOUND = 1;
	public static final byte UPPERBOUND = 2;

	private static final int DEFAULT_SIZE = 1 << 20; // 1,048,576 entries

	public static class Entry {
		public long hash;
		public int depth;
		public float score;
		public byte flag;
		public Move bestMove;
	}

	private final Entry[] table;
	private final int mask;

	public TranspositionTable() {
		this(DEFAULT_SIZE);
	}

	public TranspositionTable(int size) {
		this.table = new Entry[size];
		this.mask = size - 1;
	}

	public void clear() {
		for (int i = 0; i < table.length; i++) {
			table[i] = null;
		}
	}

	public Entry probe(long hash) {
		int index = (int) (hash & mask);
		Entry entry = table[index];
		if (entry != null && entry.hash == hash) {
			return entry;
		}
		return null;
	}

	public void store(long hash, int depth, float score, byte flag, Move bestMove) {
		int index = (int) (hash & mask);
		Entry existing = table[index];
		if (existing == null || existing.hash != hash || depth >= existing.depth) {
			Entry entry = (existing != null) ? existing : new Entry();
			entry.hash = hash;
			entry.depth = depth;
			entry.score = score;
			entry.flag = flag;
			entry.bestMove = bestMove;
			table[index] = entry;
		}
	}
}
