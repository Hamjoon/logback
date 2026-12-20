package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link DynamicConverter#getFirstOption()}.
 */
public class DynamicConverter_getFirstOption_5_STest {

    /**
     * Concrete subclass of {@link DynamicConverter} exposing a way to set the
     * protected {@code optionList} field for testing purposes.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not needed for this test
        }

        /** Allows the test to inject an option list. */
        public void setOptions(List<String> opts) {
            this.optionList = opts;
        }
    }

    @Test
    public void testGetFirstOption() {
        TestDynamicConverter converter = new TestDynamicConverter();

        // 1. No options set – should return null
        assertNull("Expected null when option list is never set", converter.getFirstOption());

        // 2. Empty option list – should return null
        converter.setOptions(Collections.emptyList());
        assertNull("Expected null for an empty option list", converter.getFirstOption());

        // 3. Single option – should return that option
        converter.setOptions(Arrays.asList("onlyOption"));
        assertEquals("onlyOption", converter.getFirstOption());

        // 4. Multiple options – should return the first one
        converter.setOptions(Arrays.asList("firstOption", "secondOption", "thirdOption"));
        assertEquals("firstOption", converter.getFirstOption());
    }
}
