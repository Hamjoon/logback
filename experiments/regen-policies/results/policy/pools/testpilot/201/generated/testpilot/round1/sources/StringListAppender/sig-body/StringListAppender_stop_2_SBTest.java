package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.StringListAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringListAppender_stop_2_SBTest {

    @Test
    public void testStop() {
        // Create the appender and start it so that it is in the "started" state.
        StringListAppender appender = new StringListAppender();
        appender.start();

        // Verify that the appender reports being started.
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Invoke the method under test.
        appender.stop();

        // After stop() the appender must report that it is no longer started.
        assertFalse("Appender should not be started after stop()", appender.isStarted());

        // Calling stop() a second time must be safe and leave the state unchanged.
        appender.stop();
        assertFalse("Appender should remain stopped after a second stop()", appender.isStarted());
    }
}
