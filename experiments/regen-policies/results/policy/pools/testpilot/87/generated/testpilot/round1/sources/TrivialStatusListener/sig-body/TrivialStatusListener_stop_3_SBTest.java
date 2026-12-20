package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TrivialStatusListener;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrivialStatusListener_stop_3_SBTest {

    @Test
    public void testStop() {
        // Create the listener
        TrivialStatusListener listener = new TrivialStatusListener();

        // Initially it should not be started
        assertFalse("Listener should be stopped initially", listener.isStarted());

        // Start the listener and verify the state
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Now stop the listener and verify that the internal flag is cleared
        listener.stop();
        assertFalse("Listener should be stopped after stop()", listener.isStarted());

        // Calling stop() again should remain safe and keep the listener stopped
        listener.stop();
        assertFalse("Listener should remain stopped after a second stop()", listener.isStarted());
    }
}
