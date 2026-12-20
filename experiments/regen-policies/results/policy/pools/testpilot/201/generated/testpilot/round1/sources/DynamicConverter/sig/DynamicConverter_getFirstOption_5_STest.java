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

    @Test
    public void testGetFirstOption() {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // conversion not needed for this test
            }
        };

        // 1. No options set → should return null
        assertNull("First option should be null when no options are set", converter.getFirstOption());

        // 2. Set multiple options → should return the first one
        List<String> multiOpts = Arrays.asList("alpha", "beta", "gamma");
        converter.setOptionList(multiOpts);
        assertEquals("alpha", converter.getFirstOption());

        // 3. Replace with a single option → should return that option
        converter.setOptionList(Collections.singletonList("single"));
        assertEquals("single", converter.getFirstOption());

        // 4. Set an empty list → should return null again
        converter.setOptionList(Collections.emptyList());
        assertNull("First option should be null when an empty option list is set", converter.getFirstOption());
    }
}
