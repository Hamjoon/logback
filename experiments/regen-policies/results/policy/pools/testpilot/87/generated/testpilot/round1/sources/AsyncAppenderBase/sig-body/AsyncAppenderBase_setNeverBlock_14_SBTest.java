package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AsyncAppenderBase#setNeverBlock(boolean)}.
 */
public class AsyncAppenderBase_setNeverBlock_14_SBTest {

    /**
     * Minimal concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it and inspect the {@code neverBlock} flag.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op – we are only interested in the flag handling.
        }
    }

    @Test
    public void testSetNeverBlock() throws Exception {
        TestAsyncAppender appender = new TestAsyncAppender();

        // Use reflection to obtain the (protected) neverBlock field.
        Field neverBlockField = AsyncAppenderBase.class.getDeclaredField("neverBlock");
        neverBlockField.setAccessible(true);

        // Default value should be false.
        assertFalse("neverBlock should be false by default",
                (boolean) neverBlockField.get(appender));

        // Set to true and verify.
        appender.setNeverBlock(true);
        assertTrue("neverBlock should be true after setNeverBlock(true)",
                (boolean) neverBlockField.get(appender));

        // Set back to false and verify again.
        appender.setNeverBlock(false);
        assertFalse("neverBlock should be false after setNeverBlock(false)",
                (boolean) neverBlockField.get(appender));
    }
}
