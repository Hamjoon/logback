package ch.qos.logback.core.spi;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ContextAwareImpl}.
 * <p>
 * The suite creates minimal concrete implementations of {@link Context}
 * and {@link StatusManager} (named {@code SimpleContext} and {@code SimpleStatusManager})
 * so that no external mocking framework is required – the tests use only
 * public APIs that appear in the supplied source code.
 * </p>
 */
public class ContextAwareImplTest {

    /* -------------------------------------------------------------
     *  Simple concrete implementations used only by the tests
     * ------------------------------------------------------------- */

    /** Very small {@link Context} implementation that only stores a {@link StatusManager}. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        // The remaining methods are not needed for the current tests; they are
        // implemented as no‑ops or simple stubs.
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /** Very small {@link StatusManager} implementation that records added {@link Status} objects. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();

        @Override public void add(Status status) { list.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }

        @Override public int getCount() { return list.size(); }

        @Override public boolean add(StatusListener listener) { return false; }

        @Override public void remove(StatusListener listener) { }

        @Override public void clear() { list.clear(); }

        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /* -------------------------------------------------------------
     *  Helper methods
     * ------------------------------------------------------------- */

    private ContextAwareImpl newInstance(Context ctx, Object origin) {
        return new ContextAwareImpl(ctx, origin);
    }

    private String captureSystemOut(Runnable runnable) {
        PrintStream original = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));
        try {
            runnable.run();
        } finally {
            System.setOut(original);
        }
        return baos.toString().trim();
    }

    /* -------------------------------------------------------------
     *  Actual test cases – one for each public method
     * ------------------------------------------------------------- */

    @Test
    public void testSetAndGetContext() {
        SimpleContext ctx1 = new SimpleContext();
        SimpleContext ctx2 = new SimpleContext();

        ContextAwareImpl impl = newInstance(null, this);
        // first set – should succeed
        impl.setContext(ctx1);
        assertSame(ctx1, impl.getContext());

        // setting the same instance again – should be a no‑op, no exception
        impl.setContext(ctx1);
        assertSame(ctx1, impl.getContext());

        // setting a *different* context – must throw IllegalStateException
        try {
            impl.setContext(ctx2);
            fail("Expected IllegalStateException when changing context");
        } catch (IllegalStateException ise) {
            // expected
        }
    }

    @Test
    public void testGetStatusManagerWhenContextIsNull() {
        ContextAwareImpl impl = newInstance(null, this);
        assertNull("StatusManager must be null when context is null", impl.getStatusManager());
    }

    @Test
    public void testGetStatusManagerWhenContextIsPresent() {
        SimpleContext ctx = new SimpleContext();
        ContextAwareImpl impl = newInstance(ctx, this);
        assertSame("StatusManager should be delegated to the context", ctx.getStatusManager(),
                impl.getStatusManager());
    }

    @Test
    public void testAddStatusWithoutContextShowsWarningOnlyOnce() {
        ContextAwareImpl impl = newInstance(null, this);

        // First call – warning should be printed
        String out1 = captureSystemOut(() -> impl.addStatus(new InfoStatus("msg1", this)));
        assertTrue(out1.contains("LOGBACK: No context given for"));

        // Second call – no further warning
        String out2 = captureSystemOut(() -> impl.addStatus(new InfoStatus("msg2", this)));
        assertEquals("", out2);
    }

    @Test
    public void testAddStatusWithContextDelegatesToStatusManager() {
        SimpleContext ctx = new SimpleContext();
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();

        ContextAwareImpl impl = newInstance(ctx, this);
        InfoStatus status = new InfoStatus("hello", this);
        impl.addStatus(status);

        assertEquals(1, sm.getCount());
        assertSame(status, sm.getCopyOfStatusList().get(0));
    }

    @Test
    public void testAddInfoCreatesInfoStatus() {
        SimpleContext ctx = new SimpleContext();
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        Object origin = "originObject";

        ContextAwareImpl impl = newInstance(ctx, origin);
        impl.addInfo("info message");

        assertEquals(1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("info message", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertNull(s.getThrowable());
    }

    @Test
    public void testAddInfoWithThrowable() {
        SimpleContext ctx = new SimpleContext();
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        RuntimeException ex = new RuntimeException("boom");
        Object origin = new Object();

        ContextAwareImpl impl = newInstance(ctx, origin);
        impl.addInfo("info with ex", ex);

        assertEquals(1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof InfoStatus);
        assertEquals("info with ex", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testAddWarnCreatesWarnStatus() {
        SimpleContext ctx = new SimpleContext();
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        Object origin = this;

        ContextAwareImpl impl = newInstance(ctx, origin);
        impl.addWarn("warn message");

        assertEquals(1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warn message", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertNull(s.getThrowable());
    }

    @Test
    public void testAddWarnWithThrowable() {
        SimpleContext ctx = new SimpleContext();
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        IllegalStateException ex = new IllegalStateException("bad state");
        Object origin = new Object();

        ContextAwareImpl impl = newInstance(ctx, origin);
        impl.addWarn("warn with ex", ex);

        assertEquals(1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof WarnStatus);
        assertEquals("warn with ex", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testAddErrorCreatesErrorStatus() {
        SimpleContext ctx = new SimpleContext();
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        Object origin = "origin";

        ContextAwareImpl impl = newInstance(ctx, origin);
        impl.addError("error occurred");

        assertEquals(1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error occurred", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertNull(s.getThrowable());
    }

    @Test
    public void testAddErrorWithThrowable() {
        SimpleContext ctx = new SimpleContext();
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        NullPointerException ex = new NullPointerException("null");
        Object origin = new Object();

        ContextAwareImpl impl = newInstance(ctx, origin);
        impl.addError("error with ex", ex);

        assertEquals(1, sm.getCount());
        Status s = sm.getCopyOfStatusList().get(0);
        assertTrue(s instanceof ErrorStatus);
        assertEquals("error with ex", s.getMessage());
        assertSame(origin, s.getOrigin());
        assertSame(ex, s.getThrowable());
    }

    @Test
    public void testNullMessageHandledByStatusConstructors() {
        SimpleContext ctx = new SimpleContext();
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();

        ContextAwareImpl impl = newInstance(ctx, this);
        impl.addInfo(null);
        impl.addWarn(null);
        impl.addError(null);

        assertEquals(3, sm.getCount());

        List<Status> statuses = sm.getCopyOfStatusList();
        assertNull(statuses.get(0).getMessage());
        assertNull(statuses.get(1).getMessage());
        assertNull(statuses.get(2).getMessage());

        assertTrue(statuses.get(0) instanceof InfoStatus);
        assertTrue(statuses.get(1) instanceof WarnStatus);
        assertTrue(statuses.get(2) instanceof ErrorStatus);
    }
}
