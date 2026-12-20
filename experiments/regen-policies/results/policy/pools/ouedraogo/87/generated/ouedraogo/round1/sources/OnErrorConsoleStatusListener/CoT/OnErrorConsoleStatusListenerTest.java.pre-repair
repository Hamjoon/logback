package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnErrorConsoleStatusListener;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class OnErrorConsoleStatusListenerTest {

    private PrintStream originalErr;
    private ByteArrayOutputStream errContent;
    private OnErrorConsoleStatusListener listener;

    @Before
    public void setUp() {
        // keep original System.err so we can restore it later
        originalErr = System.err;
        errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));

        listener = new OnErrorConsoleStatusListener();
    }

    @After
    public void tearDown() {
        // restore original System.err
        System.setErr(originalErr);
    }

    /**
     * List of public methods (inherited) that are relevant for testing:
     *
     * void addStatusEvent(Status status)
     * void start()
     * void stop()
     * boolean isStarted()
     * String getPrefix()
     * void setPrefix(String prefix)
     * long getRetrospective()
     * void setRetrospective(long retrospective)
     * boolean isResetResistant()
     * void setResetResistant(boolean resetResistant)
     *
     * The only method declared in this class is the protected
     * PrintStream getPrintStream() which returns System.err.
     */

    @Test
    public void testGetPrintStreamReturnsSystemErr() {
        // protected method – accessible because the test class is in the same package
        PrintStream ps = listener.getPrintStream();
        assertSame("getPrintStream() should return System.err", System.err, ps);
    }

    @Test
    public void testLifecycleStartStop() {
        assertFalse("Listener should not be started initially", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        listener.stop();
        assertFalse("Listener should not be started after stop()", listener.isStarted());
    }

    @Test
    public void testPrefixSetAndGet() {
        String prefix = "[MyPrefix] ";
        listener.setPrefix(prefix);
        assertEquals("Prefix returned by getPrefix() must match the value set", prefix, listener.getPrefix());
    }

    @Test
    public void testRetrospectiveSetAndGet() {
        long retrospective = 123456L;
        listener.setRetrospective(retrospective);
        assertEquals("Retrospective value must be stored and returned correctly",
                retrospective, listener.getRetrospective());
    }

    @Test
    public void testResetResistantFlag() {
        listener.setResetResistant(true);
        assertTrue("isResetResistant() must reflect value set to true", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("isResetResistant() must reflect value set to false", listener.isResetResistant());
    }

    @Test
    public void testAddStatusEventPrintsMessage() {
        listener.start(); // ensure the listener is started (some implementations ignore events when not started)

        // Create a simple Status instance (using the public constructor available in Logback)
        Status status = new Status(Status.Level.ERROR, "Test error message");

        listener.addStatusEvent(status);
        // Ensure the PrintStream is flushed so the content appears in the buffer
        System.err.flush();

        String output = errContent.toString();
        assertTrue("The printed output must contain the status message",
                output.contains("Test error message"));
        // The default prefix is null/empty – we only check that the message appears
    }

    @Test
    public void testAddStatusEventWithNullDoesNotThrow() {
        listener.start();

        try {
            listener.addStatusEvent(null);
        } catch (Exception e) {
            fail("addStatusEvent(null) should not throw an exception, but got: " + e);
        }

        // No output is expected for a null status
        System.err.flush();
        assertEquals("No output should be produced when a null status is added",
                "", errContent.toString());
    }

    @Test
    public void testAddStatusEventWithPrefix() {
        listener.setPrefix("[PREFIX] ");
        listener.start();

        Status status = new Status(Status.Level.WARN, "Warning message");
        listener.addStatusEvent(status);
        System.err.flush();

        String output = errContent.toString();
        assertTrue("Output must contain the custom prefix",
                output.contains("[PREFIX] "));
        assertTrue("Output must contain the status message",
                output.contains("Warning message"));
    }

    @Test
    public void testRetrospectiveNegativeValue() {
        // Some implementations allow negative retrospective (meaning “no retrospective”);
        // we verify that the value is stored as‑is.
        long negative = -1L;
        listener.setRetrospective(negative);
        assertEquals("Negative retrospective value should be stored unchanged",
                negative, listener.getRetrospective());
    }
}
