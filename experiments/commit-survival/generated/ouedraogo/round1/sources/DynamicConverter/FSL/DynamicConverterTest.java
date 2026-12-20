package ch.qos.logback.core.pattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

public class DynamicConverterTest {

    /**
     * Simple concrete implementation of the abstract {@link DynamicConverter}
     * so that we can instantiate it in the tests.
     */
    private static class TestDynamicConverter extends DynamicConverter<String> {
        @Override
        public String convert(String event) {
            // For the purpose of these tests the conversion logic is irrelevant.
            return event;
        }
    }

    /**
     * Minimal {@link Context} implementation required for the tests.
     * All methods return harmless defaults; the only interesting part is the
     * {@link #getStatusManager()} method which returns a {@link RecordingStatusManager}
     * that remembers the {@link Status} objects supplied to it.
     */
    private static class SimpleContext implements Context {

        private final RecordingStatusManager statusManager = new RecordingStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // -----------------------------------------------------------------
        // The remaining methods are not needed for the tests; they return
        // defaults or do nothing.  Implementations are deliberately simple.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /**
     * Minimal {@link Status} implementation – only the message and level are
     * stored.  The other methods return harmless defaults.
     */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;

        SimpleStatus(int level, String message) {
            this.level = level;
            this.message = message;
        }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { }
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /**
     * {@link StatusManager} that records every {@link Status} it receives via
     * {@code add(Status)}.  The real Logback {@code StatusManager} interface
     * contains many methods; we implement only the ones required for compilation
     * and the {@code add} method used by {@link ContextAwareBase}.
     */
    private static class RecordingStatusManager implements ch.qos.logback.core.status.StatusManager {

        private final List<Status> recorded = new ArrayList<>();

        List<Status> getRecorded() {
            return recorded;
        }

        @Override public void add(Status status) {
            recorded.add(status);
        }

        // The remaining methods are not needed for the current tests.
        @Override public void add(Status status, int level) { add(status); }
        @Override public int getCount() { return recorded.size(); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(recorded); }
        @Override public List<Status> getCopyOfStatusList(int level) { return new ArrayList<>(recorded); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(0, msg)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(0, msg)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(1, msg)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(1, msg)); }
        @Override public void addError(String msg) { add(new SimpleStatus(2, msg)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(2, msg)); }
        @Override public void add(Status status, int level, Object origin) { add(status); }
        @Override public void addInfo(String msg, Object origin) { addInfo(msg); }
        @Override public void addWarn(String msg, Object origin) { addWarn(msg); }
        @Override public void addError(String msg, Object origin) { addError(msg); }
        @Override public void add(Status status, Object origin) { add(status); }
        @Override public void addInfo(String msg, Throwable ex, Object origin) { addInfo(msg, ex); }
        @Override public void addWarn(String msg, Throwable ex, Object origin) { addWarn(msg, ex); }
        @Override public void addError(String msg, Throwable ex, Object origin) { addError(msg, ex); }
        @Override public void add(Status status, int level, Object origin, Throwable t) { add(status); }
        @Override public void addInfo(String msg, Throwable ex, Object origin, long timestamp) { addInfo(msg, ex); }
        @Override public void addWarn(String msg, Throwable ex, Object origin, long timestamp) { addWarn(msg, ex); }
        @Override public void addError(String msg, Throwable ex, Object origin, long timestamp) { addError(msg, ex); }
    }

    // -----------------------------------------------------------------
    // 1. Life‑cycle tests (start / stop / isStarted)
    // -----------------------------------------------------------------
    @Test
    public void testLifeCycle() {
        TestDynamicConverter converter = new TestDynamicConverter();

        // initially not started
        assertFalse("Converter should be stopped initially", converter.isStarted());

        // start
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // stop
        converter.stop();
        assertFalse("Converter should be stopped after stop()", converter.isStarted());
    }

