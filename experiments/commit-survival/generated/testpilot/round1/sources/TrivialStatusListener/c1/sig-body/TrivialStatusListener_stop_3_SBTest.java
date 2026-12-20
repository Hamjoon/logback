package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TrivialStatusListener;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrivialStatusListener_stop_3_SBTest {

    @Test
    public void testStop() {
        // Arrange: create the listener and start it so that the internal flag is true
        TrivialStatusListener listener = new TrivialStatusListener();
        assertTrue("Listener should be a LifeCycle", listener instanceof LifeCycle);
        ((LifeCycle) listener).start();
        assertTrue("Listener must be started after start()", ((LifeCycle) listener).isStarted());

        // Act: stop the listener
        listener.stop();

        // Assert: the listener reports it is no longer started
        assertFalse("Listener must report not started after stop()", ((LifeCycle) listener).isStarted());
    }
}
