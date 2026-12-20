package ch.qos.logback.core.model.processor.conditional;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Tests for {@link IfModelHandler}.  The tests use a small concrete {@link Context}
 * implementation and a {@link TestableIfModelHandler} that records the messages
 * added via {@code addError}/{@code addInfo}/{@code addWarn}.
 */
public class IfModelHandlerTest {

    // -------------------------------------------------------------------------
    // Helper classes
    // -------------------------------------------------------------------------

    /**
     * Very small {@link Context} implementation that only stores properties
     * and objects.  It also returns a dummy {@code StatusManager} because the
     * {@code ContextAwareBase} implementation only needs a non‑null reference.
     */
    static class SimpleContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /**
     * Subclass of {@link IfModelHandler} that captures the messages sent to the
     * {@code ContextAwareBase} methods.  The captured messages are exposed via
     * getters for assertions.
     */
    static class TestableIfModelHandler extends IfModelHandler {

        private final List<String> errors = new ArrayList<>();
        private final List<String> infos = new ArrayList<>();
        private final List<String> warns = new ArrayList<>();

        public TestableIfModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
            super.addError(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " :: " + ex.getMessage());
            super.addError(msg, ex);
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
            super.addInfo(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infos.add(msg + " :: " + ex.getMessage());
            super.addInfo(msg, ex);
        }

        @Override
        public void addWarn(String msg) {
            warns.add(msg);
            super.addWarn(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warns.add(msg + " :: " + ex.getMessage());
            super.addWarn(msg, ex);
        }

        public List<String> getErrors() { return errors; }
        public List<String> getInfos() { return infos; }
        public List<String> getWarns() { return warns; }
    }

    // -------------------------------------------------------------------------
    // Test utilities
    // -------------------------------------------------------------------------

    /**
     * Creates a fresh {@link ModelInterpretationContext} backed by a
     * {@link SimpleContext}.
     */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    /**
     * Helper that builds an {@link IfModel} with the given condition string
     * and line number.
     */
    private IfModel buildIfModel(String condition, int lineNumber) {
        IfModel im = new IfModel();
        im.setCondition(condition);
        im.setLineNumber(lineNumber);
        return im;
    }

    // -------------------------------------------------------------------------
    // Tests
    // -------------------------------------------------------------------------

    @Test
    public void testHandleConditionTrue() throws Exception {
        // Janino is expected to be present on the test class‑path.
        assumeJaninoAvailable();

        SimpleContext ctx = new SimpleContext();
        TestableIfModelHandler handler = new TestableIfModelHandler(ctx);
        ModelInterpretationContext mic = newMic();

        IfModel model = buildIfModel("true", 42);
        handler.handle(mic, model);

        // The condition evaluates to true → IF_BRANCH
        assertEquals(BranchState.IF_BRANCH, model.getBranchState());
        // An informational message about the evaluation must be present.
        assertTrue(handler.getInfos().stream()
                .anyMatch(s -> s.contains("evaluated to true") && s.contains("[true]")));
        // No error or warning should have been recorded.
        assertTrue(handler.getErrors().isEmpty());
        assertTrue(handler.getWarns().isEmpty());
    }

    @Test
    public void testHandleConditionFalse() throws Exception {
        assumeJaninoAvailable();

        SimpleContext ctx = new SimpleContext();
        TestableIfModelHandler handler = new TestableIfModelHandler(ctx);
        ModelInterpretationContext mic = newMic();

        IfModel model = buildIfModel("false", 13);
        handler.handle(mic, model);

        // The condition evaluates to false → ELSE_BRANCH
        assertEquals(BranchState.ELSE_BRANCH, model.getBranchState());
        // Verify the info message mentions the false result.
        assertTrue(handler.getInfos().stream()
                .anyMatch(s -> s.contains("evaluated to false") && s.contains("[false]")));
        assertTrue(handler.getErrors().isEmpty());
        assertTrue(handler.getWarns().isEmpty());
    }

