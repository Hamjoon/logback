package ch.qos.logback.core.pattern;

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
        // Create a concrete instance of the abstract DynamicConverter.
        // The convert method is not used in this test, so we can safely return null.
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null;
            }
        };

        // 1. When optionList is null (the default), getFirstOption should return null
        assertNull("Expected null when optionList is null", converter.getFirstOption());

        // 2. When optionList is an empty list, getFirstOption should also return null
        converter.setOptionList(Collections.emptyList());
        assertNull("Expected null when optionList is empty", converter.getFirstOption());

        // 3. When optionList contains elements, getFirstOption should return the first element
        List<String> options = Arrays.asList("firstOption", "secondOption");
        converter.setOptionList(options);
        assertEquals("Expected the first element of optionList", "firstOption", converter.getFirstOption());
    }
}
