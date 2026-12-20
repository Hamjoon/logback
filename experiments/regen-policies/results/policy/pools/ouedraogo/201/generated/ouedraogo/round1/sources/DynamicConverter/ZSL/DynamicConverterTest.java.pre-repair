package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.status.StatusManager;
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
 *   <li>Lifecycle handling (start/stop/isStarted)</li>
 *   <li>Option handling (setOptionList, getFirstOption, getOptionList)</li>
 *   <li>Context delegation (setContext / getContext)</li>
 *   <li>Delegation of the {@link ContextAware} status methods (addInfo, addWarn, addError)</li>
 *   <li>Concrete conversion logic supplied by a minimal subclass</li>
 * </ul>
 */
public class DynamicConverterTest {

    /**
     * Minimal concrete implementation of {@link DynamicConverter} used for testing.
     * It simply returns the upper‑cased version of the supplied string (or {@code null}
     * if the input is {@code null}).
     */
    private static class TestDynamicConverter extends DynamicConverter<String> {
        @Override
        public String convert(String event) {
            return event == null ? null : event.toUpperCase();
        }
    }

    /**
     * Very small {@link Context} implementation.  Only the methods that are
     * required for the tests are implemented with simple, non‑functional
     * behaviour.  This avoids the need for any external Logback classes.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();
        private final ReentrantLock configurationLock = new ReentrantLock();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return configurationLock; }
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

    @Test
    public void testLifecycleStartStop() {
        TestDynamicConverter converter = new TestDynamicConverter();

        // initially not started
        assertFalse("Converter should not be started initially", converter.isStarted());

        // start -> started flag becomes true
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // stop -> started flag becomes false again
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }

    @Test
    public void testOptionListHandling() {
        TestDynamicConverter converter = new TestDynamicConverter();

        // No option list set -> getFirstOption returns null
        assertNull("First option should be null when no option list is set", converter.getFirstOption());

        // Empty list -> also null
        converter.setOptionList(Collections.emptyList());
        assertNull("First option should be null for an empty option list", converter.getFirstOption());

        // Non‑empty list
        List<String> options = Arrays.asList("opt1", "opt2", "opt3");
        converter.setOptionList(options);
        assertEquals("First option should be the first element of the list", "opt1", converter.getFirstOption());

        // Verify that getOptionList returns the same reference (no defensive copy)
        assertSame("getOptionList should return the exact list instance passed to setOptionList",
                options, converter.getOptionList());

        // Modifying the returned list should affect the internal state
        converter.getOptionList().set(0, "changed");
        assertEquals("After mutating the returned list, getFirstOption should reflect the change",
                "changed", converter.getFirstOption());
    }

    @Test
    public void testContextDelegation() {
        TestDynamicConverter converter = new TestDynamicConverter();
        SimpleContext ctx = new SimpleContext();

        // Before setting a context, getContext should be null
        assertNull("Context should be null before it is set", converter.getContext());

        // Set and retrieve the context
        converter.setContext(ctx);
        assertSame("getContext should return the instance that was set via setContext",
                ctx, converter.getContext());
    }

    @Test
    public void testContextAwareMethodsDoNotThrow() {
        TestDynamicConverter converter = new TestDynamicConverter();
        SimpleContext ctx = new SimpleContext();
        converter.setContext(ctx);

        // These methods are delegated to ContextAwareBase; they should not throw
        // even though the SimpleContext returns a null StatusManager.
        try {
            converter.addInfo("info message");
            converter.addInfo("info with throwable", new RuntimeException("test"));
            converter.addWarn("warn message");
            converter.addWarn("warn with throwable", new IllegalStateException("test"));
            converter.addError("error message");
            converter.addError("error with throwable", new Exception("test"));
        } catch (Exception e) {
            fail("ContextAware methods should not throw an exception when a minimal Context is supplied: " + e);
        }
    }

    @Test
    public void testConcreteConversionLogic() {
        TestDynamicConverter converter = new TestDynamicConverter();

        // Simple conversion: lower‑case string becomes upper‑case
        assertEquals("HELLO", converter.convert("hello"));
        assertEquals("WORLD", converter.convert("World"));
        assertNull("convert(null) should return null", converter.convert(null));
    }

    @Test
    public void testWriteUsesConvert() {
        TestDynamicConverter converter = new TestDynamicConverter();

        // The FormattingConverter.write method (in the real library) ultimately
        // appends the result of convert() to the supplied StringBuilder.
        // We can verify that behaviour by calling write directly.
        StringBuilder sb = new StringBuilder();
        converter.write(sb, "test");

        // Expected result is the upper‑cased version of the input.
        assertEquals("WRITE should delegate to convert()", "TEST", sb.toString());
    }
}
