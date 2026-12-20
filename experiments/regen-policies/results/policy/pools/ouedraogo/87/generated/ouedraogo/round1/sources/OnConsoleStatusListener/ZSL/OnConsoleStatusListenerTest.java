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

    private PrintStream originalOut;
    private ByteArrayOutputStream capturedOut;

    @Before
    public void setUp() {
        // Preserve the original System.out so we can restore it after each test
        originalOut = System.out;
        capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));
    }

    @After
    public void tearDown() {
        // Restore the original System.out
        System.setOut(originalOut);
    }

    /**
     * Verify that the protected {@code getPrintStream()} method returns the current
     * {@code System.out} instance.  Because the test class resides in the same
     * package as {@code OnConsoleStatusListener}, we can call the protected method
     * directly.
     */
    @Test
    public void testGetPrintStreamReturnsSystemOut() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        // The listener should use the PrintStream that we installed in setUp()
        assertSame("getPrintStream() must return the current System.out",
                System.out, listener.getPrintStream());
    }

    /**
     * Verify the lifecycle methods {@code start()}, {@code stop()} and {@code isStarted()}.
     */
    @Test
    public void testLifecycle() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        assertFalse("Listener must be stopped before start()", listener.isStarted());

        listener.start();
        assertTrue("Listener must be started after start()", listener.isStarted());

        listener.stop();
        assertFalse("Listener must be stopped after stop()", listener.isStarted());
    }

    /**
     * Verify prefix handling – default is {@code null}, {@code setPrefix} stores the
     * value and {@code getPrefix} returns it.
     */
    @Test
    public void testPrefixHandling() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        assertNull("Default prefix should be null", listener.getPrefix());

        String prefix = ">>> ";
        listener.setPrefix(prefix);
        assertEquals("Prefix should be stored and returned", prefix, listener.getPrefix());
    }

    /**
     * Verify retrospective handling – default is {@code 0}, {@code setRetrospective}
     * stores the value and {@code getRetrospective} returns it.
     */
    @Test
    public void testRetrospectiveHandling() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        assertEquals("Default retrospective should be 0", 0L, listener.getRetrospective());

        long retrospective = 12345L;
        listener.setRetrospective(retrospective);
        assertEquals("Retrospective should be stored and returned", retrospective, listener.getRetrospective());
    }

    /**
     * Verify the reset‑resistant flag – default is {@code false}, it can be toggled.
     */
    @Test
    public void testResetResistantFlag() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        assertFalse("Default resetResistant should be false", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("resetResistant flag should be true after setting", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("resetResistant flag should be false after resetting", listener.isResetResistant());
    }

    /**
     * Verify that a {@link Status} added after the listener is started is printed
     * to the captured {@code System.out}.  The test checks only that the message
     * appears in the output and that the optional prefix (if set) is also present.
     */
    @Test
    public void testAddStatusEventPrintsMessage() {
        // Arrange
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        String prefix = "[TEST] ";
        listener.setPrefix(prefix);
        listener.start();

        // The concrete Status class in Logback has a public constructor
        //   Status(int level, String message)
        // Level 0 corresponds to INFO.  If the library version used in the test
        // does not expose such a constructor, the compilation will fail – the
        // assumption is safe for the given dependency signatures.
        Status status = new Status(0, "Hello‑World");

        // Act
        listener.addStatusEvent(status);
        // Ensure the stream is flushed so that the captured output is complete
        listener.getPrintStream().flush();

        // Assert
        String output = capturedOut.toString();

        // The output must contain the raw message text
        assertTrue("Output must contain the status message", output.contains("Hello‑World"));
        // And it must contain the prefix we set
        assertTrue("Output must contain the configured prefix", output.contains(prefix));
    }

    /**
     * Verify that adding a status event when the listener is *not* started does not
     * throw an exception.  The concrete implementation silently ignores the event
     * (or buffers it) – the test only ensures that no unchecked exception propagates.
     */
    @Test
    public void testAddStatusEventWhenNotStartedDoesNotThrow() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // No call to start()
        Status status = new Status(0, "Ignored‑Message");

        // The method should complete without throwing
        listener.addStatusEvent(status);
    }

    /**
     * Verify that the listener works correctly when the {@code Context} is set.
     * Although {@code OnConsoleStatusListener} does not use the context directly,
     * the base class stores it and the getter should return the same instance.
     */
    @Test
    public void testContextAwareBehavior() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // Create a minimal stub Context implementation – we can use an anonymous
        // class because Context is an interface with many methods; however, the
        // test only needs the reference to be stored and retrieved, so a simple
        // mock using Mockito is acceptable as the specification permits it.
        Context mockContext = org.mockito.Mockito.mock(Context.class);

        listener.setContext(mockContext);
        assertSame("Context set via setContext must be returned by getContext", mockContext, listener.getContext());
    }
}
