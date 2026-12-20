package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class OnConsoleStatusListenerTest {

    private PrintStream originalOut;

    @Before
    public void setUp() {
        // keep a reference to the original System.out so we can restore it later
        originalOut = System.out;
    }

    @After
    public void tearDown() {
        // restore the original System.out to avoid side‑effects on other tests
        System.setOut(originalOut);
    }

    /**
     * The listener should delegate to {@code System.out}.  By swapping the global
     * {@code System.out} with a {@link ByteArrayOutputStream} we can verify that
     * {@link OnConsoleStatusListener#getPrintStream()} really returns the current
     * standard output stream.
     */
    @Test
    public void testGetPrintStreamReturnsSystemOut() {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        assertSame("The listener must return the current System.out", System.out, listener.getPrintStream());
    }

    /**
     * Verify the LifeCycle contract: {@code start()} puts the listener in the
     * started state and {@code stop()} clears it.
     */
    @Test
    public void testLifecycleStartStop() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        assertFalse("Initially the listener must not be started", listener.isStarted());

        listener.start();
        assertTrue("After start() the listener must be started", listener.isStarted());

        listener.stop();
        assertFalse("After stop() the listener must not be started", listener.isStarted());
    }

    /**
     * The prefix is an optional string that is printed before each status line.
     * It can be set and retrieved via {@code setPrefix}/{@code getPrefix}.
     */
    @Test
    public void testPrefixSetAndGet() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        assertNull("Default prefix should be null", listener.getPrefix());

        String expectedPrefix = "[myPrefix] ";
        listener.setPrefix(expectedPrefix);
        assertEquals("Prefix must be stored correctly", expectedPrefix, listener.getPrefix());
    }

    /**
     * The retrospective window defines how far back (in milliseconds) the listener
     * should scan for past status events when it is started.  The default value
     * is {@code 0L}.  The getter/setter pair must work symmetrically.
     */
    @Test
    public void testRetrospectiveSetAndGet() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        assertEquals("Default retrospective should be 0", 0L, listener.getRetrospective());

        long newRetrospective = 12345L;
        listener.setRetrospective(newRetrospective);
        assertEquals("Retrospective must be stored correctly", newRetrospective, listener.getRetrospective());
    }

    /**
     * By default a listener is not reset‑resistant.  The flag can be toggled
     * via {@code setResetResistant} and read with {@code isResetResistant}.
     */
    @Test
    public void testResetResistantFlag() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        assertFalse("Listener should not be reset‑resistant by default", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("Listener must report reset‑resistant after being set", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("Listener must report non‑reset‑resistant after being cleared", listener.isResetResistant());
    }

    /**
     * When a {@link Status} event is added the listener prints a line to the
     * underlying {@link PrintStream}.  We replace {@code System.out} with a
     * {@link ByteArrayOutputStream} and inject a Mockito mock {@link Status}
     * whose {@code toString()} returns a known value.  The test asserts that
     * the printed line contains both the configured prefix (if any) and the
     * mocked status string.
     */
    @Test
    public void testAddStatusEventPrintsToConsole() {
        // Capture the output
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        // Prepare the listener
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        String prefix = "[test] ";
        listener.setPrefix(prefix);
        listener.start(); // start the listener so that internal state is ready

        // Create a mock Status whose toString() returns a predictable value
        Status mockStatus = mock(Status.class);
        when(mockStatus.toString()).thenReturn("MOCK_STATUS_MESSAGE");

        // Invoke the method under test
        listener.addStatusEvent(mockStatus);

        // Flush and examine the captured output
        System.out.flush();
        String output = baos.toString();

        // The output should contain the prefix and the mocked status message
        assertThat("Output must contain the configured prefix", output, containsString(prefix));
        assertThat("Output must contain the status' toString()", output, containsString("MOCK_STATUS_MESSAGE"));
    }
}
