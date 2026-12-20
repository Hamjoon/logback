package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link ElementPath#duplicate()}.
 */
public class ElementPath_duplicate_1_SBTest {

    @Test
    public void testDuplicate() throws Exception {
        // create an original ElementPath and populate it
        ElementPath original = new ElementPath();
        // the public API of ElementPath provides an add(String) method
        original.add("configuration");
        original.add("appender");
        original.add("file");

        // invoke duplicate()
        ElementPath copy = original.duplicate();

        // the duplicate must be a different instance
        assertNotSame("duplicate() should return a new instance", original, copy);

        // access the internal partList field via reflection
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> originalList = (List<String>) partListField.get(original);
        @SuppressWarnings("unchecked")
        List<String> copyList = (List<String>) partListField.get(copy);

        // the content of the lists must be equal
        assertEquals("duplicate() must copy all parts", originalList, copyList);
        // but the lists themselves must be distinct objects
        assertNotSame("internal list must be a new list", originalList, copyList);

        // mutating the original must not affect the copy
        originalList.add("new-part");
        assertFalse("copy must not reflect changes made to the original after duplication",
                copyList.contains("new-part"));
    }
}
