package chessnovice.engine.board;

public class Move {
	
	int fromRank;
	int fromCol;
	
	int toRank;
	int toCol;
	
	private String move = "";
	private Piece capturedPiece = null;
	private Piece movingPiece = null;
	private PieceType promotedPieceType = null;
	private boolean loosesLongCastling = false;
	private boolean loosesShortCastling = false;
	private boolean shortCastling = false;
	private boolean longCastling = false;
	private boolean enpassantCapture = false;
	private boolean allowsEnpassant = false;
	private boolean pawnPromoted = false;
	private boolean undo = false;

	private static int intOfA = (int)'a';
	
	
	public Move(boolean undo, Move move){
		this(move.getMoveString());
		this.undo = undo;
	}
	public Move(String moveInp)
	{
		this.move=moveInp.toLowerCase().trim();
		fromCol=charToCol(move.charAt(0));
		toCol=charToCol(move.charAt(2));
		fromRank = charToRank(move.charAt(1)+"");
		toRank = charToRank(move.charAt(3)+"");
		if(move.length()==5){
			pawnPromoted=true;
			promotedPieceType = PieceType.fromChar(move.charAt(4));
			
		}
		
	}
	

	
	public Move(int fromRank, int fromCol, int toRank, int toCol)
	{

		this.fromCol=fromCol;
		this.toCol=toCol;
		this.fromRank = fromRank;
		this.toRank = toRank;
		
	}
	
	public Move(int fromRank, int fromCol, int toRank, int toCol,PieceType promotedPieceType){
		this(fromRank,fromCol,toRank,toCol);
		pawnPromoted=true;
		this.promotedPieceType = promotedPieceType;		
	}
	
	
	
	public void setCapturedPiece(Piece capturedPiece) {
		this.capturedPiece = capturedPiece;
	}
	
	public Piece getCapturedPiece() {
		return capturedPiece;
	}
	
	public boolean isLoosesLongCastling() {
		return loosesLongCastling;
	}
	
	public boolean isLoosesShortCastling() {
		return loosesShortCastling;
	}
	
	public void setLoosesLongCastling(boolean loosesLongCastling) {
		this.loosesLongCastling = loosesLongCastling;
	}
	
	public void setLoosesShortCastling(boolean loosesShortCastling) {
		this.loosesShortCastling = loosesShortCastling;
	}
	
	public boolean isLongCastling() {
		return longCastling;
	}
	
	public boolean isShortCastling() {
		return shortCastling;
	}
	
	public void setLongCastling(boolean longCastling) {
		this.longCastling = longCastling;
	}
	
	public void setShortCastling(boolean shortCastling) {
		this.shortCastling = shortCastling;
	}
	
	public int getFromCol() {
		return fromCol;
	}
	
	public int getToCol() {
		return toCol;
	}
	
	public int getFromRank() {
		return fromRank;
	}
	
	public int getToRank() {
		return toRank;
	}
	
	public boolean isEnpassantCapture() {
		return enpassantCapture;
	}
	
	public void setEnpassantCapture(boolean enpassantCapture) {
		this.enpassantCapture = enpassantCapture;
	}
	
	public boolean isAllowsEnpassant() {
		return allowsEnpassant;
	}
	
	public void setAllowsEnpassant(boolean allowsEnpassant) {
		this.allowsEnpassant = allowsEnpassant;
	}
	
	
	public PieceType getPromotedPieceType() {
		return promotedPieceType;
	}
	
	public boolean isPawnPromoted() {
		return pawnPromoted;
	}
	
	
	public Piece getMovingPiece() {
		return movingPiece;
	}
	
	public void setMovingPiece(Piece movingPiece) {
		this.movingPiece = movingPiece;
	}
	
	
	public static Move getLongPawnMove(String to,boolean white){
		int direction = 1;
		if(!white){
			direction = -1;
		}
		int toCol=charToCol(to.charAt(0));
		int toRank = charToRank(to.charAt(1)+"")+direction;
		int fromCol = toCol;
		int fromRank = 0;
		if(white){
			fromRank = 1;
		}
		else{
			fromRank = 6;
		}
		fromCol = toCol;
		Move move = new Move(fromRank, fromCol, toRank, toCol);
		move.setAllowsEnpassant(true);
		return move;
		
		
	}

	
	private static int charToRank(String rankChar){
		return (Integer.parseInt(rankChar)-1);
	}
	
