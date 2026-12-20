package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;
import java.util.ArrayList;
import java.lang.reflect.Field;

public class ElementPath_duplicate_1_SBTest {

    @Test
    public void testDuplicate() throws Exception {
        // create original ElementPath and inject a known part list via reflection
        ElementPath original = new ElementPath();

        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);

        List<String> originalParts = new ArrayList<>();
        originalParts.add("first");
        originalParts.add("second");
        partListField.set(original, originalParts);

        // invoke duplicate()
        ElementPath duplicate = original.duplicate();

        // the two objects must be distinct
        assertNotSame("duplicate should be a different instance", original, duplicate);

        // obtain the internal lists of both objects
        @SuppressWarnings("unchecked")
        List<String> dupParts = (List<String>) partListField.get(duplicate);
        @SuppressWarnings("unchecked")
        List<String> origPartsAfter = (List<String>) partListField.get(original);

        // the content of the lists must be equal at the time of duplication
        assertEquals("duplicate should contain the same parts as original", originalParts, dupParts);
        // but they must not be the same list instance (deep copy)
        assertNotSame("internal part list must be a new list", originalParts, dupParts);

        // modify the original list after duplication and verify the duplicate is unaffected
        origPartsAfter.add("third");
        assertEquals("original list should now have three elements", 3, origPartsAfter.size());
        assertEquals("duplicate list should remain unchanged", 2, dupParts.size());
        assertThat("duplicate list content should stay the same", dupParts, Matchers.contains("first", "second"));
    }
}
