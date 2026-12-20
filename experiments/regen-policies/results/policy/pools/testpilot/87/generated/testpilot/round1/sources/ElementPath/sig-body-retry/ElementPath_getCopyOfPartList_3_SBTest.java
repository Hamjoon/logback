package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.lang.reflect.Field;

public class ElementPath_getCopyOfPartList_3_SBTest {

    @Test
    public void testGetCopyOfPartList() throws Exception {
        // Arrange: create an ElementPath and populate it via reflection
        ElementPath path = new ElementPath();

        // The internal list that stores the parts is named "partList" in the
        // current Logback implementation. Access it reflectively so the test
        // does not depend on a specific public mutator method.
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> internalList = (List<String>) partListField.get(path);
        internalList.add("first");
        internalList.add("second");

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
