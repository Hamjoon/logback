package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ContextAware;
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
import static org.hamcrest.Matchers.*;

public class OnConsoleStatusListenerTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream baos;

    @Before
    public void setUp() {
        baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));
    }

    @After
    public void tearDown() {
        System.setOut(originalOut);
    }

    /**
     * Verify that a status event is printed to {@code System.out}
     * using the default (no prefix) configuration.
     */
    @Test
    public void testAddStatusEventPrintsMessage() {
        // Arrange
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.start();

        Status mockStatus = Mockito.mock(Status.class);
        Mockito.when(mockStatus.toString()).thenReturn("TEST_STATUS_MESSAGE");

        // Act
        listener.addStatusEvent(mockStatus);

        // Assert
        String output = baos.toString();
        assertThat(output, containsString("TEST_STATUS_MESSAGE"));
    }

    /**
     * Verify that a user‑defined prefix is emitted before the status message.
     */
    @Test
    public void testPrefixIsPrinted() {
        // Arrange
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.setPrefix("[MY-PREFIX] ");
        listener.start();

        Status mockStatus = Mockito.mock(Status.class);
        Mockito.when(mockStatus.toString()).thenReturn("STATUS_WITH_PREFIX");

        // Act
        listener.addStatusEvent(mockStatus);

        // Assert
        String output = baos.toString();
        assertThat(output, startsWith("[MY-PREFIX] "));
        assertThat(output, containsString("STATUS_WITH_PREFIX"));
    }

    /**
     * Verify that no output is produced after the listener has been stopped.
     */
    @Test
    public void testNoOutputAfterStop() {
        // Arrange
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.start();

        Status mockStatus = Mockito.mock(Status.class);
        Mockito.when(mockStatus.toString()).thenReturn("SHOULD_NOT_APPEAR");

        // Act
        listener.stop();          // stop before sending the event
        listener.addStatusEvent(mockStatus);

        // Assert
        String output = baos.toString();
        assertThat(output, is(emptyString()));
    }

    /**
     * Verify that calling {@code addStatusEvent(null)} does not throw an exception
     * and does not produce any output.
     */
    @Test
    public void testAddStatusEventWithNullIsSafe() {
        // Arrange
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.start();

        // Act & Assert – should not throw
        listener.addStatusEvent(null);

        // No output expected
        String output = baos.toString();
        assertThat(output, is(emptyString()));
    }

    /**
     * Verify the LifeCycle contract: {@code isStarted()} reflects the current state.
     */
    @Test
    public void testLifeCycleIsStartedFlag() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        assertFalse("Listener should be stopped initially", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        listener.stop();
        assertFalse("Listener should be stopped after stop()", listener.isStarted());
    }

    /**
     * Verify that the default {@code getPrintStream()} implementation returns {@code System.out}.
     * This is indirectly verified by checking that the printed content appears in the
     * {@code ByteArrayOutputStream} we substituted for {@code System.out}.
     */
    @Test
    public void testGetPrintStreamPointsToSystemOut() {
        // Arrange
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.start();

        Status mockStatus = Mockito.mock(Status.class);
        Mockito.when(mockStatus.toString()).thenReturn("STREAM_CHECK");

        // Act
        listener.addStatusEvent(mockStatus);

        // Assert
        String output = baos.toString();
        assertThat(output, containsString("STREAM_CHECK"));
    }
}
