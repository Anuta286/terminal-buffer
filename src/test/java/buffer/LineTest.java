package buffer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Line operations")
class LineTest {

    @Test
    @DisplayName("New line has correct width and all cells are empty")
    void newLineIsBlank() {
        Line line = new Line(10);
        assertEquals(10, line.getWidth());
        for (int i = 0; i < 10; i++) {
            assertTrue(line.getCell(i).isEmpty());
        }
    }

    @Test
    @DisplayName("setCell and getCell round-trip correctly")
    void setCellAndGetCell() {
        Line line = new Line(5);
        Cell cell = new Cell('X', CellAttributes.DEFAULT);
        line.setCell(2, cell);
        assertEquals(cell, line.getCell(2));
    }

    @Test
    @DisplayName("fill sets every cell to the given character and attributes")
    void fillSetsAllCells() {
        Line line = new Line(5);
        line.fill('-', CellAttributes.DEFAULT);
        for (int i = 0; i < 5; i++) {
            assertEquals('-', line.getCell(i).getCharacter());
        }
    }

    @Test
    @DisplayName("clear resets every cell to empty")
    void clearResetsAllCells() {
        Line line = new Line(5);
        line.setCell(0, new Cell('A', CellAttributes.DEFAULT));
        line.clear();
        for (int i = 0; i < 5; i++) {
            assertTrue(line.getCell(i).isEmpty());
        }
    }

    @Test
    @DisplayName("insertCellAt shifts existing cells right")
    void insertCellAtShiftsRight() {
        Line line = new Line(5);
        line.setCell(0, new Cell('A', CellAttributes.DEFAULT));
        line.setCell(1, new Cell('B', CellAttributes.DEFAULT));
        line.setCell(2, new Cell('C', CellAttributes.DEFAULT));

        line.insertCellAt(1, new Cell('Z', CellAttributes.DEFAULT));

        assertEquals('A', line.getCell(0).getCharacter());
        assertEquals('Z', line.getCell(1).getCharacter());
        assertEquals('B', line.getCell(2).getCharacter());
        assertEquals('C', line.getCell(3).getCharacter());
    }

    @Test
    @DisplayName("insertCellAt returns the cell pushed off the right edge")
    void insertCellAtReturnsPushedCell() {
        Line line = new Line(3);
        line.setCell(0, new Cell('A', CellAttributes.DEFAULT));
        line.setCell(1, new Cell('B', CellAttributes.DEFAULT));
        line.setCell(2, new Cell('C', CellAttributes.DEFAULT));

        Cell pushed = line.insertCellAt(0, new Cell('Z', CellAttributes.DEFAULT));
        assertEquals('C', pushed.getCharacter());
    }

    @Test
    @DisplayName("getText returns trimmed content")
    void getTextTrimmed() {
        Line line = new Line(10);
        line.setCell(0, new Cell('H', CellAttributes.DEFAULT));
        line.setCell(1, new Cell('i', CellAttributes.DEFAULT));
        assertEquals("Hi", line.getText());
    }

    @Test
    @DisplayName("getTextPadded returns full width string")
    void getTextPaddedIsFullWidth() {
        Line line = new Line(5);
        line.setCell(0, new Cell('A', CellAttributes.DEFAULT));
        assertEquals(5, line.getTextPadded().length());
    }

    @Test
    @DisplayName("Copy constructor creates an independent copy")
    void copyConstructorIsIndependent() {
        Line original = new Line(5);
        original.setCell(0, new Cell('A', CellAttributes.DEFAULT));
        Line copy = new Line(original);
        copy.setCell(0, new Cell('B', CellAttributes.DEFAULT));
        assertEquals('A', original.getCell(0).getCharacter());
    }

    @Test
    @DisplayName("getCell throws when column is out of bounds")
    void getCellThrowsOutOfBounds() {
        Line line = new Line(5);
        assertThrows(IndexOutOfBoundsException.class, () -> line.getCell(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> line.getCell(5));
    }
}
