package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class OnErrorConsoleStatusListenerTest {

    private PrintStream originalErr;
    private ByteArrayOutputStream errContent;
    private OnErrorConsoleStatusListener listener;

    @Before
    public void setUp() {
        // keep original System.err so we can restore it later
        originalErr = System.err;

        // replace System.err with a stream we can inspect
        errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent, true));

        // create the listener and give it a (mock) context – the base class expects a context
        listener = new OnErrorConsoleStatusListener();
        Context mockContext = Mockito.mock(Context.class);
        listener.setContext(mockContext);
    }

    @After
    public void tearDown() {
        // restore the original System.err
        System.setErr(originalErr);
    }

    /**
     * Verify that the listener returns the current System.err instance.
     */
    @Test
    public void testGetPrintStreamReturnsSystemErr() {
        // The listener should delegate to System.err
        PrintStream ps = listener.getPrintStream();
        assertSame("PrintStream should be System.err", System.err, ps);
    }

    /**
     * Verify start/stop lifecycle behaviour.
     */
    @Test
    public void testLifeCycleStartStop() {
        assertFalse("Listener should not be started initially", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        listener.stop();
        assertFalse("Listener should not be started after stop()", listener.isStarted());
    }

    /**
     * Verify prefix getter and setter work correctly.
     */
    @Test
    public void testPrefixGetterSetter() {
        String defaultPrefix = listener.getPrefix(); // could be null or empty depending on implementation
        assertThat(defaultPrefix, anyOf(nullValue(), equalTo("")));

        String newPrefix = "[TEST] ";
        listener.setPrefix(newPrefix);
        assertEquals("Prefix getter should return the value set via setter", newPrefix, listener.getPrefix());
    }

    /**
     * Verify retrospective getter and setter work correctly.
     */
    @Test
    public void testRetrospectiveGetterSetter() {
        long defaultRetrospective = listener.getRetrospective();
        assertEquals("Default retrospective should be 0", 0L, defaultRetrospective);

        long newRetrospective = 12345L;
        listener.setRetrospective(newRetrospective);
        assertEquals("Retrospective getter should return the value set via setter",
                newRetrospective, listener.getRetrospective());
    }

    /**
     * Verify reset‑resistant flag handling.
     */
    @Test
    public void testResetResistantFlag() {
        // default implementation in the base class returns false
        assertFalse("Default reset‑resistant flag should be false", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("After setting to true, flag should be true", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("After resetting to false, flag should be false", listener.isResetResistant());
    }

    /**
     * Verify that a status event results in something being written to System.err.
     * The exact format of the output is not part of the public contract, so we
     * only assert that the output contains the status message and, if a prefix
     * is configured, that the prefix appears as well.
     */
    @Test
    public void testAddStatusEventWritesToErr() {
        // Prepare a simple status object.  We use a mock because the concrete
        // constructor signature of Status is not part of the public API we are
        // allowed to depend on.
        Status mockStatus = Mockito.mock(Status.class);
        String message = "sample status message";
        Mockito.when(mockStatus.getMessage()).thenReturn(message);
        // toString() of Status typically includes the message; we make sure it does.
        Mockito.when(mockStatus.toString()).thenReturn(message);

        // Configure a prefix so we can check that the listener respects it.
        String prefix = "[PREFIX] ";
        listener.setPrefix(prefix);
        listener.start(); // start the listener – some implementations ignore events before start

        // Act: send the status event
        listener.addStatusEvent(mockStatus);

        // Flush the stream to be sure all data is captured
        System.err.flush();

        String output = errContent.toString();
        assertThat("Output should not be empty after a status event", output, not(isEmptyOrNullString()));
        assertThat("Output should contain the prefix", output, containsString(prefix));
        assertThat("Output should contain the status message", output, containsString(message));
    }

    /**
     * Verify that calling addStatusEvent when the listener is not started still
     * writes to the stream (the base class does not guard against this, but we
     * document the observed behaviour).
     */
    @Test
    public void testAddStatusEventWhenNotStarted() {
        Status mockStatus = Mockito.mock(Status.class);
        Mockito.when(mockStatus.getMessage()).thenReturn("msg");
        Mockito.when(mockStatus.toString()).thenReturn("msg");

        // No explicit start()
        listener.addStatusEvent(mockStatus);
        System.err.flush();

        String output = errContent.toString();
        assertThat("Even when not started, a status event should be printed", output, containsString("msg"));
    }
}
