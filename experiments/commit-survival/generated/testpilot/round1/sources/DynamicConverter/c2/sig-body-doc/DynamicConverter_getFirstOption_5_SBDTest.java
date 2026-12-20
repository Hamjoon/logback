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

        // 1. optionList is null (default state) -> should return null
        assertNull("Expected null when option list is null", converter.getFirstOption());

        // 2. optionList is an empty list -> should return null
        converter.setOptionList(Collections.emptyList());
        assertNull("Expected null when option list is empty", converter.getFirstOption());

        // 3. optionList contains several entries -> should return the first one
        List<String> options = Arrays.asList("firstOption", "secondOption", "thirdOption");
        converter.setOptionList(options);
        assertEquals("Expected the first option to be returned", "firstOption", converter.getFirstOption());
    }
}
