package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class OnErrorConsoleStatusListenerTest {

    private OnErrorConsoleStatusListener listener;
    private PrintStream originalErr;
    private ByteArrayOutputStream errContent;

    @Before
    public void setUp() {
        // keep a reference to the real System.err so we can restore it later
        originalErr = System.err;
        errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));

        listener = new OnErrorConsoleStatusListener();
    }

    @After
    public void tearDown() {
        // restore the original System.err
        System.setErr(originalErr);
    }

    /**
     * Verify that the protected {@code getPrintStream()} method returns {@code System.err}.
     */
    @Test
    public void testGetPrintStreamReturnsSystemErr() throws Exception {
        Method m = OnErrorConsoleStatusListener.class.getDeclaredMethod("getPrintStream");
        m.setAccessible(true);
        PrintStream ps = (PrintStream) m.invoke(listener);
        assertSame(System.err, ps);
    }

    /**
     * Basic lifecycle test: start → isStarted → stop → isStarted.
     */
    @Test
    public void testLifecycleStartStop() {
        assertFalse(listener.isStarted());

        listener.start();
        assertTrue(listener.isStarted());

        // calling start again must not change the state
        listener.start();
        assertTrue(listener.isStarted());

        listener.stop();
        assertFalse(listener.isStarted());

        // calling stop again must keep the state false
        listener.stop();
        assertFalse(listener.isStarted());
    }

    /**
     * Test prefix handling (null, empty and normal values).
     */
    @Test
    public void testPrefixHandling() {
        // default prefix should be null
        assertNull(listener.getPrefix());

        listener.setPrefix("myPrefix");
        assertEquals("myPrefix", listener.getPrefix());

        listener.setPrefix("");
        assertEquals("", listener.getPrefix());

        listener.setPrefix(null);
        assertNull(listener.getPrefix());
    }

    /**
     * Test retrospective getter / setter, including edge values.
     */
    @Test
    public void testRetrospective() {
        // default retrospective is 0 (as defined in the base class)
        assertEquals(0L, listener.getRetrospective());

        listener.setRetrospective(12345L);
        assertEquals(12345L, listener.getRetrospective());

        // negative values are technically allowed – the base class does not guard against them.
        listener.setRetrospective(-1L);
        assertEquals(-1L, listener.getRetrospective());
    }

    /**
     * Verify the default reset‑resistant flag and its mutability.
     */
    @Test
    public void testResetResistantFlag() {
        // default is false
        assertFalse(listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue(listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse(listener.isResetResistant());
    }

    /**
     * Ensure that {@code addStatusEvent} prints the status message to {@code System.err}.
     * The test captures {@code System.err} and checks that the expected text appears.
     */
    @Test
    public void testAddStatusEventPrintsToErr() {
        // create a simple Status instance – the constructor used here matches the public API of logback‑core
        Status status = new Status(Status.ERROR, "Test error message", null);

        // make sure the listener is started (some implementations ignore events when not started)
        listener.start();

        listener.addStatusEvent(status);

        String output = errContent.toString();
        assertTrue("The error console output should contain the status message",
                output.contains("Test error message"));
    }

    /**
     * Edge case: passing {@code null} to {@code addStatusEvent} must not throw an exception
     * and must not alter the output stream.
     */
    @Test
    public void testAddStatusEventWithNull() {
        listener.start();

        // invoke with null – the base implementation guards against NPE
        listener.addStatusEvent(null);

        // no output should have been produced
        assertEquals("", errContent.toString());
    }

    /**
     * Verify that calling {@code addStatusEvent} while the listener is stopped does not write
     * anything to the console (the base class typically checks {@code isStarted()}).
     */
    @Test
    public void testAddStatusEventWhenStopped() {
        // listener is not started
        Status status = new Status(Status.WARN, "Warning while stopped", null);
        listener.addStatusEvent(status);

        assertEquals("", errContent.toString());

        // start, then stop, then send another event
        listener.start();
        listener.stop();
        listener.addStatusEvent(status);
        assertEquals("", errContent.toString());
    }
}
