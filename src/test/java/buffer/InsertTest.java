package buffer;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Insert tests extracted from TerminalBufferTest for better readability.
 */
@DisplayName("Insert operations")
public class InsertTest {
    private TerminalBuffer buf;

    @BeforeEach
    void setUp() {
        buf = new TerminalBuffer(10, 5, 100);
    }

    @Test
    @DisplayName("Inserting into an empty line just places the character")
    void insertIntoEmptyLine() {
        buf.setCursor(0, 0);
        buf.insert("X");
        assertEquals('X', buf.getScreenLine(0).getCell(0).getCharacter());
    }

    @Test
    @DisplayName("Inserting shifts existing characters to the right")
    void insertShiftsExistingCharsRight() {
        buf.setCursor(0, 0);
        buf.write("ABCDE");    // row 0: A B C D E _ _ _ _ _
        buf.setCursor(1, 0);
        buf.insert("Z");       // row 0: A Z B C D E _ _ _ _
        assertEquals('A', buf.getScreenLine(0).getCell(0).getCharacter());
        assertEquals('Z', buf.getScreenLine(0).getCell(1).getCharacter());
        assertEquals('B', buf.getScreenLine(0).getCell(2).getCharacter());
        assertEquals('C', buf.getScreenLine(0).getCell(3).getCharacter());
    }

    @Test
    @DisplayName("Inserting advances the cursor by the number of inserted characters")
    void insertAdvancesCursor() {
        buf.setCursor(2, 0);
        buf.insert("XY");
        assertEquals(4, buf.getCursorCol());
        assertEquals(0, buf.getCursorRow());
    }

    @Test
    @DisplayName("Characters pushed off the right edge wrap to the next line")
    void insertWrapsOverflowToNextLine() {
        // Fill row 0 completely: A B C D E F G H I J
        buf.setCursor(0, 0);
        buf.write("ABCDEFGHIJ");  // fills row 0 exactly (10 chars)

        // Insert at col 0 — 'Z' goes in, 'J' (the last char) wraps to row 1
        buf.setCursor(0, 0);
        buf.insert("Z");

        assertEquals('Z', buf.getScreenLine(0).getCell(0).getCharacter());
        assertEquals('A', buf.getScreenLine(0).getCell(1).getCharacter());
        assertEquals('J', buf.getScreenLine(1).getCell(0).getCharacter());
    }

    @Test
    @DisplayName("Overflow cascade preserves the original attributes of pushed cells")
    void insertPreservesAttributesOfPushedCells() {
        CellAttributes red = new CellAttributes(
                Color.RED, Color.defaultBackgroundColor(), Collections.emptySet());

        // Write a red 'J' at the last column of row 0
        buf.setCursor(9, 0);
        buf.setAttributes(red);
        buf.write("J");

        // Reset attributes and insert at col 0 — 'J' should wrap to row 1 keeping red
        buf.setAttributes(CellAttributes.DEFAULT);
        buf.setCursor(0, 0);
        buf.insert("Z");

        Cell wrapped = buf.getScreenLine(1).getCell(0);
        assertEquals('J', wrapped.getCharacter());
        assertEquals(red, wrapped.getAttributes());
    }

    @Test
    @DisplayName("Insert does not overwrite existing content — write does")
    void insertVsWriteDistinction() {
        buf.setCursor(0, 0);
        buf.write("HELLO");   // row 0: H E L L O _ _ _ _ _

        // write at col 1 overwrites
        buf.setCursor(1, 0);
        buf.write("X");       // row 0: H X L L O _ _ _ _ _
        assertEquals('X', buf.getScreenLine(0).getCell(1).getCharacter());
        assertEquals('L', buf.getScreenLine(0).getCell(2).getCharacter()); // unchanged

        // insert at col 1 shifts
        buf.setCursor(0, 0);
        buf.write("HELLO");   // reset row 0: H E L L O _ _ _ _ _
        buf.setCursor(1, 0);
        buf.insert("X");      // row 0: H X E L L O _ _ _ _
        assertEquals('X', buf.getScreenLine(0).getCell(1).getCharacter());
        assertEquals('E', buf.getScreenLine(0).getCell(2).getCharacter()); // shifted
    }

    @Test
    @DisplayName("Inserting empty string is a no-op")
    void insertEmptyStringIsNoOp() {
        buf.setCursor(3, 2);
        buf.insert("");
        assertEquals(3, buf.getCursorCol());
        assertEquals(2, buf.getCursorRow());
    }

    @Test
    @DisplayName("Inserting on the last row at the right edge triggers a scroll")
    void insertOnLastRowScrolls() {
        // Write 49 chars (fills rows 0–3 fully and cols 0–8 of row 4).
        // Stopping one short avoids the automatic scroll that write() triggers
        // when the cursor wraps off the very last cell.
        buf.setCursor(0, 0);
        buf.write(TestUtils.repeatString("A", 49));

        // Manually fill the last cell of row 4 so the screen is truly full,
        // but scrollbackSize is still 0.
        buf.getScreenLine(4).setCell(9, new Cell('A', CellAttributes.DEFAULT));

        int scrollBefore = buf.getScrollbackSize(); // 0

        // Insert at the start of last row — 'A' at col 9 is pushed off,
        // cascades to a new blank row created by scrollUp().
        buf.setCursor(0, 4);
        buf.insert("Z");
        assertTrue(buf.getScrollbackSize() > scrollBefore);
    }
}