package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class TimestampModelHandlerTest {

    /**
     * A very small {@link Context} implementation that only supports the operations
     * required by {@link TimestampModelHandler}. All other methods return harmless defaults.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();
        private final long birthTime;
        private final StatusManager statusManager = new SimpleStatusManager();

        SimpleContext(long birthTime) {
            this.birthTime = birthTime;
        }

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public Object getObject(String key) { return null; }

        @Override
        public void putObject(String key, Object value) { }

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
        public String getName() { return null; }

        @Override
        public void setName(String name) { }

        @Override
        public long getBirthTime() {
            return birthTime;
        }

        @Override
        public Object getConfigurationLock() { return null; }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override
        public ExecutorService getExecutorService() { return null; }

        @Override
        public ExecutorService getAlternateExecutorService() { return null; }

        @Override
        public void register(ch.qos.logback.core.spi.LifeCycle component) { }

        @Override
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }

        @Override
        public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override
        public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }

        @Override
        public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }

        @Override
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /**
     * Minimal {@link StatusManager} implementation that merely records the messages
     * added via {@link #add(Status)}. This is sufficient for the tests that need to
     * verify that an error status was generated.
     */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override
        public void add(StatusManager sm) { }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        @Override
        public List<Status> getCopyOfStatusList(int filterLevel) {
            return new ArrayList<>(statusList);
        }

        @Override
        public boolean contains(Status status) {
            return statusList.contains(status);
        }

        @Override
        public void addInfo(String msg) { }

        @Override
        public void addInfo(String msg, Throwable ex) { }

        @Override
        public void addWarn(String msg) { }

        @Override
        public void addWarn(String msg, Throwable ex) { }

        @Override
        public void addError(String msg) { }

        @Override
        public void addError(String msg, Throwable ex) { }

        @Override
        public int getLevel() { return 0; }

        @Override
        public void setLevel(int level) { }
    }

    /**
     * Helper that creates a {@link TimestampModel} with the supplied attributes.
     */
    private TimestampModel createModel(String key, String pattern, String timeReference, String scopeStr) {
        TimestampModel model = new TimestampModel();
        model.setKey(key);
        model.setDatePattern(pattern);
        model.setTimeReference(timeReference);
        model.setScopeStr(scopeStr);
        return model;
    }

    @Test
    public void testHandleWithContextBirthAndLocalScope() {
        // fixed birth time – 2021‑01‑01 00:00:00 UTC
        long fixedBirthTime = 1609459200000L;
        SimpleContext context = new SimpleContext(fixedBirthTime);
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        String key = "myTimestamp";
        String pattern = "yyyyMMddHHmmss";
        String timeReference = TimestampModel.CONTEXT_BIRTH; // use the constant defined in TimestampModel
        String scope = "local";

        TimestampModel model = createModel(key, pattern, timeReference, scope);
        TimestampModelHandler handler = new TimestampModelHandler(context);

        handler.handle(mic, model);

        // Expected value is produced by the same formatter that the handler uses
        String expected = new CachingDateFormatter(pattern).format(fixedBirthTime);
        assertEquals("Property value should match formatted birth time", expected, mic.getProperty(key));
    }

    @Test
    public void testHandleMissingKeyDoesNotSetProperty() {
        SimpleContext context = new SimpleContext(System.currentTimeMillis());
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        String key = null; // missing key
        String pattern = "yyyyMMdd";
        String timeReference = TimestampModel.CONTEXT_BIRTH;
        String scope = "local";

        TimestampModel model = createModel(key, pattern, timeReference, scope);
        TimestampModelHandler handler = new TimestampModelHandler(context);

        handler.handle(mic, model);

        // No property should be added because the handler should have aborted early
        assertNull("No property should be set when key is missing", mic.getProperty(key));
        // The context's property map should be empty
        assertTrue("Property map should be empty when an error occurs", mic.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void testHandleMissingDatePatternDoesNotSetProperty() {
        SimpleContext context = new SimpleContext(System.currentTimeMillis());
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        String key = "someKey";
        String pattern = null; // missing date pattern
        String timeReference = TimestampModel.CONTEXT_BIRTH;
        String scope = "local";

        TimestampModel model = createModel(key, pattern, timeReference, scope);
        TimestampModelHandler handler = new TimestampModelHandler(context);

        handler.handle(mic, model);

        // Property should not be set because date pattern is required
        assertNull("No property should be set when date pattern is missing", mic.getProperty(key));
        assertTrue("Property map should be empty when an error occurs", mic.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void testHandleWithSystemScope() {
        SimpleContext context = new SimpleContext(0L); // birth time irrelevant for this test
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        String key = "sysTimestamp";
        String pattern = "yyyyMMdd";
        // any value other than CONTEXT_BIRTH forces the handler to use current time
        String timeReference = "now";
        String scope = "system";

        TimestampModel model = createModel(key, pattern, timeReference, scope);
        TimestampModelHandler handler = new TimestampModelHandler(context);

        // Capture the time just before handling – the handler will call System.currentTimeMillis()
        // shortly thereafter, so the two timestamps should be very close.
        long before = System.currentTimeMillis();
        handler.handle(mic, model);
        long after = System.currentTimeMillis();

        String value = mic.getProperty(key);
        assertNotNull("Property should be set when all mandatory attributes are present", value);

        // Verify that the formatted value corresponds to a timestamp that lies between
        // the captured before/after bounds.
        // We reuse the same formatter to parse the string back to a long for verification.
        // Because CachingDateFormatter does not expose parsing, we simply re‑format the
        // captured bounds and compare strings.
        CachingDateFormatter formatter = new CachingDateFormatter(pattern);
        String formattedBefore = formatter.format(before);
        String formattedAfter = formatter.format(after);

        // The value must be equal to either formattedBefore or formattedAfter (or a value in between,
        // which for a day‑precision pattern will be the same as both).
        boolean matches = value.equals(formattedBefore) || value.equals(formattedAfter);
        assertTrue("Formatted timestamp should be within the time window of the test", matches);
    }
}
