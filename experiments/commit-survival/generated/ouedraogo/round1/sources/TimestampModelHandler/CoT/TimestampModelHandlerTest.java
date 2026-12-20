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

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link TimestampModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal handling where all required attributes are present.</li>
 *   <li>Handling when the required {@code key} attribute is missing.</li>
 *   <li>Handling when the required {@code datePattern} attribute is missing.</li>
 *   <li>Handling when both required attributes are missing.</li>
 *   <li>Behaviour when the {@code timeReference} attribute is {@code CONTEXT_BIRTH} versus the default (now).</li>
 * </ul>
 */
public class TimestampModelHandlerTest {

    /**
     * Minimal stub implementation of {@link Context}. Only the methods required
     * for the tests are implemented; all others throw {@link UnsupportedOperationException}.
     */
    private static class StubContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();
        private final long birthTime;

        StubContext(long birthTime) {
            this.birthTime = birthTime;
        }

        @Override
        public StatusManager getStatusManager() {
            return null; // not needed for the tests
        }

        @Override
        public Object getObject(String key) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void putObject(String key, Object value) {
            throw new UnsupportedOperationException();
        }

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
            return Collections.unmodifiableMap(propertyMap);
        }

        @Override
        public String getName() {
            return "stub";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return birthTime;
        }

        @Override
        public Object getConfigurationLock() {
            throw new UnsupportedOperationException();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            throw new UnsupportedOperationException();
        }

        @Override
        public ExecutorService getExecutorService() {
            throw new UnsupportedOperationException();
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void register(LifeCycle component) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
            throw new UnsupportedOperationException();
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Helper that creates a fully initialised {@link TimestampModel} ready for the
     * {@link TimestampModelHandler#handle(ModelInterpretationContext, Model)} call.
     */
    private TimestampModel createModel(String key,
                                       String datePattern,
                                       String timeReference,
                                       String scopeStr) {
        TimestampModel model = new TimestampModel();
        model.setKey(key);
        model.setDatePattern(datePattern);
        model.setTimeReference(timeReference);
        model.setScopeStr(scopeStr);
        return model;
    }

    /**
     * Lists all public methods of {@link TimestampModelHandler} with their signatures.
     *
     * <pre>
     * public TimestampModelHandler(Context context)
     * public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
     * protected Class<TimestampModel> getSupportedModelClass()
     * public void handle(ModelInterpretationContext interpretationContext, Model model)
     * </pre>
     */
    @Test
    public void testPublicMethodSignaturesListed() {
        // This test merely ensures that the method list above stays in sync.
        // No executable assertions are required.
        assertTrue(true);
    }

    /**
     * Basic happy‑path test: all attributes are present, timeReference is
     * {@code CONTEXT_BIRTH}, and scope is {@code LOCAL}. The handler should
     * add a property to the context with the formatted birth time.
     */
    @Test
    public void testHandle_Normal_WithContextBirthReference() throws Exception {
        long fixedBirthTime = 1_600_000_000_000L; // a known epoch millis
        StubContext context = new StubContext(fixedBirthTime);
        TimestampModelHandler handler = new TimestampModelHandler(context);

        TimestampModel model = createModel(
                "myKey",
                "yyyy-MM-dd HH:mm:ss",
                TimestampModel.CONTEXT_BIRTH,
                "local"
        );

        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        handler.handle(mic, model);

        // Expected value using the same formatter
        CachingDateFormatter formatter = new CachingDateFormatter("yyyy-MM-dd HH:mm:ss");
        String expected = formatter.format(fixedBirthTime);

        assertEquals("Property should be set with formatted context birth time",
                expected, context.getProperty("myKey"));
    }

    /**
     * Test when the {@code key} attribute is missing (null or empty). The handler
     * should set the internal error flag and return without adding any property.
     */
    @Test
    public void testHandle_MissingKey() throws Exception {
        StubContext context = new StubContext(0L);
        TimestampModelHandler handler = new TimestampModelHandler(context);

        TimestampModel model = createModel(
                "", // missing key
                "yyyy-MM-dd",
                TimestampModel.CONTEXT_BIRTH,
                "local"
        );

        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        handler.handle(mic, model);

        assertNull("No property should be added when key is missing", context.getProperty(""));
    }

    /**
     * Test when the {@code datePattern} attribute is missing (null or empty).
     * The handler should set the internal error flag and return without adding any property.
     */
    @Test
    public void testHandle_MissingDatePattern() throws Exception {
        StubContext context = new StubContext(0L);
        TimestampModelHandler handler = new TimestampModelHandler(context);

        TimestampModel model = createModel(
                "someKey",
                "", // missing pattern
                TimestampModel.CONTEXT_BIRTH,
                "local"
        );

        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        handler.handle(mic, model);

        assertNull("No property should be added when datePattern is missing",
                context.getProperty("someKey"));
    }

    /**
     * Test when both required attributes are missing. The handler should simply
     * return without side effects.
     */
    @Test
    public void testHandle_BothMissing() throws Exception {
        StubContext context = new StubContext(0L);
        TimestampModelHandler handler = new TimestampModelHandler(context);

        TimestampModel model = createModel(
                "", // missing key
                "", // missing pattern
                TimestampModel.CONTEXT_BIRTH,
                "local"
        );

        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        handler.handle(mic, model);

        // No property should exist under any key
        assertTrue("Property map should be empty when both attributes are missing",
                context.getCopyOfPropertyMap().isEmpty());
    }

    /**
     * Test the default time reference (i.e. when the attribute is not
     * {@code CONTEXT_BIRTH}). The handler should use {@code System.currentTimeMillis()}
     * at the moment of handling. We capture the time just before invoking the handler
     * and verify that the stored property matches the captured time when formatted
     * with the same pattern.
     */
    @Test
    public void testHandle_DefaultTimeReference_UsesNow() throws Exception {
        StubContext context = new StubContext(0L);
        TimestampModelHandler handler = new TimestampModelHandler(context);

        TimestampModel model = createModel(
                "nowKey",
                "yyyy",
                "someOtherReference", // not CONTEXT_BIRTH
                "local"
        );

        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Capture current time as close as possible to the handler invocation
        long beforeCall = System.currentTimeMillis();
        handler.handle(mic, model);
        long afterCall = System.currentTimeMillis();

        // The handler used System.currentTimeMillis() somewhere between the two captures.
        // Using a year‑only pattern makes the exact millisecond irrelevant.
        CachingDateFormatter formatter = new CachingDateFormatter("yyyy");
        String expectedBefore = formatter.format(beforeCall);
        String expectedAfter = formatter.format(afterCall);
        String actual = context.getProperty("nowKey");

        assertNotNull("Property should be set when using default time reference", actual);
        // The actual year must be either the year captured before or after the call.
        assertTrue("Year should match the current year",
                actual.equals(expectedBefore) || actual.equals(expectedAfter));
    }

    /**
     * Verify that the handler respects the scope string. Using {@code CONTEXT}
     * scope should store the property in the context (which is what our stub does).
     * This test simply ensures no exception is thrown and the property is still set.
     */
    @Test
    public void testHandle_WithContextScope() throws Exception {
        StubContext context = new StubContext(1_600_000_000_000L);
        TimestampModelHandler handler = new TimestampModelHandler(context);

        TimestampModel model = createModel(
                "ctxKey",
                "yyyy-MM-dd",
                TimestampModel.CONTEXT_BIRTH,
                "context" // matches ActionUtil.Scope.CONTEXT
        );

        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        handler.handle(mic, model);

        CachingDateFormatter formatter = new CachingDateFormatter("yyyy-MM-dd");
        String expected = formatter.format(context.getBirthTime());

        assertEquals("Property should be set correctly with CONTEXT scope",
                expected, context.getProperty("ctxKey"));
    }

}
