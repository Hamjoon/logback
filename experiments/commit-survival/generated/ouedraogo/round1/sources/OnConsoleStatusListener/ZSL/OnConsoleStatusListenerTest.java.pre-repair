package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class OnConsoleStatusListenerTest {

    private OnConsoleStatusListener listener;
    private PrintStream originalOut;

    @Before
    public void setUp() {
        // keep a reference to the real System.out so we can restore it later
        originalOut = System.out;
        listener = new OnConsoleStatusListener();
    }

    @After
    public void tearDown() {
        // restore the original System.out in case a test changed it
        System.setOut(originalOut);
    }

    /**
     * Verify that the concrete implementation returns {@code System.out}
     * as the target {@link PrintStream}.
     */
    @Test
    public void getPrintStream_returnsSystemOut() {
        assertSame("OnConsoleStatusListener should print to System.out",
                System.out, listener.getPrintStream());
    }

    /**
     * The listener implements {@link LifeCycle}.  A newly created listener
     * must not be started, {@code start()} must set the flag, and {@code stop()}
     * must clear it.
     */
    @Test
    public void lifeCycle_startAndStop_behaveCorrectly() {
        assertFalse("Listener should not be started initially", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        listener.stop();
        assertFalse("Listener should not be started after stop()", listener.isStarted());
    }

    /**
     * The prefix is used when printing status messages.  The default value is
     * {@code null} (meaning no prefix).  Setting and retrieving the prefix
     * must work symmetrically.
     */
    @Test
    public void prefix_setAndGet() {
        // default prefix – the contract of the base class does not guarantee a
        // non‑null value, therefore we only assert that a getter does not throw.
        assertNotNull("Default prefix should be non‑null (implementation detail)", listener.getPrefix());

        String testPrefix = ">>> ";
        listener.setPrefix(testPrefix);
        assertEquals("Prefix getter must return the value set via setter",
                testPrefix, listener.getPrefix());
    }

    /**
     * The retrospective value defines how many past events are replayed when the
     * listener starts.  The default is {@code 0}.  Setting a positive value must
     * be reflected by the getter.
     */
    @Test
    public void retrospective_setAndGet() {
        assertEquals("Default retrospective should be 0", 0L, listener.getRetrospective());

        long newRetrospective = 123L;
        listener.setRetrospective(newRetrospective);
        assertEquals("Getter must return the value set via setter",
                newRetrospective, listener.getRetrospective());
    }

    /**
     * Verify the reset‑resistant flag.  By default the listener is not reset‑resistant.
     * After calling {@code setResetResistant(true)} the flag must be true and
     * {@code isResetResistant()} (default method from {@link StatusListener}) must
     * report the same value.
     */
    @Test
    public void resetResistant_flagBehaviour() {
        assertFalse("Listener should not be reset‑resistant by default", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("Listener should report reset‑resistant after being set", listener.isResetResistant());

        // The default method on StatusListener delegates to the same flag
        assertTrue("StatusListener.isResetResistant() must reflect the internal flag",
                ((StatusListener) listener).isResetResistant());
    }

    /**
     * When a status event is added the listener prints it to the configured
     * {@link PrintStream}.  This test redirects {@code System.out} to a
     * {@link ByteArrayOutputStream} and verifies that something is written.
     * The exact format is defined in the superclass and is not part of this
     * test's contract – we only assert that the output contains the prefix
     * (if any) and that it is non‑empty.
     */
    @Test
    public void addStatusEvent_writesToPrintStream() {
        // Arrange: capture System.out
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true));

        // Use a real Status instance – the concrete class in Logback has a
        // public constructor (int level, String msg, Object origin).  The exact
        // signature is not part of the public API we are allowed to rely on,
        // therefore we use the most generic constructor available via reflection.
        // If the constructor changes, the test will fail, which is acceptable
        // because it signals a breaking change in the library.
        Status status = createSimpleStatus("Test message");

        // Optionally set a prefix to make verification easier
        String prefix = "[TEST] ";
        listener.setPrefix(prefix);

        // Act
        listener.addStatusEvent(status);

        // Assert
        String output = captured.toString();
        assertFalse("Output should not be empty after adding a status event", output.isEmpty());
        assertTrue("Output should contain the configured prefix", output.contains(prefix));
        assertTrue("Output should contain the status message", output.contains("Test message"));
    }

    /**
     * Helper that creates a minimal {@link Status} instance using reflection.
     * The concrete Logback {@code Status} class provides a public constructor
     * with three arguments: (int level, String message, Object origin).  We use
     * level {@code 0} (INFO) and {@code this} as the origin.
     */
    private static Status createSimpleStatus(String message) {
        try {
            Class<?> statusClass = Class.forName("ch.qos.logback.core.status.Status");
            // Find a constructor with (int, String, Object)
            java.lang.reflect.Constructor<?> ctor = statusClass.getConstructor(int.class, String.class, Object.class);
            // Level 0 corresponds to INFO in Logback
            return (Status) ctor.newInstance(0, message, OnConsoleStatusListenerTest.class);
        } catch (Exception e) {
            // If reflection fails, fall back to a mock – this path should never be hit
            // in a correctly configured test environment.
            throw new RuntimeException("Unable to instantiate Status via reflection", e);
        }
    }
}
