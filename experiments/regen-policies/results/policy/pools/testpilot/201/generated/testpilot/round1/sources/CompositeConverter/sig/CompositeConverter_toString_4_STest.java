package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.List;

/**
 * Test for {@link CompositeConverter#toString()}.
 */
public class CompositeConverter_toString_4_STest {

    @Test
    public void testToString() {
        // Create a concrete instance of the abstract CompositeConverter
        CompositeConverter<Object> converter = new CompositeConverter<Object>() {
            @Override
            protected String transform(Object event, String in) {
                // simple pass‑through implementation
                return in;
            }
        };

        // Supply a single option to the converter
        List<String> options = Collections.singletonList("myOption");
        converter.setOptionList(options);

        // Invoke the method under test
        String result = converter.toString();

        // Verify that the result contains the concrete class name
        assertTrue("toString should contain the class name",
                result.contains(converter.getClass().getName()));

        // Verify that the result contains the supplied option
        assertTrue("toString should contain the option value",
                result.contains("myOption"));
    }
}
