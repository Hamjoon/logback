package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class DynamicConverter_getFirstOption_5_SBDTest {

    @Test
    public void testGetFirstOption() {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // conversion not needed for this test
            }
        };

        // 1. optionList is null -> should return null
        assertNull("Expected null when optionList is null", converter.getFirstOption());

        // 2. optionList is empty -> should return null
        converter.setOptionList(Collections.emptyList());
        assertNull("Expected null when optionList is empty", converter.getFirstOption());

        // 3. optionList has elements -> should return the first element
        List<String> opts = Arrays.asList("firstOption", "secondOption");
        converter.setOptionList(opts);
        assertEquals("Expected the first option to be returned", "firstOption", converter.getFirstOption());
    }
}
