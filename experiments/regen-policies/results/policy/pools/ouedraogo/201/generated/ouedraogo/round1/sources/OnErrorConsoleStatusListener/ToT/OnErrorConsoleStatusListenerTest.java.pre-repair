package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.status.OnErrorConsoleStatusListener;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class OnErrorConsoleStatusListenerTest {

    private PrintStream originalErr;
    private ByteArrayOutputStream errContent;

    @Before
    public void setUpStreams() {
        // Preserve the original System.err
        originalErr = System.err;
        // Redirect System.err to a buffer so we can inspect what is printed
        errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));
    }

    @After
    public void restoreStreams() {
        // Restore original System.err
        System.setErr(originalErr);
    }

    /**
     * Verify that the listener returns System.err as its print stream.
     */
    @Test
    public void testGetPrintStreamReturnsSystemErr() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();
        assertSame("The print stream should be System.err", System.err, listener.getPrintStream());
    }

    /**
     * Verify the lifecycle methods start() / stop() and isStarted().
     */
    @Test
    public void testLifecycleStartStop() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // initially not started
        assertFalse("Listener should not be started before start()", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        listener.stop();
        assertFalse("Listener should not be started after stop()", listener.isStarted());
    }

    /**
     * Verify that the reset‑resistant flag can be toggled.
     */
    @Test
    public void testResetResistantFlag() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // default value (as defined by the interface default) is false
        assertFalse("Default reset resistant flag should be false", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("Flag should be true after setting to true", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("Flag should be false after setting back to false", listener.isResetResistant());
    }

    /**
     * Verify that prefix getter / setter work correctly.
     */
    @Test
    public void testPrefixGetterSetter() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // default prefix is null
        assertNull("Default prefix should be null", listener.getPrefix());

        String prefix = "[MyListener] ";
        listener.setPrefix(prefix);
        assertEquals("Prefix should be the one that was set", prefix, listener.getPrefix());
    }

    /**
     * Verify that retrospective getter / setter work correctly.
     */
    @Test
    public void testRetrospectiveGetterSetter() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // default retrospective is 0 (meaning no retrospective buffering)
        assertEquals("Default retrospective should be 0", 0L, listener.getRetrospective());

        long retrospective = 12345L;
        listener.setRetrospective(retrospective);
        assertEquals("Retrospective should be the value that was set", retrospective, listener.getRetrospective());
    }

    /**
     * Verify that addStatusEvent does not throw and writes something to the error stream.
     * We use a Mockito mock for Status because the concrete constructor is not part of the public API
     * provided in the exercise.
     */
    @Test
    public void testAddStatusEventWritesToErrorStream() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // Create a mock Status object – the listener only needs a non‑null reference.
        Status mockStatus = Mockito.mock(Status.class);
        // Ensure start() is called so that the listener is ready to process events.
        listener.start();

        // The method under test
        listener.addStatusEvent(mockStatus);

        // Verify that something was written to System.err.
        // The exact format is not specified, we only assert that the buffer is not empty.
        String output = errContent.toString();
        assertFalse("addStatusEvent should produce some output on System.err", output.isEmpty());
    }

    /**
     * Verify that the listener can be associated with a Context without side effects.
     * The Context interface is part of the public API; we use a simple mock for it.
     */
    @Test
    public void testSetAndGetContext() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // Mockito mock for Context (interface, allowed to mock)
        Context mockContext = Mockito.mock(Context.class);
        listener.setContext(mockContext);
        assertSame("The context retrieved should be the one that was set", mockContext, listener.getContext());
    }
}
