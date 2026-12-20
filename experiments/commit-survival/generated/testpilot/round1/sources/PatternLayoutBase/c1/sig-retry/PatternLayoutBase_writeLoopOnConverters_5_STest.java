package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class PatternLayoutBase_writeLoopOnConverters_5_STest {

    // Concrete subclass exposing the protected method for testing
    private static class TestPatternLayout extends PatternLayoutBase<String> {

        // expose the protected method
        public String callWriteLoopOnConverters(String event) {
            return writeLoopOnConverters(event);
        }

        // No additional converters needed – the default ones (msg, n) are sufficient
        @Override
        public String doLayout(String event) {
            // not used in this test
            return null;
        }

        // Provide the required default converter map
        @Override
        protected Map<String, String> getDefaultConverterMap() {
            Map<String, String> map = new HashMap<>();
            map.put("msg", "ch.qos.logback.core.pattern.IdentityCompositeConverter");
            map.put("n", "ch.qos.logback.core.pattern.LineSeparatorConverter");
            return map;
        }
    }

    @Test
    public void testWriteLoopOnConverters() {
        // -------------------------------------------------
        // Scenario 1: normal pattern with %msg and %n
        // -------------------------------------------------
        TestPatternLayout layout = new TestPatternLayout();
        Context ctx = new ContextBase();
        layout.setContext(ctx);
        layout.setPattern("%msg %n");
        layout.start(); // triggers parser and converter chain creation

        String result = layout.callWriteLoopOnConverters("hello");
        assertEquals("hello " + CoreConstants.LINE_SEPARATOR, result);

        // -------------------------------------------------
        // Scenario 2: empty pattern should yield empty string
        // -------------------------------------------------
        TestPatternLayout emptyLayout = new TestPatternLayout();
        emptyLayout.setContext(new ContextBase());
        emptyLayout.setPattern(""); // empty pattern
        emptyLayout.start();

        String emptyResult = emptyLayout.callWriteLoopOnConverters("any");
        assertEquals("", emptyResult);
    }
}
