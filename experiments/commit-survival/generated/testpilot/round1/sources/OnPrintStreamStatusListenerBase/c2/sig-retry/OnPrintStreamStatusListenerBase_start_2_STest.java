package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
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
        TestListener defaultListener = new TestListener();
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
     * Helper to obtain the private {@code outputStream} field via reflection.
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
     * Concrete subclass exposing the protected {@code outputStream}
     * field for test purposes and providing a concrete implementation of
     * {@link OnPrintStreamStatusListenerBase#getPrintStream()}.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {

        /**
         * The default stream used by the base class when {@code outputStream}
         * is {@code null}.  For the purpose of this test we return {@link System#err}.
         */
        @Override
        protected PrintStream getPrintStream() {
            return System.err;
        }

        /**
         * Sets the internal {@code outputStream} field via reflection.
         *
         * @param ps the {@link PrintStream} to install
         */
        void setOutputStream(PrintStream ps) {
            try {
                java.lang.reflect.Field f = OnPrintStreamStatusListenerBase.class.getDeclaredField("outputStream");
                f.setAccessible(true);
                f.set(this, ps);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Retrieves the current value of the internal {@code outputStream} field via reflection.
         *
         * @return the current {@link PrintStream}
         */
        PrintStream getOutputStream() {
            try {
                java.lang.reflect.Field f = OnPrintStreamStatusListenerBase.class.getDeclaredField("outputStream");
                f.setAccessible(true);
                return (PrintStream) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}
