package chessnovice.engine.main;

public class CECPEngineCommand {
	
	private boolean wait = false;
	private String command ="";
	
	
	CECPEngineCommand(boolean wait)
	{
		this.wait = wait;
	}
	
	CECPEngineCommand(String command)
	{
		this.command = command;
	}	
	
	public boolean isWait() {
		return wait;
	}
	
	public String getCommand() {
		return command;
	}
	
	@Override
	public String toString() {
		return command;
	}

}
