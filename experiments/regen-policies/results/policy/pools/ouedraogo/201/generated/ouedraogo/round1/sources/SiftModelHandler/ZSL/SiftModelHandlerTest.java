package ch.qos.logback.core.sift;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class SiftModelHandlerTest {

    /** Simple {@link StatusManager} implementation that records status messages. */
    private static class RecordingStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        // The remaining methods are not needed for the tests – they can be no‑ops.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.unmodifiableList(statuses); }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int level) {}
        @Override public void reset() { statuses.clear(); }
        @Override public void add(Status status, int i) {}
    }

    /** Minimal {@link Context} implementation that only supplies a {@link StatusManager}. */
    private static class DummyContext implements Context {
        private final RecordingStatusManager statusManager = new RecordingStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    private DummyContext context;
    private ModelInterpretationContext mic;
    private SiftModelHandler handler;

    @Before
    public void setUp() {
        context = new DummyContext();
        mic = new ModelInterpretationContext(context);
        handler = new SiftModelHandler(context);
    }

    @Test
    public void testSupportedModelClass() {
        assertEquals(SiftModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testMakeInstance() {
        SiftModelHandler instance = SiftModelHandler.makeInstance(context, mic);
        assertNotNull(instance);
        assertTrue(instance instanceof SiftModelHandler);
    }

    @Test
    public void testHandle_NoAppender_ShouldAddError() throws Exception {
        SiftModel siftModel = new SiftModel(); // no sub‑models
        // push a concrete SiftingAppender so the instanceof check passes
        SiftingAppender siftingAppender = new SiftingAppender();
        siftingAppender.setContext(context);
        mic.pushObject(siftingAppender);

        handler.handle(mic, siftModel);

        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertFalse("Expected at least one status", statuses.isEmpty());
        String lastMsg = statuses.get(statuses.size() - 1).getMessage();
        assertTrue("Error message should mention missing nested appenders",
                lastMsg.contains("No nested appenders found"));
    }

    @Test
    public void testHandle_MultipleAppenders_ShouldAddErrorWithUrl() throws Exception {
        SiftModel siftModel = new SiftModel();
        // add two AppenderModel instances
        siftModel.addSubModel(new AppenderModel());
        siftModel.addSubModel(new AppenderModel());

        SiftingAppender siftingAppender = new SiftingAppender();
        siftingAppender.setContext(context);
        mic.pushObject(siftingAppender);

        handler.handle(mic, siftModel);

        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertFalse(statuses.isEmpty());
        String lastMsg = statuses.get(statuses.size() - 1).getMessage();
        assertTrue("Error should contain the ONE_AND_ONLY_ONE_URL",
                lastMsg.contains(SiftModelHandler.ONE_AND_ONLY_ONE_URL));
    }

    @Test
    public void testHandle_UnexpectedObject_ShouldAddError() throws Exception {
        SiftModel siftModel = new SiftModel(); // still no appender -> will hit the "no appender" error first
        // push a plain Object to trigger the unexpected‑object branch
        mic.pushObject(new Object());

        handler.handle(mic, siftModel);

        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertFalse(statuses.isEmpty());
        String lastMsg = statuses.get(statuses.size() - 1).getMessage();
        assertTrue("Error should mention Unexpected object", lastMsg.contains("Unexpected object"));
    }

    @Test
    public void testHandle_SuccessfulConfiguration() throws Exception {
        SiftModel siftModel = new SiftModel();
        // exactly one AppenderModel – the happy path
        siftModel.addSubModel(new AppenderModel());

        SiftingAppender siftingAppender = new SiftingAppender();
        siftingAppender.setContext(context);
        mic.pushObject(siftingAppender);

        handler.handle(mic, siftModel);

        // No error should have been recorded
        assertTrue("No error statuses expected on successful handling",
                context.getStatusManager().getCopyOfStatusList().isEmpty());

        // Verify that the appender factory was set (field is package‑private in SiftingAppenderBase)
        java.lang.reflect.Field factoryField = SiftingAppenderBase.class.getDeclaredField("appenderFactory");
        factoryField.setAccessible(true);
        Object factory = factoryField.get(siftingAppender);
        assertNotNull("AppenderFactory should have been set on the SiftingAppender", factory);
    }
}
