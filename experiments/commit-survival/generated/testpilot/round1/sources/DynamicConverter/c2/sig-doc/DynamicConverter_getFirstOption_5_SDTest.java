package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

public class DynamicConverter_getFirstOption_5_SDTest {

    @Test
    public void testGetFirstOption() {
        // 1. No options set – should return null
        DynamicConverter<Object> noOptions = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null;
            }
        };
        assertNull("First option should be null when no options are set", noOptions.getFirstOption());

        // 2. Empty option list – should also return null
        DynamicConverter<Object> emptyOptions = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null;
            }
        };
        emptyOptions.setOptionList(Collections.emptyList());
        assertNull("First option should be null when option list is empty", emptyOptions.getFirstOption());

        // 3. Non‑empty option list – should return the first element
        DynamicConverter<Object> withOptions = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null;
            }
        };
        List<String> opts = Arrays.asList("alpha", "beta", "gamma");
        withOptions.setOptionList(opts);
        assertEquals("First option should be the first element of the list", "alpha", withOptions.getFirstOption());
    }
}
