package ch.qos.logback.core.status;

import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.Context;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class OnConsoleStatusListenerTest {

    private PrintStream originalOut;
    private ByteArrayOutputStream capturedOut;

    @Before
    public void setUp() {
        // Preserve the original System.out so we can restore it later
        originalOut = System.out;
        capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));
    }

    @After
    public void tearDown() {
        // Restore the original System.out to avoid side‑effects on other tests
        System.setOut(originalOut);
    }

    /**
     * Verify that {@link OnConsoleStatusListener#getPrintStream()} returns the
     * current {@code System.out} instance.
     */
    @Test
    public void testGetPrintStreamReturnsSystemOut() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        // The listener should use the *current* System.out (which we replaced in setUp)
        assertSame(System.out, listener.getPrintStream());
    }

    /**
     * The listener implements {@link LifeCycle}. After {@code start()} is called
     * {@link LifeCycle#isStarted()} must return {@code true}. After {@code stop()}
     * it must return {@code false}.
     */
    @Test
    public void testLifeCycleStartStop() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        assertFalse("Listener should be stopped before start()", listener.isStarted());

        listener.start();
        assertTrue("Listener should be started after start()", listener.isStarted());

        listener.stop();
        assertFalse("Listener should be stopped after stop()", listener.isStarted());
    }

    /**
     * Verify prefix handling – the prefix set via {@code setPrefix()} must be
     * returned by {@code getPrefix()} and must appear in the printed output.
     */
    @Test
    public void testPrefixIsAppliedToOutput() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.setPrefix("[TEST] ");

        assertEquals("[TEST] ", listener.getPrefix());

        listener.start();

        // Create a simple Status instance (level INFO, no throwable)
        Status status = new Status(Status.INFO, "prefix‑test‑message", null);
        listener.addStatusEvent(status);

        String out = capturedOut.toString();

        // The output must contain our prefix and the message text
        assertTrue("Output should contain the configured prefix", out.contains("[TEST] "));
        assertTrue("Output should contain the status message", out.contains("prefix‑test‑message"));
    }

    /**
     * Verify that the retrospective property can be set and retrieved.
     * The default value is defined by the base class (normally 0). We only
     * check that the getter returns what we set.
     */
    @Test
    public void testRetrospectiveProperty() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // default (implementation defined) – we just ensure the getter works
        long defaultRetrospective = listener.getRetrospective();

        // Change the value and verify the getter reflects the change
        listener.setRetrospective(1234L);
        assertEquals(1234L, listener.getRetrospective());

        // Restore default to avoid side effects
        listener.setRetrospective(defaultRetrospective);
    }

    /**
     * Verify the reset‑resistant flag behaviour.
     */
    @Test
    public void testResetResistantFlag() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();

        // By default the listener is *not* reset‑resistant
        assertFalse("Default reset‑resistant flag should be false", listener.isResetResistant());

        listener.setResetResistant(true);
        assertTrue("After setting to true, flag must be true", listener.isResetResistant());

        listener.setResetResistant(false);
        assertFalse("After resetting to false, flag must be false", listener.isResetResistant());
    }

    /**
     * Adding a {@link Status} with a multi‑line message must result in the
     * whole message being printed (the base class prints the message as‑is).
     */
    @Test
    public void testMultiLineStatusMessagePrinted() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.start();

        String multiLineMessage = "first line\nsecond line\nthird line";
        Status status = new Status(Status.WARN, multiLineMessage, null);
        listener.addStatusEvent(status);

        String out = capturedOut.toString();

        // The output must contain each line of the message
        assertTrue("Output should contain first line", out.contains("first line"));
        assertTrue("Output should contain second line", out.contains("second line"));
        assertTrue("Output should contain third line", out.contains("third line"));
    }

    /**
     * Verify that a {@code null} {@link Status} does not cause a NullPointerException
     * and does not produce output.
     */
    @Test
    public void testAddNullStatusEvent() {
        OnConsoleStatusListener listener = new OnConsoleStatusListener();
        listener.start();

        // This should be a no‑op and must not throw
        listener.addStatusEvent(null);

        // No output should have been produced
        assertEquals("No output expected when adding a null status", "", capturedOut.toString());
    }
}
