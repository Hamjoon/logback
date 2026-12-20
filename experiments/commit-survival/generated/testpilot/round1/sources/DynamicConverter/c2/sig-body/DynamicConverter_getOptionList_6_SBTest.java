package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link DynamicConverter#getOptionList()}.
 */
public class DynamicConverter_getOptionList_6_SBTest {

    /**
     * Simple concrete subclass that exposes a setter for the protected {@code optionList}
     * field so we can manipulate it in the test.
     */
    private static class TestConverter extends DynamicConverter<Object> {
        void setOptionList(List<String> optionList) {
            this.optionList = optionList;
        }
    }

    @Test
    public void testGetOptionList() {
        // Create the converter and verify the default (null) state.
        TestConverter converter = new TestConverter();
        assertNull("Option list should be null before being set", converter.getOptionList());

        // Prepare a sample option list and assign it via the exposed setter.
        List<String> expected = Arrays.asList("first", "second");
        converter.setOptionList(expected);

        // Retrieve the list through the protected getter and verify it matches.
        List<String> actual = converter.getOptionList();
        assertSame("Returned list should be the same instance that was set", expected, actual);
        assertEquals("Returned list should contain exactly two elements", 2, actual.size());
        assertEquals("First element should match", "first", actual.get(0));
        assertEquals("Second element should match", "second", actual.get(1));
    }
}
