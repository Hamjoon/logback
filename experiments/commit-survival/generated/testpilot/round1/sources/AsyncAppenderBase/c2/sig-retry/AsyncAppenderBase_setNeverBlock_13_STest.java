package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

/**
 * Test class for {@link AsyncAppenderBase#setNeverBlock(boolean)}.
 */
public class AsyncAppenderBase_setNeverBlock_13_STest {

    /**
     * Minimal concrete implementation of {@link AsyncAppenderBase} for testing purposes.
     * It simply forwards the received event to any attached appenders.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // Forward the event to any attached appenders using the protected accessor.
            getAppenderAttachableImpl().appendLoopOnAppenders(eventObject);
        }
    }

    @Test
    public void testSetNeverBlock() throws Exception {
        // Create the appender instance.
        TestAsyncAppender appender = new TestAsyncAppender();

        // Verify the default value of the private 'neverBlock' field is false.
        Field neverBlockField = AsyncAppenderBase.class.getDeclaredField("neverBlock");
        neverBlockField.setAccessible(true);
        assertFalse("neverBlock should be false by default", (Boolean) neverBlockField.get(appender));

        // Invoke the method under test.
        appender.setNeverBlock(true);

        // Verify that the field has been updated to true.
        assertTrue("neverBlock should be true after setNeverBlock(true)", (Boolean) neverBlockField.get(appender));

        // Reset to false and verify again.
        appender.setNeverBlock(false);
        assertFalse("neverBlock should be false after setNeverBlock(false)", (Boolean) neverBlockField.get(appender));
    }
}
