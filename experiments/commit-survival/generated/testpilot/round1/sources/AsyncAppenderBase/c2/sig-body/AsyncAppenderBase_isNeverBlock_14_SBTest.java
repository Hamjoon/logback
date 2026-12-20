package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link AsyncAppenderBase#isNeverBlock()}.
 */
public class AsyncAppenderBase_isNeverBlock_14_SBTest {

    /**
     * Minimal concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it and exercise the {@code neverBlock} property.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need a concrete class for testing the getter/setter.
        }
    }

    @Test
    public void testIsNeverBlock() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // By default the flag should be false (the default value in AsyncAppenderBase).
        assertFalse("Default neverBlock should be false", appender.isNeverBlock());

        // Enable never‑block mode and verify the getter reflects the change.
        appender.setNeverBlock(true);
        assertTrue("neverBlock should be true after setNeverBlock(true)", appender.isNeverBlock());

        // Disable never‑block mode again and verify.
        appender.setNeverBlock(false);
        assertFalse("neverBlock should be false after setNeverBlock(false)", appender.isNeverBlock());
    }
}
