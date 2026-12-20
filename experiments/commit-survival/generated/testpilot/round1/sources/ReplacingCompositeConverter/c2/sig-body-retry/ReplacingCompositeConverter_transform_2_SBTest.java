package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.regex.Pattern;

/**
 * Tests the protected {@code transform(E, String)} method of
 * {@link ReplacingCompositeConverter}.
 */
public class ReplacingCompositeConverter_transform_2_SBTest {

    /**
     * A concrete subclass that exposes {@code transform} for testing and provides a
     * trivial {@code convert} implementation required by {@link CompositeConverter}.
     */
    private static class TestConverter extends ReplacingCompositeConverter<Object> {
        // expose the protected method
        String callTransform(Object event, String in) {
            return super.transform(event, in);
        }

        // required abstract method from Converter (must be public)
        @Override
        public String convert(Object event) {
            return event == null ? "" : event.toString();
        }
    }

    @Test
    public void testTransform() {
        TestConverter converter = new TestConverter();

        // 1. When the converter has not been started, the input must be returned unchanged.
        String untouched = "no‑change‑123";
        assertEquals("Transformer should return the original string when not started",
                untouched, converter.callTransform(new Object(), untouched));

        // 2. Simulate a started converter with a regex that replaces all digits with '#'.
        converter.pattern = Pattern.compile("\\d+");
        converter.replacement = "#";
        converter.started = true; // LifeCycleBase's protected flag

        String input = "abc123def456ghi";
        String expected = "abc#def#ghi";
        String actual = converter.callTransform(new Object(), input);

        assertEquals("Digits should be replaced by '#'", expected, actual);
    }
}
