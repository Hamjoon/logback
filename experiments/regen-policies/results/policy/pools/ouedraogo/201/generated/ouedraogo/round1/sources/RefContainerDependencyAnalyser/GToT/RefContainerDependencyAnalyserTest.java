package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.RefContainerDependencyAnalyser;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;
import java.util.Map;
import java.util.HashMap;

import static org.junit.Assert.*;

public class RefContainerDependencyAnalyserTest {

    /** --------------------------------------------------------------------
     *  Minimal stub implementations required for the tests
     *  ----------------------------------------------------------------- */

    /** A very small {@link Context} implementation that provides a
     *  {@link StatusManager} capable of recording error messages. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
        // The remaining default methods from the interface are left as defaults.
    }

    /** Simple {@link StatusManager} that only records the {@link Status} objects
     *  it receives. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }

        /** Helper to retrieve all recorded messages. */
        List<String> getMessages() {
            List<String> msgs = new ArrayList<>();
            for (Status s : statuses) {
                try {
                    java.lang.reflect.Method m = s.getClass().getMethod("getMessage");
                    Object msg = m.invoke(s);
                    msgs.add(msg == null ? null : msg.toString());
                } catch (Exception e) {
                    // If the Status implementation does not expose getMessage(),
                    // we simply ignore it for the purpose of the test.
                }
            }
            return msgs;
        }

        // The remaining methods of StatusManager are not needed for these tests.
    }

    /** A concrete {@link Model} subclass used to verify type‑checking logic. */
    private static class DummyModel extends Model {
        // No additional behaviour required.
    }

    /** --------------------------------------------------------------------
     *  Tests for the public (and protected) API of RefContainerDependencyAnalyser
     *  ----------------------------------------------------------------- */

    @Test
    public void testConstructorStoresModelClass() throws Exception {
        Context ctx = new SimpleContext();
        RefContainerDependencyAnalyser analyser =
                new RefContainerDependencyAnalyser(ctx, DummyModel.class);

        // Use reflection to verify the private final field value.
        java.lang.reflect.Field f = RefContainerDependencyAnalyser.class.getDeclaredField("modelClass");
        f.setAccessible(true);
        Object stored = f.get(analyser);
        assertEquals(DummyModel.class, stored);
    }

    @Test
    public void testIsSupportedModelTypeReturnsTrueForMatchingInstance() {
        Context ctx = new SimpleContext();
        RefContainerDependencyAnalyser analyser =
                new RefContainerDependencyAnalyser(ctx, DummyModel.class);

        DummyModel model = new DummyModel();
        boolean result = analyser.isSupportedModelType(model);
        assertTrue("Expected true when model is instance of the configured class", result);
    }

    @Test
    public void testIsSupportedModelTypeReturnsFalseForNonMatchingInstance() {
        Context ctx = new SimpleContext();
        RefContainerDependencyAnalyser analyser =
                new RefContainerDependencyAnalyser(ctx, DummyModel.class);

        Model genericModel = new Model(); // plain Model, not a DummyModel
        boolean result = analyser.isSupportedModelType(genericModel);
        assertFalse("Expected false when model is NOT instance of the configured class", result);
    }

    @Test
    public void testIsSupportedModelTypeHandlesNullModelGracefully() {
        Context ctx = new SimpleContext();
        RefContainerDependencyAnalyser analyser =
                new RefContainerDependencyAnalyser(ctx, DummyModel.class);

        boolean result = analyser.isSupportedModelType(null);
        assertFalse("Null model should be reported as unsupported", result);
    }

    @Test
    public void testHandlePushesModelOntoInterpretationContext() throws ModelHandlerException {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);

        Model model = new Model();
        analyser.handle(mic, model);

        assertFalse("Model stack should not be empty after handle()", mic.isModelStackEmpty());
        assertSame("The model on top of the stack must be the one supplied to handle()", model, mic.peekModel());
    }

    @Test
    public void testPostHandleSucceedsWhenPoppedModelMatches() throws ModelHandlerException {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);

        Model model = new Model();
        mic.pushModel(model); // simulate the state after a successful handle()
        analyser.postHandle(mic, model);

        assertTrue("Model stack should be empty after successful postHandle()", mic.isModelStackEmpty());
    }

    @Test
    public void testPostHandleAddsErrorWhenPoppedModelDiffers() throws ModelHandlerException {
        Context ctx = new SimpleContext();
        SimpleStatusManager statusMgr = (SimpleStatusManager) ctx.getStatusManager();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);

        Model expected = new Model();
        Model different = new Model();
        mic.pushModel(different); // push a *different* model
        analyser.postHandle(mic, expected);

        // After postHandle the stack is empty regardless of match/mismatch
        assertTrue("Model stack should be empty after postHandle()", mic.isModelStackEmpty());

        // Verify that an error status was recorded because of the mismatch.
        List<String> msgs = statusMgr.getMessages();
        boolean found = false;
        for (String m : msgs) {
            if (m != null && m.contains("Popped model") && m.contains("different than expected")) {
                found = true;
                break;
            }
        }
        assertTrue("Expected an error message about mismatched popped model", found);
    }

    @Test
    public void testPostHandleWithNullModelAndNullOnStackDoesNotError() throws ModelHandlerException {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);

        mic.pushModel(null);
        // No exception should be thrown even though both are null.
        analyser.postHandle(mic, null);
        assertTrue("Stack should be empty after handling null model", mic.isModelStackEmpty());
    }
}
