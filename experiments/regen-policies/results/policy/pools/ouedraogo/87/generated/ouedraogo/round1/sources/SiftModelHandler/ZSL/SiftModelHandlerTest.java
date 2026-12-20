package ch.qos.logback.core.sift;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class SiftModelHandlerTest {

    /** Simple {@link Context} implementation that records added {@link Status} objects. */
    private static class SimpleContext implements Context {
        private final List<Status> statusList = new ArrayList<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // -----------------------------------------------------------------
        // The remaining methods are not needed for the tests; they are stubbed.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link StatusManager} that just records statuses. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        // -----------------------------------------------------------------
        // Remaining methods are unused for these tests.
        // -----------------------------------------------------------------
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public int getCount() { return statuses.size(); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public boolean containsStatus(Status status) { return statuses.contains(status); }
        @Override public void add(Status status, int level) { add(status); }
        @Override public void clear() { statuses.clear(); }
    }

    /** Minimal concrete subclass of {@link SiftingAppenderBase} that records the factory set. */
    private static class DummySiftingAppender extends SiftingAppenderBase<Object> {
        private final String discriminatorKey;
        private Object factory; // we do not need the exact type for the test

        DummySiftingAppender(String discriminatorKey) {
            this.discriminatorKey = discriminatorKey;
        }

        @Override
        public String getDiscriminatorKey() {
            return discriminatorKey;
        }

        @Override
        public void setAppenderFactory(Object appenderFactory) {
            this.factory = appenderFactory;
        }

        public Object getAppenderFactory() {
            return factory;
        }
    }

    /** A testable subclass that captures error messages passed to {@code addError}. */
    private static class TestableSiftModelHandler extends SiftModelHandler {
        private final List<String> capturedErrors = new ArrayList<>();

        TestableSiftModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg) {
            capturedErrors.add(msg);
            super.addError(msg);
        }

        public List<String> getCapturedErrors() {
            return capturedErrors;
        }
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private TestableSiftModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        handler = new TestableSiftModelHandler(context);
    }

    /** Helper to create a {@link SiftModel} with the given number of {@link AppenderModel} children. */
    private SiftModel createSiftModelWithAppenders(int count) {
        SiftModel siftModel = new SiftModel();
        for (int i = 0; i < count; i++) {
            AppenderModel am = new AppenderModel();
            siftModel.addSubModel(am);
        }
        return siftModel;
    }

    @Test
    public void testHandleNoAppenderError() throws Exception {
        SiftModel siftModel = createSiftModelWithAppenders(0);
        // push a valid SiftingAppenderBase so that the code reaches the error‑path for zero appenders
        mic.pushObject(new DummySiftingAppender("key"));

        handler.handle(mic, siftModel);

        List<String> errors = handler.getCapturedErrors();
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("No nested appenders found"));
        // The model must be marked as skipped even when an error occurs
        assertTrue(siftModel.isSkipped());
    }

    @Test
    public void testHandleMultipleAppendersError() throws Exception {
        SiftModel siftModel = createSiftModelWithAppenders(2);
        mic.pushObject(new DummySiftingAppender("key"));

        handler.handle(mic, siftModel);

        List<String> errors = handler.getCapturedErrors();
        assertEquals(1, errors.size());
        String errMsg = errors.get(0);
        assertTrue(errMsg.contains("Only and only one appender"));
        assertTrue(errMsg.contains(SiftModelHandler.ONE_AND_ONLY_ONE_URL));
        assertTrue(siftModel.isSkipped());
    }

    @Test
    public void testHandleSingleAppenderSuccess() throws Exception {
        SiftModel siftModel = createSiftModelWithAppenders(1);
        DummySiftingAppender dummyAppender = new DummySiftingAppender("myKey");
        mic.pushObject(dummyAppender);

        handler.handle(mic, siftModel);

        // No errors should be recorded
        assertTrue(handler.getCapturedErrors().isEmpty());

        // The factory must have been set on the dummy appender
        assertNotNull("AppenderFactory should have been set", dummyAppender.getAppenderFactory());
        // Verify that the factory is of the expected type
        assertEquals(AppenderFactoryUsingSiftModel.class, dummyAppender.getAppenderFactory().getClass());

        // Model must be marked as skipped
        assertTrue(siftModel.isSkipped());
    }

    @Test
    public void testHandleUnexpectedObjectError() throws Exception {
        SiftModel siftModel = createSiftModelWithAppenders(1);
        // Push an object that is NOT a SiftingAppenderBase
        mic.pushObject(new Object());

        handler.handle(mic, siftModel);

        List<String> errors = handler.getCapturedErrors();
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).startsWith("Unexpected object"));
        assertTrue(siftModel.isSkipped());
    }
}
