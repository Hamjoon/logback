package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AsyncAppenderBase_setNeverBlock_13_STest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it and exercise the {@code setNeverBlock} method.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the neverBlock flag handling.
        }
    }

    @Test
    public void testSetNeverBlock() throws Exception {
        TestAsyncAppender appender = new TestAsyncAppender();

        // Access the private field that stores the flag.
        Field neverBlockField = AsyncAppenderBase.class.getDeclaredField("neverBlock");
        neverBlockField.setAccessible(true);

        // By default the flag should be false.
        assertFalse("Default neverBlock should be false", (Boolean) neverBlockField.get(appender));

        // Set to true and verify.
        appender.setNeverBlock(true);
        assertTrue("neverBlock should be true after setNeverBlock(true)", (Boolean) neverBlockField.get(appender));

        // Set back to false and verify again.
        appender.setNeverBlock(false);
        assertFalse("neverBlock should be false after setNeverBlock(false)", (Boolean) neverBlockField.get(appender));
    }
}
