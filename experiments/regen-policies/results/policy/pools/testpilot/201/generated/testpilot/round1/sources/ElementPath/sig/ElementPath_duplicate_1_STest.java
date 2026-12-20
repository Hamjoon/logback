package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_duplicate_1_STest {

    @Test
    public void testDuplicate() {
        // create an original ElementPath and populate it
        ElementPath original = new ElementPath();
        original.addElement("first");
        original.addElement("second");

        // duplicate it
        ElementPath duplicate = original.duplicate();

        // the duplicate must be a different instance
        assertNotSame("duplicate should be a different object", original, duplicate);

        // but it must contain the same elements in the same order
        assertEquals("size must be equal", original.size(), duplicate.size());
        for (int i = 0; i < original.size(); i++) {
            assertEquals("element at index " + i + " must be equal",
                    original.getElement(i), duplicate.getElement(i));
        }

        // modifications to the original must not affect the duplicate
        original.addElement("third");
        assertEquals("original size should have increased", 3, original.size());
        assertEquals("duplicate size must remain unchanged", 2, duplicate.size());
        // the newly added element must not appear in the duplicate
        assertFalse("duplicate must not contain the newly added element",
                duplicate.getElementList().contains("third"));
    }
}
