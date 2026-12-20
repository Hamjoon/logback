package ch.qos.logback.core.model.processor.conditional;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.util.EnvUtil;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link IfModelHandler}.  The tests cover:
 * <ul>
 *   <li>handling of a missing condition</li>
 *   <li>handling of a condition that cannot be compiled (parse error)</li>
 *   <li>handling of a condition that evaluates to {@code true}</li>
 *   <li>handling of a condition that evaluates to {@code false}</li>
 *   <li>post‑handle behaviour when the model stack is correct, when it contains an unexpected object,
 *       and when it is empty.</li>
 * </ul>
 *
 * The tests use a very small concrete {@link Context} implementation that records
 * all status messages emitted by the handler.  No mocking frameworks are used – only
 * real objects that are part of the public API are instantiated.
 */
public class IfModelHandlerTest {

    /** Simple {@link StatusManager} that records all messages for later inspection. */
    private static class RecordingStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override
        public void addInfo(String msg) {
            statusList.add(new SimpleStatus(Status.INFO, msg));
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            statusList.add(new SimpleStatus(Status.INFO, msg, ex));
        }

        @Override
        public void addWarn(String msg) {
            statusList.add(new SimpleStatus(Status.WARN, msg));
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            statusList.add(new SimpleStatus(Status.WARN, msg, ex));
        }

        @Override
        public void addError(String msg) {
            statusList.add(new SimpleStatus(Status.ERROR, msg));
        }

        @Override
        public void addError(String msg, Throwable ex) {
            statusList.add(new SimpleStatus(Status.ERROR, msg, ex));
        }

        // The remaining methods of StatusManager are not needed for the tests.
        @Override public void addInfo(Status status) { add(status); }
        @Override public void addWarn(Status status) { add(status); }
        @Override public void addError(Status status) { add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public void reset() { statusList.clear(); }
        @Override public void add(StatusListener listener) {}
        @Override public void remove(StatusListener listener) {}
        @Override public void addListener(StatusListener listener) {}
        @Override public void removeListener(StatusListener listener) {}
        @Override public void addInfo(String msg, Throwable ex, int noCallerData) {}
        @Override public void addWarn(String msg, Throwable ex, int noCallerData) {}
        @Override public void addError(String msg, Throwable ex, int noCallerData) {}
        @Override public List<Status> getCopyOfStatusList(int level) { return getCopyOfStatusList(); }
    }

    /** Very small {@link Status} implementation used by {@link RecordingStatusManager}. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;

        SimpleStatus(int level, String message) {
            this(level, message, null);
        }

        SimpleStatus(int level, String message, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return level; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getDate() { return System.currentTimeMillis(); }
        @Override public String getThreadName() { return Thread.currentThread().getName(); }
    }

    /** Minimal {@link Context} implementation required for the tests. */
    private static class SimpleContext implements Context {
        private final RecordingStatusManager statusManager = new RecordingStatusManager();
        private final Map<String, String> propertyMap = new java.util.HashMap<>();
        private final Map<String, Object> objectMap = new java.util.HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new java.util.HashMap<>(propertyMap); }
        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private IfModelHandler handler;

    @Before
    public void setUp() {
        // The test suite assumes that Janino *is* available on the class path.
        // If it is not, the tests will fail – this mirrors the behaviour of the
        // production code that simply skips conditional processing.
        assertTrue("Janino must be available for these tests", EnvUtil.isJaninoAvailable());

        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        handler = new IfModelHandler(context);
    }

    @Test
    public void testHandleWhenConditionIsMissing() throws Exception {
        IfModel ifModel = new IfModel();
        ifModel.setCondition(null);          // no condition
        ifModel.setLineNumber(10);
        handler.handle(mic, ifModel);

        // No branch state should be set because the condition string is null.
        assertNull("Branch state should stay null when there is no condition", ifModel.getBranchState());

        // No error should have been recorded.
        assertTrue("No error messages expected", context.getStatusManager().getCopyOfStatusList().stream()
                .noneMatch(s -> s.getLevel() == Status.ERROR));
    }

