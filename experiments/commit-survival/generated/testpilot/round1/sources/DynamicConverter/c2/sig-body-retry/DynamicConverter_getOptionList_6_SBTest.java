package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link DynamicConverter#getOptionList()}.
 */
public class DynamicConverter_getOptionList_6_SBTest {

    @Test
    public void testGetOptionList() {
        // Create a concrete instance of DynamicConverter by providing a dummy convert implementation.
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                // No conversion needed for this test.
                return null;
            }
        };

        // Verify the default (null) state.
        assertNull("Option list should be null before being set", converter.getOptionList());

        // Prepare a sample option list and assign it via the public setter.
        List<String> expected = Arrays.asList("first", "second");
        converter.setOptionList(expected);

        // Retrieve the list through the getter and verify it matches.
        List<String> actual = converter.getOptionList();
        assertSame("Returned list should be the same instance that was set", expected, actual);
        assertEquals("Returned list should contain exactly two elements", 2, actual.size());
        assertEquals("First element should match", "first", actual.get(0));
        assertEquals("Second element should match", "second", actual.get(1));
    }
}
