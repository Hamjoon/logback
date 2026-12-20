package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.util.Loader;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConsoleAppender}.
 *
 * The suite covers:
 * <ul>
 *   <li>All public methods declared in {@code ConsoleAppender}.</li>
 *   <li>Typical usage scenarios (valid target, JANSI flag).</li>
 *   <li>Edge‑cases and error handling (null target, unknown target, JANSI class missing).</li>
 *   <li>Behaviour of the overridden {@code start()} method.</li>
 * </ul>
 *
 * No external mocking frameworks are used – the tests rely solely on the
 * public API and reflection to inspect internal state where necessary.
 */
public class ConsoleAppenderTest {

    /**
     * Helper to obtain the current {@link ConsoleTarget} used by the appender
     * via reflection (the field is protected, not public).
     */
    private ConsoleTarget getCurrentTarget(ConsoleAppender<?> appender) throws Exception {
        java.lang.reflect.Field f = ConsoleAppender.class.getDeclaredField("target");
        f.setAccessible(true);
        return (ConsoleTarget) f.get(appender);
    }

    /**
     * Helper to obtain the {@code withJansi} flag via reflection.
     */
    private boolean getWithJansiFlag(ConsoleAppender<?> appender) throws Exception {
        java.lang.reflect.Field f = ConsoleAppender.class.getDeclaredField("withJansi");
        f.setAccessible(true);
        return (Boolean) f.get(appender);
    }

    // -----------------------------------------------------------------------
    // 1.  Public getters / setters
    // -----------------------------------------------------------------------

    @Test
    public void defaultTargetIsSystemOut() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        assertEquals("System.out", appender.getTarget());
    }

    @Test
    public void setTargetValidSystemErr() throws Exception {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());

        // also verify the protected field really changed
        assertEquals(ConsoleTarget.SystemErr, getCurrentTarget(appender));
    }

    @Test
    public void setTargetIgnoresUnknownValue() throws Exception {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        // remember the original target
        ConsoleTarget original = getCurrentTarget(appender);
        appender.setTarget("NotARealTarget");
        // target must stay unchanged
        assertEquals(original, getCurrentTarget(appender));
        assertEquals("System.out", appender.getTarget());
    }

    @Test(expected = NullPointerException.class)
    public void setTargetNullThrowsNPE() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setTarget(null); // will trigger NPE on value.trim()
    }

    @Test
    public void withJansiDefaultsToFalse() throws Exception {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        assertFalse(appender.isWithJansi());
        assertFalse(getWithJansiFlag(appender));
    }

    @Test
    public void setWithJansiTogglesFlag() throws Exception {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi());
        assertTrue(getWithJansiFlag(appender));

        appender.setWithJansi(false);
        assertFalse(appender.isWithJansi());
        assertFalse(getWithWithJansiFlag(appender));
    }

    // -----------------------------------------------------------------------
    // 2.  start() behaviour – normal paths
    // -----------------------------------------------------------------------

    @Test
    public void startUsesSystemOutWhenTargetDefaultAndJansiDisabled() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setWithJansi(false);
        appender.start();

        // OutputStreamAppender#getOutputStream() should now point to System.out
        assertSame(System.out, appender.getOutputStream());
        assertTrue(appender.isStarted());
    }

    @Test
    public void startUsesSystemErrWhenTargetIsSystemErrAndJansiDisabled() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setTarget("System.err");
        appender.setWithJansi(false);
        appender.start();

        assertSame(System.err, appender.getOutputStream());
        assertTrue(appender.isStarted());
    }

    // -----------------------------------------------------------------------
    // 3.  start() edge‑cases – JANSI handling
    // -----------------------------------------------------------------------

    /**
     * When {@code withJansi} is true but the JANSI library is not present,
     * {@code wrapWithJansi} should swallow the exception and fall back to the
     * original stream without throwing.
     */
    @Test
    public void startWithJansiEnabledButClassNotFoundFallsBackGracefully() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setWithJansi(true); // request JANSI

        // The test environment does not contain the JANSI classes, so the
        // reflection inside wrapWithJansi will fail.  We only verify that:
        //   * start() completes without propagating an exception,
        //   * the resulting output stream is still System.out (default target).
        appender.start();

        assertSame(System.out, appender.getOutputStream());
        assertTrue(appender.isStarted());
    }

    /**
     * Verify that when {@code withJansi} is true and the target is
     * {@code System.err}, the fallback (if any) still respects the chosen
     * target.
     */
    @Test
    public void startWithJansiEnabledAndSystemErrTargetFallsBackToSystemErr() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setTarget("System.err");
        appender.setWithJansi(true);
        appender.start();

        assertSame(System.err, appender.getOutputStream());
        assertTrue(appender.isStarted());
    }

    // -----------------------------------------------------------------------
    // 4.  Miscellaneous – internal consistency
    // -----------------------------------------------------------------------

    @Test
    public void repeatedStartDoesNotChangeOutputStream() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.start();
        java.io.OutputStream first = appender.getOutputStream();

        // a second start should be a no‑op (the appender is already started)
        appender.start();
        java.io.OutputStream second = appender.getOutputStream();

        assertSame(first, second);
    }
}
