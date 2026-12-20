package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class OnConsoleStatusListenerTest {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream outContent;

    private OnConsoleStatusListener listener;

    @Before
    public void setUp() {
        // a fresh instance for each test
        listener = new OnConsoleStatusListener();
        // capture System.out
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @After
    public void tearDown() {
        // restore original System.out
        System.setOut(originalOut);
    }

    /**
     * ----------------------------------------------------------------------
     *  List of public methods inherited from OnPrintStreamStatusListenerBase
     * ----------------------------------------------------------------------
     *
     * void addStatusEvent(Status status)
     * void start()
     * String getPrefix()
     * void setPrefix(String prefix)
     * void setRetrospective(long retrospective)
     * long getRetrospective()
     * void stop()
     * boolean isStarted()
     * boolean isResetResistant()
     * void setResetResistant(boolean resetResistant)
     *
     * The class also inherits the protected method:
     *   protected PrintStream getPrintStream()
     * (tested via reflection)
     */

    /* --------------------------------------------------------------------
     *  Basic functionality tests
     * -------------------------------------------------------------------- */

    @Test
    public void testGetPrintStreamReturnsSystemOut() throws Exception {
        // getPrintStream is protected – use reflection to call it
        Method m = OnPrintStreamStatusListenerBase.class.getDeclaredMethod("getPrintStream");
        m.setAccessible(true);
        PrintStream ps = (PrintStream) m.invoke(listener);
        assertSame("getPrintStream should return System.out", System.out, ps);
    }

    @Test
    public void testLifecycleStartStop() {
        assertFalse("Listener should be stopped initially", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        listener.stop();
        assertFalse("Listener should be stopped after stop()", listener.isStarted());
    }

    @Test
    public void testPrefixSetAndGet() {
        String prefix = "[MyPrefix] ";
        listener.setPrefix(prefix);
        assertEquals("Prefix getter should return the value set by setter", prefix, listener.getPrefix());
    }

    @Test
    public void testRetrospectiveSetAndGet() {
        long retrospective = 123456L;
        listener.setRetrospective(retrospective);
        assertEquals("Retrospective getter should return the value set by setter",
                retrospective, listener.getRetrospective());
    }

    @Test
    public void testRetrospectiveNegativeValue() {
        long negative = -42L;
        listener.setRetrospective(negative);
        assertEquals("Negative retrospective values should be accepted",
                negative, listener.getRetrospective());
    }

    @Test
    public void testResetResistantFlag() {
        listener.setResetResistant(true);
        assertTrue("isResetResistant should reflect the value set to true", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("isResetResistant should reflect the value set to false", listener.isResetResistant());
    }

    /* --------------------------------------------------------------------
     *  addStatusEvent() functional tests
     * -------------------------------------------------------------------- */

    @Test
    public void testAddStatusEventPrintsMessage() {
        // create a simple Status (Level.ERROR, message)
        Status status = new Status(Status.Level.ERROR, "Test message for console");

        // ensure the listener is started – some implementations only print when started
        listener.start();

        listener.addStatusEvent(status);

        String output = outContent.toString();
        assertTrue("Console output should contain the status message", output.contains("Test message for console"));
    }

    @Test
    public void testAddStatusEventRespectsPrefix() {
        listener.setPrefix("[PREFIX] ");
        listener.start();

        Status status = new Status(Status.Level.WARN, "Warning message");
        listener.addStatusEvent(status);

        String output = outContent.toString();
        assertTrue("Output should start with the configured prefix", output.startsWith("[PREFIX] "));
    }

    @Test(expected = NullPointerException.class)
    public void testAddStatusEventWithNullThrowsException() {
        listener.start();
        // According to the contract of StatusListener, passing null should result in NPE
        listener.addStatusEvent(null);
    }

    /* --------------------------------------------------------------------
     *  Edge‑case tests for lifecycle and configuration after stop()
     * -------------------------------------------------------------------- */

    @Test
    public void testSetPrefixAfterStopDoesNotAffectStartedState() {
        listener.start();
        listener.stop();

        // changing configuration after stop should not restart the listener
        listener.setPrefix("newPrefix");
        assertFalse("Listener should remain stopped after configuration change", listener.isStarted());
    }

    @Test
    public void testMultipleStatusEventsAreAllPrinted() {
        listener.start();

        Status s1 = new Status(Status.Level.INFO, "first");
        Status s2 = new Status(Status.Level.INFO, "second");
        Status s3 = new Status(Status.Level.INFO, "third");

        listener.addStatusEvent(s1);
        listener.addStatusEvent(s2);
        listener.addStatusEvent(s3);

        String output = outContent.toString();
        assertTrue("Output should contain first message", output.contains("first"));
        assertTrue("Output should contain second message", output.contains("second"));
        assertTrue("Output should contain third message", output.contains("third"));
    }
}
