package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.TrivialStatusListener;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class TrivialStatusListener_stop_3_SBTest {

    @Test
    public void testStop() {
        // Arrange: create a new listener and start it so that the internal
        // start flag is true before we invoke stop().
        TrivialStatusListener listener = new TrivialStatusListener();
        assertTrue("Listener should implement LifeCycle", listener instanceof LifeCycle);
        ((LifeCycle) listener).start();
        assertTrue("Listener must be started after start()", listener.isStarted());

        // Act: stop the listener.
        listener.stop();

        // Assert: the listener must report that it is no longer started.
        assertFalse("Listener must not be started after stop()", listener.isStarted());
    }
}
