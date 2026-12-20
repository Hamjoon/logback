package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TrivialStatusListener;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrivialStatusListener_start_2_STest {

    @Test
    public void testStart() {
        // Arrange: create a fresh listener
        TrivialStatusListener listener = new TrivialStatusListener();

        // Pre‑condition: the listener must not be started yet
        assertFalse("Listener should be stopped before start()", listener.isStarted());

        // Act: start the listener
        listener.start();

        // Assert: the listener reports it is started
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Act again: calling start a second time should be a no‑op and keep the state true
        listener.start();

        // Assert: still started
        assertTrue("Listener should remain started after a second start()", listener.isStarted());
    }
}
