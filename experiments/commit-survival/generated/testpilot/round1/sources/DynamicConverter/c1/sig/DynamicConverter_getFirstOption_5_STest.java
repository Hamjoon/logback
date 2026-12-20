package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class DynamicConverter_getFirstOption_5_STest {

    @Test
    public void testGetFirstOption() {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // conversion logic not needed for this test
            }
        };

        // 1. When no option list has been set, getFirstOption should return null
        assertNull("Expected null when option list is not set", converter.getFirstOption());

        // 2. When an empty option list is set, getFirstOption should still return null
        converter.setOptionList(Collections.emptyList());
        assertNull("Expected null when option list is empty", converter.getFirstOption());

        // 3. When a non‑empty option list is set, getFirstOption should return the first element
        List<String> options = Arrays.asList("firstOption", "secondOption");
        converter.setOptionList(options);
        assertEquals("Expected the first option to be returned", "firstOption", converter.getFirstOption());
    }
}
