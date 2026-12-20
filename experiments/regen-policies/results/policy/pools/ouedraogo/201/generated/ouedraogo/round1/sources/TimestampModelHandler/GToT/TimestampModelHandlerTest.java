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

import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class TimestampModelHandlerTest {

    /**
     * Minimal {@link Context} implementation used only for the tests.
     * It stores properties in a simple {@link HashMap} and provides a
     * configurable birth time.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();
        private long birthTime = 0L;

        SimpleContext(long birthTime) {
            this.birthTime = birthTime;
        }

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(propertyMap); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return birthTime; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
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

    /** --------------------------------------------------------------------
     *  1.  Extraction of public methods
     *  --------------------------------------------------------------------
     *
     *  The class under test exposes the following public members:
     *
     *   - public TimestampModelHandler(Context context)
     *   - public static ModelHandlerBase makeInstance(Context context,
     *                         ModelInterpretationContext ic)
     *   - protected Class<TimestampModel> getSupportedModelClass()
     *   - public void handle(ModelInterpretationContext mic, Model model)
     *
     *  The first two are the only *public* API; the other two are inherited/
     *  overridden from {@link ModelHandlerBase} but are still public (the
     *  visibility is dictated by the superclass).
     */

    /** --------------------------------------------------------------------
     *  2.  Basic test for the public constructor and factory method
     *  --------------------------------------------------------------------
     */
    @Test
    public void testConstructorAndFactoryMethod() {
        SimpleContext ctx = new SimpleContext(12345L);
        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        assertNotNull(handler);
        assertEquals(TimestampModel.class, handler.getSupportedModelClass());

        ModelHandlerBase factoryResult = TimestampModelHandler.makeInstance(ctx, null);
        assertTrue(factoryResult instanceof TimestampModelHandler);
    }

    /** --------------------------------------------------------------------
     *  3.  Normal behaviour – a well‑formed model with CONTEXT_BIRTH reference
     *  --------------------------------------------------------------------
     */
    @Test
    public void testHandle_WithContextBirthReference() {
        // fixed birth time so the formatted value is deterministic
        long fixedBirth = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z
        SimpleContext ctx = new SimpleContext(fixedBirth);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        String key = "my.timestamp";
        String pattern = "yyyy-MM-dd HH:mm:ss";
        TimestampModel model = buildModel(key, pattern,
                TimestampModel.CONTEXT_BIRTH, Scope.CONTEXT.name());

        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        handler.handle(mic, model);

        // Expected value – format the fixed birth time with the same pattern
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        String expected = sdf.format(new Date(fixedBirth));

        assertEquals(expected, ctx.getProperty(key));
    }

    /** --------------------------------------------------------------------
     *  4.  Normal behaviour – a well‑formed model with default (now) reference
     *  --------------------------------------------------------------------
     */
    @Test
    public void testHandle_WithCurrentTimeReference() {
        // Use a known "now" by temporarily overriding System.currentTimeMillis()
        // – not possible without a mocking framework, therefore we test the
        // side‑effect (property existence) only.
        SimpleContext ctx = new SimpleContext(0L);
        ModelInterpretationContext mic = new ModelInterpretContext(ctx);

        String key = "now.ts";
        String pattern = "yyyy";
        TimestampModel model = buildModel(key, pattern,
                "someOtherReference", Scope.CONTEXT.name());

        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        handler.handle(mic, model);

        // Verify that a property was added and that it matches the year part
        String value = ctx.getProperty(key);
        assertNotNull(value);
        int currentYear = Integer.parseInt(new SimpleDateFormat("yyyy").format(new Date()));
        assertEquals(String.valueOf(currentYear), value);
    }

    /** --------------------------------------------------------------------
     *  5.  Edge case – missing key attribute
     *  --------------------------------------------------------------------
     */
    @Test
    public void testHandle_MissingKey() {
        SimpleContext ctx = new SimpleContext(0L);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        TimestampModel model = buildModel(null, "yyyy-MM-dd", TimestampModel.CONTEXT_BIRTH,
                Scope.CONTEXT.name());

        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        handler.handle(mic, model);

        // No property should be set because the handler aborts on error
        assertTrue(ctx.getCopyOfPropertyMap().isEmpty());
    }

    /** --------------------------------------------------------------------
     *  6.  Edge case – missing datePattern attribute
     *  --------------------------------------------------------------------
     */
    @Test
    public void testHandle_MissingDatePattern() {
        SimpleContext ctx = new SimpleContext(0L);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        TimestampModel model = buildModel("someKey", null,
                TimestampModel.CONTEXT_BIRTH, Scope.CONTEXT.name());

        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        handler.handle(mic, model);

        // The handler should have aborted, leaving the property map empty
        assertTrue(ctx.getCopyOfPropertyMap().isEmpty());
    }

    /** --------------------------------------------------------------------
     *  7.  Edge case – invalid date pattern (throws IllegalArgumentException)
     *  --------------------------------------------------------------------
     */
    @Test(expected = IllegalArgumentException.class)
    public void testHandle_InvalidDatePattern() {
        SimpleContext ctx = new SimpleContext(0L);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // An obviously illegal pattern – the CachingDateFormatter constructor
        // validates the pattern and throws IllegalArgumentException.
        TimestampModel model = buildModel("bad.pattern", "<<<invalid>>>",
                TimestampModel.CONTEXT_BIRTH, Scope.CONTEXT.name());

        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        handler.handle(mic, model);
    }

    /** --------------------------------------------------------------------
     *  8.  Edge case – unknown scope string – ActionUtil.stringToScope returns
     *      null which leads to a NPE inside ActionUtil.setProperty. The handler
     *      does not guard against this, so we assert that a NullPointerException
     *      is thrown.
     *  --------------------------------------------------------------------
     */
    @Test(expected = NullPointerException.class)
    public void testHandle_UnknownScope() {
        SimpleContext ctx = new SimpleContext(0L);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        TimestampModel model = buildModel("key", "yyyy",
                TimestampModel.CONTEXT_BIRTH, "unknownScope");

        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        handler.handle(mic, model);
    }

    /** --------------------------------------------------------------------
     *  9.  Verify that the handler respects the {@code inError} flag – when an
     *      earlier validation fails the method must return without touching
     *      the context.
     *  --------------------------------------------------------------------
     */
    @Test
    public void testHandle_StopsAfterFirstError() {
        SimpleContext ctx = new SimpleContext(0L);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Both key and datePattern are missing – the handler should stop after
        // the first check (key) and never attempt to set a property.
        TimestampModel model = buildModel("", "", TimestampModel.CONTEXT_BIRTH,
                Scope.CONTEXT.name());

        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        handler.handle(mic, model);

        assertTrue(ctx.getCopyOfPropertyMap().isEmpty());
    }

    /** --------------------------------------------------------------------
     *  10.  Helper class to expose the protected constructor of
     *      {@link ModelInterpretationContext} – the real class already provides a
     *      public constructor taking a {@link Context}, so we simply reuse it.
     *  --------------------------------------------------------------------
     */
    private static class ModelInterpretationContext extends ch.qos.logback.core.model.processor.ModelInterpretationContext {
        ModelInterpretationContext(Context ctx) {
            super(ctx);
        }
    }
}
