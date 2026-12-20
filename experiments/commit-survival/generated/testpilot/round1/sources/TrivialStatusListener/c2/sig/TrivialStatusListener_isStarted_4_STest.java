package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TrivialStatusListener;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrivialStatusListener_isStarted_4_STest {

    @Test
    public void testIsStarted() {
        // Create a new listener – it should not be started yet.
        TrivialStatusListener listener = new TrivialStatusListener();
        assertFalse("Listener should be stopped initially", listener.isStarted());

        // Start the listener and verify the flag changes to true.
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Stop the listener and verify the flag returns to false.
        listener.stop();
        assertFalse("Listener should be stopped after stop()", listener.isStarted());
    }
}
