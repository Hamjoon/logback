package ch.qos.logback.core;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import org.junit.Before;
import org.junit.Test;

import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConsoleAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API contract (method signatures, default values).</li>
 *   <li>Normal behaviour of {@code setTarget}, {@code getTarget},
 *       {@code isWithJansi}, {@code setWithJansi} and {@code start}.</li>
 *   <li>Edge‑cases such as passing {@code null}, unknown target values,
 *       and the JANSI fallback path when the JANSI classes are not present.</li>
 * </ul>
 *
 * No external mocking frameworks are used – real objects are created and
 * private members are accessed via reflection where necessary.
 */
public class ConsoleAppenderTest {

    /**
     * Minimal {@link Context} implementation that records added {@link Status}
     * objects in a list. Only the methods required by {@link ConsoleAppender}
     * are implemented.
     */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public void setName(String name) {}
        @Override public String getName() { return null; }
        @Override public void setObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void addObject(String key, Object value) {}
        @Override public Object getObject(String key, Object defaultValue) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void removeObject(String key) {}
        @Override public void reset() {}
        @Override public void setStatusManager(StatusManager statusManager) {}
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return this; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(Status status) { statusManager.add(status); }
        @Override public void addStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void removeStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public List<Status> getCopyOfStatusList() { return statusManager.getStatuses(); }
    }

    /**
     * Minimal {@link StatusManager} that only records {@link Status}
     * objects. All other methods are no‑ops.
     */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }
        @Override public void add(Status status, int i) { list.add(status); }
        @Override public void add(Status status, int i, boolean b) { list.add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c) { list.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }
        @Override public void clear() { list.clear(); }
        @Override public void addListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void reset() {}
        @Override public List<Status> getCopyOfStatusList(boolean b) { return getCopyOfStatusList(); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d) {}
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e) {}
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f) {}
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g) {}
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h) {}
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j) {}
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k) {}
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l) {}
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m) {}
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n) {}
        // The real StatusManager has many overloaded methods – we only need the
        // simple {@code add(Status)} for the tests.
    }

    private ConsoleAppender<Object> appender;
    private SimpleContext context;

    @Before
    public void setUp() {
        appender = new ConsoleAppender<>();
        context = new SimpleContext();
        appender.setContext(context);
    }

    /**
     * ----------------------------------------------------------------------
     *  Public API extraction (for documentation purposes)
     * ----------------------------------------------------------------------
     *
     * public void setTarget(String value)
     * public String getTarget()
     * public boolean isWithJansi()
     * public void setWithJansi(boolean withJansi)
     * public void start()
     *
     * (Inherited public methods from OutputStreamAppender and its super‑classes
     * are not the focus of this test suite.)
     */

    // ----------------------------------------------------------------------
    //  Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void defaultTargetIsSystemOut() {
        assertEquals("System.out", appender.getTarget());
    }

    @Test
    public void setTargetToSystemErrChangesTarget() {
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());
    }

    @Test
    public void setTargetIgnoresUnknownValue() {
        // initial target is System.out
        appender.setTarget("invalidTarget");
        assertEquals("System.out", appender.getTarget());
    }

    @Test(expected = NullPointerException.class)
    public void setTargetNullThrowsNPE() {
        appender.setTarget(null);
    }

    @Test
    public void isWithJansiDefaultsToFalse() {
        assertFalse(appender.isWithJansi());
    }

    @Test
    public void setWithJansiUpdatesFlag() {
        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi());
    }

    @Test
    public void startUsesSystemOutWhenTargetIsDefault() {
        appender.start();
        OutputStream os = appender.getOutputStream();
        assertSame(System.out, os);
    }

    @Test
    public void startUsesSystemErrWhenTargetIsSystemErr() {
        appender.setTarget("System.err");
        appender.start();
        OutputStream os = appender.getOutputStream();
        assertSame(System.err, os);
    }

    // ----------------------------------------------------------------------
    //  Edge‑case / exception handling tests
    // ----------------------------------------------------------------------

    /**
     * When {@code withJansi} is {@code true} but the JANSI library is not
     * present on the classpath, {@code wrapWithJansi} should swallow the
     * exception and fall back to the original stream.
     */
    @Test
    public void startWithJansiWhenJansiNotAvailableFallsBackToOriginalStream() throws Exception {
        // Force the JANSI path
        appender.setWithJansi(true);
        // Ensure the target is System.out so we can compare later
        appender.setTarget("System.out");
        // Start the appender – the private method will try to load the class
        // "org.fusesource.jansi.AnsiConsole" which is not on the test classpath.
        appender.start();

        // The output stream should still be System.out
        OutputStream os = appender.getOutputStream();
        assertSame(System.out, os);

        // Verify that a WARN status was added (fallback path)
        List<Status> statuses = context.getCopyOfStatusList();
        boolean foundWarn = statuses.stream()
                .anyMatch(s -> s instanceof WarnStatus &&
                               ((WarnStatus) s).getMessage().contains("Failed to create AnsiPrintStream"));
        // The exact message text may vary, but at least one WarnStatus should be present.
        assertTrue("Expected a WarnStatus about JANSI failure", foundWarn);
    }

    /**
     * Directly invoke the private {@code wrapWithJansi} method with a
     * {@code null} argument to force a {@code NullPointerException}
     * inside the method and verify that the fallback behaviour returns the
     * original {@code null} stream (i.e. does not throw the exception further).
     */
    @Test
    public void wrapWithJansiHandlesNullStreamGracefully() throws Exception {
        // Use reflection to obtain the private method
        Method wrapMethod = ConsoleAppender.class.getDeclaredMethod("wrapWithJansi", OutputStream.class);
        wrapMethod.setAccessible(true);

        // Invoke with null – the method catches any exception and returns the argument
        Object result = wrapMethod.invoke(appender, (Object) null);
        assertNull(result);
    }

    /**
     * Verify that when an invalid target name containing surrounding blanks is
     * supplied, the {@code trim()} call works and the value is still rejected.
     */
    @Test
    public void setTargetWithWhitespaceIsTrimmedAndRejectedIfInvalid() {
        appender.setTarget("   invalid   ");
        // Target must stay at the default System.out
        assertEquals("System.out", appender.getTarget());
    }

    // ----------------------------------------------------------------------
    //  Reflection helpers (used by some edge‑case tests)
    // ----------------------------------------------------------------------

    /**
     * Helper to read the private {@code target} field (of type {@link ConsoleTarget})
     * for assertions that go beyond the public API.
     */
    private ConsoleTarget getPrivateTarget() throws Exception {
        Field f = ConsoleAppender.class.getDeclaredField("target");
        f.setAccessible(true);
        return (ConsoleTarget) f.get(appender);
    }

    @Test
    public void privateTargetFieldMatchesPublicGetTarget() throws Exception {
        // Default
        assertEquals("System.out", appender.getTarget());
        assertEquals(ConsoleTarget.SystemOut, getPrivateTarget());

        // Change via public API
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());
        assertEquals(ConsoleTarget.SystemErr, getPrivateTarget());
    }
}
