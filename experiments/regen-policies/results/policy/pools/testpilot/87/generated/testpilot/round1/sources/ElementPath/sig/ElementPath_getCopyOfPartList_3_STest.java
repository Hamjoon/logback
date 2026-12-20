package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link ElementPath#getCopyOfPartList()}.
 * The method should return a new List instance containing the same elements
 * as the internal part list, and modifications to the returned list must not
 * affect the internal state of the {@link ElementPath}.
 */
public class ElementPath_getCopyOfPartList_3_STest {

    @Test
    public void testGetCopyOfPartList() {
        // Arrange: create an ElementPath and populate it with known parts
        ElementPath elementPath = new ElementPath();
        elementPath.add("first");
        elementPath.add("second");
        elementPath.add("third");

        // Act: obtain a copy of the part list
        List<String> copy = elementPath.getCopyOfPartList();

        // Assert: the copy contains the same elements in the same order
        assertEquals("Copy should contain three elements", 3, copy.size());
        assertEquals("first", copy.get(0));
        assertEquals("second", copy.get(1));
        assertEquals("third", copy.get(2));

        // Assert: the copy is a different object from the internal list
        assertNotSame("Returned list must be a new instance", copy, elementPath.getCopyOfPartList());

        // Act: modify the returned list
        copy.add("fourth");

        // Assert: modifications to the copy must not affect the original ElementPath
        List<String> afterModification = elementPath.getCopyOfPartList();
        assertEquals("Original ElementPath should still have three elements", 3, afterModification.size());
        assertFalse("Original list should not contain the newly added element",
                afterModification.contains("fourth"));
    }
}
