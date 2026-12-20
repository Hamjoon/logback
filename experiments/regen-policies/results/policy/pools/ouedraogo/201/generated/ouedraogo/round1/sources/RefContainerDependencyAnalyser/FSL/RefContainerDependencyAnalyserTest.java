package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.RefContainerDependencyAnalyser;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.spi.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link RefContainerDependencyAnalyser}.
 *
 * The tests use only the public APIs that are visible in the source code
 * fragment supplied together with the exercise.  No external mocking
 * frameworks are used – the required collaborators are provided by small
 * stub implementations that fulfil the contracts of the interfaces
 * {@link Context} and {@link StatusManager}.
 */
public class RefContainerDependencyAnalyserTest {

    /** Simple {@link Status} implementation that records the message. */
    private static class SimpleStatus implements Status {
        private final String message;

        SimpleStatus(String message) {
            this.message = message;
        }

        @Override public String getMessage() { return message; }
        @Override public int getLevel() { return 0; }
        @Override public Throwable getThrowable() { return null; }
        @Override public long getDate() { return 0; }
        @Override public String getOrigin() { return null; }
    }

    /** Minimal {@link StatusManager} that stores added {@link Status} objects. */
    private static class RecordingStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public void add(Status status, int i) { add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String s) { add(new SimpleStatus(s)); }
        @Override public void addInfo(String s, Throwable throwable) { add(new SimpleStatus(s)); }
        @Override public void addWarn(String s) { add(new SimpleStatus(s)); }
        @Override public void addWarn(String s, Throwable throwable) { add(new SimpleStatus(s)); }
        @Override public void addError(String s) { add(new SimpleStatus(s)); }
        @Override public void addError(String s, Throwable throwable) { add(new SimpleStatus(s)); }

