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

    @Test
    void testWithCharacter_NewCharacter_ShouldReturnNewCellWithSameAttributes() {
        Cell original = new Cell('A', CellAttributes.DEFAULT);
        Cell modified = original.withCharacter('B');

        assertEquals('B', modified.getCharacter());
        assertEquals(CellAttributes.DEFAULT, modified.getAttributes());
        assertNotSame(original, modified); // Should be different instances
    }

    @Test
    void testWithCharacter_SameCharacter_ShouldReturnNewCellInstance() {
        Cell original = new Cell('A', CellAttributes.DEFAULT);
        Cell modified = original.withCharacter('A');

        assertEquals('A', modified.getCharacter());
        assertEquals(CellAttributes.DEFAULT, modified.getAttributes());
        assertNotSame(original, modified); // Should still be different instances
    }

    @Test
    void testWithAttributes_SameAttributes_ShouldReturnNewCellInstance() {
        Cell original = new Cell('A', CellAttributes.DEFAULT);
        Cell modified = original.withAttributes(CellAttributes.DEFAULT);

        assertEquals('A', modified.getCharacter());
        assertEquals(CellAttributes.DEFAULT, modified.getAttributes());
        assertNotSame(original, modified); // Should still be different instances
    }

    @Test
    void testWithAttributes_OriginalUnchanged() {
        CellAttributes newAttributes = new CellAttributes(Color.RED, Color.WHITE, java.util.Collections.emptySet());
        Cell original = new Cell('A', CellAttributes.DEFAULT);
        Cell modified = original.withAttributes(newAttributes);

        assertEquals(CellAttributes.DEFAULT, original.getAttributes()); // Original should be unchanged
        assertEquals(newAttributes, modified.getAttributes());
    }

    @Test
    void testWithAttributes_NullAttributes_ShouldThrowException() {
        Cell original = new Cell('A', CellAttributes.DEFAULT);

        assertThrows(NullPointerException.class, () -> {
            original.withAttributes(null);
        });
    }
}