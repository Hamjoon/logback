package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Method;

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
        errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent, true));

        listener = new OnErrorConsoleStatusListener();
    }

    @After
    public void tearDown() {
        // restore original System.err
        System.setErr(originalErr);
    }

    /**
     * Verify that the protected {@code getPrintStream()} method returns {@code System.err}.
     */
    @Test
    public void testGetPrintStreamReturnsSystemErr() throws Exception {
        Method m = OnPrintStreamStatusListenerBase.class.getDeclaredMethod("getPrintStream");
        m.setAccessible(true);
        PrintStream ps = (PrintStream) m.invoke(listener);
        assertSame("getPrintStream should return System.err", System.err, ps);
    }

    /**
     * Verify the LifeCycle contract – start/stop and isStarted().
     */
    @Test
    public void testLifeCycle() {
        assertFalse("Initially not started", listener.isStarted());

        listener.start();
        assertTrue("After start it should be started", listener.isStarted());

        listener.stop();
        assertFalse("After stop it should not be started", listener.isStarted());
    }

    /**
     * Verify that the prefix set via {@code setPrefix()} appears in the output when a status event is added.
     */
    @Test
    public void testPrefixIsPrinted() {
        final String prefix = "[MY-PREFIX] ";
        listener.setPrefix(prefix);
        listener.start();

        // create a mock Status that returns a deterministic string via toString()
        Status mockStatus = Mockito.mock(Status.class);
        Mockito.when(mockStatus.toString()).thenReturn("MOCKED-STATUS");

        listener.addStatusEvent(mockStatus);

        String output = errContent.toString();
        assertThat("Output should contain the configured prefix", output, containsString(prefix));
        assertThat("Output should contain the status string", output, containsString("MOCKED-STATUS"));
    }

    /**
     * Verify that the retrospective value can be set and retrieved.
     */
    @Test
    public void testRetrospective() {
        // default retrospective (implementation dependent) – we just ensure the getter works
        long defaultRetrospective = listener.getRetrospective();

        long newRetrospective = 1234L;
        listener.setRetrospective(newRetrospective);
        assertEquals("Retrospective should be updated", newRetrospective, listener.getRetrospective());

        // restore default for sanity
        listener.setRetrospective(defaultRetrospective);
    }

    /**
     * Verify that {@code isResetResistant()} defaults to {@code false} and can be changed.
     */
    @Test
    public void testResetResistantFlag() {
        assertFalse("Default reset resistant flag should be false", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("Flag should be true after setting", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("Flag should be false after resetting", listener.isResetResistant());
    }

    /**
     * Verify that a status event is printed to {@code System.err}.
     * The test uses a mock Status whose {@code toString()} method returns a known value.
     */
    @Test
    public void testAddStatusEventPrintsToErr() {
        listener.start();

        Status mockStatus = Mockito.mock(Status.class);
        Mockito.when(mockStatus.toString()).thenReturn("TEST-STATUS-MESSAGE");

        listener.addStatusEvent(mockStatus);

        String output = errContent.toString();
        assertThat("Output should contain the mocked status message", output, containsString("TEST-STATUS-MESSAGE"));
    }

    /**
     * Verify that calling {@code addStatusEvent} when the listener is not started does not throw
     * and still writes to the stream (the base class does not guard against this, but the test
     * ensures no NPE occurs).
     */
    @Test
    public void testAddStatusEventWhenNotStarted() {
        // listener is not started here
        Status mockStatus = Mockito.mock(Status.class);
        Mockito.when(mockStatus.toString()).thenReturn("UNSTARTED-STATUS");

        // Should not throw
        listener.addStatusEvent(mockStatus);

        String output = errContent.toString();
        assertThat(output, containsString("UNSTARTED-STATUS"));
    }
}
