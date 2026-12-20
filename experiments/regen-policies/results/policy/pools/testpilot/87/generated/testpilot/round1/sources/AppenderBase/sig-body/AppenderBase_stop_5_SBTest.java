package ch.qos.logback.core;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderBase_stop_5_SBTest {

    @Test
    public void testStop() {
        // Create a concrete AppenderBase instance that records whether append() is invoked
        final boolean[] appended = {false};
        AppenderBase<String> appender = new AppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                appended[0] = true;
            }
        };

        // Initially the appender is not started
        assertFalse("Appender should not be started initially", appender.isStarted());

        // Start the appender and verify it is started
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Append an event and verify that the concrete append() method is called
        appender.doAppend("first");
        assertTrue("append() should have been invoked while started", appended[0]);

        // Reset flag, stop the appender and verify it is no longer started
        appended[0] = false;
        appender.stop();
        assertFalse("Appender should not be started after stop()", appender.isStarted());

        // Attempt to append another event; append() must NOT be invoked because the appender is stopped
        appender.doAppend("second");
        assertFalse("append() must not be invoked after stop()", appended[0]);
    }
}
