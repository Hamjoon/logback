package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link OnErrorConsoleStatusListener}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link OnPrintStreamStatusListenerBase}
 *       (lifecycle, configuration and flag handling).</li>
 *   <li>Behaviour of the overridden {@code getPrintStream()} method – it must
 *       return {@code System.err}.</li>
 *   <li>Typical usage of {@code addStatusEvent(Status)} and its edge cases
 *       (null argument and output routing to {@code System.err}).</li>
 * </ul>
 *
 * No external mocking of Logback’s abstract classes or interfaces is performed,
 * only a concrete {@link Status} mock (allowed by the instructions).
 */
public class OnErrorConsoleStatusListenerTest {

    /** The listener under test. */
    private OnErrorConsoleStatusListener listener;

    /** Backup of the original System.err so we can restore it after each test. */
    private PrintStream originalErr;

    /** Stream used to capture System.err output. */
    private ByteArrayOutputStream errContent;

    @Before
    public void setUp() {
        // Preserve the original System.err
        originalErr = System.err;

        // Replace System.err with a stream we can inspect
        errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));

        // Create a fresh listener for every test
        listener = new OnErrorConsoleStatusListener();
    }

    @After
    public void tearDown() {
        // Restore the original System.err
        System.setErr(originalErr);
    }

    /** Helper subclass that exposes the protected {@code getPrintStream()} method. */
    private static class ExposedOnErrorConsoleStatusListener extends OnErrorConsoleStatusListener {
        public PrintStream exposeGetPrintStream() {
            return super.getPrintStream();
        }
    }

    /* --------------------------------------------------------------
     *  1.  getPrintStream() – the only method that OnErrorConsoleStatusListener
     *      overrides.  It must return System.err.
     * -------------------------------------------------------------- */
    @Test
    public void testGetPrintStreamReturnsSystemErr() {
        ExposedOnErrorConsoleStatusListener exposed = new ExposedOnErrorConsoleStatusListener();
        assertSame("getPrintStream() should return System.err", System.err, exposed.exposeGetPrintStream());
    }

    /* --------------------------------------------------------------
     *  2.  Lifecycle management (start / stop / isStarted)
     * -------------------------------------------------------------- */
    @Test
    public void testLifecycleStartStop() {
        assertFalse("Listener should be stopped initially", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // start() is idempotent – calling it again must keep the listener started
        listener.start();
        assertTrue("Listener should stay started after a second start()", listener.isStarted());

        listener.stop();
        assertFalse("Listener should be stopped after stop()", listener.isStarted());

        // stop() is also idempotent
        listener.stop();
        assertFalse("Listener should remain stopped after a second stop()", listener.isStarted());
    }

    /* --------------------------------------------------------------
     *  3.  Prefix handling (setPrefix / getPrefix)
     * -------------------------------------------------------------- */
    @Test
    public void testPrefixSetAndGet() {
        // default prefix is null
        assertNull("Default prefix should be null", listener.getPrefix());

        String prefix = "[TEST] ";
        listener.setPrefix(prefix);
        assertEquals("Prefix getter should return the value set via setPrefix()", prefix, listener.getPrefix());

        // Setting a null prefix should be allowed and reflected by the getter
        listener.setPrefix(null);
        assertNull("Prefix should become null after setting null", listener.getPrefix());
    }

    /* --------------------------------------------------------------
     *  4.  Retrospective handling (setRetrospective / getRetrospective)
     * -------------------------------------------------------------- */
    @Test
    public void testRetrospectiveSetAndGet() {
        // default retrospective is 0 (no retrospective)
        assertEquals("Default retrospective should be 0", 0L, listener.getRetrospective());

        long retrospective = 12345L;
        listener.setRetrospective(retrospective);
        assertEquals("Retrospective getter should return the value set", retrospective, listener.getRetrospective());

        // Edge case: negative retrospective – the base class does not forbid it,
        // we simply verify that the value is stored unchanged.
        long negative = -1L;
        listener.setRetrospective(negative);
        assertEquals("Negative retrospective should be stored as‑is", negative, listener.getRetrospective());
    }

    /* --------------------------------------------------------------
     *  5.  Reset‑resistant flag (setResetResistant / isResetResistant)
     * -------------------------------------------------------------- */
    @Test
    public void testResetResistantFlag() {
        // default is false
        assertFalse("Listener should not be reset‑resistant by default", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("Listener should report reset‑resistant after being set to true", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("Listener should report not reset‑resistant after being set to false", listener.isResetResistant());
    }

    /* --------------------------------------------------------------
     *  6.  addStatusEvent(Status) – normal usage
     *
     *  The base implementation writes a formatted line to the PrintStream
     *  returned by getPrintStream().  We capture System.err and verify that
     *  something was written (the exact format is not asserted because it
     *  depends on the internal implementation of the base class).
     * -------------------------------------------------------------- */
    @Test
    public void testAddStatusEventWritesToSystemErr() {
        // Arrange
        listener.start(); // usually the listener must be started before it processes events
        Status mockStatus = Mockito.mock(Status.class);
        // The mock does not need any specific behaviour for this test – we only
        // need to ensure that the call does not throw.

        // Act
        listener.addStatusEvent(mockStatus);

        // Assert
        String output = errContent.toString();
        assertFalse("addStatusEvent should have produced some output on System.err", output.isEmpty());
    }

    /* --------------------------------------------------------------
     *  7.  addStatusEvent(null) – edge case
     *
     *  The contract of the base class does not define handling of a null
     *  argument, but a defensive implementation should throw a NullPointerException.
     * -------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testAddStatusEventWithNullThrowsNPE() {
        listener.start();
        listener.addStatusEvent(null); // expected to throw NPE
    }
}