    // -----------------------------------------------------------------
    // 2. Option‑list handling
    // -----------------------------------------------------------------
    @Test
    public void testOptionList_nullAndEmpty() {
        TestDynamicConverter converter = new TestDynamicConverter();

        // null option list
        converter.setOptionList(null);
        assertNull("First option should be null when option list is null", converter.getFirstOption());

        // empty option list
        converter.setOptionList(Collections.emptyList());
        assertNull("First option should be null when option list is empty", converter.getFirstOption());
    }

    @Test
    public void testOptionList_withValues() {
        TestDynamicConverter converter = new TestDynamicConverter();

        List<String> options = new ArrayList<>();
        options.add("first");
        options.add("second");
        converter.setOptionList(options);

        assertEquals("First option should be the first element of the list",
                "first", converter.getFirstOption());

        // verify that the internal list reference is the same one we supplied
        assertSame("getOptionList should return the exact list set via setOptionList",
                options, converter.getOptionList());
    }

    // -----------------------------------------------------------------
    // 3. Context delegation (setContext / getContext)
    // -----------------------------------------------------------------
    @Test
    public void testContextDelegation() {
        TestDynamicConverter converter = new TestDynamicConverter();
        SimpleContext ctx = new SimpleContext();

        // before setting, getContext should be null (the underlying ContextAwareBase has no context)
        assertNull("Context should be null before it is set", converter.getContext());

        // set and retrieve
        converter.setContext(ctx);
        assertSame("Context returned by getContext must be the same instance that was set",
                ctx, converter.getContext());
    }

    // -----------------------------------------------------------------
    // 4. Delegated status/info/warn/error methods – they must not throw
    //    and must forward the status to the underlying StatusManager.
    // -----------------------------------------------------------------
    @Test
    public void testStatusDelegation() {
        TestDynamicConverter converter = new TestDynamicConverter();
        SimpleContext ctx = new SimpleContext();
        converter.setContext(ctx);
        RecordingStatusManager manager = (RecordingStatusManager) ctx.getStatusManager();

        // addInfo
        converter.addInfo("info message");
        assertEquals("One status should have been recorded after addInfo", 1, manager.getRecorded().size());
        assertEquals("Recorded status level should be INFO (0)", 0, manager.getRecorded().get(0).getLevel());

        // addWarn
        converter.addWarn("warn message");
        assertEquals("Two statuses should be recorded after addWarn", 2, manager.getRecorded().size());
        assertEquals("Recorded status level should be WARN (1)", 1, manager.getRecorded().get(1).getLevel());

        // addError
        converter.addError("error message");
        assertEquals("Three statuses should be recorded after addError", 3, manager.getRecorded().size());
        assertEquals("Recorded status level should be ERROR (2)", 2, manager.getRecorded().get(2).getLevel());

        // addStatus (direct)
        SimpleStatus custom = new SimpleStatus(99, "custom status");
        converter.addStatus(custom);
        assertEquals("Four statuses should be recorded after addStatus", 4, manager.getRecorded().size());
        assertSame("The last recorded status must be the one we added directly", custom, manager.getRecorded().get(3));
    }

    // -----------------------------------------------------------------
    // 5. Ensure that the internal ContextAwareBase keeps a reference to the
    //    declaring origin (the DynamicConverter instance) – this is a sanity
    //    check for the constructor usage.
    // -----------------------------------------------------------------
    @Test
    public void testDeclaredOrigin() throws Exception {
        TestDynamicConverter converter = new TestDynamicConverter();

        // Use reflection to obtain the private field 'cab' from the superclass.
        java.lang.reflect.Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        ContextAwareBase cab = (ContextAwareBase) cabField.get(converter);

        // The declared origin should be the converter itself.
        java.lang.reflect.Method getDeclaredOrigin = ContextAwareBase.class.getDeclaredMethod("getDeclaredOrigin");
        getDeclaredOrigin.setAccessible(true);
        Object origin = getDeclaredOrigin.invoke(cab);
        assertSame("ContextAwareBase should keep the DynamicConverter instance as its declared origin",
                converter, origin);
    }
}
