package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link OnErrorConsoleStatusListener}.
 *
 * <p>The class under test is a tiny concrete subclass of
 * {@link OnPrintStreamStatusListenerBase}.  All behaviour is inherited from the
 * base class, therefore the tests focus on:</p>
 *
 * <ul>
 *   <li>Correct {@link #getPrintStream()} implementation (it must always return the current {@code System.err}).</li>
 *   <li>Life‑cycle handling – {@code start()}, {@code stop()} and {@code isStarted()}.</li>
 *   <li>Prefix handling – {@code setPrefix(String)} / {@code getPrefix()}.</li>
 *   <li>Retrospective handling – {@code setRetrospective(long)} / {@code getRetrospective()}.</li>
 *   <li>Reset‑resistance handling – {@code setResetResistant(boolean)} / {@code isResetResistant()}.</li>
 *   <li>Idempotence of {@code start()} / {@code stop()} calls.</li>
 * </ul>
 *
 * <p>No mocking or subclassing of library‑internal abstract types is performed;
 * only the public API supplied in the prompt is used.</p>
 */
public class OnErrorConsoleStatusListenerTest {

    private PrintStream originalErr;
    private ByteArrayOutputStream errCapture;
    private OnErrorConsoleStatusListener listener;

    @Before
    public void setUp() {
        // Preserve the original System.err so we can restore it later.
        originalErr = System.err;

        // Redirect System.err to a byte array so we can inspect what is printed.
        errCapture = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errCapture, true));

        // Create a fresh listener instance for each test.
        listener = new OnErrorConsoleStatusListener();
    }

    @After
    public void tearDown() {
        // Restore the original System.err irrespective of test outcome.
        System.setErr(originalErr);
    }

    /**
     * Verify that {@code getPrintStream()} returns the current {@code System.err}
     * instance.  The method must not cache the stream at construction time.
     */
    @Test
    public void testGetPrintStreamReflectsCurrentSystemErr() {
        // At this point System.err has been redirected in setUp().
        PrintStream ps = listener.getPrintStream();
        assertSame("The listener should return the redirected System.err", System.err, ps);

        // Change System.err again and verify the listener sees the new stream.
        ByteArrayOutputStream anotherCapture = new ByteArrayOutputStream();
        System.setErr(new PrintStream(anotherCapture, true));

        PrintStream psAfterChange = listener.getPrintStream();
        assertSame("After changing System.err, getPrintStream() must reflect the new stream",
                System.err, psAfterChange);
        assertNotSame("The returned stream should be different from the previous one",
                ps, psAfterChange);
    }

    /**
     * The listener must be stopped by default, become started after {@code start()},
     * and return to stopped after {@code stop()}.
     */
    @Test
    public void testLifeCycleStartStop() {
        assertFalse("Listener should be stopped before start()", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Starting again must be safe and leave the state unchanged.
        listener.start();
        assertTrue("Calling start() twice must keep the listener started", listener.isStarted());

        listener.stop();
        assertFalse("Listener should be stopped after stop()", listener.isStarted());

        // Stopping again must be safe.
        listener.stop();
        assertFalse("Calling stop() twice must keep the listener stopped", listener.isStarted());
    }

    /**
     * Prefix handling – the default prefix is {@code null}.  Setting a prefix
     * must be reflected by {@code getPrefix()}.
     */
    @Test
    public void testPrefixSetGet() {
        assertNull("Default prefix should be null", listener.getPrefix());

        String testPrefix = "[MyListener] ";
        listener.setPrefix(testPrefix);
        assertEquals("Prefix getter must return the value set via setPrefix", testPrefix, listener.getPrefix());

        // Reset to null and verify.
        listener.setPrefix(null);
        assertNull("Prefix can be reset to null", listener.getPrefix());
    }

    /**
     * Retrospective handling – the default value is {@code 0L}.  The setter
     * must store the exact value supplied.
     */
    @Test
    public void testRetrospectiveSetGet() {
        assertEquals("Default retrospective should be 0", 0L, listener.getRetrospective());

        long newRetrospective = 12345L;
        listener.setRetrospective(newRetrospective);
        assertEquals("Getter must return the value set via setRetrospective",
                newRetrospective, listener.getRetrospective());

        // Edge case: set to a negative value (the base class does not forbid it).
        long negative = -1L;
        listener.setRetrospective(negative);
        assertEquals("Negative retrospective values must be stored as‑is", negative, listener.getRetrospective());
    }

    /**
     * Reset‑resistance handling – by default the listener is not reset‑resistant.
     * The {@code setResetResistant} method must toggle the flag correctly.
     */
    @Test
    public void testResetResistantFlag() {
        assertFalse("Default reset‑resistant flag should be false", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("After setting true, isResetResistant() must return true", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("After setting false, isResetResistant() must return false", listener.isResetResistant());
    }

    /**
     * Verify that {@code start()} does not produce any output to {@code System.err}
     * (the listener only prints status events, not lifecycle events).
     */
    @Test
    public void testStartDoesNotWriteToErr() {
        listener.start();
        assertEquals("Starting the listener must not write anything to System.err",
                "", errCapture.toString());
    }

    /**
     * Verify that {@code stop()} does not produce any output to {@code System.err}.
     */
    @Test
    public void testStopDoesNotWriteToErr() {
        listener.start(); // start first to make stop meaningful
        listener.stop();
        assertEquals("Stopping the listener must not write anything to System.err",
                "", errCapture.toString());
    }

    /**
     * Confirm that calling {@code addStatusEvent(null)} does not throw an exception
     * and does not write to {@code System.err}.  The base implementation guards
     * against {@code null} values.
     */
    @Test
    public void testAddStatusEventWithNullIsNoOp() {
        listener.start();
        // The contract of the base class is to ignore a null status.
        listener.addStatusEvent(null);
        assertEquals("Adding a null status must not produce any output", "", errCapture.toString());
    }
}
