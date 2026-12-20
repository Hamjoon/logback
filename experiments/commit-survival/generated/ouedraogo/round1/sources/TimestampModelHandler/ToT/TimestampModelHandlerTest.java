package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.model.NamedModel;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TimestampModelHandlerTest {

    /* --------------------------------------------------------------------- *
     * Helper stub implementations                                            *
     * --------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation that stores properties and a
     * birth time. All other methods are no‑ops or return dummy values. */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final long birthTime;
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        SimpleContext(long birthTime) {
            this.birthTime = birthTime;
        }

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "simpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return birthTime; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link StatusManager} that records messages for later assertions. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public void addInfo(String msg) { statusList.add(new SimpleStatus(Level.INFO, msg)); }
        @Override public void addInfo(String msg, Throwable ex) { statusList.add(new SimpleStatus(Level.INFO, msg, ex)); }
        @Override public void addWarn(String msg) { statusList.add(new SimpleStatus(Level.WARN, msg)); }
        @Override public void addWarn(String msg, Throwable ex) { statusList.add(new SimpleStatus(Level.WARN, msg, ex)); }
        @Override public void addError(String msg) { statusList.add(new SimpleStatus(Level.ERROR, msg)); }
        @Override public void addError(String msg, Throwable ex) { statusList.add(new SimpleStatus(Level.ERROR, msg, ex)); }

        // Unused methods – provide simple stubs
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, String s) {}
        @Override public void addInfo(String s, int i) {}
        @Override public void addInfo(String s, int i, String s1) {}
        @Override public void addWarn(String s, int i) {}
        @Override public void addWarn(String s, int i, String s1) {}
        @Override public void addError(String s, int i) {}
        @Override public void addError(String s, int i, String s1) {}
        @Override public void addInfo(String s, String s1) {}
        @Override public void addInfo(String s, String s1, String s2) {}
        @Override public void addWarn(String s, String s1) {}
        @Override public void addWarn(String s, String s1, String s2) {}
        @Override public void addError(String s, String s1) {}
        @Override public void addError(String s, String s1, String s2) {}

        private static class SimpleStatus implements Status {
            enum Level { INFO, WARN, ERROR }
            final Level level;
            final String message;
            final Throwable throwable;

            SimpleStatus(Level level, String message) { this(level, message, null); }
            SimpleStatus(Level level, String message, Throwable t) {
                this.level = level;
                this.message = message;
                this.throwable = t;
            }
            @Override public Level getLevel() { return level; }
            @Override public String getMessage() { return message; }
            @Override public Throwable getThrowable() { return throwable; }
            @Override public long getTimestamp() { return System.currentTimeMillis(); }
            @Override public String getOrigin() { return null; }
        }
    }

    /** Helper to create a fresh {@link ModelInterpretationContext} backed by a {@link SimpleContext}. */
    private ModelInterpretationContext newMic(long birthTime) {
        SimpleContext ctx = new SimpleContext(birthTime);
        return new ModelInterpretationContext(ctx);
    }

    /** Helper to build a {@link TimestampModel} with the supplied attributes. */
    private TimestampModel buildModel(String key, String datePattern, String timeReference, String scope) {
        TimestampModel m = new TimestampModel();
        m.setKey(key);
        m.setDatePattern(datePattern);
        m.setTimeReference(timeReference);
        m.setScopeStr(scope);
        return m;
    }

    /* --------------------------------------------------------------------- *
     * Test cases                                                            *
     * --------------------------------------------------------------------- */

    @Test
    public void testHandle_WithContextBirthReference_SetsPropertyCorrectly() {
        // fixed birth time so the output is deterministic
        long fixedBirth = 1_600_000_000_000L; // corresponds to 2020‑09‑13T12:26:40Z
        ModelInterpretationContext mic = newMic(fixedBirth);
        TimestampModel model = buildModel("myKey", "yyyy-MM-dd HH:mm:ss", TimestampModel.CONTEXT_BIRTH, "context");

        TimestampModelHandler handler = new TimestampModelHandler(mic.getContext());

        handler.handle(mic, model);

        // verify that no error was recorded
        assertFalse("handler should not be in error state", handler.inError);

        // compute expected formatted value
        String expected = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss")
                .format(fixedBirth);

        // property should be stored in the context (because we used CONTEXT scope)
        assertEquals("property value must match formatted birth time",
                expected, mic.getContext().getProperty("myKey"));
    }

    @Test
    public void testHandle_WithNowReference_SetsPropertyCloseToNow() {
        ModelInterpretationContext mic = newMic(0L); // birthTime irrelevant for this test
        TimestampModel model = buildModel("nowKey", "yyyy-MM-dd HH:mm:ss.SSS", "now", "context");

        TimestampModelHandler handler = new TimestampModelHandler(mic.getContext());

        // capture time before handling
        long before = System.currentTimeMillis();
        handler.handle(mic, model);
        long after = System.currentTimeMillis();

        assertFalse(handler.inError);

        String stored = mic.getContext().getProperty("nowKey");
        assertNotNull("property should have been set", stored);

        // parse back to a timestamp and ensure it lies between before and after
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS");
            Date parsed = sdf.parse(stored);
            long value = parsed.getTime();
            assertThat("timestamp should be within the execution window",
                    value, allOf(greaterThanOrEqualTo(before), lessThanOrEqualTo(after)));
        } catch (Exception e) {
            fail("Failed to parse formatted date: " + e.getMessage());
        }
    }

    @Test
    public void testHandle_MissingKey_LeavesInErrorAndDoesNotSetProperty() {
        ModelInterpretationContext mic = newMic(0L);
        TimestampModel model = buildModel(null, "yyyy-MM-dd", "now", "context");

        TimestampModelHandler handler = new TimestampModelHandler(mic.getContext());

        handler.handle(mic, model);

        assertTrue("handler should be in error state due to missing key", handler.inError);
        assertNull("property must not be set when key is missing",
                mic.getContext().getProperty(null));
        // Check that an error status was added
        List<Status> statuses = mic.getContext().getStatusManager().getCopyOfStatusList();
        boolean found = statuses.stream()
                .anyMatch(s -> s.getMessage().contains(Action.KEY_ATTRIBUTE));
        assertTrue("An error message about missing key should be recorded", found);
    }

    @Test
    public void testHandle_MissingDatePattern_LeavesInErrorAndDoesNotSetProperty() {
        ModelInterpretationContext mic = newMic(0L);
        TimestampModel model = buildModel("someKey", null, "now", "context");

        TimestampModelHandler handler = new TimestampModelHandler(mic.getContext());

        handler.handle(mic, model);

        assertTrue("handler should be in error state due to missing datePattern", handler.inError);
        assertNull("property must not be set when datePattern is missing",
                mic.getContext().getProperty("someKey"));
        // Verify that an error status mentions the datePattern attribute
        List<Status> statuses = mic.getContext().getStatusManager().getCopyOfStatusList();
        boolean found = statuses.stream()
                .anyMatch(s -> s.getMessage().contains(TimestampAction.DATE_PATTERN_ATTRIBUTE));
        assertTrue("An error message about missing datePattern should be recorded", found);
    }

    @Test
    public void testHandle_MissingBothKeyAndDatePattern_StopsEarly() {
        ModelInterpretationContext mic = newMic(0L);
        TimestampModel model = buildModel(null, null, "now", "context");

        TimestampModelHandler handler = new TimestampModelHandler(mic.getContext());

        handler.handle(mic, model);

        assertTrue("handler should be in error state when both attributes are missing", handler.inError);
        // No property should be set for null key or any other key
        assertTrue("No properties should be added to the context",
                mic.getContext().getCopyOfPropertyMap().isEmpty());

        // Two error messages must be present
        List<Status> statuses = mic.getContext().getStatusManager().getCopyOfStatusList();
        long errorCount = statuses.stream()
                .filter(s -> s.getMessage().contains(Action.KEY_ATTRIBUTE) ||
                             s.getMessage().contains(TimestampAction.DATE_PATTERN_ATTRIBUTE))
                .count();
        assertEquals("Both missing-key and missing-datePattern errors should be recorded", 2, errorCount);
    }

    @Test
    public void testMakeInstance_ReturnsCorrectHandlerType() {
        SimpleContext ctx = new SimpleContext(0L);
        ModelHandlerBase handler = TimestampModelHandler.makeInstance(ctx, null);
        assertTrue(handler instanceof TimestampModelHandler);
        assertSame("Context passed to factory must be stored in the handler",
                ctx, handler.getContext());
    }

    @Test
    public void testGetSupportedModelClass_ReturnsTimestampModelClass() {
        SimpleContext ctx = new SimpleContext(0L);
        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        assertEquals(TimestampModel.class, handler.getSupportedModelClass());
    }
}
