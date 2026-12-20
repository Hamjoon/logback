package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ConsoleAppender}.
 *
 * <p>The tests cover:</p>
 * <ul>
 *   <li>default target handling</li>
 *   <li>setting a valid target</li>
 *   <li>handling of an invalid target (warning path)</li>
 *   <li>the {@code withJansi} flag and its impact on the output stream</li>
 *   <li>the {@code start()} logic (including the JANSI fallback branch)</li>
 * </ul>
 *
 * <p>No external mocking frameworks are used – the tests instantiate real
 * Logback objects and rely on the public API only.</p>
 */
public class ConsoleAppenderTest {

    /**
     * Verify that a newly created {@link ConsoleAppender} uses {@code System.out}
     * as its default target.
     */
    @Test
    public void defaultTargetIsSystemOut() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        assertEquals("System.out", appender.getTarget());

        // start the appender and ensure the underlying OutputStream is the one
        // returned by ConsoleTarget.SystemOut
        appender.start();
        assertSame(ConsoleTarget.SystemOut.getStream(), appender.getOutputStream());
    }

    /**
     * Setting a valid target string should change the internal target and
     * the output stream after {@code start()}.
     */
    @Test
    public void setValidTargetChangesOutputStream() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // Change to System.err
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());

        // Starting the appender must now use the System.err stream
        appender.start();
        assertSame(ConsoleTarget.SystemErr.getStream(), appender.getOutputStream());
    }

    /**
     * Providing an invalid target string must leave the current target unchanged.
     * The method {@code setTarget} silently ignores unknown values after emitting
     * a warning status (which we do not inspect directly here).
     */
    @Test
    public void setInvalidTargetLeavesTargetUnchanged() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // Record the original target
        String originalTarget = appender.getTarget();

        // Attempt to set an illegal value
        appender.setTarget("   not-a-valid-target   ");

        // The target should remain the same (default System.out)
        assertEquals(originalTarget, appender.getTarget());

        // Starting the appender must still use the original stream
        appender.start();
        assertSame(ConsoleTarget.SystemOut.getStream(), appender.getOutputStream());
    }

    /**
     * The {@code withJansi} flag is {@code false} by default.
     * Verify accessor methods work as expected.
     */
    @Test
    public void withJansiDefaultsToFalse() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        assertFalse(appender.isWithJansi());

        // Explicitly enable it
        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi());
    }

    /**
     * When {@code withJansi} is enabled but the JANSI library is not present,
     * {@code start()} must fall back to the regular console stream.
     *
     * <p>The fallback path is exercised by the fact that the test classloader
     * does not contain {@code org.fusesource.jansi.AnsiConsole}.  Therefore the
     * reflective lookup in {@code wrapWithJansi} throws {@code ClassNotFoundException}
     * and the method returns the original {@code OutputStream}.</p>
     */
    @Test
    public void startWithJansiEnabledFallsBackWhenJansiAbsent() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // Enable JANSI – the library is not on the classpath in the test environment
        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi());

        // Keep the default target (System.out) and start the appender
        appender.start();

        // Because JANSI could not be loaded, the output stream must be the plain
        // System.out stream.
        assertSame(ConsoleTarget.SystemOut.getStream(), appender.getOutputStream());
    }

    /**
     * Ensure that the {@code start()} method respects the currently configured
     * target even when JANSI is enabled (fallback case).  This test repeats the
     * previous scenario but with {@code System.err} as the target.
     */
    @Test
    public void startWithJansiEnabledAndSystemErrFallsBack() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();

        // Switch to System.err and enable JANSI
        appender.setTarget("System.err");
        appender.setWithJansi(true);
        assertEquals("System.err", appender.getTarget());

        // Start the appender – JANSI class is missing, so we expect a fallback
        appender.start();

        // The fallback stream must be System.err's stream
        assertSame(ConsoleTarget.SystemErr.getStream(), appender.getOutputStream());
    }
}
