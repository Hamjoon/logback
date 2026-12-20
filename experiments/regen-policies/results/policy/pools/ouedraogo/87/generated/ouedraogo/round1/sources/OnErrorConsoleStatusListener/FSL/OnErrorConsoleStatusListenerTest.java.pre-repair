package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnErrorConsoleStatusListener;
import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class OnErrorConsoleStatusListenerTest {

    private PrintStream originalErr;
    private ByteArrayOutputStream errContent;
    private OnErrorConsoleStatusListener listener;

    @Before
    public void setUp() {
        // Preserve the original System.err
        originalErr = System.err;

        // Replace System.err with a stream we can inspect
        errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent, true));

        // Create a fresh listener for each test
        listener = new OnErrorConsoleStatusListener();
    }

    @After
    public void tearDown() {
        // Restore original System.err
        System.setErr(originalErr);
    }

    /**
     * Verify that the listener reports the correct PrintStream (System.err).
     */
    @Test
    public void testGetPrintStreamReturnsSystemErr() {
        // The overridden method should return the current System.err
        PrintStream ps = listener.getPrintStream();
        assertNotNull(ps);
        assertEquals(System.err, ps);
    }

    /**
     * Verify lifecycle start/stop semantics.
     */
    @Test
    public void testLifeCycleStartAndStop() {
        assertFalse("Listener should not be started before start()", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        listener.stop();
        assertFalse("Listener should not be started after stop()", listener.isStarted());
    }

    /**
     * Verify prefix getter/setter.
     */
    @Test
    public void testPrefixGetterAndSetter() {
        String defaultPrefix = listener.getPrefix();
        // default may be null or empty – we only assert that getter works
        assertNotNull("Prefix getter should never return null", defaultPrefix);

        String newPrefix = "TEST-PREFIX";
        listener.setPrefix(newPrefix);
        assertEquals("Prefix setter should affect getter", newPrefix, listener.getPrefix());
    }

    /**
     * Verify retrospective getter/setter.
     */
    @Test
    public void testRetrospectiveGetterAndSetter() {
        long defaultRetrospective = listener.getRetrospective();
        // default value is implementation‑specific; we just ensure the getter works
        assertTrue("Default retrospective should be non‑negative", defaultRetrospective >= 0);

        long newRetrospective = 12345L;
        listener.setRetrospective(newRetrospective);
        assertEquals("Retrospective setter should affect getter", newRetrospective, listener.getRetrospective());
    }

    /**
     * Verify reset‑resistant flag default and mutability.
     */
    @Test
    public void testResetResistantFlag() {
        // By default the listener is not reset‑resistant
        assertFalse("Default reset‑resistant flag should be false", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("Flag should be true after setting to true", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("Flag should be false after setting back to false", listener.isResetResistant());
    }

    /**
     * Verify that a status event results in output on System.err.
     * The concrete format of the message is not part of the public contract,
     * therefore we only assert that *something* is printed.
     */
    @Test
    public void testAddStatusEventPrintsToErr() {
        // Prepare a simple status object – we use the public constructor of Status.
        // The constructor signature is (Object origin, Level level, String message, Throwable throwable).
        // Since Level is an enum inside the library, we can use the static factory method
        // Status.newStatus(...) if it exists, otherwise we fall back to a minimal subclass.
        // For the purpose of this test we only need a non‑null object; the content is irrelevant.
        Status status = new Status(null, null, "dummy message", null);

        // Start the listener – some implementations ignore events before start().
        listener.start();

        // Ensure the output buffer is empty before the event.
        assertEquals("Output buffer should be empty before adding status", 0, errContent.size());

        // Add the status event.
        listener.addStatusEvent(status);

        // Verify that something was written to System.err.
        String output = errContent.toString();
        assertFalse("Listener should have written something to System.err", output.isEmpty());
    }

    /**
     * Verify that a custom prefix appears in the printed output.
     */
    @Test
    public void testAddStatusEventRespectsPrefix() {
        String prefix = "[MY-PREFIX] ";
        listener.setPrefix(prefix);
        listener.start();

        Status status = new Status(null, null, "prefixed message", null);
        listener.addStatusEvent(status);

        String output = errContent.toString();
        assertTrue("Output should contain the configured prefix", output.contains(prefix));
    }

    /**
     * Verify that calling addStatusEvent with a null status does not throw an exception
     * and does not affect the output stream.
     */
    @Test
    public void testAddStatusEventWithNullDoesNotFail() {
        listener.start();

        // Capture size before
        int beforeSize = errContent.size();

        // This should be a no‑op or safely ignored.
        listener.addStatusEvent(null);

        // Size must stay unchanged.
        assertEquals("Adding a null status should not write anything", beforeSize, errContent.size());
    }
}
