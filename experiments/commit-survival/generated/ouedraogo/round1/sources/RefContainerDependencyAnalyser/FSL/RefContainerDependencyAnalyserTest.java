package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class RefContainerDependencyAnalyserTest {

    /**
     * Minimal {@link StatusManager} implementation that simply records the
     * {@link Status} objects it receives.  Only the methods that are required
     * for the execution of {@code RefContainerDependencyAnalyser} are
     * implemented – the rest are no‑ops.
     */
    private static class SimpleStatusManager implements StatusManager {

        private final java.util.List<Status> statusList = new java.util.ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        // The following methods are present in Logback's StatusManager.
        // For the purpose of this test they are implemented as no‑ops
        // or simple getters.

        @Override
        public int getCount() {
            return statusList.size();
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return Collections.unmodifiableList(statusList);
        }

        @Override
        public void addInfo(String msg) {
            // no‑op
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addWarn(String msg) {
            // no‑op
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op
        }

        @Override
        public void addError(String msg) {
            // no‑op
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op
        }
    }

    /**
     * Minimal {@link Context} implementation that supplies a
     * {@link SimpleStatusManager}.  All other methods return harmless defaults.
     */
    private static class SimpleContext implements Context {

        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public void putObject(String key, Object value) {
            // no‑op
        }

        @Override
        public String getProperty(String key) {
            return null;
        }

        @Override
        public void putProperty(String key, String value) {
            // no‑op
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.emptyMap();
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
            return System.currentTimeMillis();
        }

        @Override
        public Object getConfigurationLock() {
            return new Object();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(ch.qos.logback.core.spi.LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /**
     * Helper method that creates a fresh {@link ModelInterpretationContext}
     * backed by a {@link SimpleContext}.
     */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    @Test
    public void testIsSupportedModelTypePositive() {
        RefContainerDependencyAnalyser analyser =
                new RefContainerDependencyAnalyser(new SimpleContext(), Model.class);

        Model model = new Model();
        assertTrue("Model should be supported when the configured class matches",
                analyser.isSupportedModelType(model));
    }

    @Test
    public void testIsSupportedModelTypeNegative() {
        // Configure the analyser to accept only String instances (which is not a Model)
        RefContainerDependencyAnalyser analyser =
                new RefContainerDependencyAnalyser(new SimpleContext(), String.class);

        Model model = new Model(); // a Model instance – not a String
        assertFalse("Model should NOT be supported when the configured class differs",
                analyser.isSupportedModelType(model));

        // Verify that an error status has been recorded (optional, but demonstrates side‑effect)
        SimpleStatusManager sm = (SimpleStatusManager) ((SimpleContext) analyser.getContext()).getStatusManager();
        assertTrue("An error status should have been added", sm.getCount() > 0);
    }

    @Test
    public void testHandlePushesModelOntoStack() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser =
                new RefContainerDependencyAnalyser(new SimpleContext(), Model.class);

        ModelInterpretationContext mic = newMic();
        Model model = new Model();

        assertTrue("Stack should be empty before handle()", mic.isModelStackEmpty());

        analyser.handle(mic, model);

        assertFalse("Stack should contain a model after handle()", mic.isModelStackEmpty());
        assertSame("The model on top of the stack must be the one supplied to handle()", model, mic.peekModel());
    }

    @Test
    public void testPostHandleWithMatchingModelDoesNotReportError() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser =
                new RefContainerDependencyAnalyser(new SimpleContext(), Model.class);

        ModelInterpretationContext mic = newMic();
        Model model = new Model();

        // Simulate the normal workflow: push then post‑handle
        analyser.handle(mic, model);
        assertFalse("Model stack must contain the model before postHandle", mic.isModelStackEmpty());

        analyser.postHandle(mic, model);

        assertTrue("Model stack must be empty after a matching postHandle", mic.isModelStackEmpty());

        // No error should have been recorded
        SimpleStatusManager sm = (SimpleStatusManager) ((SimpleContext) analyser.getContext()).getStatusManager();
        assertEquals("No error should have been added for matching models", 0, sm.getCount());
    }

    @Test
    public void testPostHandleWithMismatchedModelAddsError() throws ModelHandlerException {
        RefContainerDependencyAnalyser analyser =
                new RefContainerDependencyAnalyser(new SimpleContext(), Model.class);

        ModelInterpretationContext mic = newMic();
        Model modelPushed = new Model();
        Model modelExpected = new Model(); // different instance

        // Push a model that is NOT the one we will pass to postHandle
        analyser.handle(mic, modelPushed);
        assertFalse("Stack must contain a model before postHandle", mic.isModelStackEmpty());

        analyser.postHandle(mic, modelExpected);

        // After postHandle the stack is empty (pop happened)
        assertTrue("Stack must be empty after postHandle even when models differ", mic.isModelStackEmpty());

        // Verify that an error status has been recorded because of the mismatch
        SimpleStatusManager sm = (SimpleStatusManager) ((SimpleContext) analyser.getContext()).getStatusManager();
        assertTrue("An error status should have been recorded for mismatched models", sm.getCount() > 0);
    }
}
