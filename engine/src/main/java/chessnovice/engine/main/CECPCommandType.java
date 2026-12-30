package chessnovice.engine.main;


public enum CECPCommandType {
	
	QUIT("quit"),
	NEW("new"),
	PROTOVER("protover"),
	PING("ping"),
	FORCE("force"),
	GO("go"),
	DRAW("draw"),
	SETBOARD("setboard"),
	ST("st "),
	MOVENOW("?"),
	NONE("");
	
	
	private String startsWith;
	
	CECPCommandType(String startsWith)
	{
		this.startsWith=startsWith;
	}
	
	public String getStartsWith() {
		return startsWith;
	}
	
	public static CECPCommandType fromString(String command){
		if(command == null || command.equals("")){
			return CECPCommandType.NONE;
		}
		for(CECPCommandType type:CECPCommandType.values()){
			if(command.startsWith(type.getStartsWith())){
				return type;
			}
		}
		return CECPCommandType.NONE;
/*		CECPCommandType type= CECPCommandType.NONE;
		if(command==null){
			type=CECPCommandType.NONE;
		}
		else if(command.startsWith(CECPCommandType.QUIT.getStartsWith())){
			type = CECPCommandType.QUIT;
		}
		else if(command.startsWith(CECPCommandType.PROTOVER.getStartsWith())){
			type = CECPCommandType.PROTOVER;
		}
		else if(command.startsWith(CECPCommandType.PING.getStartsWith())){
			type = CECPCommandType.PING;
		}
*/		
	}
}
