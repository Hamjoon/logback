package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_duplicate_1_STest {

    @Test
    public void testDuplicate() {
        // Create an ElementPath and populate it
        ElementPath original = new ElementPath();
        original.push("configuration");
        original.push("appender");

        // Duplicate the path
        ElementPath duplicate = original.duplicate();

        // The duplicate must be a different instance
        assertNotSame("duplicate should be a different instance", original, duplicate);

        // The duplicate must contain the same elements in the same order
        assertEquals("size should be equal", original.size(), duplicate.size());
        for (int i = 0; i < original.size(); i++) {
            assertEquals("element at index " + i + " should be equal",
                    original.getElement(i), duplicate.getElement(i));
        }

        // Modifying the original after duplication must not affect the duplicate
        original.push("newElement");
        assertEquals("duplicate size should remain unchanged after original modification",
                2, duplicate.size());
        assertEquals("original size should reflect the added element",
                3, original.size());

        // Also verify that duplicating an empty ElementPath works correctly
        ElementPath empty = new ElementPath();
        ElementPath emptyDup = empty.duplicate();
        assertNotSame("empty duplicate should be a different instance", empty, emptyDup);
        assertEquals("empty duplicate should have size 0", 0, emptyDup.size());
    }
}
