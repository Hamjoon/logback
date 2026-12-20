package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class DynamicConverter_getFirstOption_5_STest {

    @Test
    public void testGetFirstOption() {
        // Concrete implementation of the abstract DynamicConverter
        class TestConverter extends DynamicConverter<Object> {
            @Override
            public String convert(Object event) {
                return null; // not relevant for this test
            }
        }

        TestConverter converter = new TestConverter();

        // 1. No options have been set – should return null
        assertNull("First option should be null when no options are set", converter.getFirstOption());

        // 2. Set a non‑empty option list – should return the first element
        java.util.List<String> options = java.util.Arrays.asList("firstOption", "secondOption");
        converter.setOptionList(options);
        assertEquals("firstOption", converter.getFirstOption());

        // 3. Set an empty option list – should again return null
        converter.setOptionList(java.util.Collections.emptyList());
        assertNull("First option should be null when option list is empty", converter.getFirstOption());
    }
}
