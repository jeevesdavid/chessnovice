package chessnovice.engine.main;

import java.util.Random;
import chessnovice.engine.board.Piece;
import static chessnovice.engine.board.Constants.*;

public class ZobristKeyGenerator {
	
	private static final long[][][][] pieceKeys = new long[6][2][8][8];
	
	private static final long whiteLongCastle;
	private static final long whiteShortCastle;
	private static final long blackLongCastle;
	private static final long blackShortCastle;
	private static final long whiteMove;
	
	static {
		Random random = new Random(0xC4E55L);
		for (int pieceIndex = 0; pieceIndex < 6; pieceIndex++) {
			for (int colorIndex = 0; colorIndex < 2; colorIndex++) {
				for (int rank = 0; rank <= R; rank++) {
					for (int col = 0; col <= C; col++) {
						pieceKeys[pieceIndex][colorIndex][rank][col] = random.nextLong();
					}
				}
			}
		}
		whiteLongCastle = random.nextLong();
		whiteShortCastle = random.nextLong();
		blackLongCastle = random.nextLong();
		blackShortCastle = random.nextLong();
		whiteMove = random.nextLong();
	}
	
	public static long getPieceKey(Piece piece, int rank, int col) {
		int pieceIndex = piece.getPieceType().getPieceIndex();
		int colorIndex = piece.isWhite() ? 0 : 1;
		return pieceKeys[pieceIndex][colorIndex][rank][col];
	}
	
	public static long getWhiteMoveKey() {
		return whiteMove;
	}
	
	public static long getWhiteLongCastleKey() {
		return whiteLongCastle;
	}
	
	public static long getWhiteShortCastleKey() {
		return whiteShortCastle;
	}
	
	public static long getBlackLongCastleKey() {
		return blackLongCastle;
	}
	
	public static long getBlackShortCastleKey() {
		return blackShortCastle;
	}
}
