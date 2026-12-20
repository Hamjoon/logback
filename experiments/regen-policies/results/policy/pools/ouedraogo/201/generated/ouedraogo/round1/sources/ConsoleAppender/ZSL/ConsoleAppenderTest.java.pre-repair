package ch.qos.logback.core;

import ch.qos.logback.core.ConsoleAppender;
import ch.qos.logback.core.joran.spi.ConsoleTarget;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.filter.Filter;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.LogbackException;
import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for {@link ConsoleAppender}.
 *
 * The tests exercise:
 * <ul>
 *   <li>target handling (valid &amp; invalid values)</li>
 *   <li>getter/setter for the {@code withJansi} flag</li>
 *   <li>the {@code start()} lifecycle method, both with and without JANSI enabled</li>
 *   <li>the warning status that is produced when an illegal target is supplied</li>
 *   <li>the warning status that is produced when JANSI cannot be loaded</li>
 * </ul>
 *
 * Because the real Logback library expects a fully‑featured {@link Context}
 * implementation, the tests provide tiny stub implementations that fulfil the
 * contract required by {@link ContextAwareBase}.
 */
public class ConsoleAppenderTest {

    /** Simple {@link StatusManager} that records added {@link Status} objects. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        // The remaining methods of StatusManager are not needed for the tests.
        // They are implemented as no‑ops or simple delegations.
        @Override public void add(Status status, int i) { add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i, boolean b) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p, boolean q) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p, boolean q, boolean r) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p, boolean q, boolean r, boolean s) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p, boolean q, boolean r, boolean s, boolean t) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p, boolean q, boolean r, boolean s, boolean t, boolean u) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p, boolean q, boolean r, boolean s, boolean t, boolean u, boolean v) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p, boolean q, boolean r, boolean s, boolean t, boolean u, boolean v, boolean w) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p, boolean q, boolean r, boolean s, boolean t, boolean u, boolean v, boolean w, boolean x) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p, boolean q, boolean r, boolean s, boolean t, boolean u, boolean v, boolean w, boolean x, boolean y) { add(status); }
        @Override public void add(Status status, int i, boolean b, boolean c, boolean d, boolean e, boolean f, boolean g, boolean h, boolean j, boolean k, boolean l, boolean m, boolean n, boolean o, boolean p, boolean q, boolean r, boolean s, boolean t, boolean u, boolean v, boolean w, boolean x, boolean y, boolean z) { add(status); }
    }

    /** Minimal {@link Context} implementation that supplies the {@link SimpleStatusManager}. */
    static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void setStatusManager(StatusManager sm) { /* no‑op */ }

        // The remaining Context methods are not needed for the tests.
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public void addInstanceListener(Object listener) {}
        @Override public void removeInstanceListener(Object listener) {}
        @Override public void addPropertyChangeListener(java.beans.PropertyChangeListener listener) {}
        @Override public void removePropertyChangeListener(java.beans.PropertyChangeListener listener) {}
        @Override public void addListener(Object listener) {}
        @Override public void removeListener(Object listener) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    @Test
    public void testSetTargetWithValidValue() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setTarget("System.err");
        assertEquals("System.err", appender.getTarget());
    }

    @Test
    public void testSetTargetWithWhitespaceAndValidValue() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setTarget("  System.out  ");
        assertEquals("System.out", appender.getTarget());
    }

    @Test
    public void testSetTargetWithInvalidValueEmitsWarningAndKeepsPreviousTarget() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        SimpleContext ctx = new SimpleContext();
        appender.setContext(ctx);

        // initial target is System.out
        assertEquals("System.out", appender.getTarget());

        // supply an invalid target name
        appender.setTarget("InvalidTarget");

        // target should remain unchanged
        assertEquals("System.out", appender.getTarget());

        // a warning status should have been recorded
        List<Status> statuses = ((SimpleStatusManager) ctx.getStatusManager()).getCopyOfStatusList();
        assertFalse("Expected at least one status", statuses.isEmpty());

        boolean foundWarn = false;
        for (Status s : statuses) {
            if (s instanceof WarnStatus && s.getMessage().contains("InvalidTarget")) {
                foundWarn = true;
                break;
            }
        }
        assertTrue("Expected a WarnStatus mentioning the invalid target", foundWarn);
    }

    @Test
    public void testIsWithJansiDefaultIsFalse() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        assertFalse(appender.isWithJansi());
    }

    @Test
    public void testSetWithJansiFlag() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi());
        appender.setWithJansi(false);
        assertFalse(appender.isWithJansi());
    }

    @Test
    public void testStartWithoutJansiUsesSystemOutByDefault() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        SimpleContext ctx = new SimpleContext();
        appender.setContext(ctx);
        appender.start();

        OutputStream os = appender.getOutputStream();
        assertSame("Expected System.out as the output stream when target is default", System.out, os);
        assertTrue("Appender should be started", appender.isStarted());
    }

    @Test
    public void testStartWithTargetSystemErrUsesSystemErr() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setTarget("System.err");
        SimpleContext ctx = new SimpleContext();
        appender.setContext(ctx);
        appender.start();

        OutputStream os = appender.getOutputStream();
        assertSame("Expected System.err as the output stream after setting target to System.err", System.err, os);
        assertTrue(appender.isStarted());
    }

    @Test
    public void testStartWithJansiEnabledFallsBackAndEmitsWarning() {
        ConsoleAppender<Object> appender = new ConsoleAppender<>();
        appender.setWithJansi(true); // request JANSI usage
        SimpleContext ctx = new SimpleContext();
        appender.setContext(ctx);
        appender.start();

        // Because the JANSI library is not present on the test classpath,
        // wrapWithJansi should catch the exception and return the original stream.
        OutputStream os = appender.getOutputStream();
        // target is still the default System.out
        assertSame(System.out, os);

        // Verify that a warning about the failure to create AnsiPrintStream was added.
        List<Status> statuses = ((SimpleStatusManager) ctx.getStatusManager()).getCopyOfStatusList();
        boolean foundJansiWarn = false;
        for (Status s : statuses) {
            if (s instanceof WarnStatus && s.getMessage().contains("Failed to create AnsiPrintStream")) {
                foundJansiWarn = true;
                break;
            }
        }
        assertTrue("Expected a WarnStatus about failing to create AnsiPrintStream when JANSI is unavailable", foundJansiWarn);
    }
}
