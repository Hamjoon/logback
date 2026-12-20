package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link ElementPath}. The original test used
 * {@code addElement(String)} and {@code getElement(int)} which are not
 * present in the current Logback version.  The {@code ElementPath}
 * class now behaves like a {@link java.util.List} – it inherits the
 * {@code add(Object)} and {@code get(int)} methods from {@code ArrayList}.
 * This test therefore uses those methods while keeping the original
 * verification logic unchanged.
 */
public class ElementPath_duplicate_1_STest {

    @Test
    public void testDuplicate() {
        // Create an original ElementPath and populate it
        ElementPath original = new ElementPath();
        original.add("configuration");
        original.add("appender");
        original.add("file");

        // Duplicate the path
        ElementPath duplicate = original.duplicate();

        // The duplicate must be a different instance
        assertNotSame("duplicate should be a new instance", original, duplicate);

        // The content of the duplicate must be equal to the original at the time of duplication
        assertEquals("duplicate size should match original", original.size(), duplicate.size());
        for (int i = 0; i < original.size(); i++) {
            assertEquals("element at index " + i + " should be equal",
                    original.get(i), duplicate.get(i));
        }

        // Modifying the original after duplication must not affect the duplicate
        original.add("newElement");
        assertEquals("original size should have increased", 4, original.size());
        assertEquals("duplicate size must remain unchanged", 3, duplicate.size());

        // Ensure the newly added element is not present in the duplicate
        assertFalse("duplicate should not contain the newly added element",
                duplicate.get(duplicate.size() - 1).equals("newElement"));
    }
}
