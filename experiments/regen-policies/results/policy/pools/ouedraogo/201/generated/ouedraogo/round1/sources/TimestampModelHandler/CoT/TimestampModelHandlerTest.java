package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.junit.Before;

import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class TimestampModelHandlerTest {

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private TimestampModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        handler = new TimestampModelHandler(context);
    }

    /**
     * Helper method to create a fully‑populated TimestampModel.
     */
    private TimestampModel createModel(String key, String pattern, String timeReference, String scope) {
        TimestampModel model = new TimestampModel();
        model.setKey(key);
        model.setDatePattern(pattern);
        model.setTimeReference(timeReference);
        model.setScopeStr(scope);
        return model;
    }

    /**
     * 1. Basic successful handling – property is added to the local scope
     *    using the current system time.
     */
    @Test
    public void testHandleCreatesPropertySuccessfully() {
        String key = "myKey";
        String pattern = "yyyy-MM-dd HH:mm:ss";
        // empty timeReference means “now”
        TimestampModel model = createModel(key, pattern, "", "local");

        long before = System.currentTimeMillis();
        handler.handle(mic, model);
        long after = System.currentTimeMillis();

        String value = mic.getProperty(key);
        assertNotNull("Property should have been added", value);

        // The value must be a date formatted with the same pattern and be
        // between the captured before/after timestamps.
        CachingDateFormatter formatter = new CachingDateFormatter(pattern);
        // try parsing back using java.time (simpler: re‑format the captured timestamps)
        String expectedBefore = formatter.format(before);
        String expectedAfter  = formatter.format(after);

        // The formatted value must be equal to one of the two (same day/hour/minute/second)
        // because the test runs quickly.
        assertTrue("Formatted value should be between before and after timestamps",
                value.equals(expectedBefore) || value.equals(expectedAfter));
    }

    /**
     * 2. Using CONTEXT_BIRTH as time reference – the formatter must use the
     *    birth time supplied by the Context.
     */
    @Test
    public void testHandleWithContextBirthReference() {
        String key = "birthKey";
        String pattern = "yyyyMMdd";
        TimestampModel model = createModel(key, pattern, TimestampModel.CONTEXT_BIRTH, "local");

        handler.handle(mic, model);

        String value = mic.getProperty(key);
        assertNotNull("Property should have been added", value);

        CachingDateFormatter formatter = new CachingDateFormatter(pattern);
        String expected = formatter.format(context.getBirthTime());
        assertEquals("Value must be formatted using context birth time", expected, value);
    }

    /**
     * 3. Empty key – handler should record an error and abort processing.
     */
    @Test
    public void testHandleEmptyKeyAddsErrorAndNoProperty() {
        String key = "   "; // all spaces -> treated as empty
        String pattern = "yyyy";
        TimestampModel model = createModel(key, pattern, "", "local");

        handler.handle(mic, model);

        // inError flag should be true (package‑private, accessible from same package)
        assertTrue("Handler must be in error state", handler.inError);

        // No property must have been added.
        assertNull("No property should be set when key is empty", mic.getProperty(key.trim()));
    }

    /**
     * 4. Empty date pattern – handler should record an error and abort processing.
     */
    @Test
    public void testHandleEmptyDatePatternAddsErrorAndNoProperty() {
        String key = "validKey";
        String pattern = "   "; // empty after trimming
        TimestampModel model = createModel(key, pattern, "", "local");

        handler.handle(mic, model);

        assertTrue("Handler must be in error state", handler.inError);
        assertNull("No property should be set when date pattern is empty", mic.getProperty(key));
    }

    /**
     * 5. Invalid date pattern – CachingDateFormatter throws IllegalArgumentException.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testHandleInvalidDatePatternThrowsException() {
        String key = "badPatternKey";
        String pattern = "???"; // not a valid SimpleDateFormat pattern
        TimestampModel model = createModel(key, pattern, "", "local");

        handler.handle(mic, model);
        // Exception is expected; test will pass if thrown.
    }

    /**
     * Minimal stub implementation of the Context interface sufficient for the
     * tests. Only the methods used by TimestampModelHandler are implemented.
     */
    static class SimpleContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();
        private final long birthTime = 123456789L; // deterministic value

        @Override public StatusManager getStatusManager() { return null; }

        @Override public Object getObject(String key) { return null; }

        @Override public void putObject(String key, Object value) { }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        @Override public String getName() { return "SimpleContext"; }

        @Override public void setName(String name) { }

        @Override public long getBirthTime() { return birthTime; }

        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }

        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }

        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(LifeCycle component) { }

        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }

        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }
}
