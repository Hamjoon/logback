package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class OnConsoleStatusListenerTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream capturedOut;

    private OnConsoleStatusListener listener;

    @Before
    public void setUp() {
        // Capture System.out
        capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));

        // Create a fresh listener for each test
        listener = new OnConsoleStatusListener();
    }

    @After
    public void tearDown() {
        // Restore original System.out
        System.setOut(originalOut);
    }

    /**
     * Verify that the overridden getPrintStream() returns the current System.out.
     */
    @Test
    public void testGetPrintStreamReturnsSystemOut() {
        // The listener does not expose getPrintStream() directly, but we can
        // indirectly verify it by checking where the output goes.
        listener.start();

        Status status = new Status(Status.Level.INFO, "hello world");
        listener.addStatusEvent(status);

        String output = capturedOut.toString();
        assertTrue("Output should contain the status message", output.contains("hello world"));
    }

    /**
     * Basic lifecycle test: start → isStarted true, stop → isStarted false.
     */
    @Test
    public void testLifeCycleStartStop() {
        assertFalse("Listener should not be started initially", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        listener.stop();
        assertFalse("Listener should not be started after stop()", listener.isStarted());
    }

    /**
     * Verify that the prefix can be set and appears in the printed output.
     */
    @Test
    public void testPrefixIsPrinted() {
        String prefix = "[MyPrefix] ";
        listener.setPrefix(prefix);
        listener.start();

        Status status = new Status(Status.Level.WARN, "warning message");
        listener.addStatusEvent(status);

        String output = capturedOut.toString();
        assertTrue("Output should start with the configured prefix", output.startsWith(prefix));
        assertTrue("Output should contain the status message", output.contains("warning message"));
    }

    /**
     * Test retrospective configuration getters/setters.
     */
    @Test
    public void testRetrospectiveGetSet() {
        long retrospective = 12345L;
        listener.setRetrospective(retrospective);
        assertEquals("Retrospective value should be stored correctly", retrospective, listener.getRetrospective());
    }

    /**
     * Verify default reset‑resistant flag and ability to change it.
     */
    @Test
    public void testResetResistantFlag() {
        // Default is false (as defined in the base class)
        assertFalse("Default reset‑resistant flag should be false", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("Reset‑resistant flag should be true after setting", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("Reset‑resistant flag should be false after resetting", listener.isResetResistant());
    }

    /**
     * Edge case: add a null Status – the listener should ignore it and not throw.
     */
    @Test
    public void testAddNullStatusEvent() {
        listener.start();

        // This should not throw a NullPointerException
        listener.addStatusEvent(null);

        // No output should be produced
        assertEquals("No output should be produced for null status", "", capturedOut.toString());
    }

    /**
     * Edge case: add a Status with a null message – the listener should still print the prefix (if any)
     * but not fail.
     */
    @Test
    public void testAddStatusWithNullMessage() {
        listener.setPrefix("[nullmsg] ");
        listener.start();

        // Construct a Status with a null message (allowed by the API)
        Status status = new Status(Status.Level.ERROR, null);
        listener.addStatusEvent(status);

        String output = capturedOut.toString();
        // The prefix should still appear
        assertTrue("Output should contain the configured prefix", output.startsWith("[nullmsg] "));
        // Since the message is null, the printed line may end right after the prefix
        // We just ensure that no exception was thrown and something was printed
        assertTrue("Some output should be produced even with null message", output.length() > "[nullmsg] ".length());
    }

    /**
     * Verify that after stopping the listener, further status events are not printed.
     */
    @Test
    public void testNoOutputAfterStop() {
        listener.start();
        listener.stop();

        Status status = new Status(Status.Level.INFO, "should not appear");
        listener.addStatusEvent(status);

        assertEquals("No output should be produced after listener is stopped", "", capturedOut.toString());
    }

    /**
     * Verify that the listener works correctly when start is called multiple times.
     */
    @Test
    public void testMultipleStartCalls() {
        listener.start();
        listener.start(); // second call should be a no‑op but not fail

        Status status = new Status(Status.Level.INFO, "multiple start");
        listener.addStatusEvent(status);

        String output = capturedOut.toString();
        assertTrue("Message should be printed after multiple start calls", output.contains("multiple start"));
    }
}
