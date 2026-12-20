package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_isStarted_6_STest {

    // Simple concrete appender for testing purposes
    private static class TestAppender extends AppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }
    }

    @Test
    public void testIsStarted() {
        TestAppender appender = new TestAppender();

        // 1. Before any lifecycle call the appender must not be started
        assertFalse("Appender should be not started initially", appender.isStarted());

        // 2. Provide a context and start the appender – it should become started
        appender.setContext(new ContextBase());
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // 3. Stopping the appender must reset the started flag
        appender.stop();
        assertFalse("Appender should be not started after stop()", appender.isStarted());
    }
}
