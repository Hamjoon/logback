package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;
import java.util.Arrays;

/**
 * Tests for {@link DynamicConverter#getOptionList()}.
 */
public class DynamicConverter_getOptionList_6_STest {

    /**
     * Verifies that {@code getOptionList()} returns the list that was set via
     * {@code setOptionList(List)} and that it is {@code null} before any list
     * is assigned.
     */
    @Test
    public void testGetOptionList() {
        // Create a concrete instance of the abstract DynamicConverter
        TestConverter converter = new TestConverter();

        // Initially the option list should be null
        assertNull("Option list should be null before being set", converter.getOptionList());

        // Prepare a sample option list
        List<String> expected = Arrays.asList("firstOption", "secondOption");

        // Set the option list using the public setter defined in the superclass
        converter.setOptionList(expected);

        // The getter should return the exact same list instance
        assertSame("Getter should return the same list instance that was set", expected, converter.getOptionList());

        // Additionally verify the contents using Hamcrest matchers
        assertThat("Getter should return a list containing the expected elements in order",
                converter.getOptionList(), Matchers.contains("firstOption", "secondOption"));
    }

    /**
     * Minimal concrete implementation of {@link DynamicConverter} required for testing.
     */
    private static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            // No conversion logic needed for this test
            return "";
        }
    }
}
