package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ElementPath#getCopyOfPartList()}.
 *
 * The original test used {@code ElementPath.add(String)} which no longer exists
 * in recent versions of Logback.  To keep the test independent of the internal
 * API we populate the internal list via reflection.  This guarantees that the
 * test works with any Logback version that provides the {@code getCopyOfPartList()}
 * method while still exercising the contract that the returned list is a copy.
 */
public class ElementPath_getCopyOfPartList_3_STest {

    @Test
    public void testGetCopyOfPartList() throws Exception {
        // Arrange: create an ElementPath and inject a populated internal list
        ElementPath elementPath = new ElementPath();

        // The internal list field name in Logback is "partList".  If the
        // implementation changes, the test will fail with a clear message.
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);

        List<String> internalList = new ArrayList<>();
        internalList.add("first");
        internalList.add("second");
        internalList.add("third");
        partListField.set(elementPath, internalList);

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
