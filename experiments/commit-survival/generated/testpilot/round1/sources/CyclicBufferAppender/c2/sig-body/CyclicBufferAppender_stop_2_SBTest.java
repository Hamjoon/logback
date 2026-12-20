package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_stop_2_SBTest {

    @Test
    public void testStop() {
        // Create an appender instance and configure it
        CyclicBufferAppender<String> appender = new CyclicBufferAppender<>();
        appender.setMaxSize(5); // any positive size

        // Start the appender – this should allocate the cyclic buffer
        appender.start();

        // Verify that the buffer has been created and the appender is started
        assertNotNull("CyclicBuffer should be initialized after start()", appender.cb);
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Invoke the method under test
        appender.stop();

        // After stop(), the buffer must be cleared and the appender must be stopped
        assertNull("CyclicBuffer should be cleared (null) after stop()", appender.cb);
        assertFalse("Appender should no longer be started after stop()", appender.isStarted());
    }
}
