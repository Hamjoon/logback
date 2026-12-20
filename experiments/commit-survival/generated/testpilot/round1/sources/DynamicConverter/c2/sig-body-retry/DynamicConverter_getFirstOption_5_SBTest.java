package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link DynamicConverter#getFirstOption()}.
 */
public class DynamicConverter_getFirstOption_5_SBTest {

    /**
     * Verifies that {@code getFirstOption()} returns {@code null} when the
     * option list is {@code null} or empty, and returns the first element
     * when the list contains values.
     */
    @Test
    public void testGetFirstOption() {
        // Create a concrete instance of DynamicConverter (type parameter is irrelevant for this test)
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            // Minimal implementation required by the abstract class
            @Override
            public String convert(Object event) {
                // This test does not depend on the conversion result
                return null;
            }
        };

        // 1. optionList == null  → should return null
        converter.setOptionList(null);
        assertNull("Expected null when option list is null", converter.getFirstOption());

        // 2. optionList is empty → should return null
        converter.setOptionList(Collections.emptyList());
        assertNull("Expected null when option list is empty", converter.getFirstOption());

        // 3. optionList has elements → should return the first element
        List<String> options = new ArrayList<>();
        options.add("firstOption");
        options.add("secondOption");
        converter.setOptionList(options);
        assertEquals("Expected the first option to be returned", "firstOption", converter.getFirstOption());

        // Ensure that changes to the original list after setting do not affect the stored list
        options.add("thirdOption");
        assertEquals("First option should remain unchanged after external list modification",
                "firstOption", converter.getFirstOption());
    }
}
