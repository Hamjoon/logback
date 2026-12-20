package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnErrorConsoleStatusListener;
import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.Context;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link OnErrorConsoleStatusListener}.
 *
 * The listener simply forwards status messages to {@code System.err}.
 * The tests therefore replace {@code System.err} with an in‑memory
 * {@link PrintStream} and verify that the expected text is written.
 *
 * The test also exercises the lifecycle methods and the prefix handling
 * inherited from {@link OnPrintStreamStatusListenerBase}.
 */
public class OnErrorConsoleStatusListenerTest {

    private PrintStream originalErr;
    private ByteArrayOutputStream errContent;

    @Before
    public void setUp() {
        // Preserve the original System.err so we can restore it later.
        originalErr = System.err;
        errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent, true));
    }

    @After
    public void tearDown() {
        // Restore the original System.err to avoid side effects on other tests.
        System.setErr(originalErr);
    }

    /**
     * Verify that the overridden {@code getPrintStream()} method returns the
     * current {@code System.err} stream.
     */
    @Test
    public void testGetPrintStreamReturnsSystemErr() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();
        assertSame("getPrintStream() should return System.err", System.err, listener.getPrintStream());
    }

    /**
     * Adding a {@link Status} after the listener has been started must result
     * in the message being printed to {@code System.err}.
     */
    @Test
    public void testAddStatusEventPrintsToErr() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();
        listener.start(); // lifecycle start

        // Create a concrete Status instance.  {@link ErrorStatus} is a concrete
        // implementation provided by Logback that accepts a message and an origin.
        Status status = new ErrorStatus("Error message for test", this);

        listener.addStatusEvent(status);
        listener.stop(); // ensure clean shutdown

        String output = errContent.toString();
        assertTrue("Output should contain the status message", output.contains("Error message for test"));
    }

    /**
     * When a prefix is set, the printed line must start with that prefix.
     */
    @Test
    public void testPrefixIsApplied() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();
        listener.setPrefix("[TEST-PREFIX] ");
        listener.start();

        Status status = new ErrorStatus("prefixed message", this);
        listener.addStatusEvent(status);
        listener.stop();

        String output = errContent.toString();
        assertTrue("Output should start with the configured prefix",
                output.startsWith("[TEST-PREFIX] "));
        assertTrue("Output should contain the original message", output.contains("prefixed message"));
    }

    /**
     * Verify the lifecycle flags behave as documented.
     */
    @Test
    public void testLifecycleStartAndStop() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        assertFalse("Listener should not be started initially", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        listener.stop();
        assertFalse("Listener should not be started after stop()", listener.isStarted());
    }

    /**
     * The default retrospective value (the amount of past events to replay) is
     * defined in the base class and should be zero until explicitly changed.
     */
    @Test
    public void testDefaultRetrospectiveIsZero() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();
        assertEquals("Default retrospective should be zero", 0L, listener.getRetrospective());
    }

    /**
     * By default the listener is not reset‑resistant.
     */
    @Test
    public void testDefaultResetResistantIsFalse() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();
        assertFalse("Listener should not be reset‑resistant by default", listener.isResetResistant());

        // Toggle the flag and verify the change is reflected.
        listener.setResetResistant(true);
        assertTrue("Listener should be reset‑resistant after setting true", listener.isResetResistant());
    }

    /**
     * Ensure that calling {@code addStatusEvent} when the listener is not
     * started does not throw an exception and does not produce output.
     */
    @Test
    public void testAddStatusEventWhenNotStartedDoesNothing() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // Listener is deliberately left in the not‑started state.
        Status status = new ErrorStatus("should not appear", this);
        listener.addStatusEvent(status);

        String output = errContent.toString();
        assertEquals("No output should be produced when listener is not started", "", output);
    }
}
