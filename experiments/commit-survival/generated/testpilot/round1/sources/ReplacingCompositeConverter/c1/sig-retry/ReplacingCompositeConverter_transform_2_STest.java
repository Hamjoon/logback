package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.regex.Pattern;

/**
 * Tests the protected {@code transform(E, String)} method of
 * {@link ReplacingCompositeConverter}. The test creates a concrete
 * subclass that exposes the method, injects a compiled {@link Pattern}
 * and a replacement string via reflection and verifies that the
 * transformation behaves as expected.
 */
public class ReplacingCompositeConverter_transform_2_STest {

    /**
     * Concrete subclass that makes the protected {@code transform}
     * method publicly accessible.
     */
    private static class TestConverter extends ReplacingCompositeConverter<Object> {
        public String callTransform(String in) {
            // The first argument (event) is not used by the implementation,
            // so we can safely pass {@code null}.
            return super.transform(null, in);
        }
    }

    @Test
    public void testTransform() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create an instance of the concrete subclass.
        // -----------------------------------------------------------------
        TestConverter converter = new TestConverter();

        // -----------------------------------------------------------------
        // 2. Inject a regex pattern and a replacement string.
        //    The fields in ReplacingCompositeConverter are named
        //    "pattern" and "replacement".  They are protected in the real
        //    source, but we use reflection to be safe against any
        //    visibility changes.
        // -----------------------------------------------------------------
        Field patternField = ReplacingCompositeConverter.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(converter, Pattern.compile("foo"));

        Field replacementField = ReplacingCompositeConverter.class.getDeclaredField("replacement");
        replacementField.setAccessible(true);
        replacementField.set(converter, "bar");

        // -----------------------------------------------------------------
        // 3. Verify that the transformation replaces all occurrences.
        // -----------------------------------------------------------------
        String input = "foo123 foo xyz foo";
        String expected = "bar123 bar xyz bar";
        assertEquals("All occurrences of the pattern should be replaced",
                expected, converter.callTransform(input));

        // -----------------------------------------------------------------
        // 4. Verify the behaviour when no pattern is set (i.e. pattern == null).
        //    In this case the method should return the original string.
        // -----------------------------------------------------------------
        patternField.set(converter, null); // remove the pattern
        String unchanged = "no-replacement-here";
        assertEquals("When pattern is null the input should be returned unchanged",
                unchanged, converter.callTransform(unchanged));
    }
}
