package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.LifeCycle;
import java.io.PrintStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_stop_7_STest {

    /**
     * Concrete subclass that simply returns the {@link PrintStream} supplied via the
     * constructor. This allows us to exercise the protected {@code getPrintStream()}
     * method of {@link OnPrintStreamStatusListenerBase}.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private final PrintStream ps;

        TestListener(PrintStream ps) {
            this.ps = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return ps;
        }
    }

    @Test
    public void testStop() {
        // Arrange – use a real PrintStream (System.out) because the flush behaviour
        // of a mock PrintStream is not essential for this test.
        PrintStream realPrintStream = System.out;
        TestListener listener = new TestListener(realPrintStream);

        // Act – start the listener; this should initialise the internal output stream
        // and set the started flag.
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Act – stop the listener.
        listener.stop();

        // Assert – the started flag must be cleared.
        assertFalse("Listener should not be started after stop()", listener.isStarted());

        // No further behavioural verification is required. The purpose of this test
        // is to ensure that the LifeCycle contract (started → stopped) is honoured.
    }
}
