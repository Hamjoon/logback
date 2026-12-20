package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.color.ConverterSupplierByClassName;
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

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link PatternLayoutBase#setPattern(String)}.
 */
public class PatternLayoutBase_setPattern_7_SBTest {

    /**
     * A minimal concrete implementation of {@link PatternLayoutBase} that simply
     * returns the pattern string as the layout result. This allows us to verify
     * that {@code setPattern} really stores the supplied value.
     */
    private static class DummyLayout extends PatternLayoutBase<Object> {

        @Override
        public void start() {
            // No compilation of the pattern is required for this test.
        }

        @Override
        public String getPattern() {
            return this.pattern;
        }

        @Override
        public String doLayout(Object event) {
            // For testing purposes we just return the raw pattern string.
            return this.pattern;
        }

        /**
         * {@link PatternLayoutBase} requires subclasses to provide a default
         * converter map. For the purpose of this test an empty map is sufficient.
         */
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            return new HashMap<>();
        }
    }

    @Test
    public void testSetPattern() {
        DummyLayout layout = new DummyLayout();

        // 1. Normal (non‑null) pattern
        String pattern = "Hello %msg World";
        layout.setPattern(pattern);
        // The getter should return exactly what we set.
        assertEquals("Pattern should be stored unchanged", pattern, layout.getPattern());
        // The layout should use the stored pattern when formatting.
        assertEquals("doLayout should return the stored pattern", pattern, layout.doLayout(new Object()));

        // 2. Null pattern – the implementation simply stores the null reference.
        layout.setPattern(null);
        assertNull("Pattern should become null after setting null", layout.getPattern());
        assertNull("doLayout should return null when pattern is null", layout.doLayout(new Object()));
    }
}
