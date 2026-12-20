package ch.qos.logback.core.read;

import ch.qos.logback.core.read.CyclicBufferAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class CyclicBufferAppender_stop_2_SBTest {

    @Test
    public void testStop() {
        // Create the appender and verify its initial state
        CyclicBufferAppender appender = new CyclicBufferAppender();
        assertNull("Cyclic buffer should be null before start()", appender.cb);
        assertFalse("Appender should not be started before start()", appender.isStarted());

        // Start the appender – this should allocate the cyclic buffer and mark it as started
        appender.start();
        assertNotNull("Cyclic buffer should be created after start()", appender.cb);
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Invoke stop() – the method under test
        appender.stop();

        // After stop, the cyclic buffer must be cleared and the appender must be marked as stopped
        assertNull("Cyclic buffer should be cleared after stop()", appender.cb);
        assertFalse("Appender should be stopped after stop()", appender.isStarted());
    }
}
