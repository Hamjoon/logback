package ch.qos.logback.core.model.processor.conditional;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.conditional.Condition;
import ch.qos.logback.core.joran.conditional.PropertyEvalScriptBuilder;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ScanException;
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

/**
 * Unit tests for {@link IfModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures.</li>
 *   <li>Normal execution paths (condition evaluates to true / false).</li>
 *   <li>Edge cases:
 *       <ul>
 *         <li>Empty or null condition attribute.</li>
 *         <li>Condition containing the forbidden “new” operator.</li>
 *         <li>Model stack mismatch in {@code postHandle}.</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * A very small in‑memory {@link Context} implementation is provided to capture
 * status messages (info, warn, error) emitted by the handler.
 */
public class IfModelHandlerTest {

    /** -------------------------------------------------------------
     *  1.  List of public methods (including inherited ones) of
     *      IfModelHandler as required by the task description.
     *  ------------------------------------------------------------- */
    // public IfModelHandler(Context context)
    // public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
    // public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException
    // public void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException

    /** -------------------------------------------------------------
     *  Helper classes
     *  ------------------------------------------------------------- */

    /** Simple {@link StatusManager} that records messages for later assertions. */
    private static class RecordingStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public void add(Status status, int i) { statuses.add(status); }
        @Override public void add(Status status, int i, int i1) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public int getCount() { return statuses.size(); }
        @Override public void clear() { statuses.clear(); }