        // The remaining methods of the interface are not required for the tests.
        @Override public void add(Status status, long l) {}
        @Override public void add(Status status, String s) {}
        @Override public void addInfo(String s, long l) {}
        @Override public void addInfo(String s, String s1) {}
        @Override public void addInfo(String s, String s1, long l) {}
        @Override public void addInfo(String s, String s1, String s2) {}
        @Override public void addInfo(String s, String s1, String s2, long l) {}
        @Override public void addInfo(String s, String s1, String s2, String s3) {}
        @Override public void addInfo(String s, String s1, String s2, String s3, long l) {}
        @Override public void addInfo(String s, String s1, String s2, String s3, String s4) {}
        @Override public void addInfo(String s, String s1, String s2, String s3, String s4, long l) {}
        @Override public void addInfo(String s, String s1, String s2, String s3, String s4, String s5) {}
        @Override public void addInfo(String s, String s1, String s2, String s3, String s4, String s5, long l) {}
        @Override public void addInfo(String s, String s1, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void addInfo(String s, String s1, String s2, String s3, String s4, String s5, String s6, long l) {}
        @Override public void addInfo(String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void addInfo(String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, long l) {}
        @Override public void addInfo(String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void addInfo(String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, long l) {}
        @Override public void addInfo(String s, Object... objects) {}
        @Override public void addInfo(String s, Throwable throwable, Object... objects) {}
        @Override public void addWarn(String s, Object... objects) {}
        @Override public void addWarn(String s, Throwable throwable, Object... objects) {}
        @Override public void addError(String s, Object... objects) {}
        @Override public void addError(String s, Throwable throwable, Object... objects) {}
        @Override public void addInfo(String s, long l, String s1) {}
        @Override public void addInfo(String s, long l, String s1, String s2) {}
        @Override public void addInfo(String s, long l, String s1, String s2, String s3) {}
        @Override public void addInfo(String s, long l, String s1, String s2, String s3, String s4) {}
        @Override public void addInfo(String s, long l, String s1, String s2, String s3, String s4, String s5) {}
        @Override public void addInfo(String s, long l, String s1, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void addInfo(String s, long l, String s1, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void addInfo(String s, long l, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void addInfo(String s, long l, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void addInfo(String s, long l, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void addInfo(String s, long l, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void addInfo(String s, long l, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void addInfo(String s, long l, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void addInfo(String s, long l, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void addInfo(String s, long l, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void addInfo(String s, long l, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16) {}
        @Override public void addInfo(String s, long l, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17) {}
        @Override public void addInfo(String s, long l, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18) {}
        @Override public void addInfo(String s, long l, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19) {}
        @Override public void addInfo(String s, long l, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20) {}
        @Override public void addInfo(String s, long l, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21) {}
        @Override public void addInfo(String s, long l, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s8, String s9) {}
        // ... many overloads omitted for brevity; they are not used in the tests.
    }

    /** Very small {@link Context} implementation that supplies a {@link RecordingStatusManager}. */
    private static class DummyContext implements Context {
        private final RecordingStatusManager statusManager = new RecordingStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
    }

    /** A distinct subclass of {@link Model} used to verify type‑checking logic. */
    private static class OtherModel extends Model {
        // No additional behaviour required for the tests.
    }

    /** Helper to retrieve recorded error messages from the analyser's status manager. */
    private List<String> getErrorMessages(RefContainerDependencyAnalyser analyser) {
        RecordingStatusManager sm = (RecordingStatusManager) analyser.getStatusManager();
        List<String> msgs = new ArrayList<>();
        for (Status s : sm.getCopyOfStatusList()) {
            msgs.add(s.getMessage());
        }
        return msgs;
    }

    @Test
    public void isSupportedModelType_returnsTrueWhenModelMatches() {
        DummyContext ctx = new DummyContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);

        Model model = new Model();
        assertTrue("Supported model type should be true for Model.class instances",
                analyser.isSupportedModelType(model));

        // No error should have been recorded.
        assertTrue("No error messages expected for a supported type", getErrorMessages(analyser).isEmpty());
    }

    @Test
    public void isSupportedModelType_returnsFalseAndLogsErrorWhenModelDoesNotMatch() {
        DummyContext ctx = new DummyContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);

        OtherModel other = new OtherModel();
        assertFalse("Supported model type should be false for a different subclass",
                analyser.isSupportedModelType(other));

        List<String> errors = getErrorMessages(analyser);
        assertEquals("Exactly one error message should be recorded", 1, errors.size());
        assertTrue("Error message must contain the expected class name",
                errors.get(0).contains(Model.class.getName()));
    }

    @Test
    public void handle_pushesModelOntoMicStack() throws ModelHandlerException {
        DummyContext ctx = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);

        Model model = new Model();
        analyser.handle(mic, model);

        assertSame("Model pushed by handle() must be on top of the stack",
                model, mic.peekModel());
    }

    @Test
    public void postHandle_popsSameModelWithoutError() throws ModelHandlerException {
        DummyContext ctx = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);

        Model model = new Model();
        // Simulate the normal flow: handle() pushes, postHandle() should pop.
        analyser.handle(mic, model);
        assertFalse("Stack must not be empty after handle()", mic.isModelStackEmpty());

        analyser.postHandle(mic, model);

        assertTrue("Stack must be empty after successful postHandle()", mic.isModelStackEmpty());
        assertTrue("No error should be logged when the popped model matches", getErrorMessages(analyser).isEmpty());
    }

    @Test
    public void postHandle_detectsMismatchedModelAndLogsError() throws ModelHandlerException {
        DummyContext ctx = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, Model.class);

        Model expected = new Model();
        Model different = new Model();

        // Push a *different* model onto the MIC stack.
        mic.pushModel(different);
        assertFalse("Stack top must be different from the expected model", mic.peekModel() == expected);

        // Now invoke postHandle with the *expected* model – it should notice the mismatch.
        analyser.postHandle(mic, expected);

        List<String> errors = getErrorMessages(analyser);
        assertEquals("One error message should be recorded for the mismatch", 1, errors.size());
        assertTrue("Error message must contain the word 'different'",
                errors.get(0).contains("different"));
    }

    @Test
    public void constructorStoresModelClassAndIsUsedByIsSupportedModelType() {
        DummyContext ctx = new DummyContext();
        RefContainerDependencyAnalyser analyser = new RefContainerDependencyAnalyser(ctx, OtherModel.class);

        // The analyser should accept instances of OtherModel but reject plain Model.
        assertTrue(analyser.isSupportedModelType(new OtherModel()));
        assertFalse(analyser.isSupportedModelType(new Model()));
    }
}
