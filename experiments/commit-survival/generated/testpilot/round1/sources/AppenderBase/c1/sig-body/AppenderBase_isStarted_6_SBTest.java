package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_isStarted_6_SBTest {

    @Test
    public void testIsStarted() {
        // Concrete AppenderBase implementation for testing
        class TestAppender extends AppenderBase<Object> {
            @Override
            protected void append(Object eventObject) {
                // No-op – not needed for this test
            }
        }

        TestAppender appender = new TestAppender();

        // Before start() the appender must report not started
        assertFalse("Appender should be not started before start()", appender.isStarted());

        // After start() it should report started
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // After stop() it should report not started again
        appender.stop();
        assertFalse("Appender should be not started after stop()", appender.isStarted());
    }
}
