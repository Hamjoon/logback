package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnErrorConsoleStatusListener;
import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.Context;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link OnErrorConsoleStatusListener}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link OnPrintStreamStatusListenerBase}.</li>
 *   <li>Behaviour of the protected {@code getPrintStream()} method (exposed via a test‑only subclass).</li>
 *   <li>Edge‑case handling such as {@code null} arguments, empty prefixes and negative retrospective values.</li>
 *   <li>Correct interaction with {@code System.err} when a {@link Status} event is added.</li>
 * </ul>
 */
public class OnErrorConsoleStatusListenerTest {

    private PrintStream originalErr;
    private ByteArrayOutputStream errContent;

    /**
     * A tiny test‑only subclass that makes the protected {@code getPrintStream()}
     * method visible for verification.
     */
    private static class ExposedOnErrorConsoleStatusListener extends OnErrorConsoleStatusListener {
        PrintStream exposePrintStream() {
            return super.getPrintStream();
        }
    }

    @Before
    public void setUpStreams() {
        // Preserve the original System.err so we can restore it after the tests.
        originalErr = System.err;
        errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));
    }

    @After
    public void restoreStreams() {
        System.setErr(originalErr);
    }

    /** --------------------------------------------------------------------
     *  1.  Public method signatures (inherited) – listed for documentation.
     * -------------------------------------------------------------------- */
    // public void addStatusEvent(Status status);
    // public void start();
    // public String getPrefix();
    // public void setPrefix(String prefix);
    // public void setRetrospective(long retrospective);
    // public long getRetrospective();
    // public void stop();
    // public boolean isStarted();
    // public boolean isResetResistant();
    // public void setResetResistant(boolean resetResistant);

    /** --------------------------------------------------------------------
     *  2.  Basic functionality tests
     * -------------------------------------------------------------------- */

    @Test
    public void testGetPrintStreamReturnsSystemErr() {
        ExposedOnErrorConsoleStatusListener listener = new ExposedOnErrorConsoleStatusListener();
        assertSame("getPrintStream() should return System.err", System.err, listener.exposePrintStream());
    }

    @Test
    public void testLifecycleStartStop() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // initially not started
        assertFalse("Listener should not be started before start()", listener.isStarted());

        // start once
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // start again – should stay started and not throw
        listener.start();
        assertTrue("Listener should remain started after a second start()", listener.isStarted());

        // stop
        listener.stop();
        assertFalse("Listener should not be started after stop()", listener.isStarted());

        // stop again – should stay stopped and not throw
        listener.stop();
        assertFalse("Listener should remain stopped after a second stop()", listener.isStarted());
    }

    @Test
    public void testPrefixGetSet() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // default prefix is null
        assertNull("Default prefix should be null", listener.getPrefix());

        // set a non‑null prefix
        String prefix = "TEST-PREFIX";
        listener.setPrefix(prefix);
        assertEquals("Prefix should be returned exactly as set", prefix, listener.getPrefix());

        // set empty string (edge case)
        listener.setPrefix("");
        assertEquals("Empty prefix should be stored correctly", "", listener.getPrefix());

        // set null again (edge case)
        listener.setPrefix(null);
        assertNull("Prefix should be null after setting null", listener.getPrefix());
    }

    @Test
    public void testRetrospectiveGetSet() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // default retrospective is 0 (as defined in the base class)
        assertEquals("Default retrospective should be 0", 0L, listener.getRetrospective());

        // regular positive value
        long value = 12345L;
        listener.setRetrospective(value);
        assertEquals("Retrospective should be stored correctly", value, listener.getRetrospective());

        // edge case: negative value – the base class does not guard against it,
        // we only verify that the setter stores the given value.
        long negative = -1L;
        listener.setRetrospective(negative);
        assertEquals("Negative retrospective should be stored as‑is", negative, listener.getRetrospective());
    }

    @Test
    public void testResetResistantFlag() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // default is false
        assertFalse("Default reset‑resistant flag should be false", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("Flag should be true after setting to true", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("Flag should be false after setting back to false", listener.isResetResistant());
    }

    /** --------------------------------------------------------------------
     *  3.  Edge‑case & exception handling tests
     * -------------------------------------------------------------------- */

    @Test
    public void testAddStatusEventWritesToSystemErr() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();
        listener.start(); // ensure the listener is in a started state (some implementations require this)

        String testMessage = "Hello‑Status‑Message";
        // ErrorStatus is a concrete subclass of Status that is safe to instantiate.
        Status status = new ErrorStatus(testMessage, this);

        listener.addStatusEvent(status);
        // Flush the PrintStream to make sure all bytes are written to the ByteArrayOutputStream.
        System.err.flush();

        String output = errContent.toString();
        assertTrue("System.err should contain the status message", output.contains(testMessage));
    }

    @Test
    public void testAddStatusEventWithNullDoesNotThrow() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();
        // The contract of StatusListener does not specify an exception for null,
        // so the implementation should simply ignore it.
        try {
            listener.addStatusEvent(null);
        } catch (Exception e) {
            fail("addStatusEvent(null) should not throw an exception, but threw: " + e);
        }
        // No further assertions – we only care that no exception is raised.
    }

    @Test
    public void testAddStatusEventWithLargeMessage() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();
        listener.start();

        // Build a large message (several kilobytes) to ensure no truncation or buffer issues.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            sb.append('x');
        }
        String largeMessage = sb.toString();

        Status largeStatus = new ErrorStatus(largeMessage, this);
        listener.addStatusEvent(largeStatus);
        System.err.flush();

        String output = errContent.toString();
        assertTrue("Output should contain the large status message", output.contains(largeMessage));
    }

    /** --------------------------------------------------------------------
     *  4.  Reflection based sanity check (optional but useful)
     * -------------------------------------------------------------------- */
    @Test
    public void testProtectedGetPrintStreamIsAccessibleViaReflection() throws Exception {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();
        Method method = OnPrintStreamStatusListenerBase.class.getDeclaredMethod("getPrintStream");
        method.setAccessible(true);
        PrintStream ps = (PrintStream) method.invoke(listener);
        assertSame("Reflectively obtained PrintStream should be System.err", System.err, ps);
    }
}
