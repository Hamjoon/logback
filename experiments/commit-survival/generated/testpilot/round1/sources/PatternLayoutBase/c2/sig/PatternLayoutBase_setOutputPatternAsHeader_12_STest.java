package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_setOutputPatternAsHeader_12_STest {

    /**
     * Concrete implementation of {@link PatternLayoutBase} required for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // No real formatting needed for this test.
            return "";
        }
    }

    @Test
    public void testSetOutputPatternAsHeader() {
        // -----------------------------------------------------------------
        // Scenario 1: outputPatternAsHeader left at its default value (false)
        // -----------------------------------------------------------------
        TestPatternLayout layoutDefault = new TestPatternLayout();
        Context ctx1 = new ContextBase();
        layoutDefault.setContext(ctx1);
        layoutDefault.setPattern("%msg");
        layoutDefault.start();                     // start the layout
        assertNull("Header should be null when outputPatternAsHeader is false",
                layoutDefault.getHeader());

        // ---------------------------------------------------------------
        // Scenario 2: outputPatternAsHeader explicitly set to true
        // ---------------------------------------------------------------
        TestPatternLayout layoutHeader = new TestPatternLayout();
        Context ctx2 = new ContextBase();
        layoutHeader.setContext(ctx2);
        layoutHeader.setPattern("%msg");
        layoutHeader.setOutputPatternAsHeader(true); // the method under test
        layoutHeader.start();                         // start the layout
        assertEquals("Header should equal the pattern when outputPatternAsHeader is true",
                "%msg", layoutHeader.getHeader());
    }
}
