package chessnovice.engine.main;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import chessnovice.engine.board.Board;
import chessnovice.engine.board.Move;

/**
 * Simple classpath-backed opening book mapping move-sequence prefixes
 * to candidate next moves, selecting randomly when multiple lines exist.
 */
public class OpeningBook {

	private static final Logger logger = LoggerFactory.getLogger(OpeningBook.class);
	private static final String BOOK_RESOURCE = "/opening-book.txt";
	private static final Map<String, List<String>> BOOK_MOVES = new HashMap<>();
	private static final Random RANDOM = new Random();

	static {
		loadBook();
	}

	private static void loadBook() {
		InputStream in = OpeningBook.class.getResourceAsStream(BOOK_RESOURCE);
		if (in == null) {
			logger.warn("Opening book resource not found: " + BOOK_RESOURCE);
			return;
		}
		int linesLoaded = 0;
		try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
			String line;
			while ((line = reader.readLine()) != null) {
				String trimmed = line.trim();
				if (trimmed.isEmpty() || trimmed.startsWith("#")) {
					continue;
				}
				String[] moves = trimmed.split("\\s+");
				StringBuilder prefix = new StringBuilder();
				for (String move : moves) {
					String key = prefix.toString();
					List<String> candidates = BOOK_MOVES.get(key);
					if (candidates == null) {
						candidates = new ArrayList<>();
						BOOK_MOVES.put(key, candidates);
					}
					if (!candidates.contains(move)) {
						candidates.add(move);
					}
					if (prefix.length() > 0) {
						prefix.append(' ');
					}
					prefix.append(move);
				}
				linesLoaded++;
			}
			logger.info("Loaded opening book: " + linesLoaded + " lines, " + BOOK_MOVES.size() + " positions");
		} catch (IOException e) {
			logger.error("Failed to load opening book", e);
		}
	}

	public static Move getRandomBookMove(Board board) {
		if (BOOK_MOVES.isEmpty()) {
			return null;
		}
		List<Move> history = board.getMoveHistory();
		if (history.isEmpty() && (board.getMoves() > 0 || !board.isWhiteMove()
				|| board.getWhitePieces().size() != 16 || board.getBlackPieces().size() != 16)) {
			return null;
		}
		StringBuilder key = new StringBuilder();
		for (int i = 0; i < history.size(); i++) {
			if (i > 0) {
				key.append(' ');
			}
			key.append(history.get(i).getMoveString());
		}
		List<String> candidates = BOOK_MOVES.get(key.toString());
		if (candidates == null || candidates.isEmpty()) {
			return null;
		}
		String chosen = candidates.get(RANDOM.nextInt(candidates.size()));
		return new Move(chosen);
	}
}
