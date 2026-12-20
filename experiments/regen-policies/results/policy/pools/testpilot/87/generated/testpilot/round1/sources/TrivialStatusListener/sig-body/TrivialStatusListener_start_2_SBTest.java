package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TrivialStatusListener;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrivialStatusListener_start_2_SBTest {

    @Test
    public void testStart() {
        // Arrange: create a new instance of the listener
        TrivialStatusListener listener = new TrivialStatusListener();

        // Pre‑condition: the listener should not be started yet
        assertFalse("Listener should be stopped before start() is called", listener.isStarted());

        // Act: invoke the start method
        listener.start();

        // Assert: after start() the listener must report that it is started
        assertTrue("Listener should be started after start() is called", listener.isStarted());
    }
}
