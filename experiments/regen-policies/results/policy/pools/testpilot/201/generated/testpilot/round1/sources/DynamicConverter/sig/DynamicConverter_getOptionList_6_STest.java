package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link DynamicConverter#getOptionList()}.
 */
public class DynamicConverter_getOptionList_6_STest {

    /**
     * A minimal concrete implementation of {@link DynamicConverter} so that we can
     * instantiate it and exercise the protected {@code getOptionList()} method.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not needed for this test
        }
    }

    @Test
    public void testGetOptionList() {
        // Create the converter and verify the default state (no options set)
        TestDynamicConverter converter = new TestDynamicConverter();
        assertNull("Option list should be null before any options are set", converter.getOptionList());

        // Prepare a list of options and assign it to the converter
        List<String> options = new ArrayList<>();
        options.add("first");
        options.add("second");
        converter.setOptionList(options);

        // Verify that getOptionList returns the exact same list instance
        List<String> returned = converter.getOptionList();
        assertSame("Returned list should be the same instance that was set", options, returned);
        assertThat("Returned list should contain the expected elements in order",
                returned, Matchers.contains("first", "second"));

        // Mutate the returned list and ensure the internal state reflects the change
        returned.add("third");
        assertEquals("Option list size should reflect the added element", 3, converter.getOptionList().size());
        assertEquals("The newly added element should be present", "third", converter.getOptionList().get(2));
    }
}
