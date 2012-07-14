package chessnovice.engine.main;

public class CECPCommand{

	private String command="";
	private String commandParam="";
	private CECPCommandType commandType = CECPCommandType.NONE;
	
	
	CECPCommand(String command)
	{
		this.command=command;
		commandType=CECPCommandType.fromString(command);
		if(command!=null){
			if(command.length()>commandType.getStartsWith().length()){
				commandParam =	command.substring(commandType.getStartsWith().length());
			}
		}

		
	}
	
	public String getCommand() {
		return command;
	}
	
	public String getCommandParam() {
		return commandParam;
	}
	
	public CECPCommandType getCommandType() {
		return commandType;
	}

}
