package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TrivialStatusListener;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrivialStatusListener_start_2_SBTest {

    @Test
    public void testStart() {
        // Arrange: create a fresh listener
        TrivialStatusListener listener = new TrivialStatusListener();

        // Pre‑condition: the listener must not be started yet
        assertFalse("Listener should not be started before start()", ((LifeCycle) listener).isStarted());

        // Act: start the listener
        listener.start();

        // Post‑condition: the listener reports that it is started
        assertTrue("Listener should be started after start()", ((LifeCycle) listener).isStarted());
    }
}
