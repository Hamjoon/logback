package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link AsyncAppenderBase#setNeverBlock(boolean)}.
 */
public class AsyncAppenderBase_setNeverBlock_14_SBTest {

    /**
     * Simple concrete implementation of {@link AsyncAppenderBase} for testing.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        // expose the protected field via a public getter for the test
        public boolean isNeverBlock() {
            return this.neverBlock;
        }

        @Override
        protected String buildEventObject(String eventObject) {
            // For the purpose of this test we can just return the original object.
            return eventObject;
        }

        @Override
        public void start() {
            // No‑op – we do not need any start‑up logic for this test.
        }

        @Override
        public void stop() {
            // No‑op – we do not need any shut‑down logic for this test.
        }
    }

    @Test
    public void testSetNeverBlock() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // By default the flag should be false (the default value in AsyncAppenderBase)
        assertFalse("Default neverBlock should be false", appender.isNeverBlock());

        // Set to true and verify
        appender.setNeverBlock(true);
        assertTrue("neverBlock should be true after setNeverBlock(true)", appender.isNeverBlock());

        // Set back to false and verify again
        appender.setNeverBlock(false);
        assertFalse("neverBlock should be false after setNeverBlock(false)", appender.isNeverBlock());
    }
}
