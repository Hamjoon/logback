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

    private OnConsoleStatusListener listener;
    private PrintStream originalOut;
    private ByteArrayOutputStream outContent;

    @Before
    public void setUp() {
        // keep a reference to the real System.out so we can restore it later
        originalOut = System.out;
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        listener = new OnConsoleStatusListener();
    }

    @After
    public void tearDown() {
        // restore the original System.out
        System.setOut(originalOut);
    }

    /**
     * Verify that the listener returns {@code System.out} as its print stream.
     */
    @Test
    public void testGetPrintStream() {
        assertSame("getPrintStream should return System.out", System.out, listener.getPrintStream());
    }

    /**
     * Verify life‑cycle start/stop behaviour.
     */
    @Test
    public void testStartAndStop() {
        assertFalse("Initially not started", listener.isStarted());

        listener.start();
        assertTrue("After start() it must be started", listener.isStarted());

        listener.stop();
        assertFalse("After stop() it must not be started", listener.isStarted());
    }

    /**
     * Verify prefix handling – default is {@code null} and can be changed.
     */
    @Test
    public void testPrefix() {
        assertNull("Default prefix should be null", listener.getPrefix());

        String prefix = "[MyPrefix] ";
        listener.setPrefix(prefix);
        assertEquals("Prefix should be updated", prefix, listener.getPrefix());
    }

    /**
     * Verify retrospective handling – default is {@code 0L}.
     */
    @Test
    public void testRetrospective() {
        assertEquals("Default retrospective should be 0", 0L, listener.getRetrospective());

        long newRetrospective = 12345L;
        listener.setRetrospective(newRetrospective);
        assertEquals("Retrospective should be updated", newRetrospective, listener.getRetrospective());
    }

    /**
     * Verify reset‑resistant flag – default {@code false}, can be set to {@code true}.
     */
    @Test
    public void testResetResistant() {
        assertFalse("Default reset resistant flag should be false", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("After setting true, flag must be true", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("After setting false again, flag must be false", listener.isResetResistant());
    }

    /**
     * Verify that {@code addStatusEvent} prints a formatted line to the console.
     * The test captures {@code System.out} and checks that the output contains
     * the message and, when a prefix is configured, that the prefix appears.
     */
    @Test
    public void testAddStatusEvent() {
        // Prepare a simple status object – use the public constructor that exists in Logback
        Status status = new Status(Status.StatusLevel.INFO, "Test message");

        // No prefix – just start the listener and add the event
        listener.start();
        listener.addStatusEvent(status);
        String outputWithoutPrefix = outContent.toString().trim();
        assertTrue("Output should contain the status message", outputWithoutPrefix.contains("Test message"));
        // The default prefix is null, so the output must not start with a '[' character
        assertFalse("Output should not start with a prefix when none is set", outputWithoutPrefix.startsWith("["));

        // Reset the captured stream for the next part of the test
        outContent.reset();

        // Set a prefix and add another status event
        String prefix = "[PREFIX] ";
        listener.setPrefix(prefix);
        listener.addStatusEvent(status);
        String outputWithPrefix = outContent.toString().trim();
        assertTrue("Output should contain the status message", outputWithPrefix.contains("Test message"));
        assertTrue("Output should start with the configured prefix", outputWithPrefix.startsWith(prefix));
    }

    /**
     * Verify that calling {@code addStatusEvent} with a {@code null} status does not
     * throw an exception and does not write anything to the console.
     */
    @Test
    public void testAddStatusEventWithNull() {
        listener.start();
        try {
            listener.addStatusEvent(null);
        } catch (Exception e) {
            fail("addStatusEvent(null) should not throw, but threw: " + e);
        }
        assertEquals("No output should be produced for a null status", "", outContent.toString());
    }

    /**
     * Verify that the listener correctly reports its {@code ContextAware} origin.
     */
    @Test
    public void testDeclaredOrigin() {
        // The origin of a freshly constructed listener should be the listener itself
        Object origin = listener.getDeclaredOrigin();
        assertSame("Declared origin must be the listener instance itself", listener, origin);
    }

    /**
     * Verify that the listener can be associated with a {@code Context} without error.
     */
    @Test
    public void testContextAssociation() {
        // Create a minimal Context implementation – Logback provides a concrete class,
        // but for the purpose of this test we can use a simple stub that fulfills the contract.
        Context dummyContext = new Context() {
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public StatusManager getStatusManager() { return null; }
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
        };

        // No exception should be thrown
        listener.setContext(dummyContext);
        assertSame("Context should be stored correctly", dummyContext, listener.getContext());
    }
}
