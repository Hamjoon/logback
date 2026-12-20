package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class OnConsoleStatusListenerTest {

    private PrintStream originalOut;
    private ByteArrayOutputStream capturedOut;
    private OnConsoleStatusListener listener;

    @Before
    public void setUp() {
        // Preserve the original System.out
        originalOut = System.out;

        // Replace System.out with a stream we can inspect
        capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));

        listener = new OnConsoleStatusListener();
    }

    @After
    public void tearDown() {
        // Restore the original System.out irrespective of test outcome
        System.setOut(originalOut);
    }

    /**
     * Verify that the overridden {@code getPrintStream()} method returns the
     * current {@code System.out} reference.
     */
    @Test
    public void testGetPrintStreamReturnsSystemOut() {
        PrintStream ps = listener.getPrintStream();
        assertSame("getPrintStream() should return System.out", System.out, ps);
    }

    /**
     * The listener implements {@link LifeCycle}. This test checks the
     * start/stop semantics and the {@code isStarted()} flag.
     */
    @Test
    public void testLifeCycleStartStop() {
        assertFalse("Listener must be initially stopped", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        listener.stop();
        assertFalse("Listener should be stopped after stop()", listener.isStarted());
    }

    /**
     * Verify that the prefix can be set and retrieved correctly.
     */
    @Test
    public void testPrefixGetterSetter() {
        // default prefix may be null – we only test the setter/getter contract
        String defaultPrefix = listener.getPrefix();
        assertNull("Default prefix is expected to be null", defaultPrefix);

        String newPrefix = "[MyPrefix] ";
        listener.setPrefix(newPrefix);
        assertEquals("Prefix getter must return the value set via setter", newPrefix, listener.getPrefix());
    }

    /**
     * Verify that the retrospective value can be set and retrieved.
     */
    @Test
    public void testRetrospectiveGetterSetter() {
        long defaultRetrospective = listener.getRetrospective();
        assertEquals("Default retrospective should be 0L", 0L, defaultRetrospective);

        long newRetrospective = 12345L;
        listener.setRetrospective(newRetrospective);
        assertEquals("Retrospective getter must return the value set via setter",
                newRetrospective, listener.getRetrospective());
    }

    /**
     * Test the reset‑resistant flag (inherited from {@link OnPrintStreamStatusListenerBase}).
     */
    @Test
    public void testResetResistantFlag() {
        // By default a listener is not reset‑resistant
        assertFalse("Default resetResistant flag should be false", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("resetResistant flag should be true after setting it", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("resetResistant flag should be false after resetting it", listener.isResetResistant());
    }

    /**
     * The core behaviour of {@code OnConsoleStatusListener} is to write incoming
     * {@link Status} events to the console (i.e. {@code System.out}). This test
     * verifies that the message (and optionally the prefix) appears in the
     * captured output.
     */
    @Test
    public void testAddStatusEventWritesToConsole() {
        // Prepare a simple status message
        String message = "Test status message";
        Status status = new Status(Status.Level.INFO, message);

        // Define a prefix and start the listener (some implementations ignore start(),
        // but we call it to follow the LifeCycle contract)
        String prefix = "[PREFIX] ";
        listener.setPrefix(prefix);
        listener.start();

        // Trigger the event
        listener.addStatusEvent(status);

        // Flush the stream to make sure everything is written out
        listener.getPrintStream().flush();

        String output = capturedOut.toString();

        // The output must contain the original message
        assertTrue("Output should contain the status message", output.contains(message));

        // The output must contain the prefix (if the implementation respects it)
        // We do not assert its position, only its presence.
        assertTrue("Output should contain the configured prefix", output.contains(prefix));
    }

    /**
     * Ensure that calling {@code addStatusEvent} while the listener is not
     * started does **not** throw an exception and still writes to the console.
     * (The concrete implementation of Logback does not guard against this,
     * but this test documents the expected tolerant behaviour.)
     */
    @Test
    public void testAddStatusEventWhenNotStarted() {
        // Ensure the listener is in the stopped state
        listener.stop();
        assertFalse("Listener must be stopped", listener.isStarted());

        Status status = new Status(Status.Level.WARN, "Warning while stopped");
        // No exception should be thrown
        listener.addStatusEvent(status);
        listener.getPrintStream().flush();

        String output = capturedOut.toString();
        assertTrue("Even when stopped, the message should appear in the output",
                output.contains("Warning while stopped"));
    }

    /**
     * Verify that the listener correctly reports its associated {@link ContextAware}
     * behaviour (inherited from {@link ContextAwareBase}). Setting and retrieving a
     * {@link Context} should work without side effects.
     */
    @Test
    public void testContextAwareBehaviour() {
        // Create a dummy Context (the concrete class is part of the public API)
        Context dummyContext = new ContextBase(); // ContextBase is a concrete implementation in logback

        // Initially no context is associated
        assertNull("Initial context should be null", listener.getContext());

        // Associate a context and verify
        listener.setContext(dummyContext);
        assertSame("The listener should return the context that was set", dummyContext, listener.getContext());

        // The declared origin of the listener (inherited from ContextAwareBase) should be the listener itself
        assertSame("Declared origin should be the listener instance itself",
                listener, listener.getDeclaredOrigin());
    }

    // -----------------------------------------------------------------------
    // Helper class to provide a minimal concrete Context implementation.
    // Logback ships a ContextBase class that implements the Context interface.
    // Using it avoids any reflection or mocking.
    // -----------------------------------------------------------------------
    private static class ContextBase implements Context {
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public StatusManager getStatusManager() { return null; }
    }
}