    @Test
    public void testHandleConditionWithNewOperator() throws Exception {
        assumeJaninoAvailable();

        SimpleContext ctx = new SimpleContext();
        TestableIfModelHandler handler = new TestableIfModelHandler(ctx);
        ModelInterpretationContext mic = newMic();

        // The string contains the forbidden "new " operator.
        IfModel model = buildIfModel("new Foo()", 7);
        handler.handle(mic, model);

        // The handler must have recorded the two specific error messages.
        assertTrue(handler.getErrors().stream()
                .anyMatch(s -> s.contains(IfModelHandler.NEW_OPERATOR_DISALLOWED_MSG)));
        assertTrue(handler.getErrors().stream()
                .anyMatch(s -> s.contains(IfModelHandler.NEW_OPERATOR_DISALLOWED_SEE)));

        // Branch state must remain untouched (null) because processing stopped early.
        assertNull(model.getBranchState());
    }

    @Test
    public void testHandleConditionVariableSubstitutionFailure() throws Exception {
        // Force a ScanException by using an ill‑formed variable reference.
        SimpleContext ctx = new SimpleContext();
        TestableIfModelHandler handler = new TestableIfModelHandler(ctx);
        ModelInterpretationContext mic = newMic();

        // "${unclosed" triggers a ScanException inside OptionHelper.substVars.
        IfModel model = buildIfModel("${unclosed", 99);
        handler.handle(mic, model);

        // The handler should have recorded an error that mentions the original text.
        assertTrue(handler.getErrors().stream()
                .anyMatch(s -> s.contains("Failed to parse input [${unclosed]")));
        // The branch state must be set to IN_ERROR.
        assertEquals(BranchState.IN_ERROR, model.getBranchState());
    }

    @Test
    public void testPostHandleSuccess() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestableIfModelHandler handler = new TestableIfModelHandler(ctx);
        ModelInterpretationContext mic = newMic();

        IfModel model = buildIfModel("true", 1);
        // Simulate the normal handling flow: push the model onto the stack.
        mic.pushModel(model);
        handler.ifModel = model; // expose the internal reference for the test

        handler.postHandle(mic, model);

        // The stack must be empty after a successful postHandle.
        assertTrue(mic.isModelStackEmpty());
        // No error or warning should have been recorded.
        assertTrue(handler.getErrors().isEmpty());
        assertTrue(handler.getWarns().isEmpty());
    }

    @Test
    public void testPostHandleEmptyStack() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestableIfModelHandler handler = new TestableIfModelHandler(ctx);
        ModelInterpretationContext mic = newMic();

        // No model has been pushed – the stack is empty.
        IfModel model = buildIfModel("true", 1);
        handler.ifModel = model;

        handler.postHandle(mic, model);

        // An error about an unexpected empty stack must be recorded.
        assertTrue(handler.getErrors().stream()
                .anyMatch(s -> s.contains("Unexpected unexpected empty model stack.")));
    }

    @Test
    public void testPostHandleMismatchedModel() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestableIfModelHandler handler = new TestableIfModelHandler(ctx);
        ModelInterpretationContext mic = newMic();

        // Push a *different* model onto the stack.
        Model other = new Model();
        mic.pushModel(other);

        IfModel model = buildIfModel("true", 1);
        handler.ifModel = model; // the handler expects this instance

        handler.postHandle(mic, model);

        // A warning about the mismatched top‑of‑stack object must be present.
        assertTrue(handler.getWarns().stream()
                .anyMatch(s -> s.contains("The object [" + other + "] on the top the of the stack is not the expected [" + model)));
        // The stack should still contain the original (wrong) model.
        assertFalse(mic.isModelStackEmpty());
        assertSame(other, mic.peekModel());
    }

    // -------------------------------------------------------------------------
    // Utility to skip tests when Janino is not on the class‑path.
    // -------------------------------------------------------------------------

    /**
     * JUnit assumes that Janino is present.  If it is not, the tests that rely
     * on script compilation are skipped.
     */
    private void assumeJaninoAvailable() {
        if (!EnvUtil.isJaninoAvailable()) {
            System.out.println("Janino not available – skipping test that requires it.");
            org.junit.Assume.assumeTrue("Janino not available", false);
        }
    }
}
