package ch.qos.logback.core.model.processor;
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
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.time.*;
import java.time.format.DateTimeFormatter;

import static org.junit.Assert.*;

public class TimestampModelHandlerTest {

    /**
     * Very small concrete {@link Context} implementation that stores properties
     * and records status messages.  Only the methods used by {@link TimestampModelHandler}
     * are implemented; the rest throw {@link UnsupportedOperationException}.
     */
    static class SimpleContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();
        private final List<Status> statusList = new ArrayList<>();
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
            return new HashMap<>(propertyMap);
        }

        @Override
        public String getName() {
            return "SimpleContext";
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
        public ReentrantLock getConfigurationLock() {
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
        public void register(ch.qos.logback.core.spi.LifeCycle component) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            throw new UnsupportedOperationException();
        }

        @Override
        public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {
            throw new UnsupportedOperationException();
        }

        // -----------------------------------------------------------------
        // Helper to expose recorded statuses for assertions
        // -----------------------------------------------------------------
        List<Status> getRecordedStatuses() {
            return statusList;
        }

        /** Simple {@link StatusManager} that records {@link Status} objects. */
        private class SimpleStatusManager implements StatusManager {

            @Override
            public void add(Status status) {
                statusList.add(status);
            }

            @Override
            public void addInfo(String msg) {
                add(new InfoStatus(msg, SimpleContext.this));
            }

            @Override
            public void addInfo(String msg, Throwable ex) {
                add(new InfoStatus(msg, SimpleContext.this, ex));
            }

            @Override
            public void addWarn(String msg) {
                add(new ch.qos.logback.core.status.WarnStatus(msg, SimpleContext.this));
            }

            @Override
            public void addWarn(String msg, Throwable ex) {
                add(new ch.qos.logback.core.status.WarnStatus(msg, SimpleContext.this, ex));
            }

            @Override
            public void addError(String msg) {
                add(new ErrorStatus(msg, SimpleContext.this));
            }

            @Override
            public void addError(String msg, Throwable ex) {
                add(new ErrorStatus(msg, SimpleContext.this, ex));
            }

            @Override
            public void add(Status status, int i) {
                add(status);
            }

            @Override
            public void addInfo(Status status) {
                add(status);
            }

            @Override
            public void addWarn(Status status) {
                add(status);
            }

            @Override
            public void addError(Status status) {
                add(status);
            }

            @Override
            public List<Status> getCopyOfStatusList() {
                return new ArrayList<>(statusList);
            }

            @Override
            public int getCount() {
                return statusList.size();
            }

            @Override
            public void add(Status status, Throwable t) {
                add(status);
            }
        }
    }

    /**
     * Helper method that creates a {@link TimestampModel} with the supplied
     * attributes.
     */
    private TimestampModel createModel(String key, String datePattern, String timeReference, String scopeStr) {
        TimestampModel model = new TimestampModel();
        model.setKey(key);
        model.setDatePattern(datePattern);
        model.setTimeReference(timeReference);
        model.setScopeStr(scopeStr);
        return model;
    }

    @Test
    public void testGetSupportedModelClass() {
        SimpleContext ctx = new SimpleContext(System.currentTimeMillis());
        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        assertEquals(TimestampModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testMakeInstanceReturnsCorrectType() {
        SimpleContext ctx = new SimpleContext(System.currentTimeMillis());
        ModelHandlerBase instance = TimestampModelHandler.makeInstance(ctx, null);
        assertTrue(instance instanceof TimestampModelHandler);
    }

    @Test
    public void testHandleSetsPropertyUsingContextBirthTime() {
        // fixed birth time – 2022‑03‑01 12:34:56 UTC
        long fixedBirth = Instant.parse("2022-03-01T12:34:56Z").toEpochMilli();
        SimpleContext ctx = new SimpleContext(fixedBirth);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        String key = "my.timestamp";
        String pattern = "yyyy-MM-dd HH:mm:ss";
        TimestampModel model = createModel(key, pattern, TimestampModel.CONTEXT_BIRTH, "local");

        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        handler.handle(mic, model);

        // expected value using the same formatter
        String expected = new CachingDateFormatter(pattern).format(fixedBirth);
        assertEquals(expected, ctx.getProperty(key));

        // verify that an INFO status was recorded for the property addition
        boolean foundInfo = ctx.getRecordedStatuses().stream()
                .anyMatch(s -> s instanceof InfoStatus && s.getMessage().contains("Adding property"));
        assertTrue("Expected an INFO status about adding the property", foundInfo);
    }

    @Test
    public void testHandleWithMissingKeyDoesNotAddPropertyAndRecordsError() {
        SimpleContext ctx = new SimpleContext(System.currentTimeMillis());
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        String key = ""; // empty key -> error
        String pattern = "yyyy";
        TimestampModel model = createModel(key, pattern, TimestampModel.CONTEXT_BIRTH, "local");

        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        handler.handle(mic, model);

        assertNull("Property should not be added when key is empty", ctx.getProperty(key));

        // an error status must be present
        boolean foundError = ctx.getRecordedStatuses().stream()
                .anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains(Action.KEY_ATTRIBUTE));
        assertTrue("Expected an ERROR status about missing key attribute", foundError);
    }

    @Test
    public void testHandleWithMissingDatePatternDoesNotAddPropertyAndRecordsError() {
        SimpleContext ctx = new SimpleContext(System.currentTimeMillis());
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        String key = "validKey";
        String pattern = "   "; // blank pattern -> error
        TimestampModel model = createModel(key, pattern, TimestampModel.CONTEXT_BIRTH, "local");

        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        handler.handle(mic, model);

        assertNull("Property should not be added when datePattern is blank", ctx.getProperty(key));

        boolean foundError = ctx.getRecordedStatuses().stream()
                .anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains(TimestampAction.DATE_PATTERN_ATTRIBUTE));
        assertTrue("Expected an ERROR status about missing datePattern attribute", foundError);
    }

    @Test
    public void testHandleUsesCurrentTimeWhenTimeReferenceIsNotContextBirth() {
        SimpleContext ctx = new SimpleContext(System.currentTimeMillis());
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        String key = "now.timestamp";
        // pattern that includes milliseconds so we can compare epoch values
        String pattern = "yyyyMMddHHmmssSSS";
        TimestampModel model = createModel(key, pattern, "someOtherReference", "local");

        // Capture the time as close as possible to the call of handle()
        long before = System.currentTimeMillis();

        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        handler.handle(mic, model);

        long after = System.currentTimeMillis();

        String stored = ctx.getProperty(key);
        assertNotNull("Property must be set when key and pattern are valid", stored);

        // Parse the stored string back to epoch milliseconds
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern(pattern).withZone(ZoneId.systemDefault());
        long storedEpoch = Instant.from(dtf.parse(stored)).toEpochMilli();

        // The stored epoch should lie between the two captured instants
        assertTrue("Stored epoch should be >= time captured before handling", storedEpoch >= before);
        assertTrue("Stored epoch should be <= time captured after handling", storedEpoch <= after);
    }

    @Test
    public void testHandleRespectsScopeString() {
        SimpleContext ctx = new SimpleContext(System.currentTimeMillis());
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        String key = "scoped.key";
        String pattern = "yyyy";
        // Use a non‑standard scope string that maps to Scope.LOCAL
        TimestampModel model = createModel(key, pattern, TimestampModel.CONTEXT_BIRTH, "local");

        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        handler.handle(mic, model);

        // The property should be present in the context (Scope.LOCAL resolves to the context)
        assertNotNull("Property must be set for valid scope", ctx.getProperty(key));

        // Verify that the info message mentions the correct scope
        boolean foundScopeInfo = ctx.getRecordedStatuses().stream()
                .filter(s -> s instanceof InfoStatus)
                .anyMatch(s -> s.getMessage().contains("LOCAL"));
        assertTrue("Info status should contain the scope name", foundScopeInfo);
    }
}