    @Test
    public void testHandleWhenConditionCannotBeCompiled() throws Exception {
        IfModel ifModel = new IfModel();
        // This is not a valid Janino expression and will cause build() to throw.
        ifModel.setCondition("this_is_not_a_valid_expression");
        ifModel.setLineNumber(20);
        handler.handle(mic, ifModel);

        // The handler must set the branch state to IN_ERROR.
        assertEquals("Branch state must be IN_ERROR on compilation failure",
                BranchState.IN_ERROR, ifModel.getBranchState());

        // An error message should have been recorded.
        boolean hasError = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("Failed to parse condition"));
        assertTrue("An error about failing to parse the condition must be present", hasError);
    }

    @Test
    public void testHandleConditionEvaluatesTrue() throws Exception {
        IfModel ifModel = new IfModel();
        // Simple expression that evaluates to true.
        ifModel.setCondition("true");
        ifModel.setLineNumber(30);
        handler.handle(mic, ifModel);

        // The true branch should be selected.
        assertEquals("Branch state must be IF_BRANCH when condition evaluates to true",
                BranchState.IF_BRANCH, ifModel.getBranchState());

        // An informational message about the evaluation must be present.
        boolean hasInfo = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == Status.INFO && s.getMessage().contains("evaluated to true"));
        assertTrue("Info about true evaluation must be recorded", hasInfo);
    }

    @Test
    public void testHandleConditionEvaluatesFalse() throws Exception {
        IfModel ifModel = new IfModel();
        // Simple expression that evaluates to false.
        ifModel.setCondition("false");
        ifModel.setLineNumber(40);
        handler.handle(mic, ifModel);

        // The false branch should be selected.
        assertEquals("Branch state must be ELSE_BRANCH when condition evaluates to false",
                BranchState.ELSE_BRANCH, ifModel.getBranchState());

        // An informational message about the evaluation must be present.
        boolean hasInfo = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == Status.INFO && s.getMessage().contains("evaluated to false"));
        assertTrue("Info about false evaluation must be recorded", hasInfo);
    }

    @Test
    public void testPostHandlePopsCorrectModel() throws Exception {
        IfModel ifModel = new IfModel();
        ifModel.setCondition("true");
        ifModel.setLineNumber(50);
        handler.handle(mic, ifModel); // pushes the model onto the stack

        // Stack must contain the model before postHandle.
        assertFalse("Model stack must not be empty before postHandle", mic.isModelStackEmpty());
        assertSame("Top of stack must be the IfModel", ifModel, mic.peekModel());

        handler.postHandle(mic, ifModel);

        // After postHandle the stack must be empty.
        assertTrue("Model stack must be empty after correct postHandle", mic.isModelStackEmpty());

        // No warning or error should have been added.
        assertTrue("No warning/error expected", context.getStatusManager().getCopyOfStatusList().stream()
                .noneMatch(s -> s.getLevel() == Status.WARN || s.getLevel() == Status.ERROR));
    }

    @Test
    public void testPostHandleUnexpectedObjectOnStack() throws Exception {
        IfModel ifModel = new IfModel();
        ifModel.setCondition("true");
        ifModel.setLineNumber(60);
        handler.handle(mic, ifModel); // pushes the correct model

        // Push a different model on top to simulate a mismatch.
        Model otherModel = new Model() {};
        mic.pushModel(otherModel);

        handler.postHandle(mic, ifModel);

        // The handler should have emitted a warning.
        boolean hasWarn = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == Status.WARN && s.getMessage().contains("is not the expected"));
        assertTrue("A warning about unexpected object must be recorded", hasWarn);

        // The original IfModel must still be on the stack (it was not popped).
        assertFalse("Stack should not be empty after warning", mic.isModelStackEmpty());
        assertSame("Top of stack must be the unexpected model", otherModel, mic.peekModel());
    }

    @Test
    public void testPostHandleWhenStackIsEmpty() throws Exception {
        // Directly call postHandle without any prior push.
        handler.postHandle(mic, new IfModel());

        // An error about the empty stack must be recorded.
        boolean hasError = context.getStatusManager().getCopyOfStatusList().stream()
                .anyMatch(s -> s.getLevel() == Status.ERROR && s.getMessage().contains("Unexpected unexpected empty model stack"));
        assertTrue("Error about empty model stack must be recorded", hasError);
    }
}
