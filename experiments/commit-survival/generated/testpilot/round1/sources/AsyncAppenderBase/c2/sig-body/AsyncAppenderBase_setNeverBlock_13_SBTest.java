package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AsyncAppenderBase_setNeverBlock_13_SBTest {

    // Minimal concrete subclass of AsyncAppenderBase for testing purposes
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need a concrete instance to invoke setNeverBlock
        }
    }

    @Test
    public void testSetNeverBlock() throws Exception {
        TestAsyncAppender appender = new TestAsyncAppender();

        // Verify default value (should be false)
        Field neverBlockField = AsyncAppenderBase.class.getDeclaredField("neverBlock");
        neverBlockField.setAccessible(true);
        assertFalse("Default neverBlock should be false", (boolean) neverBlockField.get(appender));

        // Set to true and verify
        appender.setNeverBlock(true);
        assertTrue("neverBlock should be true after setNeverBlock(true)",
                (boolean) neverBlockField.get(appender));

        // Set back to false and verify
        appender.setNeverBlock(false);
        assertFalse("neverBlock should be false after setNeverBlock(false)",
                (boolean) neverBlockField.get(appender));
    }
}
