package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import java.io.PrintStream;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link OnPrintStreamStatusListenerBase#start()}.
 */
public class OnPrintStreamStatusListenerBase_start_2_STest {

    /**
     * Verifies that {@code start()} marks the listener as started and
     * correctly initialises the {@code outputStream} field:
     * <ul>
     *   <li>If the stream is {@code null} before start, it is set to {@link System#err}.</li>
     *   <li>If a custom stream is supplied beforehand, start() leaves it unchanged.</li>
     * </ul>
     */
    @Test
    public void testStart() {
        // ----- Scenario 1: default initialisation (outputStream == null) -----
        OnPrintStreamStatusListenerBase defaultListener = new OnPrintStreamStatusListenerBase();
        assertFalse("Listener should not be started before start()", defaultListener.isStarted());

        // start the listener
        defaultListener.start();

        assertTrue("Listener should be started after start()", defaultListener.isStarted());

        // outputStream should have been defaulted to System.err
        PrintStream defaultStream = getOutputStreamViaReflection(defaultListener);
        assertSame("When no stream is set, start() should default to System.err",
                System.err, defaultStream);

        // ----- Scenario 2: custom PrintStream supplied before start -----
        TestListener customListener = new TestListener();
        PrintStream mockStream = Mockito.mock(PrintStream.class);
        customListener.setOutputStream(mockStream);

        // sanity check before start
        assertSame("Custom stream must be set before start()", mockStream, customListener.getOutputStream());
        assertFalse("Listener should not be started before start()", customListener.isStarted());

        // start the listener
        customListener.start();

        assertTrue("Listener should be started after start()", customListener.isStarted());
        // the custom stream must remain unchanged
        assertSame("Start must not overwrite a pre‑set outputStream",
                mockStream, customListener.getOutputStream());
    }

    /**
     * Helper to obtain the protected {@code outputStream} field via reflection.
     */
    private static PrintStream getOutputStreamViaReflection(OnPrintStreamStatusListenerBase listener) {
        try {
            java.lang.reflect.Field f = OnPrintStreamStatusListenerBase.class.getDeclaredField("outputStream");
            f.setAccessible(true);
            return (PrintStream) f.get(listener);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Simple concrete subclass exposing the protected {@code outputStream}
     * field for test purposes.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        void setOutputStream(PrintStream ps) {
            this.outputStream = ps;
        }

        PrintStream getOutputStream() {
            return this.outputStream;
        }
    }
}
