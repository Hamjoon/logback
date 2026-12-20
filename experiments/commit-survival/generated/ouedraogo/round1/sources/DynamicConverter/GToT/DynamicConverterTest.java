package ch.qos.logback.core.pattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.Status;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DynamicConverter}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>All public methods declared in {@code DynamicConverter}</li>
 *   <li>Typical usage scenarios</li>
 *   <li>Edge‑case handling (null / empty option lists, null messages, etc.)</li>
 *   <li>Life‑cycle behaviour (start / stop / isStarted)</li>
 * </ul>
 *
 * <p>Because {@code DynamicConverter} is abstract we create a minimal concrete
 * subclass {@code TestDynamicConverter} that implements the single abstract
 * method {@code convert}.  No external mocking frameworks are used – only
 * simple stub implementations of {@link Context} and {@link Status} that
 * satisfy the required interfaces.
 */
public class DynamicConverterTest {

    /* --------------------------------------------------------------------- *
     *  Helper concrete subclass                                           *
     * --------------------------------------------------------------------- */
    /** Minimal concrete implementation used only for testing. */
    private static class TestDynamicConverter extends DynamicConverter<String> {
        @Override
        public String convert(String event) {
            // For testing we simply return the event unchanged.
            return event;
        }
    }

    /* --------------------------------------------------------------------- *
     *  Very small stub implementations of Context and Status               *
     * --------------------------------------------------------------------- */
    /** Stub {@link Context} implementation – returns harmless defaults. */
    private static class StubContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { /* no‑op */ }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Stub {@link Status} implementation – all getters return fixed values. */
    private static class StubStatus implements Status {

        private final String message;
        private final Throwable throwable;
        private final int level;

        StubStatus(String message, int level, Throwable throwable) {
            this.message = message;
            this.level = level;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return Collections.emptyIterator(); }

        // The constants defined in the interface (INFO, WARN, ERROR) are
        // implicitly static final, but we expose them for readability.
        static final int INFO = 0;
        static final int WARN = 1;
        static final int ERROR = 2;
    }

    /* --------------------------------------------------------------------- *
     *  Test fixture                                                       *
     * --------------------------------------------------------------------- */
    private TestDynamicConverter converter;

    @Before
    public void setUp() {
        converter = new TestDynamicConverter();
    }

    /* --------------------------------------------------------------------- *
     *  Life‑cycle tests                                                   *
     * --------------------------------------------------------------------- */
    @Test
    public void testStartStopIsStarted() {
        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("After start() should be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() should not be started", converter.isStarted());
    }

    /* --------------------------------------------------------------------- *
     *  Option‑list handling tests                                         *
     * --------------------------------------------------------------------- */
    @Test
    public void testSetAndGetOptionList() {
        List<String> list = new ArrayList<>();
        list.add("opt1");
        list.add("opt2");
        converter.setOptionList(list);
        assertSame("Getter should return the same list that was set", list, converter.getOptionList());
    }

    @Test
    public void testGetFirstOption_NullList() {
        converter.setOptionList(null);
        assertNull("First option must be null when option list is null", converter.getFirstOption());
    }

    @Test
    public void testGetFirstOption_EmptyList() {
        converter.setOptionList(Collections.emptyList());
        assertNull("First option must be null when option list is empty", converter.getFirstOption());
    }

    @Test
    public void testGetFirstOption_NonEmpty() {
        List<String> list = new ArrayList<>();
        list.add("first");
        list.add("second");
        converter.setOptionList(list);
        assertEquals("Should return the first element of the list", "first", converter.getFirstOption());
    }

    @Test
    public void testGetFirstOption_FirstElementIsNull() {
        List<String> list = new ArrayList<>();
        list.add(null);
        list.add("second");
        converter.setOptionList(list);
        assertNull("Should return null when the first element itself is null", converter.getFirstOption());
    }

    /* --------------------------------------------------------------------- *
     *  Context handling tests                                             *
     * --------------------------------------------------------------------- */
    @Test
    public void testSetAndGetContext() {
        StubContext ctx = new StubContext();
        converter.setContext(ctx);
        assertSame("getContext() must return the Context that was set", ctx, converter.getContext());
    }

    /* --------------------------------------------------------------------- *
     *  Status / Info / Warn / Error handling tests                         *
     * --------------------------------------------------------------------- */
    @Test
    public void testAddStatusDoesNotThrow() {
        StubStatus status = new StubStatus("test status", StubStatus.INFO, null);
        // No assertion – the test passes if no exception is thrown.
        converter.addStatus(status);
    }

    @Test
    public void testAddInfoWithMessageOnly() {
        converter.addInfo("simple info message");
    }

    @Test
    public void testAddInfoWithMessageAndThrowable() {
        converter.addInfo("info with throwable", new RuntimeException("boom"));
    }

    @Test
    public void testAddInfoWithNullMessage() {
        // The contract of ContextAwareBase does not forbid null; we only verify
        // that the call does not result in a NullPointerException.
        converter.addInfo(null);
    }

    @Test
    public void testAddInfoWithNullMessageAndThrowable() {
        converter.addInfo(null, null);
    }

    @Test
    public void testAddWarnWithMessageOnly() {
        converter.addWarn("warning message");
    }

    @Test
    public void testAddWarnWithMessageAndThrowable() {
        converter.addWarn("warn with throwable", new IllegalArgumentException("bad"));
    }

    @Test
    public void testAddErrorWithMessageOnly() {
        converter.addError("error message");
    }

    @Test
    public void testAddErrorWithMessageAndThrowable() {
        converter.addError("error with throwable", new IllegalStateException("illegal"));
    }

    /* --------------------------------------------------------------------- *
     *  Additional sanity check – inherited final methods from FormattingConverter *
     * --------------------------------------------------------------------- */
    @Test
    public void testWriteDelegatesToParentImplementation() {
        StringBuilder sb = new StringBuilder();
        converter.write(sb, "event");
        // The default implementation of FormattingConverter.write simply
        // appends the converted string; we verify that something was written.
        assertEquals("event", sb.toString());
    }
}
