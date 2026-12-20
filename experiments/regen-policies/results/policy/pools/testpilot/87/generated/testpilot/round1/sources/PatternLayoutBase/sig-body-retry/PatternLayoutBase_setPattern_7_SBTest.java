package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link PatternLayoutBase#setPattern(String)}.
 */
public class PatternLayoutBase_setPattern_7_SBTest {

    /**
     * Simple concrete implementation of {@link PatternLayoutBase} that
     * exposes the protected {@code pattern} field via a getter.
     */
    private static class DummyLayout extends PatternLayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // No real formatting needed for this test.
            return "";
        }

        /** Expose the protected {@code pattern} field for assertions. */
        public String getPattern() {
            return this.pattern;
        }

        /**
         * {@link PatternLayoutBase} requires subclasses to provide a map of
         * default converters. For the purpose of this test an empty map is
         * sufficient.
         */
        @Override
        public Map<String, String> getDefaultConverterMap() {
            return Collections.emptyMap();
        }
    }

    @Test
    public void testSetPattern() {
        DummyLayout layout = new DummyLayout();

        // 1. Normal non‑null pattern
        String pattern1 = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n";
        layout.setPattern(pattern1);
        assertEquals("Pattern should be stored unchanged", pattern1, layout.getPattern());

        // 2. Empty string pattern
        String pattern2 = "";
        layout.setPattern(pattern2);
        assertEquals("Empty pattern should be stored as empty string", pattern2, layout.getPattern());

        // 3. Null pattern – the implementation simply assigns the value,
        //    so we expect a null after the call.
        layout.setPattern(null);
        assertNull("Pattern should be null after setting null", layout.getPattern());
    }
}
