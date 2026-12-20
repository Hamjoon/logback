package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DynamicConverter_getFirstOption_5_SBDTest {

    @Test
    public void testGetFirstOption() {
        // Create a minimal concrete instance of DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not used in this test
            }
        };

        // 1. optionList is null (default state) -> should return null
        assertNull("When optionList is null, getFirstOption() must return null",
                converter.getFirstOption());

        // 2. optionList is an empty list -> should return null
        converter.setOptionList(Collections.emptyList());
        assertNull("When optionList is empty, getFirstOption() must return null",
                converter.getFirstOption());

        // 3. optionList contains several entries -> should return the first one
        List<String> options = new ArrayList<>();
        options.add("firstOption");
        options.add("secondOption");
        converter.setOptionList(options);
        assertEquals("When optionList has elements, getFirstOption() must return the first element",
                "firstOption", converter.getFirstOption());
    }
}
