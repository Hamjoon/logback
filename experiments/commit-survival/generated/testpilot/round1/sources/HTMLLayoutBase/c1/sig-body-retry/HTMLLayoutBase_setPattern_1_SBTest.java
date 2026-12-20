package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Map;

/**
 * Test for {@link HTMLLayoutBase#setPattern(String)}.
 */
public class HTMLLayoutBase_setPattern_1_SBTest {

    @Test
    public void testSetPattern() {
        // Arrange: create a concrete instance of HTMLLayoutBase that exposes the protected field
        HTMLLayoutBaseTestable layout = new HTMLLayoutBaseTestable();

        // Act & Assert: set a non‑null pattern and verify it is stored correctly
        String pattern = "%d{HH:mm:ss.SSS} %-5level %logger - %msg%n";
        layout.setPattern(pattern);
        assertEquals("Pattern should be stored exactly as supplied", pattern, layout.getPattern());

        // Act & Assert: set a null pattern and verify the field becomes null
        layout.setPattern(null);
        assertNull("Pattern should be null after setting null", layout.getPattern());
    }

    /**
     * Minimal concrete subclass of {@link HTMLLayoutBase} that
     * exposes the protected {@code pattern} field via a getter.
     * The {@code doLayout} method is not needed for this test,
     * so it returns {@code null}.
     *
     * The abstract {@code getDefaultConverterMap()} method is implemented
     * with an empty map because the test does not depend on any converters.
     */
    private static class HTMLLayoutBaseTestable extends HTMLLayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            return null;
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // No converters are required for this test.
            return Collections.emptyMap();
        }

        public String getPattern() {
            return this.pattern;
        }
    }
}
