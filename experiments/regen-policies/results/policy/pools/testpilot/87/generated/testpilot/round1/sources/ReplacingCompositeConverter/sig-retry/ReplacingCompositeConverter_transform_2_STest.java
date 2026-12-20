package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;

/**
 * Tests for {@link ReplacingCompositeConverter#transform(Object, String)}.
 */
public class ReplacingCompositeConverter_transform_2_STest {

    /**
     * Concrete subclass exposing the protected {@code transform} method.
     */
    private static class TestConverter extends ReplacingCompositeConverter<Object> {
        TestConverter(String regex, String replacement) {
            // set the fields that ReplacingCompositeConverter expects
            this.regex = regex;
            this.replacement = replacement;   // corrected field name
            // compile the pattern (the start() method does this)
            this.start();
        }

        /** Public wrapper for the protected {@code transform}. */
        String callTransform(Object event, String in) {
            return transform(event, in);
        }
    }

    @Test
    public void testTransform() {
        // Arrange: a converter that replaces "foo" with "bar"
        TestConverter converter = new TestConverter("foo", "bar");

        // Act & Assert: normal replacement
        String input = "foo123foo";
        String expected = "bar123bar";
        assertEquals("The string should be transformed according to the regex replacement",
                expected, converter.callTransform(null, input));

        // Act & Assert: null input should yield null (no NPE)
        assertNull("Transform should return null when the input string is null",
                converter.callTransform(null, null));
    }
}
