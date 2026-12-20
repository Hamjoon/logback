package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TrivialStatusListener;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrivialStatusListener_stop_3_STest {

    @Test
    public void testStop() {
        // Create a new listener – it should not be started initially.
        TrivialStatusListener listener = new TrivialStatusListener();
        assertFalse("Listener should be stopped before start()", listener.isStarted());

        // Start the listener and verify the state.
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Stop the listener and verify that it reports being stopped.
        listener.stop();
        assertFalse("Listener should be stopped after stop()", listener.isStarted());

        // Stopping again must be safe and leave the listener stopped.
        listener.stop();
        assertFalse("Listener should remain stopped after a second stop()", listener.isStarted());
    }
}