        // The remaining methods are not used by the tests.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, int i1) {}
        @Override public void addInfo(String msg, Throwable ex, int i) {}
        @Override public void addWarn(String msg, Throwable ex, int i) {}
        @Override public void addError(String msg, Throwable ex, int i) {}
        @Override public void addInfo(String msg, int i) {}
        @Override public void addWarn(String msg, int i) {}
        @Override public void addError(String msg, int i) {}
        @Override public void addInfo(String msg, Throwable ex, int i, int i1) {}
        @Override public void addWarn(String msg, Throwable ex, int i, int i1) {}
        @Override public void addError(String msg, Throwable ex, int i, int i1) {}
        @Override public void addInfo(String msg, int i, int i1) {}
        @Override public void addWarn(String msg, int i, int i1) {}
        @Override public void addError(String msg, int i, int i1) {}
        @Override public void add(Status status, int i, int i1) {}
        @Override public void addInfo(String msg, int i, int i1) {}
        @Override public void addWarn(String msg, int i, int i1) {}
        @Override public void addError(String msg, int i, int i1) {}
        @Override public void addInfo(String msg, Throwable ex, int i, int i1, int i2) {}
        @Override public void addWarn(String msg, Throwable ex, int i, int i1, int i2) {}
        @Override public void addError(String msg, Throwable ex, int i, int i1, int i2) {}
    }

    /** Minimal {@link Context} implementation sufficient for the tests. */
    private static class SimpleContext implements Context {
        private final RecordingStatusManager statusManager = new RecordingStatusManager();
        private final Map<String, Object> objectMap = new java.util.HashMap<>();
        private final Map<String, String> propertyMap = new java.util.HashMap<>();
        private String name = "simple";

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new java.util.HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** -------------------------------------------------------------
     *  2.  Basic test cases for each public method
     *  ------------------------------------------------------------- */

    @Test
    public void testMakeInstance() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase handler = IfModelHandler.makeInstance(ctx, mic);
        assertNotNull(handler);
        assertTrue(handler instanceof IfModelHandler);
    }

    @Test
    public void testHandleConditionTrue() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        IfModelHandler handler = new IfModelHandler(ctx);

        IfModel ifModel = new IfModel();
        ifModel.setCondition("1 == 1");          // simple script that evaluates to true
        ifModel.setLineNumber(10);
        handler.handle(mic, ifModel);

        // branch state must be IF_BRANCH (true)
        assertEquals(BranchState.IF_BRANCH, ifModel.getBranchState());

        // an info message about the evaluation must have been recorded
        boolean found = ctx.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("evaluated to true"));
        assertTrue("Expected an info message about true evaluation", found);
    }

    @Test
    public void testHandleConditionFalse() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        IfModelHandler handler = new IfModelHandler(ctx);

        IfModel ifModel = new IfModel();
        ifModel.setCondition("1 == 2");          // evaluates to false
        ifModel.setLineNumber(20);
        handler.handle(mic, ifModel);

        // branch state must be ELSE_BRANCH (false)
        assertEquals(BranchState.ELSE_BRANCH, ifModel.getBranchState());

        // an info message about the evaluation must have been recorded
        boolean found = ctx.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("evaluated to false"));
        assertTrue("Expected an info message about false evaluation", found);
    }

    @Test
    public void testHandleEmptyCondition() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        IfModelHandler handler = new IfModelHandler(ctx);

        IfModel ifModel = new IfModel();
        ifModel.setCondition(null);   // null condition – nothing to evaluate
        ifModel.setLineNumber(30);
        handler.handle(mic, ifModel);

        // BranchState should stay as default (null) because we never called setBranchState
        assertNull(ifModel.getBranchState());

        // No error or warning should have been added
        assertTrue(ctx.getStatusManager().getCopyOfStatusList().isEmpty());
    }

    @Test
    public void testHandleConditionWithNewOperator() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        IfModelHandler handler = new IfModelHandler(ctx);

        IfModel ifModel = new IfModel();
        ifModel.setCondition("new Object()");   // contains forbidden "new "
        ifModel.setLineNumber(40);
        handler.handle(mic, ifModel);

        // BranchState must stay unchanged (null)
        assertNull(ifModel.getBranchState());

        // Two error messages must have been recorded (the constant messages)
        List<Status> errors = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(2, errors.size());
        assertTrue(errors.get(0).getMessage().contains(IfModelHandler.NEW_OPERATOR_DISALLOWED_MSG));
        assertTrue(errors.get(1).getMessage().contains(IfModelHandler.NEW_OPERATOR_DISALLOWED_SEE));
    }

    /** -------------------------------------------------------------
     *  3.  Edge‑case tests for postHandle()
     *  ------------------------------------------------------------- */

    @Test
    public void testPostHandleSuccessfulPop() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        IfModelHandler handler = new IfModelHandler(ctx);

        IfModel ifModel = new IfModel();
        ifModel.setCondition("1 == 1");
        ifModel.setLineNumber(50);
        handler.handle(mic, ifModel); // pushes the model onto the stack

        // At this point the stack must contain the IfModel
        assertFalse(mic.isModelStackEmpty());

        // postHandle should pop it without warnings
        handler.postHandle(mic, ifModel);
        assertTrue(mic.isModelStackEmpty());

        // No warnings should have been recorded
        assertTrue(ctx.getStatusManager().getCopyOfStatusList().isEmpty());
    }

    @Test
    public void testPostHandleMismatchedModel() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        IfModelHandler handler = new IfModelHandler(ctx);

        // Push a *different* model onto the stack
        Model otherModel = new Model() {}; // anonymous subclass just to have an instance
        mic.pushModel(otherModel);

        // Create a proper IfModel (the handler will store it internally)
        IfModel ifModel = new IfModel();
        ifModel.setCondition("1 == 1");
        ifModel.setLineNumber(60);
        // We deliberately do NOT call handle() – we just want to test postHandle's warning path
        // but we need the handler's internal ifModel reference to be non‑null.
        // The easiest way is to call handle() with a dummy IfModel that has an empty condition.
        IfModel dummy = new IfModel();
        dummy.setCondition(null);
        dummy.setLineNumber(61);
        handler.handle(mic, dummy); // pushes dummy onto the stack (will be popped later)
        // Now replace the internal reference with our real ifModel to simulate mismatch.
        java.lang.reflect.Field f = IfModelHandler.class.getDeclaredField("ifModel");
        f.setAccessible(true);
        f.set(handler, ifModel);

        // Now invoke postHandle – it should detect the mismatch and issue a warning.
        handler.postHandle(mic, ifModel);

        // Verify a warning has been added
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(1, statuses.size());
        assertTrue(statuses.get(0).getMessage().contains("The object ["));
        assertTrue(statuses.get(0).getMessage().contains("is not the expected"));
    }

    /** -------------------------------------------------------------
     *  4.  Utility method to retrieve recorded messages (used for assertions)
     *  ------------------------------------------------------------- */
    private static List<String> getAllMessages(StatusManager sm) {
        List<String> msgs = new ArrayList<>();
        for (Status s : sm.getCopyOfStatusList()) {
            msgs.add(s.getMessage());
        }
        return msgs;
    }
}
