package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_stop_7_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code isStarted} flag
     * via a public accessor. This allows us to verify the effect of {@code stop()}.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        boolean isStarted() {
            return super.isStarted;
        }
    }

    @Test
    public void testStop() {
        // Arrange: create the listener and start it so that isStarted == true
        TestListener listener = new TestListener();
        listener.start();                     // LifeCycle.start() sets isStarted = true
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Act: stop the listener
        listener.stop();                      // should set isStarted = false

        // Assert: the internal flag is cleared
        assertFalse("Listener should not be started after stop()", listener.isStarted());
    }
}
