package ch.qos.logback.core.sift;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.AppenderModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.status.SimpleStatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SiftModelHandler}.
 *
 * The suite covers:
 * <ul>
 *   <li>Public constructor and static factory method.</li>
 *   <li>Supported model class declaration.</li>
 *   <li>Normal and error handling paths of {@code handle(..)}.</li>
 *   <li>Edge cases: zero, one and multiple nested {@link AppenderModel}s,
 *       and an unexpected object on the {@link ModelInterpretationContext}
 *       stack.</li>
 * </ul>
 *
 * No external mocking frameworks are used – real objects from the
 * Logback core library (or minimal test‑doubles) are instantiated.
 */
public class SiftModelHandlerTest {

    /** Simple {@link Context} implementation that supplies a {@link SimpleStatusManager}. */
    private static class TestContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        // -----------------------------------------------------------------
        // The remaining Context methods are not needed for the tests and are
        // therefore implemented as no‑ops or simple stubs.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    private TestContext testContext;
    private ModelInterpretationContext mic;
    private SiftModelHandler handler;

    @Before
    public void setUp() {
        testContext = new TestContext();
        mic = new ModelInterpretationContext(testContext);
        handler = new SiftModelHandler(testContext);
    }

    /** Helper to fetch the latest error message recorded by the context. */
    private String lastErrorMessage() {
        List<Status> statusList = testContext.getStatusManager().getCopyOfStatusList();
        assertFalse("No status recorded", statusList.isEmpty());
        // The most recent status is appended at the end of the list.
        return statusList.get(statusList.size() - 1).getMessage();
    }

    // -----------------------------------------------------------------
    // 1. Public API – constructor & static factory
    // -----------------------------------------------------------------
    @Test
    public void testConstructor_setsContext() {
        assertSame("Handler must retain the supplied context", testContext, handler.getContext());
    }

    @Test
    public void testMakeInstance_returnsNonNullHandler() {
        SiftModelHandler created = SiftModelHandler.makeInstance(testContext, mic);
        assertNotNull("makeInstance should never return null", created);
        assertSame("Context inside created handler must be the supplied one",
                testContext, created.getContext());
    }

    // -----------------------------------------------------------------
    // 2. Supported model class
    // -----------------------------------------------------------------
    @Test
    public void testGetSupportedModelClass_returnsSiftModelClass() {
        assertEquals("Supported model class must be SiftModel",
                SiftModel.class, handler.getSupportedModelClass());
    }

    // -----------------------------------------------------------------
    // 3. handle(..) – error scenarios
    // -----------------------------------------------------------------
    @Test
    public void testHandle_noAppenderModels_reportsError() throws Exception {
        // SiftModel with *no* sub‑models
        SiftModel sift = new SiftModel();
        // push a dummy object so that peekObject() returns something
        // that is *not* a SiftingAppenderBase (error path)
        mic.pushObject("dummy");
        handler.handle(mic, sift);

        String msg = lastErrorMessage();
        assertTrue("Error message should mention missing nested appenders",
                msg.contains("No nested appenders found"));
    }

    @Test
    public void testHandle_multipleAppenderModels_reportsError() throws Exception {
        SiftModel sift = new SiftModel();
        // add two AppenderModel instances – this triggers the “only one” rule
        sift.addSubModel(new AppenderModel());
        sift.addSubModel(new AppenderModel());

        mic.pushObject("dummy");
        handler.handle(mic, sift);

        String msg = lastErrorMessage();
        assertTrue("Error message should reference ONE_AND_ONLY_ONE_URL",
                msg.contains("Only and only one appender"));
        assertTrue("Message should contain the documentation URL",
                msg.contains(SiftModelHandler.ONE_AND_ONLY_ONE_URL));
    }

    @Test
    public void testHandle_unexpectedObject_reportsError() throws Exception {
        // Exactly one AppenderModel – the count check passes
        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel());

        // Push an object that is *not* a SiftingAppenderBase
        mic.pushObject("I am not a SiftingAppenderBase");
        handler.handle(mic, sift);

        String msg = lastErrorMessage();
        assertTrue("Error should mention unexpected object",
                msg.contains("Unexpected object"));
        assertTrue("Error should contain the string representation of the object",
                msg.contains("I am not a SiftingAppenderBase"));
    }

    // -----------------------------------------------------------------
    // 4. handle(..) – successful path (one appender + correct object)
    // -----------------------------------------------------------------
    /**
     * Minimal concrete subclass of {@link SiftingAppenderBase} that records
     * the factory passed to {@code setAppenderFactory(..)}.
     *
     * The real {@code SiftingAppenderBase} is abstract and expects a lot of
     * infrastructure; for the purpose of this test we only need the two
     * methods used by {@code SiftModelHandler}.
     */
    private static class DummySiftingAppender extends SiftingAppenderBase<Object> {
        private Object factorySet;

        @Override
        public String getDiscriminatorKey() {
            return "dummyKey";
        }

        @Override
        public void setAppenderFactory(Object factory) {
            this.factorySet = factory;
        }

        public Object getFactorySet() {
            return factorySet;
        }

        // The remaining abstract methods are given empty implementations.
        @Override protected void start() {}
        @Override protected void stop() {}
        @Override public void startIfNecessary() {}
        @Override public void stopIfNecessary() {}
    }

    @Test
    public void testHandle_successfulSetsAppenderFactory() throws Exception {
        SiftModel sift = new SiftModel();
        sift.addSubModel(new AppenderModel()); // exactly one -> passes count check

        DummySiftingAppender dummyAppender = new DummySiftingAppender();
        mic.pushObject(dummyAppender); // now peekObject() returns a SiftingAppenderBase

        handler.handle(mic, sift);

        // No error should have been recorded
        List<Status> statuses = testContext.getStatusManager().getCopyOfStatusList();
        assertTrue("No error status expected on successful handling", statuses.isEmpty());

        // The dummy appender must have received a non‑null factory instance
        assertNotNull("AppenderFactory should have been set on the SiftingAppenderBase",
                dummyAppender.getFactorySet());
        // The factory type is AppenderFactoryUsingSiftModel (package‑private)
        assertEquals("Factory type must be AppenderFactoryUsingSiftModel",
                AppenderFactoryUsingSiftModel.class,
                dummyAppender.getFactorySet().getClass());
    }
}
