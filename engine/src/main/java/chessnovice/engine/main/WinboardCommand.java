package chessnovice.engine.main;

public class WinboardCommand{
	
	public static final String PROTOVER = "protover";
	public static final String QUIT = "quit";
	
	private String command;
	WinboardCommandType commandType = WinboardCommandType.NONE;
	
	
	WinboardCommand(String command)
	{
		this.command=command;
		if(command==null){
			return;
		}
		if(command.startsWith(QUIT)){
			commandType = commandType.QUIT;
		}
		if(command.startsWith(PROTOVER)){
			commandType = commandType.PROTOVER;
		}
		
	}

}
