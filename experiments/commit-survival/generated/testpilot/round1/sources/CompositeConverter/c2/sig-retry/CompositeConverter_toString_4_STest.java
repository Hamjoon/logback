package ch.qos.logback.core.pattern;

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
     * contains the concrete class name and the converter name that would be set
     * via {@link ch.qos.logback.core.pattern.Converter#setName(String)}.
     *
     * <p>The {@code setName} method is not available in the version of Logback
     * used for this kata, so the test supplies the name by overriding
     * {@code getName()} in an anonymous subclass.</p>
     */
    @Test
    public void testToString() {
        // Distinctive name for the converter.
        final String converterName = "myTestConverter";

        // Create a concrete instance of CompositeConverter via an anonymous subclass.
        CompositeConverter<Object> converter = new CompositeConverter<Object>() {
            @Override
            protected String transform(Object event, String in) {
                // No transformation needed for this test.
                return in;
            }

            // Override getName() to simulate a name that would have been set via setName().
            @Override
            public String getName() {
                return converterName;
            }
        };

        // Obtain the string representation.
        String result = converter.toString();

        // The expected format (as per Logback's implementation) is:
        //   <concrete class name>[<converter name>]
        // Verify that both parts appear in the result.
        assertThat("toString should contain the concrete class name",
                result, Matchers.containsString(converter.getClass().getName()));
        assertThat("toString should contain the converter name set via getName()",
                result, Matchers.containsString(converterName));
    }
}
