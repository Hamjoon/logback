package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.Arrays;

/**
 * Tests for {@link DynamicConverter#getOptionList()}.
 */
public class DynamicConverter_getOptionList_6_STest {

    /**
     * Verifies that {@code getOptionList()} returns the list that was set via
     * {@code setOptionList(List)} and that it is {@code null} when no list has
     * been provided.
     */
    @Test
    public void testGetOptionList() {
        // --- scenario 1: option list has been set ---
        List<String> expected = Arrays.asList("opt1", "opt2", "opt3");
        MyConverter converter = new MyConverter();
        // setOptionList is public in the super‑class Converter
        converter.setOptionList(expected);

        // The returned list should be the same instance (not a copy)
        assertSame("The option list returned should be the same instance that was set",
                expected, converter.getOptionList());

        // --- scenario 2: option list has not been set ---
        MyConverter freshConverter = new MyConverter();
        assertNull("When no option list is set, getOptionList() should return null",
                freshConverter.getOptionList());
    }

    /**
     * Minimal concrete implementation of {@link DynamicConverter} so that we
     * can instantiate it for testing. The {@code convert} method is irrelevant for
     * the {@code getOptionList} test.
     */
    private static class MyConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            // No conversion logic needed for this test.
            return null;
        }
    }
}
