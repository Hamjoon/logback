package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TrivialStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrivialStatusListener_stop_3_SBTest {

    @Test
    public void testStop() {
        // Arrange: create a listener and start it so that the internal
        // "started" flag is true before we invoke stop().
        TrivialStatusListener listener = new TrivialStatusListener();
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Act: stop the listener.
        listener.stop();

        // Assert: the internal started flag must now be false.
        assertFalse("Listener should not be started after stop()", listener.isStarted());
    }
}
