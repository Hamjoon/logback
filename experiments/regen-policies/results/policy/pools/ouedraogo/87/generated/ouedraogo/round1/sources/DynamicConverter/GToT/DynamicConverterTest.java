package ch.qos.logback.core.pattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DynamicConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Lifecycle methods (start, stop, isStarted)</li>
 *   <li>Option‑list handling (setOptionList, getFirstOption, getOptionList)</li>
 *   <li>Context delegation (setContext, getContext)</li>
 *   <li>All {@code ContextAware} methods (addStatus, addInfo, addWarn, addError)
 *       with normal, {@code null} and exception arguments.</li>
 * </ul>
 *
 * A tiny concrete subclass {@code TestDynamicConverter} is used because
 * {@code DynamicConverter} is abstract.  The subclass implements the only
 * abstract method {@code convert(E)} with a trivial identity conversion.
 *
 * Simple stub implementations of {@link Context} and {@link Status} are
 * provided so that the tests exercise the real logic of {@code DynamicConverter}
 * without requiring the full Logback runtime.
 */
public class DynamicConverterTest {

    /* -------------------------------------------------------------
     *  Minimal concrete implementation of DynamicConverter
     * ------------------------------------------------------------- */
    private static class TestDynamicConverter extends DynamicConverter<String> {
        @Override
        public String convert(String event) {
            // trivial implementation – just return the event unchanged
            return event;
        }
    }

    /* -------------------------------------------------------------
     *  Very small stub for the Context interface
     * ------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /* -------------------------------------------------------------
     *  Minimal stub for Status and StatusManager
     * ------------------------------------------------------------- */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;

        SimpleStatus(int level, String message, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return SimpleStatus.class; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { }
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    private static class SimpleStatusManager implements StatusManager {
        // The real StatusManager has many methods; for the purpose of these
        // tests we only need a no‑op implementation that accepts a Status.
        @Override public void add(Status status) { /* no‑op */ }

        // The remaining methods are not used by DynamicConverter; we provide
        // simple stubs to satisfy the compiler.
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void add(Status status, int maxDepth) { }
        @Override public int getCount() { return 0; }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int maxDepth) { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int maxDepth, boolean filterByLevel) { return Collections.emptyList(); }
        @Override public void add(Status status, int maxDepth, boolean filterByLevel) { }
        @Override public void add(Status status, int maxDepth, boolean filterByLevel, boolean addOrigin) { }
    }

    /* -------------------------------------------------------------
     *  1. Lifecycle tests
     * ------------------------------------------------------------- */
    @Test
    public void testStartStopLifecycle() {
        TestDynamicConverter conv = new TestDynamicConverter();

        // initially not started
        assertFalse(conv.isStarted());

        conv.start();
        assertTrue(conv.isStarted());

        conv.stop();
        assertFalse(conv.isStarted());
    }

    /* -------------------------------------------------------------
     *  2. Option‑list handling
     * ------------------------------------------------------------- */
    @Test
    public void testOptionListBasic() {
        TestDynamicConverter conv = new TestDynamicConverter();

        List<String> opts = new ArrayList<>();
        opts.add("first");
        opts.add("second");
        conv.setOptionList(opts);

        // getFirstOption should return the first element
        assertEquals("first", conv.getFirstOption());

        // getOptionList should return the same list instance
        assertSame(opts, conv.getOptionList());
    }

    @Test
    public void testOptionListWithNullList() {
        TestDynamicConverter conv = new TestDynamicConverter();
        conv.setOptionList(null);
        assertNull(conv.getFirstOption());
        assertNull(conv.getOptionList());
    }

    @Test
    public void testOptionListWithEmptyList() {
        TestDynamicConverter conv = new TestDynamicConverter();
        conv.setOptionList(Collections.emptyList());
        assertNull(conv.getFirstOption());
        assertEquals(0, conv.getOptionList().size());
    }

    @Test
    public void testOptionListFirstElementIsNull() {
        TestDynamicConverter conv = new TestDynamicConverter();
        List<String> opts = new ArrayList<>();
        opts.add(null);
        opts.add("second");
        conv.setOptionList(opts);
        // The contract says the first option may be null
        assertNull(conv.getFirstOption());
    }

    /* -------------------------------------------------------------
     *  3. Context delegation
     * ------------------------------------------------------------- */
    @Test
    public void testContextSetAndGet() {
        TestDynamicConverter conv = new TestDynamicConverter();
        SimpleContext ctx = new SimpleContext();

        // initially no context
        assertNull(conv.getContext());

        conv.setContext(ctx);
        assertSame(ctx, conv.getContext());
    }

    /* -------------------------------------------------------------
     *  4. ContextAware methods – they must not throw
     * ------------------------------------------------------------- */
    @Test
    public void testAddInfoWarnErrorDoNotThrow() {
        TestDynamicConverter conv = new TestDynamicConverter();
        SimpleContext ctx = new SimpleContext();
        conv.setContext(ctx); // context is optional but we set it for completeness

        // Normal messages
        conv.addInfo("info message");
        conv.addWarn("warn message");
        conv.addError("error message");

        // Messages with a throwable
        Throwable t = new IllegalArgumentException("bad arg");
        conv.addInfo("info with ex", t);
        conv.addWarn("warn with ex", t);
        conv.addError("error with ex", t);

        // Null messages – the implementation should tolerate them
        conv.addInfo(null);
        conv.addWarn(null);
        conv.addError(null);

        conv.addInfo(null, null);
        conv.addWarn(null, null);
        conv.addError(null, null);
    }

    @Test
    public void testAddStatusDoesNotThrow() {
        TestDynamicConverter conv = new TestDynamicConverter();
        SimpleContext ctx = new SimpleContext();
        conv.setContext(ctx);

        Status infoStatus = new SimpleStatus(Status.INFO, "info status", null);
        Status warnStatus = new SimpleStatus(Status.WARN, "warn status", new RuntimeException("oops"));
        Status errorStatus = new SimpleStatus(Status.ERROR, "error status", null);

        conv.addStatus(infoStatus);
        conv.addStatus(warnStatus);
        conv.addStatus(errorStatus);
    }
}
