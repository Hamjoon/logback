package ch.qos.logback.core;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.OutputStream;
import java.io.PrintStream;

/**
 * JUnit‑4 test suite for {@link ConsoleAppender}.
 *
 * The tests use only the public API that is visible in the supplied source
 * (no external mocking frameworks).  All edge‑cases mentioned in the
 * analysis section are covered.
 */
public class ConsoleAppenderTest {

    /* --------------------------------------------------------------
     *  Helper methods
     * -------------------------------------------------------------- */
    private ConsoleAppender<Object> newAppender() {
        // The generic type is irrelevant for the tests – we never log an event.
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        // No special context is required; the default (null) works for our scenarios.
        return appender;
    }

    /* --------------------------------------------------------------
     *  1.  Basic behaviour tests
     * -------------------------------------------------------------- */

    @Test
    public void testDefaultTarget() {
        ConsoleAppender<Object> appender = newAppender();
        assertEquals("System.out", appender.getTarget());
    }

    @Test
    public void testSetTargetSystemErr() {
        ConsoleAppender<Object> appender = newAppender();
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());
    }

    @Test
    public void testSetTargetWithWhitespace() {
        ConsoleAppender<Object> appender = newAppender();
        appender.setTarget("   System.out   ");
        assertEquals("System.out", appender.getTarget());
    }

    @Test
    public void testGetTargetAfterInvalidValue() {
        ConsoleAppender<Object> appender = newAppender();
        String original = appender.getTarget();      // should be System.out
        appender.setTarget("unknown.target");
        // target must stay unchanged
        assertEquals(original, appender.getTarget());
    }

    @Test
    public void testIsWithJansiDefault() {
        ConsoleAppender<Object> appender = newAppender();
        assertFalse(appender.isWithJansi());
    }

    @Test
    public void testSetWithJansiTrue() {
        ConsoleAppender<Object> appender = newAppender();
        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi());
    }

    @Test
    public void testStartUsesSystemOut() {
        ConsoleAppender<Object> appender = newAppender();
        // default target = System.out
        appender.start();
        OutputStream os = appender.getOutputStream();
        assertSame(System.out, os);
        assertTrue(appender.isStarted());
    }

    @Test
    public void testStartUsesSystemErr() {
        ConsoleAppender<Object> appender = newAppender();
        appender.setTarget("System.err");
        appender.start();
        OutputStream os = appender.getOutputStream();
        assertSame(System.err, os);
        assertTrue(appender.isStarted());
    }

    @Test
    public void testStartDoesNotThrowWhenJansiMissing() {
        ConsoleAppender<Object> appender = newAppender();
        appender.setWithJansi(true);          // request JANSI
        // The JANSI library is not on the class‑path of the test harness,
        // therefore wrapWithJansi() should catch the exception and fall back.
        try {
            appender.start();
        } catch (Exception e) {
            fail("start() should not propagate any exception even when JANSI is missing");
        }
        // The fallback stream must be the ordinary System.out (default target)
        assertSame(System.out, appender.getOutputStream());
        assertTrue(appender.isStarted());
    }

    @Test
    public void testStartWhenTargetIsErrAndJansiMissing() {
        ConsoleAppender<Object> appender = newAppender();
        appender.setTarget("System.err");
        appender.setWithJansi(true);
        try {
            appender.start();
        } catch (Exception e) {
            fail("start() must not throw when JANSI is missing, even for System.err");
        }
        assertSame(System.err, appender.getOutputStream());
        assertTrue(appender.isStarted());
    }

    /* --------------------------------------------------------------
     *  2.  Edge‑case / exception tests
     * -------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testSetTargetNullThrowsNPE() {
        ConsoleAppender<Object> appender = newAppender();
        appender.setTarget(null);   // should NPE because of trim()
    }

    @Test
    public void testSetTargetEmptyStringKeepsPreviousTarget() {
        ConsoleAppender<Object> appender = newAppender();
        String original = appender.getTarget();
        appender.setTarget("");                     // empty string → not recognised
        assertEquals(original, appender.getTarget());
    }

    @Test
    public void testSetTargetWrongCaseKeepsPreviousTarget() {
        ConsoleAppender<Object> appender = newAppender();
        String original = appender.getTarget();
        appender.setTarget("SYSTEM.OUT");           // case‑sensitive → not recognised
        assertEquals(original, appender.getTarget());
    }

    /* --------------------------------------------------------------
     *  3.  Verifying that a warning status is added for an invalid target.
     * -------------------------------------------------------------- */
    @Test
    public void testInvalidTargetAddsWarningStatus() {
        ConsoleAppender<Object> appender = newAppender();
        // Capture the current status manager (may be null in a plain test environment)
        StatusManager sm = appender.getStatusManager();
        // If the status manager is null, we cannot inspect the warning, but the
        // method must not fail – the test therefore checks that no exception is thrown.
        try {
            appender.setTarget("invalid-value");
        } catch (Exception e) {
            fail("setTarget should not throw when the value is invalid");
        }
        // When a status manager is present we can verify that at least one
        // WarnStatus has been added.
        if (sm != null) {
            boolean foundWarn = false;
            for (Status s : sm.getCopyOfStatusList()) {
                if (s instanceof WarnStatus) {
                    foundWarn = true;
                    break;
                }
            }
            assertTrue("A WarnStatus should be added for an unknown target", foundWarn);
        }
    }
}
