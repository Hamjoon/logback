package ch.qos.logback.core.pattern;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link PatternLayoutBase#getPresentationHeader()}.
 */
public class PatternLayoutBase_getPresentationHeader_13_STest {

    /**
     * Verifies that {@code getPresentationHeader()} returns {@code null}
     * by default and returns the value that is stored in the protected
     * {@code outputPatternAsHeader} field after it is set (simulating the
     * behaviour of {@code PatternLayoutBase} after a successful start).
     */
    @Test
    public void testGetPresentationHeader() throws Exception {
        // Arrange: create a concrete instance of the abstract class.
        DummyPatternLayout layout = new DummyPatternLayout();
        layout.setContext(new ContextBase());

        // By default no header has been set.
        assertNull("Presentation header should be null before start", layout.getPresentationHeader());

        // Simulate the internal state that would be populated by start().
        Field headerField = PatternLayoutBase.class.getDeclaredField("outputPatternAsHeader");
        headerField.setAccessible(true);
        String expectedHeader = "=== LOG HEADER ===";
        headerField.set(layout, expectedHeader);

        // Act & Assert: the getter must now return the value we injected.
        assertEquals("Presentation header should reflect the injected value",
                     expectedHeader, layout.getPresentationHeader());
    }

    /**
     * Minimal concrete subclass of {@link PatternLayoutBase} required for testing.
     */
    private static class DummyPatternLayout extends PatternLayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // No actual layout needed for this test.
            return "";
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // Return an empty, immutable map – sufficient for the test.
            return Collections.emptyMap();
        }
    }
}
