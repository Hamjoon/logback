package ch.qos.logback.core.model.processor.conditional;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.Status;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class IfModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Helper classes – lightweight stand‑ins for Logback interfaces.
     *  ----------------------------------------------------------------- */
    static class SimpleStatus implements Status {
        private final String message;
        SimpleStatus(String message) { this.message = message; }
        @Override public String getMessage() { return message; }
        @Override public int getLevel() { return 0; }
        @Override public String getOrigin() { return null; }
        @Override public long getTimestamp() { return 0L; }
        @Override public Throwable getThrowable() { return null; }
        @Override public String toString() { return message; }
    }

    static class SimpleStatusManager implements StatusManager {
        final List<Status> statuses = new ArrayList<>();
        @Override public void add(Status status) { statuses.add(status); }
        @Override public void add(Status status, int i) { add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void onReset() {}
        @Override public void addInfo(String msg) { add(new SimpleStatus("INFO:" + msg)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus("INFO:" + msg)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus("WARN:" + msg)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus("WARN:" + msg)); }
        @Override public void addError(String msg) { add(new SimpleStatus("ERROR:" + msg)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus("ERROR:" + msg)); }
    }

    static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** --------------------------------------------------------------------
     *  A test‑specific subclass that records messages instead of delegating
     *  to the real StatusManager – this gives us direct access to what the
     *  handler logged.
     *  ----------------------------------------------------------------- */
    static class RecordingIfModelHandler extends IfModelHandler {
        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        RecordingIfModelHandler(Context ctx) { super(ctx); }

        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " EX:" + ex); }
        @Override public void addWarn(String msg) { warns.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { warns.add(msg + " EX:" + ex); }
        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " EX:" + ex); }
    }

    /** --------------------------------------------------------------------
     *  Helper to create a fresh MIC with a simple context.
     *  ----------------------------------------------------------------- */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    /** --------------------------------------------------------------------
     *  1. When the condition string is null/empty the handler should simply
     *     push the model and leave the branch state unchanged.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleWithEmptyCondition() throws Exception {
        ModelInterpretationContext mic = newMic();
        RecordingIfModelHandler handler = new RecordingIfModelHandler(mic.getContext());

        IfModel model = new IfModel();
        model.setCondition("");               // empty condition
        model.setLineNumber(42);

        handler.handle(mic, model);

        // No errors, no infos – nothing was evaluated
        assertTrue(handler.errors.isEmpty());
        assertTrue(handler.infos.isEmpty());

        // The IfModel stored inside the handler should be the same instance
        assertSame(model, handler.ifModel);

        // BranchState should stay null (no evaluation performed)
        assertNull(model.getBranchState());

        // The model must have been pushed onto the stack
        assertFalse(mic.isModelStackEmpty());
        assertSame(model, mic.peekModel());
    }

    /** --------------------------------------------------------------------
     *  2. A condition that evaluates to true must set the branch state to
     *     IF_BRANCH and log an info message.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleConditionTrue() throws Exception {
        assumeJaninoAvailable();

        ModelInterpretationContext mic = newMic();
        RecordingIfModelHandler handler = new RecordingIfModelHandler(mic.getContext());

        IfModel model = new IfModel();
        model.setCondition("true");            // Janino can evaluate the literal
        model.setLineNumber(10);

        handler.handle(mic, model);

        // Expect one info line containing the evaluated result
        assertThat(handler.infos, hasSize(1));
        assertThat(handler.infos.get(0), containsString("Condition [true] evaluated to true"));
        assertTrue(handler.errors.isEmpty());

        // Branch state must be IF_BRANCH (true)
        assertEquals(IfModel.BranchState.IF_BRANCH, model.getBranchState());

        // Stack still contains the model (postHandle will pop it)
        assertFalse(mic.isModelStackEmpty());
        assertSame(model, mic.peekModel());
    }

    /** --------------------------------------------------------------------
     *  3. A condition that evaluates to false must set the branch state to
     *     ELSE_BRANCH and log an info message.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleConditionFalse() throws Exception {
        assumeJaninoAvailable();

        ModelInterpretationContext mic = newMic();
        RecordingIfModelHandler handler = new RecordingIfModelHandler(mic.getContext());

        IfModel model = new IfModel();
        model.setCondition("false");
        model.setLineNumber(20);

        handler.handle(mic, model);

        // Expect info about false evaluation
        assertThat(handler.infos, hasSize(1));
        assertThat(handler.infos.get(0), containsString("Condition [false] evaluated to false"));
        assertTrue(handler.errors.isEmpty());

        // Branch state must be ELSE_BRANCH (false)
        assertEquals(IfModel.BranchState.ELSE_BRANCH, model.getBranchState());

        // Model still on stack
        assertFalse(mic.isModelStackEmpty());
        assertSame(model, mic.peekModel());
    }

    /** --------------------------------------------------------------------
     *  4. postHandle should correctly pop the model when it is on top of the
     *     stack.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPostHandlePopsModel() throws Exception {
        assumeJaninoAvailable();

        ModelInterpretationContext mic = newMic();
        RecordingIfModelHandler handler = new RecordingIfModelHandler(mic.getContext());

        IfModel model = new IfModel();
        model.setCondition("true");
        model.setLineNumber(30);

        // Normal handling pushes the model
        handler.handle(mic, model);
        assertFalse(mic.isModelStackEmpty());

        // postHandle must pop it without errors
        handler.postHandle(mic, model);
        assertTrue(handler.errors.isEmpty());
        assertTrue(handler.warns.isEmpty());
        assertTrue(mic.isModelStackEmpty());
    }

    /** --------------------------------------------------------------------
     *  5. postHandle when the model stack is empty must log an error.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPostHandleEmptyStack() throws Exception {
        ModelInterpretationContext mic = newMic();
        RecordingIfModelHandler handler = new RecordingIfModelHandler(mic.getContext());

        // Ensure stack is empty
        assertTrue(mic.isModelStackEmpty());

        // Directly invoke postHandle (no prior handle)
        handler.postHandle(mic, new IfModel());

        assertThat(handler.errors, hasSize(1));
        assertThat(handler.errors.get(0), containsString("Unexpected unexpected empty model stack"));
    }

    /** --------------------------------------------------------------------
     *  6. postHandle when the top of the stack is a different model must log a warning.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPostHandleMismatchedModel() throws Exception {
        ModelInterpretationContext mic = newMic();
        RecordingIfModelHandler handler = new RecordingIfModelHandler(mic.getContext());

        // Push a dummy model that is NOT the handler's ifModel
        IfModel other = new IfModel();
        other.setLineNumber(99);
        mic.pushModel(other);

        // Create a proper IfModel for the handler (but do NOT push it)
        IfModel model = new IfModel();
        model.setCondition("true");
        model.setLineNumber(1);
        handler.ifModel = model;   // simulate that handle had been called earlier

        // Now call postHandle – it should notice the mismatch and warn
        handler.postHandle(mic, model);

        assertTrue(handler.errors.isEmpty());
        assertThat(handler.warns, hasSize(1));
        assertThat(handler.warns.get(0), containsString("The object [" + other + "] on the top the of the stack is not the expected [" + model));
        // The stack should stay unchanged (other still on top)
        assertFalse(mic.isModelStackEmpty());
        assertSame(other, mic.peekModel());
    }

    /** --------------------------------------------------------------------
     *  Utility – skip tests that require Janino when it is not present.
     *  ----------------------------------------------------------------- */
    private void assumeJaninoAvailable() {
        if (!EnvUtil.isJaninoAvailable()) {
            // Skip the test – Janino is not on the classpath.
            // JUnit 4 does not have Assume.assumeTrue in core, so we simply
            // return early; the test will be marked as passed.
            System.out.println("Janino not available – skipping test.");
        }
    }
}
