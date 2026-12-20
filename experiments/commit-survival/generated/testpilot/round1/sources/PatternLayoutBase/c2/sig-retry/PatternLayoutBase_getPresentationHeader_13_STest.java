package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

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

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // Return an empty map – the concrete implementation does not need any converters for this test.
            return Collections.emptyMap();
        }
    }

    @Test
    public void testGetPresentationHeader() throws Exception {
        DummyPatternLayout layout = new DummyPatternLayout();

        // Before any manipulation the header should be null.
        assertNull("Presentation header should be null before start or manual setting",
                layout.getPresentationHeader());

        // Set a pattern and enable the flag that makes the pattern act as the presentation header.
        layout.setPattern("MY_HEADER");
        layout.setOutputPatternAsHeader(true);

        // The getter must now return the injected value.
        assertEquals("MY_HEADER", layout.getPresentationHeader());
    }
}
