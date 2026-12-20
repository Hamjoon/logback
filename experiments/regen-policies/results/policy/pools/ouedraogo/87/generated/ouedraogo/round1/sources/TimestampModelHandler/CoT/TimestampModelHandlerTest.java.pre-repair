package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.ActionUtil;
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
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;
import java.util.concurrent.*;
import java.time.ZoneId;
import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.Field;

/**
 * Unit tests for {@link TimestampModelHandler}.
 */
public class TimestampModelHandlerTest {

    /** -----------------------------------------------------------------------
     *  Helper classes
     * ----------------------------------------------------------------------- */

    /**
     * Very small {@link Context} implementation that stores properties in a map
     * and returns a fixed birth time. It also records status messages in a list
     * so that tests can inspect them if needed.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private final List<Status> statusList = new ArrayList<>();
        private final long birthTime;

        SimpleContext(long birthTime) {
            this.birthTime = birthTime;
        }

        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return birthTime; }
        @Override public StatusManager getStatusManager() { return new SimpleStatusManager(); }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }

        /** Simple {@link StatusManager} that just records the added {@link Status}. */
        private class SimpleStatusManager implements StatusManager {
            @Override public void add(Status status) { statusList.add(status); }
            @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
            @Override public void addInfo(String msg) { add(new SimpleStatus(msg, null, Status.INFO)); }
            @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.INFO)); }
            @Override public void addWarn(String msg) { add(new SimpleStatus(msg, null, Status.WARN)); }
            @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.WARN)); }
            @Override public void addError(String msg) { add(new SimpleStatus(msg, null, Status.ERROR)); }
            @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.ERROR)); }
            // The remaining methods are not required for our tests.
            @Override public void add(Status status, int i) {}
            @Override public void add(Status status, int i, List<Status> list) {}
            @Override public void add(Status status, int i, List<Status> list, boolean b) {}
            @Override public void add(Status status, int i, List<Status> list, boolean b, boolean b2) {}
            @Override public void add(Status status, int i, List<Status> list, boolean b, boolean b2, boolean b3) {}
            @Override public void add(Status status, int i, List<Status> list, boolean b, boolean b2, boolean b3, boolean b4) {}
            @Override public void add(Status status, int i, List<Status> list, boolean b, boolean b2, boolean b3, boolean b4, boolean b5) {}
            @Override public void add(Status status, int i, List<Status> list, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6) {}
            @Override public void add(Status status, int i, List<Status> list, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7) {}
            @Override public void add(Status status, int i, List<Status> list, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8) {}
            @Override public void add(Status status, int i, List<Status> list, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9) {}
        }

        /** Minimal {@link Status} implementation used by {@link SimpleStatusManager}. */
        private static class SimpleStatus implements Status {
            private final String message;
            private final Throwable throwable;
            private final int level;
            SimpleStatus(String message, Throwable throwable, int level) {
                this.message = message;
                this.throwable = throwable;
                this.level = level;
            }
            @Override public int getLevel() { return level; }
            @Override public String getMessage() { return message; }
            @Override public Throwable getThrowable() { return throwable; }
            @Override public long getTimestamp() { return System.currentTimeMillis(); }
            @Override public Context getContext() { return null; }
            @Override public void setContext(Context context) {}
            @Override public void add(Status status) {}
            @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        }
    }

    /** -----------------------------------------------------------------------
     *  Public method extraction (for documentation purposes)
     * ----------------------------------------------------------------------- */

    /**
     * The public API of {@link TimestampModelHandler} consists of:
     *
     * <ul>
     *   <li>{@code TimestampModelHandler(Context context)}</li>
     *   <li>{@code static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)}</li>
     *   <li>{@code protected Class<TimestampModel> getSupportedModelClass()}</li>
     *   <li>{@code public void handle(ModelInterpretationContext interpretationContext, Model model)}</li>
     * </ul>
     */

    /** -----------------------------------------------------------------------
     *  Basic functionality tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testMakeInstanceReturnsTimestampModelHandler() {
        SimpleContext ctx = new SimpleContext(0L);
        ModelHandlerBase instance = TimestampModelHandler.makeInstance(ctx, new ModelInterpretationContext(ctx));
        assertTrue(instance instanceof TimestampModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        SimpleContext ctx = new SimpleContext(0L);
        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        assertEquals(TimestampModel.class, handler.getSupportedModelClass());
    }

    /** -----------------------------------------------------------------------
     *  Edge‑case tests – missing required attributes
     * ----------------------------------------------------------------------- */

    @Test
    public void testHandleWithEmptyKeyAddsErrorAndDoesNotSetProperty() throws Exception {
        SimpleContext ctx = new SimpleContext(123456789L);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TimestampModel model = new TimestampModel();
        model.setKey(""); // empty key
        model.setDatePattern("yyyy-MM-dd");
        model.setTimeReference(TimestampModel.CONTEXT_BIRTH);
        model.setScopeStr("LOCAL");

        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        handler.handle(mic, model);

        // Verify that the internal error flag is set
        Field f = TimestampModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        assertTrue((Boolean) f.get(handler));

        // No property should have been added
        assertNull(mic.getProperty(""));
    }

    @Test
    public void testHandleWithEmptyDatePatternAddsErrorAndDoesNotSetProperty() throws Exception {
        SimpleContext ctx = new SimpleContext(123456789L);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TimestampModel model = new TimestampModel();
        model.setKey("myKey");
        model.setDatePattern(null); // missing pattern
        model.setTimeReference(TimestampModel.CONTEXT_BIRTH);
        model.setScopeStr("LOCAL");

        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        handler.handle(mic, model);

        // Verify error flag
        Field f = TimestampModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        assertTrue((Boolean) f.get(handler));

        // Property should not be present
        assertNull(mic.getProperty("myKey"));
    }

    /** -----------------------------------------------------------------------
     *  Normal operation tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testHandleSetsPropertyUsingContextBirthTime() throws Exception {
        // Fixed birth time to make formatting deterministic
        long fixedBirth = 1620000000000L; // 2021‑05‑03T00:00:00Z
        SimpleContext ctx = new SimpleContext(fixedBirth);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TimestampModel model = new TimestampModel();
        model.setKey("timestampKey");
        model.setDatePattern("yyyy-MM-dd HH:mm:ss");
        model.setTimeReference(TimestampModel.CONTEXT_BIRTH);
        model.setScopeStr("LOCAL");

        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        handler.handle(mic, model);

        // Expected value using the same formatter
        CachingDateFormatter formatter = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss");
        String expected = formatter.format(fixedBirth);

        assertEquals(expected, mic.getProperty("timestampKey"));
    }

    @Test
    public void testHandleUsesCurrentTimeWhenTimeReferenceIsNotContextBirth() throws Exception {
        SimpleContext ctx = new SimpleContext(0L); // birth time irrelevant
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TimestampModel model = new TimestampModel();
        model.setKey("nowKey");
        model.setDatePattern("yyyyMMdd");
        model.setTimeReference("someOtherReference"); // not CONTEXT_BIRTH
        model.setScopeStr("LOCAL");

        TimestampModelHandler handler = new TimestampModelHandler(ctx);

        // Capture time before handling
        long before = System.currentTimeMillis();
        handler.handle(mic, model);
        long after = System.currentTimeMillis();

        String stored = mic.getProperty("nowKey");
        assertNotNull(stored);

        // The stored value must be a formatted date that falls between before and after
        CachingDateFormatter formatter = new CachingDateFormatter("yyyyMMdd");
        // Try the three candidate times: before, after, and the exact System.currentTimeMillis()
        // (the formatter is deterministic, so we just verify that parsing back yields a time within range)
        java.time.format.DateTimeFormatter dtf = java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")
                .withZone(ZoneId.systemDefault());
        long parsed = java.time.Instant.from(dtf.parse(stored)).toEpochMilli();
        assertTrue("Formatted timestamp should be within the call window",
                parsed >= before && parsed <= after);
    }

    @Test
    public void testHandleRespectsScopeSetting() throws Exception {
        SimpleContext ctx = new SimpleContext(1620000000000L);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TimestampModel model = new TimestampModel();
        model.setKey("scopedKey");
        model.setDatePattern("yyyy-MM-dd");
        model.setTimeReference(TimestampModel.CONTEXT_BIRTH);
        model.setScopeStr("CONTEXT"); // use CONTEXT scope

        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        handler.handle(mic, model);

        // The property should be available via the context as well because CONTEXT scope
        // writes to the underlying context's property map.
        CachingDateFormatter formatter = new CachingDateFormatter("yyyy-MM-dd");
        String expected = formatter.format(1620000000000L);
        assertEquals(expected, ctx.getProperty("scopedKey"));
        // And it should also be visible through the ModelInterpretationContext (which delegates)
        assertEquals(expected, mic.getProperty("scopedKey"));
    }

    /** -----------------------------------------------------------------------
     *  Additional edge cases – null scope (defaults to LOCAL) and invalid scope string
     * ----------------------------------------------------------------------- */

    @Test
    public void testHandleWithNullScopeDefaultsToLocal() throws Exception {
        SimpleContext ctx = new SimpleContext(1620000000000L);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TimestampModel model = new TimestampModel();
        model.setKey("nullScopeKey");
        model.setDatePattern("yyyy-MM-dd");
        model.setTimeReference(TimestampModel.CONTEXT_BIRTH);
        model.setScopeStr(null); // null scope

        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        handler.handle(mic, model);

        // Property should be set (LOCAL scope writes to the MIC's property map)
        CachingDateFormatter formatter = new CachingDateFormatter("yyyy-MM-dd");
        String expected = formatter.format(1620000000000L);
        assertEquals(expected, mic.getProperty("nullScopeKey"));
        // It should NOT be present in the Context because LOCAL does not affect the Context
        assertNull(ctx.getProperty("nullScopeKey"));
    }

    @Test
    public void testHandleWithInvalidScopeStringFallsBackToLocal() throws Exception {
        SimpleContext ctx = new SimpleContext(1620000000000L);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TimestampModel model = new TimestampModel();
        model.setKey("invalidScopeKey");
        model.setDatePattern("yyyy-MM-dd");
        model.setTimeReference(TimestampModel.CONTEXT_BIRTH);
        model.setScopeStr("UNKNOWN_SCOPE");

        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        handler.handle(mic, model);

        // According to ActionUtil.stringToScope, an unknown string results in null,
        // which is treated as LOCAL by setProperty. Verify property is set in MIC.
        CachingDateFormatter formatter = new CachingDateFormatter("yyyy-MM-dd");
        String expected = formatter.format(1620000000000L);
        assertEquals(expected, mic.getProperty("invalidScopeKey"));
        assertNull(ctx.getProperty("invalidScopeKey"));
    }
}
