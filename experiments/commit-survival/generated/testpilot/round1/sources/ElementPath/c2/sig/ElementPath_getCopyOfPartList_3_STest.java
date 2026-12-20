package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Tests for {@link ElementPath#getCopyOfPartList()}.
 */
public class ElementPath_getCopyOfPartList_3_STest {

    @Test
    public void testGetCopyOfPartList() {
        // Arrange: create an ElementPath and populate it with parts
        ElementPath elementPath = new ElementPath();
        elementPath.add("first");
        elementPath.add("second");
        elementPath.add("third");

        // Act: obtain a copy of the internal part list
        List<String> copy1 = elementPath.getCopyOfPartList();

        // Assert: the copy reflects the current state
        assertEquals("Copy should contain three elements", 3, copy1.size());
        assertEquals("first", copy1.get(0));
        assertEquals("second", copy1.get(1));
        assertEquals("third", copy1.get(2));

        // Assert: the returned list is a new instance each call
        List<String> copy2 = elementPath.getCopyOfPartList();
        assertNotSame("Each call should return a new list instance", copy1, copy2);

        // Act: modify the first copy
        copy1.add("extra");

        // Assert: modifications to the copy must not affect the ElementPath's internal list
        List<String> afterModification = elementPath.getCopyOfPartList();
        assertEquals("Internal list size should remain unchanged", 3, afterModification.size());
        assertFalse("Modified copy should not be reflected in the original list",
                afterModification.contains("extra"));
    }
}
