package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class OnConsoleStatusListenerTest {

    private PrintStream originalOut;
    private ByteArrayOutputStream testOut;

    @Before
    public void setUpStreams() {
        // keep the original System.out so we can restore it later
        originalOut = System.out;
        testOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(testOut));
    }

    @After
    public void restoreStreams() {
        System.setOut(originalOut);
    }

    /**
     * Helper to create a simple {@link Status} instance.
     * The concrete Logback {@code Status} class has a constructor
     * {@code Status(int level, String message)} where the level constants
     * are defined in the class itself (INFO, WARN, ERROR, …).
     */
    private Status createStatus(String message) {
        // Use the ERROR level for visibility in the output.
        return new Status(Status.ERROR, message);
    }

    // -----------------------------------------------------------------
    // List of public methods (including inherited) of OnConsoleStatusListener
    // -----------------------------------------------------------------
    // void addStatusEvent(Status status)
    // void start()
    // void stop()
    // boolean isStarted()
    // String getPrefix()
    // void setPrefix(String prefix)
    // long getRetrospective()
    // void setRetrospective(long retrospective)
    // boolean isResetResistant()
    // void setResetResistant(boolean resetResistant)
    // -----------------------------------------------------------------

    @Test
    public void testGetPrintStreamReturnsSystemOut() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        // The overridden method should return the current System.out
        assertSame(System.out, listener.getPrintStream());
    }

    @Test
    public void testLifecycleStartStop() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        assertFalse("Listener should be stopped before start()", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        listener.stop();
        assertFalse("Listener should be stopped after stop()", listener.isStarted());
    }

    @Test
    public void testPrefixGetterSetter() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // default prefix is null
        assertNull(listener.getPrefix());

        listener.setPrefix("TEST-PREFIX");
        assertEquals("TEST-PREFIX", listener.getPrefix());

        // Setting null should be allowed and result in a null prefix
        listener.setPrefix(null);
        assertNull(listener.getPrefix());
    }

    @Test
    public void testRetrospectiveGetterSetter() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // default retrospective is 0 (no retrospective logging)
        assertEquals(0L, listener.getRetrospective());

        listener.setRetrospective(12345L);
        assertEquals(12345L, listener.getRetrospective());

        // Edge case: negative retrospective – the base class stores the value as‑is
        listener.setRetrospective(-1L);
        assertEquals(-1L, listener.getRetrospective());
    }

    @Test
    public void testResetResistantFlag() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // default is false
        assertFalse(listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue(listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse(listener.isResetResistant());
    }

    @Test
    public void testAddStatusEventWhenStarted() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.start();

        Status status = createStatus("Hello world");
        listener.addStatusEvent(status);

        // The base implementation prints the prefix (if any) and the message.
        // Since we did not set a prefix, we only expect the message to appear.
        String output = testOut.toString();
        assertTrue("Output should contain the status message", output.contains("Hello world"));
    }

    @Test
    public void testAddStatusEventWhenStoppedDoesNotPrint() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        // Intentionally NOT starting the listener
        Status status = createStatus("Should not appear");
        listener.addStatusEvent(status);

        String output = testOut.toString();
        assertFalse("Output must be empty when listener is not started", output.contains("Should not appear"));
    }

    @Test
    public void testAddStatusEventWithNullStatusThrowsNPE() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.start();

        try {
            listener.addStatusEvent(null);
            fail("Expected NullPointerException when adding null status");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }

    @Test
    public void testMultipleStatusEventsArePrintedInOrder() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.start();

        listener.addStatusEvent(createStatus("first"));
        listener.addStatusEvent(createStatus("second"));
        listener.addStatusEvent(createStatus("third"));

        String output = testOut.toString();

        // Verify that all three messages appear and in the correct order
        int firstIdx = output.indexOf("first");
        int secondIdx = output.indexOf("second");
        int thirdIdx = output.indexOf("third");

        assertTrue("First message should be present", firstIdx >= 0);
        assertTrue("Second message should be present", secondIdx >= 0);
        assertTrue("Third message should be present", thirdIdx >= 0);
        assertTrue("Messages should be printed in order", firstIdx < secondIdx && secondIdx < thirdIdx);
    }

    @Test
    public void testPrefixIsPrintedWhenSet() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.setPrefix("[MY-PREFIX]");
        listener.start();

        listener.addStatusEvent(createStatus("prefixed message"));

        String output = testOut.toString();
        assertTrue("Output should contain the configured prefix", output.contains("[MY-PREFIX]"));
        assertTrue("Output should contain the status message", output.contains("prefixed message"));
    }

    @Test
    public void testLifecycleIdempotence() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // Calling start() multiple times should not break the started flag
        listener.start();
        listener.start();
        assertTrue(listener.isStarted());

        // Calling stop() multiple times should keep the stopped flag
        listener.stop();
        listener.stop();
        assertFalse(listener.isStarted());
    }

    @Test
    public void testContextAwareMethodsDoNotThrow() {
        // Although not directly part of OnConsoleStatusListener's public API,
        // the class inherits ContextAwareBase. Ensure those methods work without NPE.
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // set a dummy context (null is allowed – the implementation guards against NPE)
        listener.setContext(null);
        assertNull(listener.getContext());

        // Adding informational messages should not throw
        listener.addInfo("info message");
        listener.addWarn("warn message");
        listener.addError("error message");

        // No assertions needed – the test passes if no exception is thrown
    }
}
