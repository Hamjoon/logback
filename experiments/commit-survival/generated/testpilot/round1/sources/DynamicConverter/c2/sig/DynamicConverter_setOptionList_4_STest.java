package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link DynamicConverter#setOptionList(java.util.List)}.
 */
public class DynamicConverter_setOptionList_4_STest {

    /**
     * Verify that {@code setOptionList} stores the supplied list and that the
     * same list can be retrieved via {@code getOptionList}. The test also checks
     * that a {@code null} argument is handled correctly.
     */
    @Test
    public void testSetOptionList() {
        // Create a concrete instance of the abstract DynamicConverter.
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                // No conversion needed for this test.
                return null;
            }
        };

        // 1. Normal non‑empty list
        List<String> options = Arrays.asList("opt1", "opt2", "opt3");
        converter.setOptionList(options);
        // The same reference should be returned.
        assertSame("Option list should be stored as the same instance", options, converter.getOptionList());
        // The contents should be unchanged.
        assertEquals("Option list contents should match the supplied list", options, converter.getOptionList());

        // 2. Empty list
        List<String> empty = Arrays.asList();
        converter.setOptionList(empty);
        assertSame("Empty option list should be stored as the same instance", empty, converter.getOptionList());
        assertTrue("Option list should be empty", converter.getOptionList().isEmpty());

        // 3. Null argument
        converter.setOptionList(null);
        assertNull("Option list should become null when setOptionList(null) is called", converter.getOptionList());
    }
}
