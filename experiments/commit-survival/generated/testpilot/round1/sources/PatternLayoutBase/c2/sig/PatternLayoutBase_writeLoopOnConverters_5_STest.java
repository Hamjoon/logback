package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutBase_writeLoopOnConverters_5_STest {

    /**
     * Concrete subclass that exposes the protected {@code writeLoopOnConverters}
     * method for testing.
     */
    private static class TestPatternLayout extends PatternLayoutBase<String> {
        @Override
        public String doLayout(String event) {
            // Not used in this test.
            return null;
        }

        /** Helper that simply forwards to the protected method. */
        public String writeLoop(String event) {
            return writeLoopOnConverters(event);
        }
    }

    @Test
    public void testWriteLoopOnConverters() {
        // -----------------------------------------------------------------
        // 1. Simple pattern that prints the message only.
        // -----------------------------------------------------------------
        TestPatternLayout layout1 = new TestPatternLayout();
        layout1.setContext(new ContextBase());
        layout1.setPattern("%msg");
        layout1.start();

        String result1 = layout1.writeLoop("hello world");
        assertEquals("hello world", result1);

        // -----------------------------------------------------------------
        // 2. Pattern with literal text and a line separator.
        // -----------------------------------------------------------------
        TestPatternLayout layout2 = new TestPatternLayout();
        layout2.setContext(new ContextBase());
        layout2.setPattern("prefix-%msg-%n");
        layout2.start();

        String result2 = layout2.writeLoop("test");
        String expected2 = "prefix-test-" + CoreConstants.LINE_SEPARATOR;
        assertEquals(expected2, result2);

        // -----------------------------------------------------------------
        // 3. Empty pattern should yield an empty string (no converters).
        // -----------------------------------------------------------------
        TestPatternLayout layout3 = new TestPatternLayout();
        layout3.setContext(new ContextBase());
        layout3.setPattern("");
        layout3.start();

        String result3 = layout3.writeLoop("anything");
        assertEquals("", result3);
    }
}
