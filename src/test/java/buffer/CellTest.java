
package buffer;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CellTest {

    @Test
    void testConstructorWithValidAttributes() {
        Cell cell = new Cell('A', CellAttributes.DEFAULT);
        assertEquals('A', cell.getCharacter());
        assertEquals(CellAttributes.DEFAULT, cell.getAttributes());
    }

    @Test
    void testConstructorWithNullAttributes() {
        assertThrows(NullPointerException.class, () -> {
            new Cell('A', null);
        });
    }

    @Test
    void testConstructorWithNullAttributesMessage() {
        NullPointerException exception = assertThrows(NullPointerException.class, () -> {
            new Cell('A', null);
        });
        assertEquals("attributes must not be null", exception.getMessage());
    }

    @Test
    void testGetCharacter() {
        Cell cell = new Cell('X', CellAttributes.DEFAULT);
        assertEquals('X', cell.getCharacter());
    }

    @Test
    void testGetAttributes() {
        Cell cell = new Cell('Y', CellAttributes.DEFAULT);
        assertEquals(CellAttributes.DEFAULT, cell.getAttributes());
    }

    @Test
    void testEmptyConstant() {
        assertEquals(' ', Cell.EMPTY.getCharacter());
        assertEquals(CellAttributes.DEFAULT, Cell.EMPTY.getAttributes());
    }

    @Test
    void testIsEmpty() {
        assertTrue(Cell.EMPTY.isEmpty());

        Cell emptyEquivalent = new Cell(' ', CellAttributes.DEFAULT);
        assertTrue(emptyEquivalent.isEmpty());

        Cell nonEmpty = new Cell('A', CellAttributes.DEFAULT);
        assertFalse(nonEmpty.isEmpty());
    }

    @Test
    void testEqualsAndHashCode() {
        Cell cell1 = new Cell('A', CellAttributes.DEFAULT);
        Cell cell2 = new Cell('A', CellAttributes.DEFAULT);
        Cell cell3 = new Cell('B', CellAttributes.DEFAULT);

        assertEquals(cell1, cell2);
        assertNotEquals(cell1, cell3);
        assertEquals(cell1.hashCode(), cell2.hashCode());
    }

    @Test
    void testToString() {
        Cell cell = new Cell('Z', CellAttributes.DEFAULT);
        String result = cell.toString();
        assertTrue(result.contains("'Z'"));
        assertTrue(result.startsWith("Cell{"));
        assertTrue(result.endsWith("}"));
    }
}