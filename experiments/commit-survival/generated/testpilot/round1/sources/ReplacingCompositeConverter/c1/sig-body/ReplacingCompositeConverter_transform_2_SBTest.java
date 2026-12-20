package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.ReplacingCompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

/**
 * Tests the protected {@code transform(E, String)} method of
 * {@link ReplacingCompositeConverter}. The test covers both the
 * {@code !started} branch (the input should be returned unchanged) and the
 * {@code started} branch (the configured regular‑expression replacement should be
 * applied).
 */
public class ReplacingCompositeConverter_transform_2_SBTest {

    /**
     * Concrete subclass used only for testing – the generic type is {@code Object}
     * because the implementation does not depend on the event type.
     */
    private static class TestConverter extends ReplacingCompositeConverter<Object> {
        // No additional behaviour required.
    }

    @Test
    public void testTransform() {
        // --------------------------------------------------------------------
        // 1. When the converter has not been started it must return the input
        //    unchanged.
        // --------------------------------------------------------------------
        TestConverter notStarted = new TestConverter();
        String unchangedInput = "unchanged";
        assertEquals("When not started, transform should return the original string",
                unchangedInput, notStarted.transform(null, unchangedInput));

        // --------------------------------------------------------------------
        // 2. When the converter is started it must apply the configured pattern
        //    replacement.  We replace every occurrence of the letter 'a' with 'z'.
        // --------------------------------------------------------------------
        TestConverter started = new TestConverter();
        List<String> options = Arrays.asList("a", "z"); // pattern, replacement
        started.setOptionList(options);
        started.start(); // compiles the pattern and marks the converter as started

        String original = "banana";
        String expected = "bznznz"; // all 'a' replaced by 'z'
        assertEquals("When started, transform should apply the regex replacement",
                expected, started.transform(null, original));
    }
}
