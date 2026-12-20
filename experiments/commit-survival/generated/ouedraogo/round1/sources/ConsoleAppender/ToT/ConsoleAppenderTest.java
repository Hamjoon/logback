package ch.qos.logback.core;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.Context;
import org.junit.Test;

import java.io.OutputStream;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConsoleAppender}.
 *
 * <p>The tests cover:</p>
 * <ul>
 *   <li>valid and invalid {@code setTarget(String)} handling</li>
 *   <li>the {@code getTarget()} accessor</li>
 *   <li>the {@code start()} behaviour with and without JANSI enabled</li>
 *   <li>the {@code isWithJansi()} / {@code setWithJansi(boolean)} pair</li>
 * </ul>
 *
 * <p>Only public API of the supplied classes is used; no mocking or subclassing of
 * Logback library types is performed.  A minimal {@link Context} implementation
 * is provided solely to satisfy the {@code ConsoleAppender} constructor.</p>
 */
public class ConsoleAppenderTest {

    /**
     * Very small {@link Context} implementation that does nothing but
     * satisfy the contract required by {@link ConsoleAppender}.
     */
    private static class SimpleContext implements Context {
        @Override public void setName(String name) {}
        @Override public String getName() { return null; }
        @Override public void setStatusManager(StatusManager sm) {}
        @Override public StatusManager getStatusManager() { return null; }
        @Override public void addObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key, Object defaultValue) { return defaultValue; }
        @Override public void addListener(ContextListener listener) {}
        @Override public void removeListener(ContextListener listener) {}
        @Override public void reset() {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** Helper to create a fresh appender with a simple context. */
    private ConsoleAppender<Object> newAppender() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setContext(new SimpleContext());
        return appender;
    }

    /** --------------------------------------------------------------------- *
     *  Test 1 – valid target handling (System.err)
     *  --------------------------------------------------------------------- */
    @Test
    public void testSetAndGetTarget_ValidValue() {
        ConsoleAppender<Object> appender = newAppender();
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());
        // internal enum must have been switched
        assertSame(ConsoleTarget.SystemErr, getInternalTarget(appender));
    }

    /** --------------------------------------------------------------------- *
     *  Test 2 – invalid target handling – should keep previous (default) target
     *  --------------------------------------------------------------------- */
    @Test
    public void testSetTarget_InvalidValueKeepsPrevious() {
        ConsoleAppender<Object> appender = newAppender();
        // default is System.out
        assertEquals("System.out", appender.getTarget());

        // attempt to set an illegal value
        appender.setTarget("   unknown   ");
        // still default
        assertEquals("System.out", appender.getTarget());
        assertSame(ConsoleTarget.SystemOut, getInternalTarget(appender));
    }

    /** --------------------------------------------------------------------- *
     *  Test 3 – start() without JANSI, default target (System.out)
     *  --------------------------------------------------------------------- */
    @Test
    public void testStart_NoJansi_DefaultTarget() {
        ConsoleAppender<Object> appender = newAppender(); // default target = System.out
        appender.start();

        OutputStream expected = ConsoleTarget.SystemOut.getStream();
        assertSame("OutputStream should be System.out stream", expected, appender.getOutputStream());
    }

    /** --------------------------------------------------------------------- *
     *  Test 4 – start() without JANSI, explicit System.err target
     *  --------------------------------------------------------------------- */
    @Test
    public void testStart_NoJansi_SystemErrTarget() {
        ConsoleAppender<Object> appender = newAppender();
        appender.setTarget("System.err");
        appender.start();

        OutputStream expected = ConsoleTarget.SystemErr.getStream();
        assertSame("OutputStream should be System.err stream", expected, appender.getOutputStream());
    }

    /** --------------------------------------------------------------------- *
     *  Test 5 – isWithJansi / setWithJansi getter‑setter pair
     *  --------------------------------------------------------------------- */
    @Test
    public void testWithJansiFlag() {
        ConsoleAppender<Object> appender = newAppender();

        // default is false
        assertFalse(appender.isWithJansi());

        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi());

        appender.setWithJansi(false);
        assertFalse(appender.isWithJansi());
    }

    /** --------------------------------------------------------------------- *
     *  Test 6 – start() with JANSI enabled but JANSI classes missing.
     *  The code should gracefully fall back to the original stream.
     *  --------------------------------------------------------------------- */
    @Test
    public void testStart_WithJansi_ClassNotFoundFallsBack() {
        ConsoleAppender<Object> appender = newAppender();

        // Force JANSI usage
        appender.setWithJansi(true);
        // Ensure target is the default System.out
        appender.setTarget("System.out");
        appender.start();

        // Because the JANSI class cannot be loaded in the test environment,
        // the appender must have fallen back to the original System.out stream.
        OutputStream expected = ConsoleTarget.SystemOut.getStream();
        assertSame("When JANSI class is absent, fallback to original stream", expected,
                appender.getOutputStream());
    }

    /** --------------------------------------------------------------------- *
     *  Reflection helper – the field {@code target} is package‑private,
     *  but we access it via a public getter that returns the enum name.
     *  To compare the enum instance itself we use reflection.
     *  --------------------------------------------------------------------- */
    private ConsoleTarget getInternalTarget(ConsoleAppender<?> appender) {
        try {
            java.lang.reflect.Field f = ConsoleAppender.class.getDeclaredField("target");
            f.setAccessible(true);
            return (ConsoleTarget) f.get(appender);
        } catch (Exception e) {
            throw new AssertionError("Unable to access internal target field", e);
        }
    }
}
