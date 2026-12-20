package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link PatternLayoutBase#getPresentationHeader()}.
 */
public class PatternLayoutBase_getPresentationHeader_13_STest {

    /**
     * A minimal concrete implementation of {@link PatternLayoutBase} required for testing.
     */
    private static class DummyPatternLayout extends PatternLayoutBase<Object> {
        @Override
        protected Converter<Object> buildFormattingConverter(String pattern) {
            // No conversion needed for this test.
            return null;
        }

        @Override
        public String doLayout(Object event) {
            // Not used in this test.
            return null;
        }
    }

    @Test
    public void testGetPresentationHeader() throws Exception {
        DummyPatternLayout layout = new DummyPatternLayout();

        // Before any manipulation the header should be null.
        assertNull("Presentation header should be null before start or manual setting", layout.getPresentationHeader());

        // Use reflection to inject a known header value into the private field.
        Field headerField = PatternLayoutBase.class.getDeclaredField("outputPatternAsHeader");
        headerField.setAccessible(true);
        headerField.set(layout, "MY_HEADER");

        // The getter must now return the injected value.
        assertEquals("MY_HEADER", layout.getPresentationHeader());
    }
}
