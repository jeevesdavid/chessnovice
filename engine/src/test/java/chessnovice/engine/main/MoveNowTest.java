package chessnovice.engine.main;

import chessnovice.engine.board.Board;
import junit.framework.TestCase;

public class MoveNowTest extends TestCase {

	@Override
	protected void setUp() throws Exception {
		Board.initializeStatic();
	}

	public void testMoveNowInterruptsTimerImmediately() {
		Engine.setBoard("rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq e6 0 2");
		Engine.setPly(10);

		Thread stopper = new Thread(new Runnable() {
			@Override
			public void run() {
				try {
					Thread.sleep(250);
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
				Engine.setStopSearch(true);
			}
		});

		long start = System.currentTimeMillis();
		stopper.start();
		Engine.getEngineMove(10000);
		long elapsed = System.currentTimeMillis() - start;

		assertTrue("Expected getEngineMove to return promptly on MOVENOW, took " + elapsed + " ms",
				elapsed < 3000);
	}
}
