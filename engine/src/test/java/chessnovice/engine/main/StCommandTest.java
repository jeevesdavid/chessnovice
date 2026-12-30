package chessnovice.engine.main;

import junit.framework.TestCase;

public class StCommandTest extends TestCase {

	public void testParsesStCommandType() {
		CECPCommand cmd = new CECPCommand("st 47");
		assertEquals(CECPCommandType.ST, cmd.getCommandType());
		assertEquals("47", cmd.getCommandParam().trim());
	}

	public void testWorkerThreadUpdatesTimePerMoveWithBuffer() throws InterruptedException {
		WorkerThread worker = new WorkerThread(new CECPCommand("st 47"));
		worker.start();
		worker.join();
		assertEquals(45000L, Engine.getTimePerMove());
	}

	public void testWorkerThreadClampsSmallStValues() throws InterruptedException {
		WorkerThread worker = new WorkerThread(new CECPCommand("st 1"));
		worker.start();
		worker.join();
		assertEquals(1000L, Engine.getTimePerMove());
	}
}
