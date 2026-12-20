package ch.qos.logback.core;

import ch.qos.logback.core.joran.spi.ConsoleTarget;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.OutputStream;

import static org.junit.Assert.*;

public class ConsoleAppenderTest {

    private ConsoleAppender<Object> appender;

    @Before
    public void setUp() {
        appender = new ConsoleAppender<>();
    }

    @After
    public void tearDown() {
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Verify that a valid target string updates the internal target
     * and that {@link ConsoleAppender#getTarget()} returns the expected name.
     */
    @Test
    public void testSetAndGetTarget_Valid() {
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());

        // internal field is protected; we can infer correctness by checking the output stream after start()
        appender.start();
        OutputStream out = appender.getOutputStream();
        assertSame(System.err, out);
        appender.stop();
    }

    /**
     * Verify that an invalid target string does **not** change the target.
     * The default target is {@link ConsoleTarget#SystemOut}.
     */
    @Test
    public void testSetTarget_InvalidValue_IsIgnored() {
        // default is System.out
        assertEquals("System.out", appender.getTarget());

        appender.setTarget("invalidTargetName");
        // target should remain unchanged
        assertEquals("System.out", appender.getTarget());

        // start and ensure the output stream is still System.out
        appender.start();
        OutputStream out = appender.getOutputStream();
        assertSame(System.out, out);
        appender.stop();
    }

    /**
     * Passing {@code null} to {@link ConsoleAppender#setTarget(String)} should
     * result in a {@link NullPointerException} because the method invokes
     * {@code value.trim()} without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testSetTarget_Null_ThrowsNPE() {
        appender.setTarget(null);
    }

    /**
     * The default value of the {@code withJansi} flag is {@code false}.
     */
    @Test
    public void testIsWithJansi_DefaultsToFalse() {
        assertFalse(appender.isWithJansi());
    }

    /**
     * Setter and getter for the {@code withJansi} flag work as expected.
     */
    @Test
    public void testSetWithJansi_ToggleFlag() {
        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi());

        appender.setWithJansi(false);
        assertFalse(appender.isWithJansi());
    }

    /**
     * When {@code withJansi} is {@code false}, {@link ConsoleAppender#start()}
     * should set the output stream to the plain {@link ConsoleTarget} stream
     * (System.out by default).
     */
    @Test
    public void testStart_WithoutJansi_UsesPlainConsoleStream() {
        // ensure default target is System.out
        assertEquals("System.out", appender.getTarget());

        appender.start();
        OutputStream out = appender.getOutputStream();
        assertSame(System.out, out);
        appender.stop();
    }

    /**
     * When {@code withJansi} is {@code true} but the JANSI library is not
     * present on the classpath, {@code wrapWithJansi} should fall back to the
     * original console stream without throwing an exception.
     * (The test environment does not contain JANSI, so this path is exercised.)
     */
    @Test
    public void testStart_WithJansi_ClassNotFound_FallsBackToPlainStream() {
        appender.setWithJansi(true);
        // keep default target (System.out)
        appender.start();

        OutputStream out = appender.getOutputStream();
        // fallback should be the original System.out stream
        assertSame(System.out, out);
        appender.stop();
    }

    /**
     * Verify that {@code start()} respects a custom target when JANSI is disabled.
     */
    @Test
    public void testStart_WithCustomTarget_NoJansi() {
        appender.setTarget("System.err"); // switch to System.err
        appender.start();

        OutputStream out = appender.getOutputStream();
        assertSame(System.err, out);
        appender.stop();
    }

    /**
     * Edge case: calling {@code start()} multiple times should not change the
     * output stream after the first successful start.
     */
    @Test
    public void testStart_MultipleCalls_Idempotent() {
        appender.start();
        OutputStream first = appender.getOutputStream();

        // second start should be a no‑op (still the same stream)
        appender.start();
        OutputStream second = appender.getOutputStream();

        assertSame(first, second);
        appender.stop();
    }
}
