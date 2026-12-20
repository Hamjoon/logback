package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests the {@code setPrefix(String)} method of {@link OnPrintStreamStatusListenerBase}.
 */
public class OnPrintStreamStatusListenerBase_setPrefix_4_STest {

    /**
     * Minimal concrete implementation of {@link OnPrintStreamStatusListenerBase}
     * that supplies a {@link PrintStream} and exposes a setter for it.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private PrintStream printStream;

        /** Provide the stream required by the abstract base class. */
        @Override
        protected PrintStream getPrintStream() {
            return printStream;
        }

        /** Allows the test to inject its own {@link PrintStream}. */
        public void setPrintStream(PrintStream ps) {
            this.printStream = ps;
        }
    }

    @Test
    public void testSetPrefix() {
        // Arrange: capture printed output in a byte array.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        TestListener listener = new TestListener();

        // Inject the custom PrintStream into the listener.
        listener.setPrintStream(ps);

        // Set a distinctive prefix.
        String prefix = "TEST-PREFIX: ";
        listener.setPrefix(prefix);

        // Start the listener so it will accept status events.
        ((LifeCycle) listener).start();

        // Act: fire a simple status event.
        Status status = new InfoStatus("hello world", listener);
        listener.addStatusEvent(status);
        // Ensure everything is flushed.
        ps.flush();

        // Assert: the captured output must contain the prefix followed by the message.
        String output = baos.toString();
        assertTrue("Output should contain the configured prefix", output.contains(prefix));
        assertTrue("Output should contain the original message", output.contains("hello world"));
    }
}
