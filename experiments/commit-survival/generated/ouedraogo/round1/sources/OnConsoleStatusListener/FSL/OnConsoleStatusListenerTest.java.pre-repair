package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class OnConsoleStatusListenerTest {

    private PrintStream originalOut;
    private ByteArrayOutputStream baos;
    private PrintStream testOut;

    @Before
    public void setUpStreams() {
        // Preserve the original System.out
        originalOut = System.out;

        // Create a stream we can inspect
        baos = new ByteArrayOutputStream();
        testOut = new PrintStream(baos);
        System.setOut(testOut);
    }

    @After
    public void restoreStreams() {
        // Restore original System.out so other tests are not affected
        System.setOut(originalOut);
    }

    /**
     * Verify that the listener reports {@code System.out} as its print stream.
     */
    @Test
    public void testGetPrintStreamReturnsSystemOut() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        assertSame("The print stream must be System.out", System.out, listener.getPrintStream());
    }

    /**
     * Basic LifeCycle tests – start, stop and the corresponding state flags.
     */
    @Test
    public void testLifeCycleStartStop() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // initially not started
        assertFalse("Listener should not be started before start()", listener.isStarted());

        // start the listener
        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // stop the listener
        listener.stop();
        assertFalse("Listener should not be started after stop()", listener.isStarted());
    }

    /**
     * Verify prefix handling – default is {@code null}, can be set and retrieved.
     */
    @Test
    public void testPrefixHandling() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // default prefix should be null
        assertNull("Default prefix should be null", listener.getPrefix());

        // set a custom prefix and read it back
        String customPrefix = "[MyPrefix] ";
        listener.setPrefix(customPrefix);
        assertEquals("Prefix getter must return the value set via setter", customPrefix, listener.getPrefix());
    }

    /**
     * Verify retrospective handling – default is 0L, can be set and retrieved.
     */
    @Test
    public void testRetrospectiveHandling() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // default retrospective should be 0
        assertEquals("Default retrospective should be 0", 0L, listener.getRetrospective());

        // set a custom retrospective value
        long retrospective = 123456L;
        listener.setRetrospective(retrospective);
        assertEquals("Retrospective getter must return the value set via setter", retrospective, listener.getRetrospective());
    }

    /**
     * Verify the reset‑resistant flag – default is {@code false}, can be toggled.
     */
    @Test
    public void testResetResistantFlag() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // default should be false
        assertFalse("Listener should not be reset‑resistant by default", listener.isResetResistant());

        // enable reset‑resistance
        listener.setResetResistant(true);
        assertTrue("Listener should be reset‑resistant after setting to true", listener.isResetResistant());

        // disable again
        listener.setResetResistant(false);
        assertFalse("Listener should not be reset‑resistant after setting to false", listener.isResetResistant());
    }

    /**
     * Verify that {@code addStatusEvent} prints a formatted line to the
     * underlying {@link PrintStream}. We capture {@code System.out} and inspect
     * the produced text.
     *
     * The concrete implementation of {@code OnPrintStreamStatusListenerBase}
     * formats the status by invoking {@code status.toString()} (or
     * {@code status.getMessage()}) – both are covered by the mock.
     */
    @Test
    public void testAddStatusEventWritesToPrintStream() {
        // Arrange
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.start();

        // Prepare a mock Status that returns a known message when toString() is called.
        Status mockStatus = Mockito.mock(Status.class);
        Mockito.when(mockStatus.toString()).thenReturn("Mocked status message");

        // Act
        listener.addStatusEvent(mockStatus);
        testOut.flush(); // ensure everything is written to the ByteArrayOutputStream

        // Assert
        String output = baos.toString();
        assertNotNull("Output should not be null", output);
        assertTrue("Output must contain the mocked status message", output.contains("Mocked status message"));
    }

    /**
     * Verify that a prefix, when set, appears in the output generated by
     * {@code addStatusEvent}.
     */
    @Test
    public void testAddStatusEventRespectsPrefix() {
        // Arrange
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.setPrefix("[TEST] ");
        listener.start();

        Status mockStatus = Mockito.mock(Status.class);
        Mockito.when(mockStatus.toString()).thenReturn("another message");

        // Act
        listener.addStatusEvent(mockStatus);
        testOut.flush();

        // Assert
        String output = baos.toString();
        assertTrue("Output must contain the configured prefix", output.contains("[TEST] "));
        assertTrue("Output must contain the status message", output.contains("another message"));
    }

    /**
     * Ensure that calling {@code addStatusEvent} when the listener has not been
     * started does not throw an exception and still writes to the stream.
     * (The base class does not guard against this, but the test guarantees
     * graceful handling.)
     */
    @Test
    public void testAddStatusEventWhenNotStarted() {
        // Arrange
        OnConsoleStatusListener listener = new OnConsoleStatusListener(); // not started

        Status mockStatus = Mockito.mock(Status.class);
        Mockito.when(mockStatus.toString()).thenReturn("message while stopped");

        // Act & Assert – no exception expected
        listener.addStatusEvent(mockStatus);
        testOut.flush();

        String output = baos.toString();
        assertTrue("Even when not started, the message should be printed", output.contains("message while stopped"));
    }
}
