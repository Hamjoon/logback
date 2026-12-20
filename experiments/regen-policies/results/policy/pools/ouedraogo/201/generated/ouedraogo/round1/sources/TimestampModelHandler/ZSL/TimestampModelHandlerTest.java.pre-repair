package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.NOPStatusManager;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class TimestampModelHandlerTest {

    /**
     * Very small concrete {@link Context} implementation that is sufficient for the
     * tests.  It stores properties in a {@link HashMap} and returns a fixed
     * birth time that can be inspected.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final long birthTime;
        private final StatusManager statusManager = new NOPStatusManager();

        SimpleContext(long birthTime) {
            this.birthTime = birthTime;
        }

        // ----- PropertyContainer -------------------------------------------------
        @Override
        public String getProperty(String key) {
            return propertyMap.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            propertyMap.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(propertyMap);
        }

        // ----- Context -----------------------------------------------------------
        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public long getBirthTime() {
            return birthTime;
        }

        // ----- Unused methods – provide simple stubs ----------------------------
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /**
     * Helper that creates a {@link TimestampModel} with the supplied attributes.
     */
    private TimestampModel buildModel(String key, String datePattern,
                                       String timeReference, String scopeStr) {
        TimestampModel model = new TimestampModel();
        model.setKey(key);
        model.setDatePattern(datePattern);
        model.setTimeReference(timeReference);
        model.setScopeStr(scopeStr);
        return model;
    }

    @Test
    public void testHandleAddsLocalPropertyUsingCurrentTime() throws Exception {
        // Context with arbitrary birth time – not used in this test
        SimpleContext context = new SimpleContext(0L);
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        TimestampModel model = buildModel("myKey", "yyyy", null, ActionUtil.Scope.LOCAL.name());

        TimestampModelHandler handler = new TimestampModelHandler(context);
        handler.handle(mic, model);

        // The property should be stored in the MIC (local scope)
        String value = mic.getProperty("myKey");
        assertNotNull("Local property should have been added", value);

        // Verify that the value matches the current year
        String expectedYear = new SimpleDateFormat("yyyy").format(new Date());
        assertEquals("Year formatted value should match current year", expectedYear, value);
    }

    @Test
    public void testHandleAddsContextPropertyUsingBirthTime() throws Exception {
        // Choose a deterministic birth time (e.g., 1 Jan 2000 00:00:00 GMT)
        long birthTime = 946684800000L; // 2000-01-01
        SimpleContext context = new SimpleContext(birthTime);
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        TimestampModel model = buildModel("birthKey", "yyyy", TimestampModel.CONTEXT_BIRTH,
                ActionUtil.Scope.CONTEXT.name());

        TimestampModelHandler handler = new TimestampModelHandler(context);
        handler.handle(mic, model);

        // Property should be stored in the Context (context scope)
        String value = context.getProperty("birthKey");
        assertNotNull("Context property should have been added", value);

        String expectedYear = new SimpleDateFormat("yyyy").format(new Date(birthTime));
        assertEquals("Formatted value should reflect context birth year", expectedYear, value);
    }

    @Test
    public void testHandleDoesNotAddPropertyWhenKeyIsMissing() throws Exception {
        SimpleContext context = new SimpleContext(0L);
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Empty key – should trigger an error and abort property creation
        TimestampModel model = buildModel("", "yyyy-MM-dd", null, ActionUtil.Scope.LOCAL.name());

        TimestampModelHandler handler = new TimestampModelHandler(context);
        handler.handle(mic, model);

        // No property should be present in either MIC or Context
        assertNull("No property should be added to MIC when key is missing",
                mic.getProperty(""));
        assertTrue("Context property map should be empty when key is missing",
                context.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void testHandleDoesNotAddPropertyWhenDatePatternIsMissing() throws Exception {
        SimpleContext context = new SimpleContext(0L);
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Missing date pattern – should trigger an error
        TimestampModel model = buildModel("someKey", "", null, ActionUtil.Scope.LOCAL.name());

        TimestampModelHandler handler = new TimestampModelHandler(context);
        handler.handle(mic, model);

        // Property must not be added
        assertNull("Property should not be added when date pattern is missing",
                mic.getProperty("someKey"));
        assertNull("Context should not contain the key when date pattern is missing",
                context.getProperty("someKey"));
    }

    @Test
    public void testHandleIgnoresFurtherProcessingAfterError() throws Exception {
        SimpleContext context = new SimpleContext(0L);
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Both key and pattern are missing – first error sets inError flag,
        // second error should not cause a NPE or further processing.
        TimestampModel model = buildModel("", "", null, ActionUtil.Scope.LOCAL.name());

        TimestampModelHandler handler = new TimestampModelHandler(context);
        handler.handle(mic, model);

        // Ensure that no property was added and that handler completed without exception.
        assertTrue("No properties should be present after error handling",
                mic.getCopyOfPropertyMap().isEmpty());
        assertTrue("Context should contain no properties after error handling",
                context.getCopyOfPropertyMap().isEmpty());
    }
}
