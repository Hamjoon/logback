package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class HTMLLayoutBase_start_5_SBTest {

    /**
     * Tests that {@link HTMLLayoutBase#start()} correctly starts the layout when the pattern
     * is valid and does **not** start it (and records an error) when the pattern is invalid.
     */
    @Test
    public void testStart() {
        // ----- valid pattern -------------------------------------------------
        TestHTMLLayout validLayout = new TestHTMLLayout();
        validLayout.setPattern("%msg");          // a simple, valid pattern
        validLayout.start();

        // the layout should be marked as started and no errors should be recorded
        assertTrue("Layout should be started for a valid pattern", validLayout.isStarted());
        assertEquals("No errors should be recorded for a valid pattern", 0, validLayout.getErrorCount());

        // ----- invalid pattern ------------------------------------------------
        TestHTMLLayout invalidLayout = new TestHTMLLayout();
        invalidLayout.setPattern("%invalid{");   // malformed pattern that triggers ScanException
        invalidLayout.start();

        // the layout must NOT be started and an error must be recorded
        assertFalse("Layout must NOT be started for an invalid pattern", invalidLayout.isStarted());
        assertEquals("Exactly one error should be recorded for the invalid pattern",
                1, invalidLayout.getErrorCount());
    }

    /**
     * Minimal concrete subclass of {@link HTMLLayoutBase} exposing the protected
     * {@code pattern} field and the {@code isStarted()} method for testing.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        /** Allows the test to set the pattern directly. */
        public void setPattern(String pattern) {
            this.pattern = pattern;
        }

        /** Exposes the protected {@code started} flag via the public API. */
        @Override
        public boolean isStarted() {
            return super.isStarted();
        }

        /** Exposes the error count from {@link LayoutBase}. */
        public int getErrorCount() {
            return super.getErrorCount();
        }

        /** Required abstract method – we do not need any converters for this test. */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }
    }
}
