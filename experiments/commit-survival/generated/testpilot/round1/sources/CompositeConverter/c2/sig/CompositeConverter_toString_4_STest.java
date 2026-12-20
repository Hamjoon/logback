package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CompositeConverter#toString()}.
 */
public class CompositeConverter_toString_4_STest {

    /**
     * Verifies that {@code CompositeConverter#toString()} returns a string that
     * contains the concrete class name and the converter name that was set via
     * {@link ch.qos.logback.core.pattern.Converter#setName(String)}.
     */
    @Test
    public void testToString() {
        // Create a concrete instance of CompositeConverter via an anonymous subclass.
        CompositeConverter<Object> converter = new CompositeConverter<Object>() {
            @Override
            protected String transform(Object event, String in) {
                // No transformation needed for this test.
                return in;
            }
        };

        // Set a distinctive name for the converter.
        String converterName = "myTestConverter";
        converter.setName(converterName);

        // Obtain the string representation.
        String result = converter.toString();

        // The expected format (as per Logback's implementation) is:
        //   <concrete class name>[<converter name>]
        // Verify that both parts appear in the result.
        assertThat("toString should contain the concrete class name",
                result, Matchers.containsString(converter.getClass().getName()));
        assertThat("toString should contain the converter name set via setName",
                result, Matchers.containsString(converterName));
    }
}
