package chessnovice.engine.main;

import java.util.Random;
import static chessnovice.engine.board.Constants.*;

public class ZobristKeyGenerator {
	
	
	private static long[][][][]  pieceKeys = new long[6][2][8][8];
	
	private static long whiteLongCastle = 0;
	private static long whiteShortCastle = 0;
	private static long blackLongCastle = 0;
	private static long blackShortCastle = 0;
	private static long enpassant = 0;
	private static long whiteMove = 0;
	
	static{
		Random random = new Random();
		for(int pieceIndex = 0; pieceIndex <=6 ; pieceIndex++){
			for(int colorIndex = 0; colorIndex<=1;colorIndex++){
				for(int rank = 0; rank<=R;rank++){
					for(int col = 0; col<=C;col++){
						pieceKeys[pieceIndex][colorIndex][rank][col] = random.nextLong();
					}					
				}
			}
			
		}
		
		whiteLongCastle = random.nextLong();
		whiteShortCastle = random.nextLong();
		blackLongCastle = random.nextLong();
		blackShortCastle = random.nextLong();
		enpassant = random.nextLong();
		whiteMove = random.nextLong();		
		
	}
	
	
	
	
	
	
	
	

}
