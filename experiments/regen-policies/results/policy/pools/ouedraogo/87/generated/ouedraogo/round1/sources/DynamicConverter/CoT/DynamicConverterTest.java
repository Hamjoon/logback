package ch.qos.logback.core.pattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * JUnit‑4 test suite for {@link DynamicConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>public lifecycle methods (start, stop, isStarted)</li>
 *   <li>option handling (setOptionList, getFirstOption, getOptionList)</li>
 *   <li>ContextAware delegation (setContext, getContext, addInfo/…)</li>
 *   <li>edge cases such as null/empty option lists and exception‑free status handling</li>
 * </ul>
 *
 * A minimal concrete subclass {@code StringDynamicConverter} is defined because
 * {@code DynamicConverter} is abstract.  Simple stub implementations of {@link Context}
 * and {@link Status} are provided so that the tests can instantiate real objects
 * without using any external library classes.
 */
public class DynamicConverterTest {

    /**
     * Concrete implementation of the abstract {@code DynamicConverter}.
     * It simply returns the supplied event string.
     */
    private static class StringDynamicConverter extends DynamicConverter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Very small {@code Context} implementation sufficient for the tests.
     * Only the methods required by {@code ContextAwareBase} are fully functional.
     */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private String name;

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * Minimal {@code Status} implementation – only the methods used by the test
     * (addStatus) are required to exist; their bodies can be empty.
     */
    private static class SimpleStatus implements Status {
        private final String message;
        SimpleStatus(String message) { this.message = message; }

        @Override public int getLevel() { return 0; }
        @Override public int getEffectiveLevel() { return 0; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return null; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) {}
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
        // default methods from the interface are not needed for the test
    }

    /* --------------------------------------------------------------
     *  Lifecycle tests
     * -------------------------------------------------------------- */
    @Test
    public void testStartStopIsStarted() {
        StringDynamicConverter converter = new StringDynamicConverter();

        // initially not started
        assertFalse("Converter should be stopped initially", converter.isStarted());

        // start
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // stop
        converter.stop();
        assertFalse("Converter should be stopped after stop()", converter.isStarted());
    }

    /* --------------------------------------------------------------
     *  Option handling tests
     * -------------------------------------------------------------- */
    @Test
    public void testGetFirstOptionWithNullAndEmptyLists() {
        StringDynamicConverter converter = new StringDynamicConverter();

        // null option list → null result
        converter.setOptionList(null);
        assertNull("First option must be null when option list is null", converter.getFirstOption());

        // empty list → null result
        converter.setOptionList(Collections.emptyList());
        assertNull("First option must be null when option list is empty", converter.getFirstOption());
    }

    @Test
    public void testGetFirstOptionWithNonEmptyList() {
        StringDynamicConverter converter = new StringDynamicConverter();

        List<String> opts = Arrays.asList("alpha", "beta", "gamma");
        converter.setOptionList(opts);

        assertEquals("The first element of the list should be returned",
                     "alpha", converter.getFirstOption());
    }

    @Test
    public void testGetOptionListReturnsExactReference() {
        StringDynamicConverter converter = new StringDynamicConverter();

        List<String> list = new ArrayList<>();
        list.add("onlyOne");
        converter.setOptionList(list);

        assertSame("getOptionList() must return the same reference passed to setOptionList()",
                   list, converter.getOptionList());
    }

    /* --------------------------------------------------------------
     *  ContextAware delegation tests
     * -------------------------------------------------------------- */
    @Test
    public void testContextDelegation() {
        StringDynamicConverter converter = new StringDynamicConverter();
        SimpleContext ctx = new SimpleContext();
        ctx.setName("myTestContext");

        converter.setContext(ctx);
        assertSame("Context returned by getContext() must be the same instance set via setContext()",
                   ctx, converter.getContext());
    }

    @Test
    public void testStatusAndMessageMethodsDoNotThrow() {
        StringDynamicConverter converter = new StringDynamicConverter();
        SimpleStatus status = new SimpleStatus("sample status");

        // The following calls are void; the test succeeds if no exception is thrown.
        converter.addStatus(status);
        converter.addInfo("info only");
        converter.addInfo("info with exception", new RuntimeException("test"));
        converter.addWarn("warning only");
        converter.addWarn("warning with exception", new IllegalStateException("test"));
        converter.addError("error only");
        converter.addError("error with exception", new NullPointerException("test"));
    }
}
