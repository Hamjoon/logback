package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.ScheduledFuture;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class RefContainerDependencyAnalyserTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link Status} implementation that only stores a message. */
    private static class SimpleStatus implements Status {
        private final String message;

        SimpleStatus(String message) {
            this.message = message;
        }

        @Override public String getMessage() { return message; }
        @Override public int getLevel() { return 0; }
        @Override public Object getOrigin() { return null; }
        @Override public Throwable getThrowable() { return null; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
    }

    /** Minimal {@link StatusManager} that records added {@link Status} objects. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public void add(Status status, int i) { add(status); }
        @Override public void add(Status status, Throwable throwable) { add(status); }
        @Override public void add(Status status, int i, Throwable throwable) { add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg)); }

        /** Returns the recorded messages in order of addition. */
        List<String> getMessages() {
            List<String> msgs = new ArrayList<>();
            for (Status s : statuses) {
                msgs.add(s.getMessage());
            }
            return msgs;
        }
    }

    /** Minimal {@link Context} implementation that only supplies a {@link StatusManager}. */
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
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Simple concrete subclass of {@link Model} used for type‑checking tests. */
    private static class DummyModel extends Model {
        private final String name;

        DummyModel(String name) {
            this.name = name;
        }

        @Override public String toString() {
            return "DummyModel(" + name + ")";
        }
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsSupportedModelTypeReturnsTrueForCorrectType() {
        Context ctx = new SimpleContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, DummyModel.class);

        DummyModel model = new DummyModel("ok");
        assertTrue("Expected model to be supported", analyser.isSupportedModelType(model));

        // No error should have been recorded
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertTrue("No errors should be added for supported model", sm.getMessages().isEmpty());
    }

    @Test
    public void testIsSupportedModelTypeReturnsFalseAndLogsErrorForWrongType() {
        Context ctx = new SimpleContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, DummyModel.class);

        Model plainModel = new Model(); // not a DummyModel
        assertFalse("Expected model to be unsupported", analyser.isSupportedModelType(plainModel));

        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        List<String> msgs = sm.getMessages();
        assertEquals("Exactly one error message should be recorded", 1, msgs.size());
        assertTrue("Error message should contain the expected class name",
                msgs.get(0).contains(DummyModel.class.getName()));
    }

    @Test
    public void testHandlePushesModelOntoStack() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);

        Model model = new Model();
        analyser.handle(mic, model);

        assertFalse("Model stack should not be empty after handle", mic.isModelStackEmpty());
        assertSame("Top of the stack should be the model passed to handle", model, mic.peekModel());
    }

    @Test
    public void testPostHandleWithMatchingModelDoesNotLogError() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);

        Model model = new Model();
        // Simulate a prior handle call
        mic.pushModel(model);

        // Call postHandle – it should pop the same model and not log an error
        analyser.postHandle(mic, model);

        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertTrue("No error should be logged when models match", sm.getMessages().isEmpty());
        assertTrue("Model stack should be empty after successful postHandle", mic.isModelStackEmpty());
    }

    @Test
    public void testPostHandleWithMismatchedModelLogsError() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);

        Model expected = new Model();
        Model different = new Model();

        // Push a *different* model onto the stack
        mic.pushModel(different);

        // Invoke postHandle with the *expected* model – mismatch should be reported
        analyser.postHandle(mic, expected);

        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        List<String> msgs = sm.getMessages();
        assertEquals("One error should be recorded for mismatched model", 1, msgs.size());
        String err = msgs.get(0);
        assertTrue("Error message should mention the popped model", err.contains(different.toString()));
        assertTrue("Error message should mention the expected model", err.contains(expected.toString()));
    }
}
