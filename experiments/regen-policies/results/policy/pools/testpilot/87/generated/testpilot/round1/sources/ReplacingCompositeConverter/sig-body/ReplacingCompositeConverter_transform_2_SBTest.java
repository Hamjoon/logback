package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;

/**
 * Tests the protected {@code transform(E, String)} method of
 * {@link ReplacingCompositeConverter}. The test verifies both the
 * {@code !started} shortcut and the actual pattern‑replacement logic.
 */
public class ReplacingCompositeConverter_transform_2_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code transform} method
     * for testing and provides a minimal implementation of the abstract
     * {@code convert} method required by {@link ReplacingCompositeConverter}.
     */
    private static class TestConverter extends ReplacingCompositeConverter<Object> {
        // expose the protected method via a public wrapper
        public String callTransform(Object event, String in) {
            return super.transform(event, in);
        }

        // required abstract method – not used in this test
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    @Test
    public void testTransform() {
        // -----------------------------------------------------------------
        // 1. When the converter is NOT started it must return the input unchanged.
        // -----------------------------------------------------------------
        TestConverter converter = new TestConverter();
        String original = "sample text 123";

        // ensure the converter is in the not‑started state
        converter.started = false;
        String notStartedResult = converter.callTransform(null, original);
        assertEquals("When not started, transform should return the original string",
                     original, notStartedResult);

        // -----------------------------------------------------------------
        // 2. When the converter IS started it must apply the compiled pattern
        //    and replace all occurrences with the supplied replacement.
        // -----------------------------------------------------------------
        converter.started = true;
        converter.pattern = Pattern.compile("abc");
        converter.replacement = "XYZ";

        String input = "abc123abc";
        String expected = "XYZ123XYZ";

        String startedResult = converter.callTransform(null, input);
        assertEquals("When started, transform should replace all pattern matches",
                     expected, startedResult);
    }
}
