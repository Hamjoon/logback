package ch.qos.logback.core.pattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class DynamicConverterTest {

    /**
     * Minimal concrete subclass of the abstract {@link DynamicConverter}
     * so that we can instantiate it.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return event == null ? null : event.toString();
        }
    }

    /**
     * Very small {@link Context} implementation that satisfies the contract
     * required by {@link ContextAwareBase}. All methods either return a stub
     * value or do nothing – the only method that is used by the tests is
     * {@link #getStatusManager()}.
     */
    private static class DummyContext implements Context {

        private final DummyStatusManager statusManager = new DummyStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
        // default methods from the interface are inherited automatically
    }

    /**
     * Very small {@link StatusManager} implementation that simply records the
     * {@link Status} objects it receives. This allows us to assert that the
     * delegation performed by {@link ContextAwareBase} really reaches the
     * manager.
     */
    private static class DummyStatusManager implements StatusManager {

        private final List<Status> received = new ArrayList<>();

        public List<Status> getReceived() {
            return received;
        }

        @Override
        public void add(Status status) {
            received.add(status);
        }

        // The real StatusManager interface contains many other methods.
        // For the purpose of these tests we provide no‑op implementations.
        @Override public void add(Status status, int i) { add(status); }
        @Override public void add(Status status, int i, boolean b) { add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(received); }
        @Override public void addInfo(String msg) { /* not used */ }
        @Override public void addInfo(String msg, Throwable ex) { /* not used */ }
        @Override public void addWarn(String msg) { /* not used */ }
        @Override public void addWarn(String msg, Throwable ex) { /* not used */ }
        @Override public void addError(String msg) { /* not used */ }
        @Override public void addError(String msg, Throwable ex) { /* not used */ }
        @Override public void addStatusListener(StatusListener listener) { }
        @Override public void remove(StatusListener listener) { }
        @Override public void clear() { received.clear(); }
        @Override public boolean hasEntryWithLevel(int level) { return false; }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int level) { }
        @Override public int getMaxLevel() { return 0; }
        @Override public void setMaxLevel(int maxLevel) { }
    }

    @Test
    public void testLifecycleMethods() {
        TestDynamicConverter converter = new TestDynamicConverter();

        // By default the converter has not been started
        assertFalse("Converter should be stopped initially", converter.isStarted());

        // start() must set the flag to true
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // stop() must reset the flag
        converter.stop();
        assertFalse("Converter should be stopped after stop()", converter.isStarted());
    }

    @Test
    public void testOptionListHandling() {
        TestDynamicConverter converter = new TestDynamicConverter();

        // No options set → getFirstOption returns null
        assertNull("First option should be null when no list is set", converter.getFirstOption());

        // Empty list → also null
        converter.setOptionList(Collections.emptyList());
        assertNull("First option should be null for empty list", converter.getFirstOption());

        // List with several entries
        List<String> opts = new ArrayList<>();
        opts.add("first");
        opts.add("second");
        converter.setOptionList(opts);

        assertEquals("first", converter.getFirstOption());
        // The internal list reference should be the same object we supplied
        assertSame("Returned option list should be the same instance", opts, converter.getOptionList());
    }

    @Test
    public void testContextDelegation() {
        TestDynamicConverter converter = new TestDynamicConverter();
        DummyContext dummyContext = new DummyContext();

        // Initially there is no context associated
        assertNull("Context should be null before it is set", converter.getContext());

        // After setting, getContext must return the same instance
        converter.setContext(dummyContext);
        assertSame("Context getter must return the instance that was set", dummyContext, converter.getContext());
    }

    @Test
    public void testStatusDelegationDoesNotThrow() {
        TestDynamicConverter converter = new TestDynamicConverter();
        DummyContext dummyContext = new DummyContext();

        // Attach a dummy context so that the internal StatusManager is non‑null
        converter.setContext(dummyContext);
        DummyStatusManager sm = (DummyStatusManager) dummyContext.getStatusManager();

        // Call the various ContextAware methods – they should forward to the
        // StatusManager without throwing an exception.
        converter.addInfo("info message");
        converter.addInfo("info with exception", new RuntimeException("test"));
        converter.addWarn("warn message");
        converter.addWarn("warn with exception", new IllegalStateException("test"));
        converter.addError("error message");
        converter.addError("error with exception", new NullPointerException("test"));

        // Verify that the StatusManager received exactly six Status objects.
        assertEquals("Six status objects should have been recorded", 6, sm.getReceived().size());

        // Basic sanity checks on the recorded statuses
        assertThat(sm.getReceived().get(0).getMessage(), org.hamcrest.Matchers.containsString("info"));
        assertThat(sm.getReceived().get(2).getMessage(), org.hamcrest.Matchers.containsString("warn"));
        assertThat(sm.getReceived().get(4).getMessage(), org.hamcrest.Matchers.containsString("error"));
    }

    @Test
    public void testAddStatusDirectly() {
        TestDynamicConverter converter = new TestDynamicConverter();
        DummyContext dummyContext = new DummyContext();
        converter.setContext(dummyContext);
        DummyStatusManager sm = (DummyStatusManager) dummyContext.getStatusManager();

        // Create a tiny Status implementation to pass to addStatus
        Status customStatus = new Status() {
            @Override public int getLevel() { return 0; }
            @Override public int getEffectiveLevel() { return 0; }
            @Override public Object getOrigin() { return this; }
            @Override public String getMessage() { return "custom"; }
            @Override public Throwable getThrowable() { return null; }
            @Override public long getTimestamp() { return System.currentTimeMillis(); }
            @Override public boolean hasChildren() { return false; }
            @Override public void add(Status child) { }
            @Override public boolean remove(Status child) { return false; }
            @Override public java.util.Iterator<Status> iterator() { return Collections.emptyIterator(); }
        };

        converter.addStatus(customStatus);
        assertEquals("One custom status should be recorded", 1, sm.getReceived().size());
        assertEquals("custom", sm.getReceived().get(0).getMessage());
    }
}
