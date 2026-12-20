package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@code addStatusEvent(Status)} method of
 * {@link OnPrintStreamStatusListenerBase}.
 *
 * The test creates a concrete subclass of the abstract base class,
 * redirects its output to a {@link ByteArrayOutputStream}, adds a
 * {@link InfoStatus} and verifies that the message is written to the
 * stream.
 */
public class OnPrintStreamStatusListenerBase_addStatusEvent_1_STest {

    /**
     * Minimal concrete implementation of {@link OnPrintStreamStatusListenerBase}
     * required for testing. All lifecycle methods are no‑ops because the
     * behaviour under test does not depend on them.
     */
    private static class DummyListener extends OnPrintStreamStatusListenerBase implements LifeCycle {

        private final PrintStream printStream;

        DummyListener(PrintStream ps) {
            this.printStream = ps;
        }

        @Override
        public PrintStream getPrintStream() {
            return printStream;
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return true;
        }
    }

    @Test
    public void testAddStatusEvent() throws Exception {
        // Capture the output of the listener
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos, true, StandardCharsets.UTF_8.name());

        // Create the listener that writes to our PrintStream
        DummyListener listener = new DummyListener(ps);

        // Create a simple status with a known message
        String expectedMessage = "JUnit test message";
        InfoStatus status = new InfoStatus(expectedMessage, listener);

        // Invoke the method under test
        listener.addStatusEvent(status);

        // Flush to make sure everything is written
        ps.flush();

        // Convert captured bytes to a string
        String output = baos.toString(StandardCharsets.UTF_8.name());

        // Verify that the output contains the status message
        assertThat(output, Matchers.containsString(expectedMessage));

        // The implementation prints a line separator after the message;
        // ensure that at least one line separator is present.
        assertTrue("Output should contain a line separator", output.contains(System.lineSeparator()));
    }
}
