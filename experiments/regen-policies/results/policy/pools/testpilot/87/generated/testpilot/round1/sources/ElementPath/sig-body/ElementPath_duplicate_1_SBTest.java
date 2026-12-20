package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.List;

public class ElementPath_duplicate_1_SBTest {

    @Test
    public void testDuplicate() throws Exception {
        // Create an original ElementPath and populate its internal partList via reflection
        ElementPath original = new ElementPath();

        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> originalParts = (List<String>) partListField.get(original);
        originalParts.add("first");
        originalParts.add("second");

        // Invoke duplicate()
        ElementPath duplicate = original.duplicate();

        // Verify that a new instance is returned
        assertNotSame("duplicate should be a different instance", original, duplicate);

        // Retrieve the partList from the duplicate
        @SuppressWarnings("unchecked")
        List<String> duplicateParts = (List<String>) partListField.get(duplicate);

        // The contents must be equal but the list objects must be distinct
        assertEquals("duplicate should contain the same number of parts", originalParts.size(), duplicateParts.size());
        assertThat(duplicateParts, Matchers.contains("first", "second"));
        assertNotSame("partList inside duplicate must be a different list object", originalParts, duplicateParts);

        // Mutate the original and ensure the duplicate remains unchanged
        originalParts.add("third");
        assertEquals("original partList should now have three elements", 3, originalParts.size());
        assertEquals("duplicate partList should still have two elements", 2, duplicateParts.size());
    }
}
