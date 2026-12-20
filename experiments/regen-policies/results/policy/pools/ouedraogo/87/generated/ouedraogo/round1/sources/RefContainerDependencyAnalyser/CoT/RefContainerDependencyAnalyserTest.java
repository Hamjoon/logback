package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class RefContainerDependencyAnalyserTest {

    /* -------------------------------------------------
     * Helper test doubles for Context and StatusManager
     * ------------------------------------------------- */

    /** Minimal {@link Status} implementation that only stores a message. */
    private static class SimpleStatus implements Status {
        private final String message;

        SimpleStatus(String message) {
            this.message = message;
        }

        @Override public String getMessage() { return message; }
        @Override public int getLevel() { return 0; }
        @Override public long getTimestamp() { return 0L; }
        @Override public String getThreadName() { return null; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Object getOrigin() { return null; }
    }

    /** Minimal {@link StatusManager} that records added statuses. */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public void add(Status status, int i) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg)); }
        // The remaining methods are not needed for the tests.
        @Override public void add(Status status, int i, String s) {}
        @Override public void addInfo(String s, int i) {}
        @Override public void addWarn(String s, int i) {}
        @Override public void addError(String s, int i) {}
        @Override public void addInfo(String s, int i, String s1) {}
        @Override public void addWarn(String s, int i, String s1) {}
        @Override public void addError(String s, int i, String s1) {}
    }

    /** Minimal {@link Context} implementation that returns the test {@link StatusManager}. */
    private static class TestContext implements Context {
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        // The remaining methods are not used by the class under test.
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return null; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /* -------------------------------------------------
     * 1. List of public methods (including inherited ones)
     * ------------------------------------------------- */

    // RefContainerDependencyAnalyser public API:
    //  - RefContainerDependencyAnalyser(Context context, Class<?> modelClass)
    //  - void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException
    //  - void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException
    //  - String toString()                (inherited from ModelHandlerBase)
    //  - protected boolean isSupportedModelType(Model model)   (overridden, but accessible from same package)

    /* -------------------------------------------------
     * 2. Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testConstructorInitialisesModelClass() throws Exception {
        TestContext ctx = new TestContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);

        // modelClass field is package‑private, we can reach it via reflection
        java.lang.reflect.Field f = RefContainerDependencyAnalyser.class.getDeclaredField("modelClass");
        f.setAccessible(true);
        Object storedClass = f.get(analyser);
        assertEquals(Model.class, storedClass);
    }

    @Test
    public void testIsSupportedModelTypeReturnsTrueForCorrectType() {
        TestContext ctx = new TestContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);
        Model model = new Model();

        boolean supported = analyser.isSupportedModelType(model);
        assertTrue("Model of the expected type should be supported", supported);
        // No error should have been recorded
        assertTrue(((TestStatusManager) ctx.getStatusManager()).getCopyOfStatusList().isEmpty());
    }

    @Test
    public void testIsSupportedModelTypeReturnsFalseAndLogsErrorForWrongType() {
        TestContext ctx = new TestContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);
        Object notAModel = new Object();

        boolean supported = analyser.isSupportedModelType((Model) notAModel); // forced cast to compile
        assertFalse("Object that is not a Model should not be supported", supported);

        List<Status> errors = ((TestStatusManager) ctx.getStatusManager()).getCopyOfStatusList();
        assertFalse("An error status should have been added", errors.isEmpty());
        String msg = errors.get(0).getMessage();
        assertTrue("Error message should contain the expected class name",
                msg.contains(Model.class.getName()));
    }

    @Test
    public void testHandlePushesModelOntoMicStack() throws Exception {
        TestContext ctx = new TestContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();

        analyser.handle(mic, model);
        assertEquals("Model should be on top of the MIC stack after handle()", model, mic.peekModel());
    }

    @Test
    public void testPostHandlePopsMatchingModelWithoutError() throws Exception {
        TestContext ctx = new TestContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();

        // Simulate a prior handle()
        mic.pushModel(model);
        analyser.postHandle(mic, model);

        // Stack should be empty and no error recorded
        assertTrue("Model stack should be empty after successful postHandle", mic.isModelStackEmpty());
        assertTrue(((TestStatusManager) ctx.getStatusManager()).getCopyOfStatusList().isEmpty());
    }

    @Test
    public void testPostHandleDetectsMismatchedModelAndLogsError() throws Exception {
        TestContext ctx = new TestContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model pushedModel = new Model();
        Model differentModel = new Model();

        mic.pushModel(pushedModel);
        analyser.postHandle(mic, differentModel);

        List<Status> errors = ((TestStatusManager) ctx.getStatusManager()).getCopyOfStatusList();
        assertFalse("An error should be logged when popped model differs", errors.isEmpty());
        String msg = errors.get(0).getMessage();
        assertTrue("Error message should contain the popped model's toString()", msg.contains(pushedModel.toString()));
        assertTrue("Error message should contain the expected model's toString()", msg.contains(differentModel.toString()));
    }

    /* -------------------------------------------------
     * 3. Edge‑case and exception handling tests
     * ------------------------------------------------- */

    @Test
    public void testIsSupportedModelTypeWithNullModel() throws Exception {
        TestContext ctx = new TestContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);

        boolean supported = analyser.isSupportedModelType(null);
        assertFalse("null should not be a supported model type", supported);

        List<Status> errors = ((TestStatusManager) ctx.getStatusManager()).getCopyOfStatusList();
        assertFalse("An error status must be recorded for null model", errors.isEmpty());
        assertTrue(errors.get(0).getMessage().contains(Model.class.getName()));
    }

    @Test
    public void testHandleAcceptsNullModel() throws Exception {
        TestContext ctx = new TestContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // According to the implementation, null is simply pushed.
        analyser.handle(mic, null);
        assertNull("peekModel should return null after pushing a null model", mic.peekModel());
    }

    @Test
    public void testPostHandleWhenStackIsEmptyLogsError() throws Exception {
        TestContext ctx = new TestContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model model = new Model();

        // The stack is empty; popModel will return null (implementation of ModelInterpretationContext)
        analyser.postHandle(mic, model);

        List<Status> errors = ((TestStatusManager) ctx.getStatusManager()).getCopyOfStatusList();
        assertFalse("An error should be logged when popModel returns null", errors.isEmpty());
        String msg = errors.get(0).getMessage();
        assertTrue("Error message should mention the expected model", msg.contains(model.toString()));
    }

    @Test
    public void testToStringDelegatesToSuperclassImplementation() {
        TestContext ctx = new TestContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);
        // The concrete string is not specified; we only verify that it does not throw and returns a non‑null value.
        String s = analyser.toString();
        assertNotNull("toString() should never return null", s);
    }
}
