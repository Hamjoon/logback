package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link OnConsoleStatusListener}.
 *
 * <p>The tests exercise every public method that can be reached through the
 * {@code OnConsoleStatusListener} type, including the behaviour inherited from
 * {@link OnPrintStreamStatusListenerBase}.  The suite purposefully avoids any
 * mocking of Logback‑specific abstract classes or interfaces (as required by the
 * prompt) and instead works with real objects and the standard JDK.</p>
 *
 * <p>Because the concrete implementation of {@code OnPrintStreamStatusListenerBase}
 * prints status events to a {@link java.io.PrintStream}, the test redirects
 * {@code System.out} to a {@link ByteArrayOutputStream} so that the output can be
 * inspected without polluting the console.</p>
 */
public class OnConsoleStatusListenerTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream outContent;

    /** Redirect {@code System.out} before each test. */
    @Before
    public void setUpStreams() {
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    /** Restore the original {@code System.out} after each test. */
    @After
    public void restoreStreams() {
        System.setOut(originalOut);
    }

    /**
     * Verify that {@code getPrintStream()} returns the current {@code System.out}
     * instance.  The listener should always delegate to {@code System.out}
     * irrespective of when the method is called.
     */
    @Test
    public void testGetPrintStreamReturnsSystemOut() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // The listener should use the *current* System.out, not a cached reference.
        assertSame("PrintStream must be System.out", System.out, listener.getPrintStream());

        // Change System.out and verify that the listener reflects the change.
        PrintStream another = new PrintStream(new ByteArrayOutputStream());
        System.setOut(another);
        assertSame("PrintStream must follow System.out changes", another, listener.getPrintStream());
    }

    /**
     * Lifecycle: start → isStarted() must be true, stop → isStarted() must be false.
     */
    @Test
    public void testLifeCycleStartStop() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        assertFalse("Initially not started", listener.isStarted());

        listener.start();
        assertTrue("After start() it must be started", listener.isStarted());

        listener.stop();
        assertFalse("After stop() it must not be started", listener.isStarted());
    }

    /**
     * The {@code prefix} property is mutable.  Verify default (null) and
     * subsequent set/get behaviour.
     */
    @Test
    public void testPrefixSetAndGet() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // Default prefix is null (as defined in the base class)
        assertNull("Default prefix should be null", listener.getPrefix());

        String prefix = "[TEST] ";
        listener.setPrefix(prefix);
        assertEquals("Prefix must be the value that was set", prefix, listener.getPrefix());

        // Setting to null again should be allowed.
        listener.setPrefix(null);
        assertNull("Prefix can be cleared to null", listener.getPrefix());
    }

    /**
     * Verify that the retrospective window (in milliseconds) can be set and retrieved.
     */
    @Test
    public void testRetrospectiveSetAndGet() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // The default retrospective is defined by the base class; we only assert that
        // a value can be stored and retrieved.
        long defaultRetrospective = listener.getRetrospective();
        assertTrue("Default retrospective should be non‑negative", defaultRetrospective >= 0);

        long newRetrospective = 12345L;
        listener.setRetrospective(newRetrospective);
        assertEquals("Retrospective must reflect the value that was set",
                newRetrospective, listener.getRetrospective());
    }

    /**
     * The {@code resetResistant} flag determines whether the listener survives a
     * call to {@code StatusManager.reset()}.  Verify default (false) and mutability.
     */
    @Test
    public void testResetResistantFlag() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // Default is false according to the base implementation.
        assertFalse("Default resetResistant should be false", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("Flag must be true after setting to true", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("Flag must be false after resetting", listener.isResetResistant());
    }

    /**
     * Adding a {@link Status} event should cause a line to be printed on the
     * configured {@link PrintStream}.  The exact format is defined in the base
     * class, but we can assert that *something* is written and that the prefix,
     * if set, appears at the beginning of the line.
     */
    @Test
    public void testAddStatusEventPrintsMessage() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // Prepare a simple Status instance.  The concrete class has a public
        // constructor taking a message string (as per Logback's API).
        Status status = new Status("sample-message");

        // No prefix – the output should contain the raw message.
        listener.addStatusEvent(status);
        String outputWithoutPrefix = outContent.toString().trim();
        assertTrue("Output must contain the status message",
                outputWithoutPrefix.contains("sample-message"));

        // Clear the captured output for the next assertion.
        outContent.reset();

        // Set a prefix and add another status.
        String prefix = "[PREFIX] ";
        listener.setPrefix(prefix);
        listener.addStatusEvent(status);
        String outputWithPrefix = outContent.toString().trim();

        // The line should start with the prefix we set.
        assertTrue("Output must start with the configured prefix",
                outputWithPrefix.startsWith(prefix));

        // The remainder of the line must still contain the original message.
        assertTrue("Output must still contain the status message after the prefix",
                outputWithPrefix.contains("sample-message"));
    }

    /**
     * Verify that invoking {@code addStatusEvent(null)} does not throw an exception
     * and does not write anything to the stream.  The base class guards against a
     * null argument, but we test the contract explicitly.
     */
    @Test
    public void testAddStatusEventWithNullIsNoOp() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // Should not throw NPE.
        listener.addStatusEvent(null);

        // No output should have been produced.
        assertEquals("No output must be produced for a null status event",
                "", outContent.toString());
    }

    /**
     * Integration‑style test: start the listener, configure all mutable properties,
     * emit a status, and verify that the printed line reflects the full configuration.
     */
    @Test
    public void testFullConfigurationPrintsCorrectly() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // Start the listener to make it operational.
        listener.start();
        assertTrue(listener.isStarted());

        // Configure all optional properties.
        listener.setPrefix("[FULL] ");
        listener.setRetrospective(2000L);
        listener.setResetResistant(true);

        // Emit a status.
        Status status = new Status("full-config-test");
        listener.addStatusEvent(status);

        String line = outContent.toString().trim();

        // Verify that the line respects the prefix.
        assertTrue("Line must start with the configured prefix", line.startsWith("[FULL] "));

        // Verify that the status message appears.
        assertTrue("Line must contain the status message", line.contains("full-config-test"));
    }
}
