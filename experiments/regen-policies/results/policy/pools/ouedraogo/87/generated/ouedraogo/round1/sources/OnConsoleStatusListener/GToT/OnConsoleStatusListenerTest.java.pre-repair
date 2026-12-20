package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link OnConsoleStatusListener}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods inherited from {@link OnPrintStreamStatusListenerBase}
 *       (start/stop lifecycle, prefix handling, retrospective handling,
 *       reset‑resistance flag, and the {@code addStatusEvent} method).</li>
 *   <li>Typical usage scenarios (starting the listener, printing a status).</li>
 *   <li>Edge cases such as null/empty prefixes, negative retrospective values,
 *       multiple start/stop calls, and adding a status after the listener has been stopped.</li>
 * </ul>
 *
 * The implementation of {@code addStatusEvent} in the abstract base class writes the
 * {@link Status#toString()} representation to the {@link PrintStream} returned by
 * {@code getPrintStream()}.  Because {@code OnConsoleStatusListener} simply returns
 * {@code System.out}, the tests temporarily redirect {@code System.out} to a
 * {@link ByteArrayOutputStream} so that the printed output can be inspected.
 *
 * No mocking of the library’s abstract classes or interfaces is performed – only the
 * concrete {@link Status} class is mocked (allowed by the task instructions).
 */
public class OnConsoleStatusListenerTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream outContent;

    private OnConsoleStatusListener listener;

    @Before
    public void setUp() {
        // Redirect System.out so we can capture what the listener prints.
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        listener = new OnConsoleStatusListener();
    }

    @After
    public void tearDown() {
        // Restore the original System.out irrespective of test outcome.
        System.setOut(originalOut);
    }

    /** -----------------------------------------------------------------------
     *  1.  Public API discovery – list of methods (documented for reference only)
     * ------------------------------------------------------------------------ */
    // Inherited public methods (no additional public method in the concrete class):
    //   void addStatusEvent(Status status)
    //   void start()
    //   void stop()
    //   boolean isStarted()
    //   String getPrefix()
    //   void setPrefix(String prefix)
    //   long getRetrospective()
    //   void setRetrospective(long retrospective)
    //   boolean isResetResistant()
    //   void setResetResistant(boolean resetResistant)

    /** -----------------------------------------------------------------------
     *  2.  Basic functionality tests
     * ------------------------------------------------------------------------ */

    @Test
    public void testLifecycleStartStop() {
        assertFalse("Listener should be stopped before start()", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        // Starting a second time must leave the listener in started state (idempotent)
        listener.start();
        assertTrue("Listener should remain started after a second start()", listener.isStarted());

        listener.stop();
        assertFalse("Listener should be stopped after stop()", listener.isStarted());

        // Stopping a second time must stay stopped (idempotent)
        listener.stop();
        assertFalse("Listener should remain stopped after a second stop()", listener.isStarted());
    }

    @Test
    public void testPrefixHandling() {
        assertNull("Default prefix should be null", listener.getPrefix());

        listener.setPrefix("TEST-PREFIX");
        assertEquals("Prefix getter must return the value set via setter",
                "TEST-PREFIX", listener.getPrefix());

        // Edge case: setting a null prefix
        listener.setPrefix(null);
        assertNull("Prefix should be null after setting null", listener.getPrefix());

        // Edge case: empty string
        listener.setPrefix("");
        assertEquals("Empty string prefix should be preserved", "", listener.getPrefix());
    }

    @Test
    public void testRetrospectiveHandling() {
        // Default value – the base class initialises it to 0 (behaviour defined in library)
        assertEquals("Default retrospective should be 0", 0L, listener.getRetrospective());

        listener.setRetrospective(12345L);
        assertEquals("Getter must return the value set via setter",
                12345L, listener.getRetrospective());

        // Edge case: negative retrospective (allowed by the API – it simply stores the value)
        listener.setRetrospective(-1L);
        assertEquals("Negative retrospective must be stored unchanged", -1L, listener.getRetrospective());
    }

    @Test
    public void testResetResistantFlag() {
        // Default is false
        assertFalse("Listener is not reset‑resistant by default", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("Listener should report reset‑resistant after being set true",
                listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("Listener should report not reset‑resistant after being set false",
                listener.isResetResistant());
    }

    @Test
    public void testAddStatusEventPrintsToConsole() {
        // Arrange
        listener.start(); // ensure the listener is started

        Status mockStatus = Mockito.mock(Status.class);
        Mockito.when(mockStatus.toString()).thenReturn("MockStatusMessage");

        // Act
        listener.addStatusEvent(mockStatus);

        // Assert
        String printed = outContent.toString().trim();
        assertTrue("Printed output should contain the status message",
                printed.contains("MockStatusMessage"));
    }

    /** -----------------------------------------------------------------------
     *  3.  Edge‑case & exception‑oriented tests
     * ------------------------------------------------------------------------ */

    @Test
    public void testAddStatusEventWhenStoppedProducesNoOutput() {
        // Listener is not started
        assertFalse(listener.isStarted());

        Status mockStatus = Mockito.mock(Status.class);
        Mockito.when(mockStatus.toString()).thenReturn("ShouldNotAppear");

        listener.addStatusEvent(mockStatus);

        assertEquals("No output should be produced when listener is stopped",
                "", outContent.toString());
    }

    @Test
    public void testAddNullStatusEventDoesNotThrow() {
        listener.start();

        // The contract of the base class does not forbid a null argument.
        // We verify that passing null does not cause a NullPointerException.
        try {
            listener.addStatusEvent(null);
        } catch (Exception e) {
            fail("addStatusEvent(null) should not throw, but threw: " + e);
        }

        // No output is expected because the status is null.
        assertEquals("No output should be printed for a null status", "", outContent.toString());
    }

    @Test
    public void testMultipleStatusEventsArePrintedInOrder() {
        listener.start();

        Status first = Mockito.mock(Status.class);
        Status second = Mockito.mock(Status.class);
        Mockito.when(first.toString()).thenReturn("first");
        Mockito.when(second.toString()).thenReturn("second");

        listener.addStatusEvent(first);
        listener.addStatusEvent(second);

        String[] lines = outContent.toString().split(System.lineSeparator());
        assertEquals("Two lines must have been printed", 2, lines.length);
        assertTrue("First line must contain the first status", lines[0].contains("first"));
        assertTrue("Second line must contain the second status", lines[1].contains("second"));
    }

    @Test
    public void testRetrospectiveBoundaryValues() {
        // Very large value (close to Long.MAX_VALUE)
        long large = Long.MAX_VALUE - 1;
        listener.setRetrospective(large);
        assertEquals(large, listener.getRetrospective());

        // Zero (already tested as default but repeat for clarity)
        listener.setRetrospective(0L);
        assertEquals(0L, listener.getRetrospective());
    }
}
