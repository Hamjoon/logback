package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

public class DynamicConverter_getFirstOption_5_SDTest {

    @Test
    public void testGetFirstOption() {
        // Create a concrete instance of DynamicConverter via an anonymous subclass
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // conversion not needed for this test
            }
        };

        // Scenario 1: No options have been set – expect null
        assertNull("First option should be null when no options are set",
                converter.getFirstOption());

        // Scenario 2: An empty option list – still expect null
        List<String> emptyList = new ArrayList<>();
        converter.setOptionList(emptyList);
        assertNull("First option should be null when option list is empty",
                converter.getFirstOption());

        // Scenario 3: A list with multiple options – expect the first element
        List<String> options = new ArrayList<>();
        options.add("firstOption");
        options.add("secondOption");
        converter.setOptionList(options);
        assertEquals("firstOption", converter.getFirstOption());
    }
}
