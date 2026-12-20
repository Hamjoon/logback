package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_stop_7_SBTest {

    /**
     * Verify that {@code stop()} clears the {@code isStarted} flag.
     * The test creates a concrete subclass of the abstract base class,
     * starts it (so {@code isStarted} becomes {@code true}), invokes {@code stop()},
     * and then checks that the flag is {@code false}.
     */
    @Test
    public void testStop() {
        // Concrete test implementation exposing the protected isStarted flag
        class TestListener extends OnPrintStreamStatusListenerBase {
            @Override
            protected java.io.PrintStream getPrintStream() {
                // Use a dummy stream; the actual stream is irrelevant for this test
                return System.out;
            }

            // Helper to expose the protected field for assertions
            boolean isStartedPublic() {
                return isStarted;
            }
        }

        TestListener listener = new TestListener();

        // Initially the listener should not be started
        assertFalse("Listener should be stopped before start()", listener.isStartedPublic());

        // Start the listener – this should set isStarted to true
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStartedPublic());

        // Invoke stop() – the method under test
        listener.stop();

        // After stop(), the flag must be false
        assertFalse("Listener should be stopped after stop()", listener.isStartedPublic());

        // Re‑calling stop() must leave the flag false (idempotent behaviour)
        listener.stop();
        assertFalse("Listener should remain stopped after a second stop()", listener.isStartedPublic());
    }
}
