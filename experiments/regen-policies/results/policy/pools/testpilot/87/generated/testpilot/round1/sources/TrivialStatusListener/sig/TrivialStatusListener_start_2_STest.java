package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TrivialStatusListener;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrivialStatusListener_start_2_STest {

    @Test
    public void testStart() {
        // Create a new listener instance – it should not be started initially.
        TrivialStatusListener listener = new TrivialStatusListener();
        LifeCycle lc = listener;

        assertFalse("Listener should be stopped before start()", lc.isStarted());

        // Invoke start() and verify the started flag becomes true.
        listener.start();
        assertTrue("Listener should be started after start()", lc.isStarted());

        // Calling start() again must leave the listener in the started state without error.
        listener.start();
        assertTrue("Listener should remain started after a second start()", lc.isStarted());

        // Finally, stop the listener to clean up and verify the stopped state.
        listener.stop();
        assertFalse("Listener should be stopped after stop()", lc.isStarted());
    }
}
