package ch.qos.logback.core.model.processor.conditional;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusListener;


import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.ScanException;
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
 * Comprehensive JUnit‑4 test suite for {@link IfModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction and static factory.</li>
 *   <li>Supported model class reporting.</li>
 *   <li>Successful condition evaluation (true / false).</li>
 *   <li>Rejection of the {@code new} operator.</li>
 *   <li>Handling of malformed scripts (build failure).</li>
 *   <li>Behaviour when the condition attribute is missing/empty.</li>
 *   <li>postHandle normal flow and error paths (empty stack, mismatched model).</li>
 * </ul>
 *
 * A minimal in‑memory {@link Context} implementation ( {@code TestContext} )
 * together with a simple {@link StatusManager} ( {@code TestStatusManager} )
 * are used so that we do not rely on any external Logback infrastructure.
 */
public class IfModelHandlerTest {

    /** Simple {@link StatusManager} that records messages for assertions. */
    private static class TestStatusManager implements StatusManager {
        final List<String> messages = new ArrayList<>();

        @Override public void add(Status status) { messages.add(status.getMessage()); }
        @Override public void addInfo(String msg) { messages.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { messages.add(msg + " - " + ex); }
        @Override public void addWarn(String msg) { messages.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { messages.add(msg + " - " + ex); }
        @Override public void addError(String msg) { messages.add(msg); }
        @Override public void addError(String msg, Throwable ex) { messages.add(msg + " - " + ex); }

        // The remaining methods are not needed for the tests.
        @Override public boolean isResetResistant() { return false; }
        @Override public void setResetResistant(boolean resetResistant) {}
        @Override public void add(StatusListener listener) {}
        @Override public void remove(StatusListener listener) {}
        @Override public List<Status> getCopyOfStatusList() { return null; }
        @Override public List<Status> getCopyOfStatusList(int filterLevel) { return null; }
        @Override public void clear() {}
        @Override public void reset() {}
        @Override public void add(Status status, int i) {}
        @Override public void addInfo(String msg, int i) {}
        @Override public void addWarn(String msg, int i) {}
        @Override public void addError(String msg, int i) {}
    }

    /** Minimal {@link Context} implementation required by the handler. */
    private static class TestContext implements Context {
        private final TestStatusManager statusManager = new TestStatusManager();
        private final Map<String, String> propertyMap = new java.util.HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new java.util.HashMap<>(propertyMap); }
        @Override public String getName() { return "test-context"; }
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
        // PropertyContainer methods (inherited from Context) are not used directly in the tests.
    }

    private Context context;
    private ModelInterpretationContext mic;
    private IfModelHandler handler;
    private IfModel ifModel;

    @Before
    public void setUp() {
        // Ensure Janino is reported as available – in a normal test environment it is.
        assertTrue("Janino must be available for these tests", EnvUtil.isJaninoAvailable());

        context = new TestContext();
        mic = new ModelInterpretationContext(context);
        handler = new IfModelHandler(context);
        ifModel = new IfModel();
        ifModel.setLineNumber(123); // arbitrary line number for error messages
    }

    /** Helper to retrieve the recorded status messages. */
    private List<String> getStatusMessages() {
        return ((TestStatusManager) context.getStatusManager()).messages;
    }

    @Test
    public void testStaticFactoryCreatesInstance() {
        ModelHandlerBase instance = IfModelHandler.makeInstance(context, mic);
        assertNotNull(instance);
        assertTrue(instance instanceof IfModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        assertEquals(IfModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleWithTrueCondition() throws Exception {
        ifModel.setCondition("true"); // Janino can compile the literal 'true'
        handler.handle(mic, ifModel);

        // The condition should evaluate to true → IF_BRANCH
        assertEquals(BranchState.IF_BRANCH, ifModel.getBranchState());

        // An info message about the evaluation must have been added
        assertTrue(getStatusMessages().stream()
                .anyMatch(msg -> msg.contains("evaluated to true")));
    }

    @Test
    public void testHandleWithFalseCondition() throws Exception {
        ifModel.setCondition("false");
        handler.handle(mic, ifModel);

        // The condition evaluates to false → ELSE_BRANCH
        assertEquals(BranchState.ELSE_BRANCH, ifModel.getBranchState());

        assertTrue(getStatusMessages().stream()
                .anyMatch(msg -> msg.contains("evaluated to false")));
    }

    @Test
    public void testHandleRejectsNewOperator() throws Exception {
        ifModel.setCondition("new java.lang.Object()");
        handler.handle(mic, ifModel);

        // The handler should not change branch state (remains null) and should log the two errors.
        assertNull(ifModel.getBranchState());

        List<String> msgs = getStatusMessages();
        assertTrue(msgs.stream().anyMatch(m -> m.equals(IfModelHandler.NEW_OPERATOR_DISALLOWED_MSG)));
        assertTrue(msgs.stream().anyMatch(m -> m.equals(IfModelHandler.NEW_OPERATOR_DISALLOWED_SEE)));
    }

    @Test
    public void testHandleWithMalformedScript() throws Exception {
        // An expression that Janino cannot compile.
        ifModel.setCondition("this is not valid java");
        handler.handle(mic, ifModel);

        // Branch state must be set to IN_ERROR
        assertEquals(BranchState.IN_ERROR, ifModel.getBranchState());

        // An error message about failing to parse the condition must be present.
        assertTrue(getStatusMessages().stream()
                .anyMatch(m -> m.contains("Failed to parse condition")));
    }

    @Test
    public void testHandleWithEmptyConditionDoesNothing() throws Exception {
        // No condition set (null)
        ifModel.setCondition(null);
        handler.handle(mic, ifModel);

        // Branch state stays unchanged (null) and no error/info should be recorded.
        assertNull(ifModel.getBranchState());
        assertTrue(getStatusMessages().isEmpty());

        // Same for empty string
        IfModel another = new IfModel();
        another.setCondition("");
        handler.handle(mic, another);
        assertNull(another.getBranchState());
        assertTrue(getStatusMessages().isEmpty());
    }

    @Test
    public void testPostHandleNormalFlow() throws Exception {
        // Push the model, then call postHandle – it should pop it without warning.
        mic.pushModel(ifModel);
        handler.postHandle(mic, ifModel);

        assertTrue(mic.isModelStackEmpty());
        assertTrue(getStatusMessages().isEmpty());
    }

    @Test
    public void testPostHandleEmptyStack() throws Exception {
        // Ensure stack is empty before calling postHandle.
        assertTrue(mic.isModelStackEmpty());

        handler.postHandle(mic, ifModel);

        // An error about unexpected empty stack must be recorded.
        assertTrue(getStatusMessages().stream()
                .anyMatch(m -> m.contains("Unexpected unexpected empty model stack")));
    }

    @Test
    public void testPostHandleMismatchedModel() throws Exception {
        // Push a different model onto the stack.
        IfModel other = new IfModel();
        mic.pushModel(other);

        handler.postHandle(mic, ifModel); // passing a different IfModel

        // A warning about the mismatch must be logged and the stack should remain unchanged.
        List<String> msgs = getStatusMessages();
        assertTrue(msgs.stream()
                .anyMatch(m -> m.contains("The object [") && m.contains("is not the expected")));

        assertFalse(mic.isModelStackEmpty());
        assertSame(other, mic.peekModel());
    }
}