	private static String rankToChar(int rank){
		return String.valueOf(rank+1);
	}
	
	private static int charToCol(char colChar)
	{
		return (int)(colChar)-intOfA;
	}
	
	private static String colToChar(int col){
		
		return (char)(intOfA+col)+"";
	}
	
	public String getMoveString(){
		if(move==null || move.length()<=0){
			this.move = colToChar(fromCol)+rankToChar(fromRank)+colToChar(toCol)+rankToChar(toRank);
			if(promotedPieceType!=null){
				move+=promotedPieceType.toString();
			}
		}
		return move;
	}
	
	@Override
	public boolean equals(Object obj) {
		
		if(obj ==null){
			return false;
		}
		else if(obj instanceof Move){
			Move other = (Move)obj;
			if(getMoveString().equals(other.getMoveString()) && (enpassantCapture == other.enpassantCapture) && (allowsEnpassant == other.allowsEnpassant)){
				if(capturedPiece == other.capturedPiece){
					return true;
				}
				else if(capturedPiece!=null && capturedPiece.equals(other.capturedPiece)){
					return true;
				}
				return false;
			}
			else{
				return false;
			}
		}
		else{
			return false;
		}
	}
	
	@Override
	public String toString() {
		if(undo){
			return "undoing" + getMoveString();
		}
		return getMoveString();
	}
	
	public String toBigString(){
		StringBuffer stringBuf = new StringBuffer();
		stringBuf.append(colToChar(fromCol)+rankToChar(fromRank)+colToChar(toCol)+rankToChar(toRank));
		if(promotedPieceType!=null){
			stringBuf.append(promotedPieceType.toString()+System.lineSeparator());
		}
		if(capturedPiece!=null){
			stringBuf.append("captured piece "+capturedPiece+System.lineSeparator());
		}		
		stringBuf.append(" ,loosesLongCastling:"+loosesLongCastling);
		stringBuf.append(" ,loosesShortCastling:"+loosesShortCastling);
		stringBuf.append(" ,shortCastling:"+shortCastling);
		stringBuf.append(" ,longCastling:"+longCastling);
		stringBuf.append(" ,enpassantCapture:"+enpassantCapture);
		stringBuf.append(" ,allowsEnpassant:"+allowsEnpassant);
		stringBuf.append(" ,pawnPromoted:"+pawnPromoted+" as "+promotedPieceType);
		return stringBuf.toString();		
	}
	
	public static boolean isValidMove(String moveString){
		
		if(moveString.length()>=4 && moveString.length()<=5){
			if(Character.isLetter(moveString.charAt(0)) && 
					Character.isDigit(moveString.charAt( 1)) &&
					Character.isLetter(moveString.charAt(2)) &&
					Character.isDigit(moveString.charAt( 3))){
				return true;
			}
		}
		return false;
	}
	
	public static void main(String[] args) {
		
		Move move = new Move("e2e4");
		System.out.println(move.toString());
		move = new Move("a2h8");
		System.out.println(move.toString());		
		move = new Move("e1g1");
		System.out.println(move.toString());		
		
		move = new Move(6,0,7,0,PieceType.q);
		System.out.println(move.toString());
		
		move = new Move(6,1,7,1);
		System.out.println(move.toString());	
		
		System.out.println(Move.isValidMove("a1a2"));
		System.out.println(Move.isValidMove("a1a2b"));
		System.out.println(Move.isValidMove("aaa2"));
		System.out.println(Move.isValidMove("1a1a"));
		
		System.out.println(move.getMoveString());
		System.out.println(Move.getLongPawnMove("e3", true));
		System.out.println(Move.getLongPawnMove("c6", false));

		
	}
	

	

}

