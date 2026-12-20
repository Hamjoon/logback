package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test that verifies the {@code getPattern()} / {@code setPattern(String)} contract
 * of {@link HTMLLayoutBase}.  The original test tried to use {@code HTMLLayout},
 * which does not exist in the version of Logback under test.  Instead we create a
 * minimal concrete subclass of {@code HTMLLayoutBase} that implements the
 * required abstract methods.
 */
public class HTMLLayoutBase_getPattern_2_SBTest {

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase} needed for the
     * test.  The generic type parameter is {@code Object} because the test does
     * not depend on any specific logging event type.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public String getContentType() {
            // Required by HTMLLayoutBase – any non‑null value is acceptable for the test.
            return "text/html";
        }

        @Override
        public String getHeader() {
            // Header/footer are not relevant for this test.
            return "";
        }

        @Override
        public String getFooter() {
            return "";
        }

        @Override
        public String doLayout(Object event) {
            // The layout logic is irrelevant for pattern handling.
            return "";
        }
    }

    @Test
    public void testGetPattern() {
        // Arrange: create a concrete HTMLLayoutBase implementation.
        HTMLLayoutBase<Object> layout = new TestHTMLLayout();

        // Act & Assert: the default pattern should be null.
        assertNull("Pattern should be null before it is set", layout.getPattern());

        // Set a specific pattern.
        String expectedPattern = "%d{HH:mm:ss.SSS} %-5level %logger - %msg%n";
        layout.setPattern(expectedPattern);

        // Verify that getPattern returns the value we just set.
        assertEquals("getPattern should return the pattern that was set",
                     expectedPattern, layout.getPattern());
    }
}
