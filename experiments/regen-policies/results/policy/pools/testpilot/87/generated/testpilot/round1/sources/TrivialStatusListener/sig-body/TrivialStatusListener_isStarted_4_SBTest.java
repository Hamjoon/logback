package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TrivialStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrivialStatusListener_isStarted_4_SBTest {

    @Test
    public void testIsStarted() {
        // Arrange: create a new listener (should be not started)
        TrivialStatusListener listener = new TrivialStatusListener();

        // Assert: initially isStarted() must be false
        assertFalse("Listener should not be started initially", listener.isStarted());

        // Act: start the listener
        listener.start();

        // Assert: after start, isStarted() must be true
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Act: stop the listener
        listener.stop();

        // Assert: after stop, isStarted() must be false again
        assertFalse("Listener should not be started after stop()", listener.isStarted());
    }
}
