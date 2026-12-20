package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * Unit tests for {@link TimestampModelHandler}.
 *
 * The tests instantiate real {@link Context} and {@link ModelInterpretationContext}
 * objects (no mocking) and verify the different execution paths:
 *
 * <ul>
 *   <li>normal handling with a valid key, date pattern and a time reference of
 *       {@code TimestampModel.CONTEXT_BIRTH}</li>
 *   <li>normal handling with the default (current) time reference</li>
 *   <li>handling when the required {@code key} attribute is missing</li>
 *   <li>handling when the required {@code datePattern} attribute is missing</li>
 *   <li>verification that the {@code scope} attribute is honoured (local vs context)</li>
 * </ul>
 */
public class TimestampModelHandlerTest {

    /**
     * Very small {@link Context} implementation that stores properties in a map
     * and returns a configurable birth time.
     */
    static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final long birthTime;
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        SimpleContext(long birthTime) {
            this.birthTime = birthTime;
        }

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return birthTime; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }

        // The remaining methods of the interface are not needed for the tests.
    }

    /**
     * Minimal {@link StatusManager} that records statuses in a list.
     */
    static class SimpleStatusManager implements ch.qos.logback.core.status.StatusManager {
        private final List<ch.qos.logback.core.status.Status> statuses = new ArrayList<>();

        @Override public void add(ch.qos.logback.core.status.Status status) { statuses.add(status); }
        @Override public List<ch.qos.logback.core.status.Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg, ch.qos.logback.core.status.Status.INFO)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ch.qos.logback.core.status.Status.INFO, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg, ch.qos.logback.core.status.Status.WARN)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ch.qos.logback.core.status.Status.WARN, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg, ch.qos.logback.core.status.Status.ERROR)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ch.qos.logback.core.status.Status.ERROR, ex)); }
        @Override public void addError(String msg, ch.qos.logback.core.status.Status status) { add(status); }
        @Override public void addInfo(String msg, ch.qos.logback.core.status.Status status) { add(status); }
        @Override public void addWarn(String msg, ch.qos.logback.core.status.Status status) { add(status); }
        @Override public void add(ch.qos.logback.core.status.Status status, int i) { add(status); }
        @Override public void add(ch.qos.logback.core.status.Status status, int i, Throwable ex) { add(status); }

        private void add(ch.qos.logback.core.status.Status status) {
            statuses.add(status);
        }
    }

    /**
     * Simple {@link ch.qos.logback.core.status.Status} implementation that only
     * stores a message and a level.
     */
    static class SimpleStatus implements ch.qos.logback.core.status.Status {
        private final String message;
        private final int level;
        private final Throwable throwable;

        SimpleStatus(String message, int level) {
            this(message, level, null);
        }

        SimpleStatus(String message, int level, Throwable throwable) {
            this.message = message;
            this.level = level;
            this.throwable = throwable;
        }

        @Override public String getMessage() { return message; }
        @Override public int getLevel() { return level; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public ch.qos.logback.core.spi.ContextAware getOrigin() { return null; }
        @Override public void setOrigin(ch.qos.logback.core.spi.ContextAware origin) { /* no‑op */ }
        @Override public String toString() { return "[" + level + "] " + message; }
    }

    /**
     * Helper that creates a {@link TimestampModel} with the supplied attributes.
     */
    private TimestampModel buildModel(String key, String datePattern, String timeReference, String scope) {
        TimestampModel m = new TimestampModel();
        m.setKey(key);
        m.setDatePattern(datePattern);
        m.setTimeReference(timeReference);
        m.setScopeStr(scope);
        return m;
    }

    @Test
    public void testHandleWithContextBirthReferenceAndLocalScope() throws Exception {
        // Arrange ------------------------------------------------------------
        long fixedBirth = 0L;                         // epoch -> year 1970
        SimpleContext ctx = new SimpleContext(fixedBirth);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        String key = "my.timestamp";
        String pattern = "yyyy";                     // only the year part
        TimestampModel model = buildModel(key, pattern, TimestampModel.CONTEXT_BIRTH, "local");

        TimestampModelHandler handler = new TimestampModelHandler(ctx);

        // Act ----------------------------------------------------------------
        handler.handle(mic, model);

        // Assert -------------------------------------------------------------
        // The formatted value should be "1970" because we forced the birth time.
        String expected = new CachingDateFormatter(pattern).format(fixedBirth);
        assertEquals("Property value should be derived from context birth time", expected,
                mic.getProperty(key));
        assertFalse("Handler must not be in error state", handler.inError);
    }

    @Test
    public void testHandleWithCurrentTimeReferenceAndContextScope() throws Exception {
        // Arrange ------------------------------------------------------------
        SimpleContext ctx = new SimpleContext(123456789L); // birth time is irrelevant here
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        String key = "now.year";
        String pattern = "yyyy";
        TimestampModel model = buildModel(key, pattern, "now", "context"); // any non‑CONTEXT_BIRTH value

        TimestampModelHandler handler = new TimestampModelHandler(ctx);

        // Capture the current year before invoking the handler
        String beforeYear = new CachingDateFormatter(pattern).format(System.currentTimeMillis());

        // Act ----------------------------------------------------------------
        handler.handle(mic, model);

        // Assert -------------------------------------------------------------
        String afterYear = ctx.getProperty(key);
        assertNotNull("Property should be set in the context", afterYear);
        // The year produced by the handler must be either the same as before or
        // differ by at most one (if the test runs across a year boundary).
        assertTrue("Year should be current", afterYear.equals(beforeYear) ||
                Integer.parseInt(afterYear) == Integer.parseInt(beforeYear) + 1);
        assertFalse("Handler must not be in error state", handler.inError);
    }

    @Test
    public void testHandleWithMissingKeyProducesErrorAndNoProperty() throws Exception {
        // Arrange ------------------------------------------------------------
        SimpleContext ctx = new SimpleContext(0L);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // key is null – this should trigger an error
        TimestampModel model = buildModel(null, "yyyy-MM-dd", TimestampModel.CONTEXT_BIRTH, "local");

        TimestampModelHandler handler = new TimestampModelHandler(ctx);

        // Act ----------------------------------------------------------------
        handler.handle(mic, model);

        // Assert -------------------------------------------------------------
        assertTrue("Handler must be in error state due to missing key", handler.inError);
        assertNull("No property should be set when there is an error", mic.getProperty(null));
    }

    @Test
    public void testHandleWithMissingDatePatternProducesErrorAndNoProperty() throws Exception {
        // Arrange ------------------------------------------------------------
        SimpleContext ctx = new SimpleContext(0L);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // datePattern is empty – this should trigger an error
        TimestampModel model = buildModel("someKey", "", TimestampModel.CONTEXT_BIRTH, "local");

        TimestampModelHandler handler = new TimestampModelHandler(ctx);

        // Act ----------------------------------------------------------------
        handler.handle(mic, model);

        // Assert -------------------------------------------------------------
        assertTrue("Handler must be in error state due to missing date pattern", handler.inError);
        assertNull("Property must not be set when there is an error", mic.getProperty("someKey"));
    }

    @Test
    public void testScopeStringConversionAndPropertyPlacement() throws Exception {
        // Arrange ------------------------------------------------------------
        SimpleContext ctx = new SimpleContext(0L);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Test three scopes: local, context, system (system behaves like context for the purpose of this test)
        String[] scopes = {"local", "context", "system"};
        for (String scopeStr : scopes) {
            String key = "key." + scopeStr;
            TimestampModel model = buildModel(key, "yyyy", TimestampModel.CONTEXT_BIRTH, scopeStr);
            TimestampModelHandler handler = new TimestampModelHandler(ctx);

            // Act ------------------------------------------------------------
            handler.handle(mic, model);

            // Assert ---------------------------------------------------------
            Scope scope = ActionUtil.stringToScope(scopeStr);
            String expected = new CachingDateFormatter("yyyy").format(0L); // year 1970

            if (scope == Scope.LOCAL) {
                assertEquals("Property should be stored locally for scope LOCAL", expected, mic.getProperty(key));
                assertNull("Context should not contain the property for LOCAL scope", ctx.getProperty(key));
            } else {
                // CONTEXT or SYSTEM – property ends up in the context
                assertEquals("Property should be stored in the context for scope " + scope, expected,
                        ctx.getProperty(key));
                // Local map must not contain it
                assertNull("Local property map should not contain the key for non‑LOCAL scope", mic.getProperty(key));
            }

            // Reset the handler for the next iteration
            handler.inError = false;
        }
    }
}
