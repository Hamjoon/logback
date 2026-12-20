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
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimestampModelHandlerTest {

    /**
     * Minimal {@link Context} implementation used only for the tests.
     */
    private static class TestContext implements Context {

        private final Map<String, String> properties = new HashMap<>();
        private final long birthTime;

        TestContext(long birthTime) {
            this.birthTime = birthTime;
        }

        /* ---------- Property handling ---------- */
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

        /* ---------- Birth time ---------- */
        @Override
        public long getBirthTime() {
            return birthTime;
        }

        /* ---------- The rest of the Context contract (not used in the tests) ---------- */
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public ReentrantLock getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * Sub‑class of {@link TimestampModelHandler} that records the messages
     * sent to {@code addInfo}/{@code addError}. This avoids the need for a
     * full‑blown {@link StatusManager}.
     */
    private static class RecordingTimestampModelHandler extends TimestampModelHandler {

        final List<String> infoMessages = new ArrayList<>();
        final List<String> errorMessages = new ArrayList<>();

        RecordingTimestampModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addInfo(String msg) {
            infoMessages.add(msg);
        }

        @Override
        public void addError(String msg) {
            errorMessages.add(msg);
        }
    }

    @Test
    public void testMakeInstanceReturnsCorrectType() {
        Context ctx = new TestContext(0L);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase handler = TimestampModelHandler.makeInstance(ctx, mic);
        assertThat(handler, instanceOf(TimestampModelHandler.class));
    }

    @Test
    public void testGetSupportedModelClass() {
        Context ctx = new TestContext(0L);
        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        assertEquals(TimestampModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleWithContextBirthReferenceCreatesProperty() throws Exception {
        // Fixed birth time – 2021‑01‑01 00:00:00 UTC
        long fixedBirth = 1609459200000L;
        TestContext ctx = new TestContext(fixedBirth);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RecordingTimestampModelHandler handler = new RecordingTimestampModelHandler(ctx);

        TimestampModel model = new TimestampModel();
        model.setKey("myKey");
        model.setDatePattern("yyyy-MM-dd");
        model.setTimeReference(TimestampModel.CONTEXT_BIRTH); // trigger context‑birth path
        model.setScopeStr("LOCAL");

        handler.handle(mic, model);

        // Verify that the property was added with the correctly formatted date.
        String expected = new CachingDateFormatter("yyyy-MM-dd").format(fixedBirth);
        assertEquals(expected, ctx.getProperty("myKey"));

        // Verify that appropriate informational messages were recorded.
        assertThat(handler.infoMessages, hasItem(containsString("Using context birth as time reference")));
        assertThat(handler.infoMessages, hasItem(containsString("Adding property to the context with key=\"myKey\"")));
    }

    @Test
    public void testHandleWithEmptyKeyAddsErrorAndStopsProcessing() throws Exception {
        TestContext ctx = new TestContext(0L);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RecordingTimestampModelHandler handler = new RecordingTimestampModelHandler(ctx);

        TimestampModel model = new TimestampModel();
        model.setKey("   ");                     // blank key triggers error
        model.setDatePattern("yyyy-MM-dd");
        model.setTimeReference("now");
        model.setScopeStr("LOCAL");

        handler.handle(mic, model);

        // No property should have been added.
        assertTrue(ctx.getCopyOfPropertyMap().isEmpty());

        // An error message about the missing key must be present.
        assertThat(handler.errorMessages, hasItem(containsString(Action.KEY_ATTRIBUTE)));
        // The handler should have set its internal error flag; we verify that the second validation
        // (date‑pattern) was *not* executed by checking that no date‑pattern error is present.
        assertThat(handler.errorMessages, not(hasItem(containsString(TimestampAction.DATE_PATTERN_ATTRIBUTE))));
    }

    @Test
    public void testHandleWithEmptyDatePatternAddsErrorAndStopsProcessing() throws Exception {
        TestContext ctx = new TestContext(0L);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RecordingTimestampModelHandler handler = new RecordingTimestampModelHandler(ctx);

        TimestampModel model = new TimestampModel();
        model.setKey("someKey");
        model.setDatePattern("   ");            // blank pattern triggers error
        model.setTimeReference("now");
        model.setScopeStr("LOCAL");

        handler.handle(mic, model);

        // No property should have been added.
        assertTrue(ctx.getCopyOfPropertyMap().isEmpty());

        // Verify that the correct error message was recorded.
        assertThat(handler.errorMessages, hasItem(containsString(TimestampAction.DATE_PATTERN_ATTRIBUTE)));
    }

    @Test
    public void testHandleWithNullScopeUsesDefaultScope() throws Exception {
        // This test ensures that a null scope string does not cause an exception.
        // The expected behaviour of ActionUtil.stringToScope(null) is to return null,
        // which is then accepted by ActionUtil.setProperty (it treats null as CONTEXT scope).
        TestContext ctx = new TestContext(0L);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RecordingTimestampModelHandler handler = new RecordingTimestampModelHandler(ctx);

        TimestampModel model = new TimestampModel();
        model.setKey("nullScopeKey");
        model.setDatePattern("yyyy");
        model.setTimeReference("now");
        model.setScopeStr(null); // explicitly null

        handler.handle(mic, model);

        // The property must be present (the exact value depends on the current time,
        // but it must be non‑null and parsable by the formatter).
        String stored = ctx.getProperty("nullScopeKey");
        assertNotNull(stored);
        // The formatter with pattern "yyyy" should produce a 4‑digit year.
        assertThat(stored, matchesPattern("\\d{4}"));
    }
}
