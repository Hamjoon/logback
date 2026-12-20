package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Unit tests for {@link TimestampModelHandler}.
 *
 * The tests are written without any external mocking frameworks – only concrete
 * implementations (or tiny stubs) that are defined inside this file are used.
 * This respects the requirement to rely solely on the APIs that appear in the
 * supplied source code.
 */
public class TimestampModelHandlerTest {

    /* --------------------------------------------------------------------- */
    /*  Helper / stub implementations                                         */
    /* --------------------------------------------------------------------- */

    /**
     * Minimal {@link StatusManager} implementation that simply records the
     * status messages that are added via {@code addInfo}, {@code addWarn},
     * {@code addError}.  The recorded messages are useful for assertions
     * in the tests.
     */
    private static class SimpleStatusManager implements StatusManager {
        private final List<String> infos = new ArrayList<>();
        private final List<String> warns = new ArrayList<>();
        private final List<String> errors = new ArrayList<>();

        @Override public void add(Status status) { /* not needed */ }

        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }

        @Override public void addInfo(String msg) { infos.add(msg); }

        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex); }

        @Override public void addWarn(String msg) { warns.add(msg); }

        @Override public void addWarn(String msg, Throwable ex) { warns.add(msg + " : " + ex); }

        @Override public void addError(String msg) { errors.add(msg); }

        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " : " + ex); }

        List<String> getInfos() { return infos; }
        List<String> getWarns() { return warns; }
        List<String> getErrors() { return errors; }
    }

    /**
     * Very small {@link Context} implementation that stores properties in a map,
     * returns a fixed birth time and provides a {@link SimpleStatusManager}.
     */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final long birthTime;
        private final Map<String, Object> objectMap = new HashMap<>();

        SimpleContext() {
            this.birthTime = System.currentTimeMillis();
        }

        SimpleContext(long fixedBirthTime) {
            this.birthTime = fixedBirthTime;
        }

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return birthTime; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return Executors.newCachedThreadPool(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /* --------------------------------------------------------------------- */
    /*  1.  Public API of TimestampModelHandler                               */
    /* --------------------------------------------------------------------- */

    /**
     * The public methods of {@link TimestampModelHandler} that need to be
     * exercised are:
     *
     * <ul>
     *   <li>public TimestampModelHandler(Context context)</li>
     *   <li>public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)</li>
     *   <li>protected Class<TimestampModel> getSupportedModelClass()</li>
     *   <li>public void handle(ModelInterpretationContext interpretationContext, Model model)</li>
     * </ul>
     *
     * The protected {@code getSupportedModelClass} method is accessed via a
     * concrete subclass instance (the handler itself) inside the tests.
     */

    /* --------------------------------------------------------------------- */
    /*  2.  Basic test cases                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testConstructorAndSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        assertNotNull(handler);
        // verify that the supported model class is TimestampModel.class
        assertEquals(TimestampModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testMakeInstanceFactoryMethod() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase instance = TimestampModelHandler.makeInstance(ctx, mic);
        assertTrue(instance instanceof TimestampModelHandler);
    }

    /* --------------------------------------------------------------------- */
    /*  3.  Edge‑case & exception scenarios                                   */
    /* --------------------------------------------------------------------- */

    /**
     * Helper that creates a {@link TimestampModel} with the supplied values.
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

    /**
     * Verifies that when both {@code key} and {@code datePattern} are valid,
     * a property is added to the context (LOCAL scope is the default used
     * by {@link ActionUtil#setProperty} when the scope is {@code LOCAL}).
     */
    @Test
    public void testHandleValidModelLocalScope() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TimestampModelHandler handler = new TimestampModelHandler(ctx);

        TimestampModel model = buildModel("myKey", "yyyy-MM-dd", "now", "LOCAL");
        handler.handle(mic, model);

        // the property should be present in the context map
        String stored = ctx.getProperty("myKey");
        assertNotNull("Property should have been set", stored);
        // The stored value must match the formatted current time (within a second)
        String expected = new CachingDateFormatter("yyyy-MM-dd").format(System.currentTimeMillis());
        // allow a small tolerance because the handler may have used a slightly
        // earlier timestamp (the timeReference is captured before formatting)
        assertTrue(stored.matches("\\d{4}-\\d{2}-\\d{2}"));
        // basic sanity check – the formatted string is a valid date according to the pattern
        assertEquals(expected, stored);
    }

    /**
     * When the {@code key} attribute is missing or empty, the handler must
     * record an error and must *not* add any property to the context.
     */
    @Test
    public void testHandleMissingKey() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TimestampModelHandler handler = new TimestampModelHandler(ctx);

        TimestampModel model = buildModel(null, "yyyy-MM-dd", "now", "LOCAL");
        handler.handle(mic, model);

        assertTrue("No property should be added when key is missing",
                ctx.getCopyOfPropertyMap().isEmpty());

        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertFalse("An error should have been recorded", sm.getErrors().isEmpty());
        assertTrue(sm.getErrors().get(0).contains(Action.KEY_ATTRIBUTE));
    }

    /**
     * When the {@code datePattern} attribute is missing or empty, the handler
     * must record an error and must *not* add any property.
     */
    @Test
    public void testHandleMissingDatePattern() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TimestampModelHandler handler = new TimestampModelHandler(ctx);

        TimestampModel model = buildModel("myKey", null, "now", "LOCAL");
        handler.handle(mic, model);

        assertTrue("No property should be added when datePattern is missing",
                ctx.getCopyOfPropertyMap().isEmpty());

        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertFalse("An error should have been recorded", sm.getErrors().isEmpty());
        assertTrue(sm.getErrors().get(0).contains(TimestampAction.DATE_PATTERN_ATTRIBUTE));
    }

    /**
     * The handler supports a special time reference value
     * {@link TimestampModel#CONTEXT_BIRTH}.  When it is used the timestamp
     * must be based on {@link Context#getBirthTime()} rather than the
     * current system time.
     */
    @Test
    public void testHandleContextBirthTimeReference() {
        // fixed birth time to make the test deterministic
        long fixedBirth = 1_600_000_000_000L; // some past epoch millis
        SimpleContext ctx = new SimpleContext(fixedBirth);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TimestampModelHandler handler = new TimestampModelHandler(ctx);

        TimestampModel model = buildModel("birthKey", "yyyy-MM-dd HH:mm:ss",
                TimestampModel.CONTEXT_BIRTH, "LOCAL");
        handler.handle(mic, model);

        String stored = ctx.getProperty("birthKey");
        assertNotNull(stored);
        String expected = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss").format(fixedBirth);
        assertEquals(expected, stored);
    }

    /**
     * Verify that {@code SYSTEM} scope actually writes to a system property.
     * The test cleans up the system property afterwards to avoid side effects.
     */
    @Test
    public void testHandleSystemScopeSetsSystemProperty() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TimestampModelHandler handler = new TimestampModelHandler(ctx);

        String sysKey = "sysTimestampTest";
        // Ensure the key is not present before the test
        System.clearProperty(sysKey);
        assertNull(System.getProperty(sysKey));

        TimestampModel model = buildModel(sysKey, "yyyyMMdd", "now", "SYSTEM");
        handler.handle(mic, model);

        String sysValue = System.getProperty(sysKey);
        assertNotNull("System property should have been set for SYSTEM scope", sysValue);
        // Verify formatting
        String expected = new CachingDateFormatter("yyyyMMdd").format(System.currentTimeMillis());
        assertEquals(expected, sysValue);

        // Clean up
        System.clearProperty(sysKey);
    }

    /**
     * Test that an unknown scope string falls back to {@code LOCAL} (the
     * behaviour of {@link ActionUtil#stringToScope} for unknown values is to
     * return {@code LOCAL}). The handler should still set the property in the
     * context.
     */
    @Test
    public void testHandleUnknownScopeFallsBackToLocal() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TimestampModelHandler handler = new TimestampModelHandler(ctx);

        TimestampModel model = buildModel("unknownScopeKey", "yyyy-MM-dd", "now", "UNKNOWN_SCOPE");
        handler.handle(mic, model);

        assertNotNull("Property must be set even with unknown scope", ctx.getProperty("unknownScopeKey"));
    }

    /* --------------------------------------------------------------------- */
    /*  4.  Comprehensive test file (merged)                                  */
    /* --------------------------------------------------------------------- */
}
