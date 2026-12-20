package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Unit test for {@link OnPrintStreamStatusListenerBase#stop()}.
 *
 * The test verifies that the {@code stop()} method correctly updates the
 * lifecycle state of the listener (i.e. {@code isStarted()} becomes {@code false})
 * and that invoking {@code stop()} repeatedly does not change the outcome
 * or throw an exception.
 */
public class OnPrintStreamStatusListenerBase_stop_7_STest {

    /**
     * A minimal concrete implementation of {@link OnPrintStreamStatusListenerBase}
     * required because the class is abstract.  No additional behaviour is needed
     * for the purpose of this test.
     */
    private static class ConcreteListener extends OnPrintStreamStatusListenerBase {
        // Provide a dummy PrintStream so the abstract method is satisfied.
        private final PrintStream dummyPrintStream =
                new PrintStream(new ByteArrayOutputStream());

        @Override
        protected PrintStream getPrintStream() {
            return dummyPrintStream;
        }
    }

    @Test
    public void testStop() {
        // Arrange: create a concrete listener and start it so that it is in the
        // "started" state before we invoke stop().
        ConcreteListener listener = new ConcreteListener();
        assertFalse("Listener should initially be stopped", listener.isStarted());

        // Act: start the listener.
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Act: stop the listener.
        listener.stop();

        // Assert: after stop() the listener must report not started.
        assertFalse("Listener should be stopped after stop()", listener.isStarted());

        // Act & Assert: calling stop() again must leave the state unchanged and
        // must not throw any exception.
        try {
            listener.stop();
        } catch (Exception e) {
            fail("Calling stop() a second time should not throw an exception, but got: " + e);
        }
        assertFalse("Listener should remain stopped after a second stop()", listener.isStarted());

        // Additionally, verify that the listener still implements LifeCycle correctly.
        assertTrue("Listener should be an instance of LifeCycle", listener instanceof LifeCycle);
    }
}
