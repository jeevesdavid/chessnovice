package chessnovice.engine.main;

import java.util.ArrayList;
import java.util.List;

import chessnovice.engine.board.Board;
import chessnovice.engine.board.Move;

/**
 * Manual benchmark for iterative-deepening search time per ply to estimate
 * diminishing returns as the move time limit increases.
 */
public class PerformanceTest {

	public void runAllBenchmarks() {
		Board.initializeStatic();
		runBenchmark("Opening (after 1.e4 e5)",
				"rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq e6 0 2", 8);
		runBenchmark("Middlegame",
				"r2qk2r/1ppbbppp/p4n2/3p2N1/4p2Q/2NnP3/PPPP1PPP/R1B1K2R w KQkq - 0 11", 8);
		runBenchmark("Endgame",
				"7r/p2k1p2/2p1p3/2Bb4/5P2/1P2K3/P7/2R5 w - - 1 36", 8);
	}

	private void runBenchmark(String label, String fen, int maxPly) {
		System.out.println("=== " + label + " ===");
		Engine.setBoard(fen);
		Engine.setGlobalPvMoves(new ArrayList<Move>());
		Engine.setStopSearch(false);

		long cumulativeMs = 0;
		long prevPlyMs = 0;
		for (int ply = 1; ply <= maxPly; ply++) {
			List<Move> pv = new ArrayList<Move>();
			long start = System.currentTimeMillis();
			float eval = Engine.alphaBeta(ply, -Engine.INFINITY, Engine.INFINITY, pv, ply, 0f);
			long elapsedMs = System.currentTimeMillis() - start;
			cumulativeMs += elapsedMs;
			Engine.setGlobalPvMoves(pv);

			String ratio = (prevPlyMs > 0) ? String.format("%.1fx", (double) elapsedMs / prevPlyMs) : "-";
			String best = pv.isEmpty() ? "none" : pv.get(0).getMoveString();
			System.out.println(String.format(
					"  ply %d: %6d ms (cum: %6d ms, ratio: %6s) | best: %-5s | eval: %.3f",
					ply, elapsedMs, cumulativeMs, ratio, best, eval));
			prevPlyMs = elapsedMs;
		}
		System.out.println();
	}

	public static void main(String[] args) {
		new PerformanceTest().runAllBenchmarks();
	}
}
