package ch.qos.logback.core.pattern;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Unit tests for {@link DynamicConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Life‑cycle handling (start/stop/isStarted)</li>
 *   <li>Option list handling (setOptionList, getFirstOption, getOptionList)</li>
 *   <li>Context delegation (setContext / getContext)</li>
 *   <li>Delegation of status/info/warn/error methods to the internal {@link ContextAwareBase}
 *       (ensuring they do not throw exceptions)</li>
 * </ul>
 */
public class DynamicConverterTest {

    /**
     * Minimal concrete subclass of {@link DynamicConverter} so that we can
     * instantiate the abstract class. The {@code convert} method simply returns
     * the supplied event unchanged.
     */
    private static class DummyConverter extends DynamicConverter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Very small {@link Context} implementation that satisfies the interface
     * contract but does not provide any real functionality. It is sufficient
     * for testing the delegation performed by {@link ContextAwareBase}.
     */
    private static class DummyContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }

        @Override public Object getObject(String key) { return null; }

        @Override public void putObject(String key, Object value) { /* no‑op */ }

        @Override public String getProperty(String key) { return null; }

        @Override public void putProperty(String key, String value) { /* no‑op */ }

        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }

        @Override public String getName() { return "dummy"; }

        @Override public void setName(String name) { /* no‑op */ }

        @Override public long getBirthTime() { return 0L; }

        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public ExecutorService getExecutorService() { return null; }

        @Override public ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }

        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* default method – no‑op */ }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Minimal {@link Status} implementation used only to verify that the
     * {@code addStatus} method can be invoked without throwing an exception.
     */
    private static class DummyStatus implements Status {

        @Override public int getLevel() { return 0; }

        @Override public int getEffectiveLevel() { return 0; }

        @Override public Object getOrigin() { return null; }

        @Override public String getMessage() { return "dummy"; }

        @Override public Throwable getThrowable() { return null; }

        @Override public long getTimestamp() { return System.currentTimeMillis(); }

        @Override public boolean hasChildren() { return false; }

        @Override public void add(Status child) { /* no‑op */ }

        @Override public boolean remove(Status child) { return false; }

        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }

        // The following constants are defined in the interface; we simply return
        // placeholder values.
        @Override public int INFO() { return 0; }

        @Override public int WARN() { return 1; }

        @Override public int ERROR() { return 2; }

        // Default method (Java 8+) – we do not need to override.
        @Override public Long getDate() { return null; }
    }

    @Test
    public void testLifeCycle() {
        DummyConverter converter = new DummyConverter();
        assertFalse("Initially not started", converter.isStarted());

        converter.start();
        assertTrue("After start() should be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() should not be started", converter.isStarted());
    }

    @Test
    public void testOptionListHandling() {
        DummyConverter converter = new DummyConverter();

        // No option list set -> getFirstOption should return null
        assertNull("No option list => first option null", converter.getFirstOption());

        // Empty list -> first option null
        converter.setOptionList(Collections.emptyList());
        assertNull("Empty option list => first option null", converter.getFirstOption());

        // List with several entries
        List<String> options = Arrays.asList("first", "second", "third");
        converter.setOptionList(options);

        assertEquals("First option should be the first element of the list",
                     "first", converter.getFirstOption());

        // Ensure the internal list reference is the same as the one we provided
        assertSame("getOptionList should return the exact list set via setOptionList",
                   options, converter.getOptionList());
    }

    @Test
    public void testContextDelegation() {
        DummyConverter converter = new DummyConverter();
        DummyContext dummyContext = new DummyContext();

        // Before setting a context, getContext should return null (the default of ContextAwareBase)
        assertNull("Context should be null before setContext()", converter.getContext());

        // Set a context and verify that the same instance is returned
        converter.setContext(dummyContext);
        assertSame("getContext must return the context that was set", dummyContext, converter.getContext());
    }

    @Test
    public void testStatusAndInfoMethodsDoNotThrow() {
        DummyConverter converter = new DummyConverter();

        // These calls are expected to complete without throwing any exception.
        // The actual handling (logging, status manager interaction) is part of
        // ContextAwareBase and is not the focus of this unit test.
        converter.addInfo("simple info message");
        converter.addInfo("info with exception", new IllegalArgumentException("test"));
        converter.addWarn("simple warning");
        converter.addWarn("warning with exception", new RuntimeException("test"));
        converter.addError("simple error");
        converter.addError("error with exception", new NullPointerException("test"));
        converter.addStatus(new DummyStatus());

        // If we reach this point, none of the above calls threw an exception.
        assertTrue("All status/info/warn/error methods executed without exception", true);
    }
}
