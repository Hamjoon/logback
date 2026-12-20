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

    /** A minimal concrete {@link Status} implementation that simply forwards the constructor arguments
     *  to the protected {@code Status} constructor.  This avoids any dependence on internal Logback
     *  subclasses while still exercising the behaviour of {@link OnPrintStreamStatusListenerBase}.
     */
    private static class SimpleStatus extends Status {
        public SimpleStatus(int level, String message, Object origin) {
            super(level, message, origin);
        }
    }

    @Before
    public void setUp() {
        // Preserve the original System.err so we can restore it after each test.
        originalErr = System.err;

        // Replace System.err with a stream that we can inspect.
        errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));

        listener = new OnErrorConsoleStatusListener();
    }

    @After
    public void tearDown() {
        // Restore the original System.err to avoid side‑effects on other tests.
        System.setErr(originalErr);
    }

    @Test
    public void testGetPrintStreamReturnsSystemErr() {
        // The overridden method must return the current System.err instance.
        assertSame("getPrintStream should return System.err", System.err, listener.getPrintStream());
    }

    @Test
    public void testLifecycleStartStop() {
        assertFalse("Listener should not be started before start()", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        listener.stop();
        assertFalse("Listener should not be started after stop()", listener.isStarted());
    }

    @Test
    public void testPrefixIsPrinted() {
        listener.setPrefix("PREFIX: ");
        listener.start();

        SimpleStatus status = new SimpleStatus(Status.INFO, "message-with-prefix", this);
        listener.addStatusEvent(status);

        String output = errContent.toString();
        assertTrue("Output should start with the configured prefix", output.startsWith("PREFIX: "));
        assertTrue("Output should contain the status message", output.contains("message-with-prefix"));
    }

    @Test
    public void testAddStatusEventPrintsMessage() {
        listener.start();

        SimpleStatus status = new SimpleStatus(Status.ERROR, "critical failure", this);
        listener.addStatusEvent(status);

        String output = errContent.toString();
        // The exact format is defined by the base class; we only assert that the message appears.
        assertTrue("The printed output must contain the status message", output.contains("critical failure"));
    }

    @Test
    public void testRetrospectiveDoesNotAffectCurrentPrint() {
        // Setting a retrospective value should not prevent the current event from being printed.
        listener.setRetrospective(1000L); // 1 second retrospective – arbitrary non‑zero value
        listener.start();

        SimpleStatus status = new SimpleStatus(Status.WARN, "delayed warning", this);
        listener.addStatusEvent(status);

        String output = errContent.toString();
        assertTrue("Output should contain the warning message even when retrospective is set", output.contains("delayed warning"));
    }

    @Test
    public void testMultipleStatusEventsArePrintedSequentially() {
        listener.start();

        SimpleStatus first = new SimpleStatus(Status.INFO, "first", this);
        SimpleStatus second = new SimpleStatus(Status.INFO, "second", this);
        listener.addStatusEvent(first);
        listener.addStatusEvent(second);

        String output = errContent.toString();
        // Both messages must appear, in the order they were added.
        int idxFirst = output.indexOf("first");
        int idxSecond = output.indexOf("second");
        assertTrue("First message should be present", idxFirst >= 0);
        assertTrue("Second message should be present", idxSecond >= 0);
        assertTrue("First message should appear before second message", idxFirst < idxSecond);
    }
}
