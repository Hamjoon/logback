package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

/**
 * Tests for {@link DynamicConverter#getFirstOption()}.
 */
public class DynamicConverter_getFirstOption_5_SDTest {

    @Test
    public void testGetFirstOption() {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not used in this test
            }
        };

        // When no options have been set, the method should return null
        assertNull("First option should be null when no options are provided", converter.getFirstOption());

        // Set a list of options
        converter.setOptionList(Arrays.asList("alpha", "beta", "gamma"));

        // The first option should now be the first element of the list
        assertEquals("alpha", converter.getFirstOption());

        // Change the options to a single element list and verify again
        converter.setOptionList(Arrays.asList("single"));
        assertEquals("single", converter.getFirstOption());

        // Finally, set an empty list and verify that null is returned again
        converter.setOptionList(Arrays.asList());
        assertNull("First option should be null when an empty option list is provided", converter.getFirstOption());
    }
}
