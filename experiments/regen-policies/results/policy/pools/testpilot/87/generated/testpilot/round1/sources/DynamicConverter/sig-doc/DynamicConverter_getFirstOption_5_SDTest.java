package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

public class DynamicConverter_getFirstOption_5_SDTest {

    @Test
    public void testGetFirstOption() {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // conversion logic not needed for this test
            }
        };

        // 1. No options have been set – the method should return null
        assertNull("When no options are set, getFirstOption() must return null",
                converter.getFirstOption());

        // 2. Set a list with several options – the first one should be returned
        List<String> options = new ArrayList<>();
        options.add("firstOption");
        options.add("secondOption");
        converter.setOptionList(options);
        assertEquals("When options are set, getFirstOption() must return the first element",
                "firstOption", converter.getFirstOption());

        // 3. Set an empty list – the method should again return null
        converter.setOptionList(new ArrayList<>());
        assertNull("When an empty option list is set, getFirstOption() must return null",
                converter.getFirstOption());
    }
}
