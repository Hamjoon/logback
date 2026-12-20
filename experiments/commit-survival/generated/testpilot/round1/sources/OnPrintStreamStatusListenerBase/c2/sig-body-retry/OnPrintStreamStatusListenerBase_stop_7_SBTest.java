package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.PrintStream;
import java.io.ByteArrayOutputStream;

/**
 * Test that {@link OnPrintStreamStatusListenerBase#stop()} correctly clears the
 * started flag.
 */
public class OnPrintStreamStatusListenerBase_stop_7_SBTest {

    /**
     * Minimal concrete implementation of {@link OnPrintStreamStatusListenerBase}
     * that supplies a {@code PrintStream}.  The default {@code isStarted()}
     * implementation (inherited from {@link LifeCycle}) is public, so we can
     * use it directly in the assertions.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private final PrintStream ps = new PrintStream(new ByteArrayOutputStream());

        @Override
        protected PrintStream getPrintStream() {
            return ps;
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
