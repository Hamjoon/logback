package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.util.InterruptUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Test class for {@link AsyncAppenderBase#setNeverBlock(boolean)}.
 */
public class AsyncAppenderBase_setNeverBlock_13_STest {

    // Minimal concrete implementation of AsyncAppenderBase for testing purposes.
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // Forward the event to any attached appenders.
            this.appendLoopOnAppenders(eventObject);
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
