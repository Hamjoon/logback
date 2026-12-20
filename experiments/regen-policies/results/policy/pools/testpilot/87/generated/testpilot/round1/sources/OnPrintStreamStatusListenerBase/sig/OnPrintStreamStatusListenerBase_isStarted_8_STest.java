package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import java.io.PrintStream;
import java.io.ByteArrayOutputStream;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_isStarted_8_STest {

    /**
     * Simple concrete implementation of the abstract {@link OnPrintStreamStatusListenerBase}
     * that supplies a dummy {@link PrintStream}. This allows us to exercise the
     * {@code start()}, {@code stop()} and {@code isStarted()} lifecycle methods.
     */
    private static class DummyListener extends OnPrintStreamStatusListenerBase {
        private final PrintStream ps;

        DummyListener(PrintStream ps) {
            this.ps = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return ps;
        }
    }

    @Test
    public void testIsStarted() {
        // Prepare a harmless PrintStream (writes to a byte array, never used)
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream dummyPrintStream = new PrintStream(baos);

        // Create the concrete listener
        DummyListener listener = new DummyListener(dummyPrintStream);

        // Initially the listener must not be started
        assertFalse("Listener should be not started before start()", listener.isStarted());

        // After start() it must report started
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // After stop() it must report not started again
        listener.stop();
        assertFalse("Listener should be not started after stop()", listener.isStarted());
    }
}
