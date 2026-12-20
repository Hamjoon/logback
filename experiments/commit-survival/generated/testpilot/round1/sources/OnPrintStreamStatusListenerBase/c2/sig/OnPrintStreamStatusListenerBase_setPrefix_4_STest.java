package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.util.StatusPrinter;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests the {@code setPrefix(String)} method of {@link OnPrintStreamStatusListenerBase}.
 */
public class OnPrintStreamStatusListenerBase_setPrefix_4_STest {

    /**
     * A minimal concrete implementation of {@link OnPrintStreamStatusListenerBase}
     * that exposes the protected {@code outputStream} field.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        // No additional behaviour needed – the base class does all the work.
    }

    @Test
    public void testSetPrefix() {
        // Arrange: capture printed output in a byte array.
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        TestListener listener = new TestListener();

        // The base class provides a setter for the stream.
        listener.setPrintStream(ps);
        // Set a distinctive prefix.
        String prefix = "TEST-PREFIX: ";
        listener.setPrefix(prefix);
        // Start the listener so it will accept status events.
        listener.start();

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
