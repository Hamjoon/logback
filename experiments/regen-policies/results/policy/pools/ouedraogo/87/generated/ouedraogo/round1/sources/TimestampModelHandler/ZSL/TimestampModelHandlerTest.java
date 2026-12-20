package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.NamedModel;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Field;

/**
 * Unit tests for {@link TimestampModelHandler}.
 * <p>
 * The tests construct real {@link Context}, {@link ModelInterpretationContext},
 * and {@link TimestampModel} objects – no mocking of library classes is performed.
 */
public class TimestampModelHandlerTest {

    /**
     * Minimal {@link Context} implementation required for the tests.
     */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final long birthTime;
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        SimpleContext(long birthTime) {
            this.birthTime = birthTime;
        }

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public void putObject(String key, Object value) {
            // not needed for tests
        }

        @Override
        public String getProperty(String key) {
            return properties.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            properties.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(properties);
        }

        @Override
        public String getName() {
            return "SimpleContext";
        }

        @Override
        public void setName(String name) {
            // no-op
        }

        @Override
        public long getBirthTime() {
            return birthTime;
        }

        @Override
        public java.util.concurrent.locks.ReentrantLock getConfigurationLock() {
            throw new UnsupportedOperationException();
        }

        @Override
        public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() {
            throw new UnsupportedOperationException();
        }

        @Override
        public java.util.concurrent.ExecutorService getExecutorService() {
            throw new UnsupportedOperationException();
        }

        @Override
        public java.util.concurrent.ExecutorService getAlternateExecutorService() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void register(LifeCycle component) {
            // no-op
        }

        @Override
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
            // no-op
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no-op
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no-op
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            // no-op
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no-op
        }
    }

    /**
     * Very small {@link StatusManager} that records added {@link Status} objects.
     */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        public List<Status> getStatusList() {
            return Collections.unmodifiableList(statusList);
        }

        // The remaining methods of StatusManager are not required for these tests.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status) {}
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}
        @Override public void addError(Status status) {}
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}
        @Override public void addError(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return getStatusList(); }
    }

    /**
     * Helper to read the private {@code inError} field from {@link TimestampModelHandler}
     * using reflection.
     */
    private static boolean isInError(TimestampModelHandler handler) throws Exception {
        Field f = TimestampModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        return f.getBoolean(handler);
    }

    /**
     * Test the happy‑path where all attributes are valid and the time reference is
     * {@code TimestampModel.CONTEXT_BIRTH}. The handler must store a formatted
     * timestamp in the local scope of the {@link ModelInterpretationContext}.
     */
    @Test
    public void testHandleValidContextBirth() throws Exception {
        long fixedBirth = 1_600_000_000_000L; // a deterministic epoch millis
        SimpleContext context = new SimpleContext(fixedBirth);
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        TimestampModel model = new TimestampModel();
        model.setKey("myKey");
        model.setDatePattern("yyyy-MM-dd HH:mm:ss");
        model.setTimeReference(TimestampModel.CONTEXT_BIRTH);
        model.setScopeStr("local"); // ActionUtil.stringToScope will map to Scope.LOCAL

        TimestampModelHandler handler = new TimestampModelHandler(context);
        handler.handle(mic, model);

        // Verify that the property was added to the MIC (local scope)
        String expected = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss")
                .format(fixedBirth);
        assertEquals("Property value should match formatted birth time",
                expected, mic.getProperty("myKey"));

        // No error flag should be set
        assertFalse("inError must be false for successful handling", isInError(handler));
    }

    /**
     * When the {@code key} attribute is missing or empty the handler must set the
     * internal error flag and abort processing – no property should be added.
     */
    @Test
    public void testHandleMissingKey() throws Exception {
        SimpleContext context = new SimpleContext(System.currentTimeMillis());
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        TimestampModel model = new TimestampModel();
        model.setKey("   "); // blank key – will be treated as empty by OptionHelper
        model.setDatePattern("yyyy-MM-dd");
        model.setTimeReference(null);
        model.setScopeStr("local");

        TimestampModelHandler handler = new TimestampModelHandler(context);
        handler.handle(mic, model);

        assertTrue("inError must be true when key is empty", isInError(handler));
        assertNull("No property should be set when key is invalid",
                mic.getProperty("   "));
    }

    /**
     * When the {@code datePattern} attribute is missing or empty the handler must
     * flag an error and abort – again no property should be added.
     */
    @Test
    public void testHandleMissingDatePattern() throws Exception {
        SimpleContext context = new SimpleContext(System.currentTimeMillis());
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        TimestampModel model = new TimestampModel();
        model.setKey("validKey");
        model.setDatePattern("   "); // blank pattern
        model.setTimeReference(null);
        model.setScopeStr("local");

        TimestampModelHandler handler = new TimestampModelHandler(context);
        handler.handle(mic, model);

        assertTrue("inError must be true when datePattern is empty", isInError(handler));
        assertNull("Property must not be set when datePattern is invalid",
                mic.getProperty("validKey"));
    }

    /**
     * Verify that when the {@code timeReference} attribute is not the special
     * {@code CONTEXT_BIRTH} value the handler uses the current system time.
     * Because the system time is not deterministic we only check that a property
     * was created and that its value parses back to a long that is within a
     * reasonable window of {@code System.currentTimeMillis()}.
     */
    @Test
    public void testHandleWithCurrentTimeReference() throws Exception {
        SimpleContext context = new SimpleContext(0L);
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        TimestampModel model = new TimestampModel();
        model.setKey("nowKey");
        model.setDatePattern("yyyyMMddHHmmss");
        model.setTimeReference("now"); // any non‑CONTEXT_BIRTH string
        model.setScopeStr("local");

        TimestampModelHandler handler = new TimestampModelHandler(context);
        handler.handle(mic, model);

        assertFalse("inError must be false for valid handling", isInError(handler));

        String value = mic.getProperty("nowKey");
        assertNotNull("Property must be set", value);

        // Parse the value back to a date using the same pattern to ensure it is a valid timestamp
        java.time.format.DateTimeFormatter formatter =
                java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
                        .withZone(java.time.ZoneId.systemDefault());
        long parsedMillis = java.time.Instant.from(formatter.parse(value)).toEpochMilli();

        long now = System.currentTimeMillis();
        long diff = Math.abs(now - parsedMillis);
        assertTrue("Parsed timestamp should be within 5 seconds of now (diff=" + diff + "ms)",
                diff < 5000L);
    }

    /**
     * The handler should honour the {@code scope} attribute. When the scope is
     * {@code CONTEXT} the property must be stored in the underlying {@link Context}
     * rather than the local MIC property map.
     */
    @Test
    public void testHandleWithContextScope() throws Exception {
        SimpleContext context = new SimpleContext(1_500_000_000_000L);
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        TimestampModel model = new TimestampModel();
        model.setKey("ctxKey");
        model.setDatePattern("yyyy-MM-dd");
        model.setTimeReference(TimestampModel.CONTEXT_BIRTH);
        model.setScopeStr("context"); // maps to Scope.CONTEXT

        TimestampModelHandler handler = new TimestampModelHandler(context);
        handler.handle(mic, model);

        assertFalse(isInError(handler));

        // Property should be present in the Context, not only in the MIC
        String expected = new CachingDateFormatter("yyyy-MM-dd")
                .format(context.getBirthTime());
        assertEquals("Context property value must match formatted birth time",
                expected, context.getProperty("ctxKey"));
        // also accessible via MIC because Context properties are visible there
        assertEquals(expected, mic.getProperty("ctxKey"));
    }
}
