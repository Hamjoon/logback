package ch.qos.logback.core.status;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.StatusManager;
import java.io.PrintStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link OnPrintStreamStatusListenerBase#start()}.
 */
public class OnPrintStreamStatusListenerBase_start_2_STest {

    @Test
    public void testStart() {
        // Mock the StatusManager that the listener should register with.
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        // Use a real ContextBase (which implements the required Context interface)
        // and inject the mocked StatusManager.
        ContextBase context = new ContextBase();
        context.setStatusManager(mockStatusManager);

        // Create a concrete instance of the abstract base class.
        // The concrete implementation only needs to supply a PrintStream.
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected PrintStream getPrintStream() {
                // Use a harmless stream; the test does not depend on its output.
                return System.out;
            }
        };

        // Attach the context to the listener.
        listener.setContext(context);

        // Pre‑condition: the listener must not be started yet.
        assertFalse("Listener should be stopped before start()", listener.isStarted());

        // Invoke the method under test.
        listener.start();

        // Post‑condition 1: the listener reports it is started.
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Post‑condition 2: the listener registers itself with the StatusManager.
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(listener);
    }
}
