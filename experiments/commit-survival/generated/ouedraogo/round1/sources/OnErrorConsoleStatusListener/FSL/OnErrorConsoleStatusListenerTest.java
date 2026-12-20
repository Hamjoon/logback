package ch.qos.logback.core.status;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for {@link OnErrorConsoleStatusListener}.
 *
 * The class under test only overrides {@link OnPrintStreamStatusListenerBase#getPrintStream()}
 * to return {@code System.err}.  The remaining behaviour (lifecycle handling,
 * prefix handling and the actual printing of {@link Status} objects) is inherited
 * from {@code OnPrintStreamStatusListenerBase}.  The tests therefore concentrate
 * on the following aspects:
 *
 * <ul>
 *   <li>the {@code getPrintStream()} implementation returns {@code System.err}</li>
 *   <li>the listener correctly participates in the {@link LifeCycle} contract</li>
 *   <li>prefix handling (setter / getter) works as expected</li>
 *   <li>the {@code isResetResistant()} flag can be toggled</li>
 *   <li>adding a {@link Status} event results in the expected text being written to {@code System.err}</li>
 * </ul>
 *
 * The tests capture {@code System.err} using a {@link ByteArrayOutputStream}
 * so that they do not pollute the real console output.
 */
public class OnErrorConsoleStatusListenerTest {

    private PrintStream originalErr;
    private ByteArrayOutputStream errContent;

    @Before
    public void setUpStreams() {
        originalErr = System.err;
        errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));
    }

    @After
    public void restoreStreams() {
        System.setErr(originalErr);
    }

    /**
     * Verify that {@code getPrintStream()} returns the current {@code System.err}
     * instance (which we have replaced with a test stream).
     */
    @Test
    public void testGetPrintStreamReturnsSystemErr() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();
        // The listener should return the *current* System.err (the test double)
        assertSame("getPrintStream() must return System.err", System.err, listener.getPrintStream());
    }

    /**
     * The listener implements {@link LifeCycle}.  After {@code start()} the
     * {@code isStarted()} flag must be true, and after {@code stop()} it must be false.
     */
    @Test
    public void testLifeCycleStartStop() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        assertFalse("Initially not started", listener.isStarted());

        listener.start();
        assertTrue("After start() listener must be started", listener.isStarted());

        listener.stop();
        assertFalse("After stop() listener must not be started", listener.isStarted());
    }

    /**
     * Prefix handling: the default prefix is {@code null}.  Setting a new
     * prefix must be reflected by {@code getPrefix()} and must appear in the
     * printed output of a {@link Status} event.
     */
    @Test
    public void testPrefixHandling() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // default prefix is null (or empty string depending on implementation)
        assertNull("Default prefix should be null", listener.getPrefix());

        String testPrefix = "[TEST] ";
        listener.setPrefix(testPrefix);
        assertEquals("Prefix setter/getter must work", testPrefix, listener.getPrefix());

        // Prepare a simple status object
        Status status = new Status(Status.ERROR, "prefix‑test‑message", this);
        listener.start(); // ensure the listener is started before receiving events
        listener.addStatusEvent(status);

        // Flush the stream to make sure all data is written
        System.err.flush();

        String output = errContent.toString();
        // The output must contain both the prefix and the message
        assertThat("Output must contain the configured prefix", output, containsString(testPrefix));
        assertThat("Output must contain the status message", output, containsString("prefix‑test‑message"));
    }

    /**
     * Verify that the {@code isResetResistant()} flag can be toggled via the
     * corresponding setter and that the getter (default method from
     * {@link StatusListener}) reflects the new value.
     */
    @Test
    public void testResetResistantFlag() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        // By default the listener is not reset‑resistant
        assertFalse("Default reset‑resistant flag must be false", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("After setting to true, flag must be true", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("After setting to false, flag must be false", listener.isResetResistant());
    }

    /**
     * Adding a {@link Status} event must result in something being written to
     * {@code System.err}.  The exact format depends on the base class, but we
     * can safely assert that the status message appears in the captured output.
     */
    @Test
    public void testAddStatusEventWritesToErr() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();
        listener.start();

        String message = "unique‑status‑message‑12345";
        Status status = new Status(Status.WARN, message, this);
        listener.addStatusEvent(status);

        System.err.flush();
        String output = errContent.toString();

        assertThat("The status message must be present in System.err output",
                output, containsString(message));
    }

    /**
     * Verify that {@code setRetrospective(long)} and {@code getRetrospective()}
     * round‑trip correctly.  The retrospective value influences which historic
     * status events are printed when the listener starts; we only test the
     * accessor behaviour here.
     */
    @Test
    public void testRetrospectiveAccessor() {
        OnErrorConsoleStatusListener listener = new OnErrorConsoleStatusListener();

        long retrospective = 1234L;
        listener.setRetrospective(retrospective);
        assertEquals("Retrospective getter must return the value set via setter",
                retrospective, listener.getRetrospective());
    }
}
