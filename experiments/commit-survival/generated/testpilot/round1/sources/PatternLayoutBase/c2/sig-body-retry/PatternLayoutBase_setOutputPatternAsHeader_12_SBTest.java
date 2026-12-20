package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_setOutputPatternAsHeader_12_SBTest {

    /**
     * Minimal concrete implementation of {@link PatternLayoutBase} required for the test.
     * The only abstract method to implement is {@code getDefaultConverterMap()}.
     */
    private static class SimplePatternLayout extends PatternLayoutBase<String> {
        @Override
        public String doLayout(String event) {
            // No real formatting needed for this test – just return the raw event.
            return event;
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // Return an empty map – the test does not rely on any converters.
            return Collections.emptyMap();
        }
    }

    @Test
    public void testSetOutputPatternAsHeader() {
        // First scenario – outputPatternAsHeader = true
        SimplePatternLayout layout = new SimplePatternLayout();
        Context ctx = new ContextBase();
        layout.setContext(ctx);
        layout.setPattern("%msg");
        layout.setOutputPatternAsHeader(true);
        layout.start();

        // When the flag is true the header should be the pattern string
        assertEquals("%msg", layout.getHeader());

        layout.stop();

        // Second scenario – outputPatternAsHeader = false
        SimplePatternLayout layout2 = new SimplePatternLayout();
        layout2.setContext(new ContextBase());
        layout2.setPattern("%msg");
        layout2.setOutputPatternAsHeader(false);
        layout2.start();

        // Header must be null when the flag is false
        assertNull(layout2.getHeader());

        layout2.stop();
    }
}
