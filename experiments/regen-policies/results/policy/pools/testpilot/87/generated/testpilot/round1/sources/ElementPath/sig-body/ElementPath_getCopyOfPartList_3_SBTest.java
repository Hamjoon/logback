package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

public class ElementPath_getCopyOfPartList_3_SBTest {

    @Test
    public void testGetCopyOfPartList() {
        // Arrange: create an ElementPath and populate it
        ElementPath path = new ElementPath();
        path.add("first");
        path.add("second");

        // Act: obtain a copy of the internal part list
        List<String> copy = path.getCopyOfPartList();

        // Assert: the copy reflects the current state
        assertEquals(2, copy.size());
        assertEquals("first", copy.get(0));
        assertEquals("second", copy.get(1));

        // Modify the returned list
        copy.add("third");

        // Verify that the internal list inside ElementPath has not changed
        List<String> afterModification = path.getCopyOfPartList();
        assertEquals(2, afterModification.size());
        assertFalse(afterModification.contains("third"));
    }
}
