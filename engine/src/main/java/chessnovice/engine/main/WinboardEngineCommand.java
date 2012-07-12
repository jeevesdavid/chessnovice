package chessnovice.engine.main;

public class WinboardEngineCommand {
	
	public static final String NEWLINE=System.lineSeparator();
	public static final String FEATURE="feature";
	
	public static final String getFeaturesCommand()
	{
		StringBuffer features = new StringBuffer("feature myname=\"David Jeeves\"");
		features.append(" done=1");
		return features.toString();
	}

}
