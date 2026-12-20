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
public class DynamicConverter_getFirstOption_5_SBTest {

    @Test
    public void testGetFirstOption() {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not needed for this test
            }
        };

        // 1. optionList is null -> should return null
        assertNull("When optionList is null, getFirstOption() must return null", converter.getFirstOption());

        // 2. optionList is empty -> should return null
        converter.setOptionList(Collections.emptyList());
        assertNull("When optionList is empty, getFirstOption() must return null", converter.getFirstOption());

        // 3. optionList has elements -> should return the first element
        List<String> options = Arrays.asList("firstOption", "secondOption");
        converter.setOptionList(options);
        assertEquals("When optionList has elements, getFirstOption() must return the first one",
                "firstOption", converter.getFirstOption());
    }
}
