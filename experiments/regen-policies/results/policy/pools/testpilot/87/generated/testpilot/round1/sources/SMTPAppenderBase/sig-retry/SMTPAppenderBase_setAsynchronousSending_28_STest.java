package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setAsynchronousSending_28_STest {

    /**
     * Minimal concrete subclass of the abstract {@link SMTPAppenderBase}.
     * Only the abstract {@code makeNewToPatternLayout} method is implemented
     * with a no‑op {@link LayoutBase} because the test does not exercise any
     * layout functionality.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for testing
        }

        @Override
        protected LayoutBase<Object> makeNewToPatternLayout(String pattern) {
            // Return a dummy layout that simply returns an empty string.
            return new LayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    return "";
                }
            };
        }
    }

    @Test
    public void testSetAsynchronousSending() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Access private fields via reflection
        Field asyncField = SMTPAppenderBase.class.getDeclaredField("asynchronousSending");
        asyncField.setAccessible(true);
        Field trackerField = SMTPAppenderBase.class.getDeclaredField("cyclicBufferTracker");
        trackerField.setAccessible(true);

        // 1. Default state: asynchronousSending should be false and tracker null
        assertFalse("Default asynchronousSending should be false", (boolean) asyncField.get(appender));
        assertNull("Default cyclicBufferTracker should be null", trackerField.get(appender));

        // 2. Enable asynchronous sending
        appender.setAsynchronousSending(true);
        assertTrue("asynchronousSending should be true after enabling", (boolean) asyncField.get(appender));
        assertNotNull("cyclicBufferTracker should be instantiated when async is true", trackerField.get(appender));

        // 3. Disable asynchronous sending again
        appender.setAsynchronousSending(false);
        assertFalse("asynchronousSending should be false after disabling", (boolean) asyncField.get(appender));
        assertNull("cyclicBufferTracker should be cleared when async is false", trackerField.get(appender));
    }
}
