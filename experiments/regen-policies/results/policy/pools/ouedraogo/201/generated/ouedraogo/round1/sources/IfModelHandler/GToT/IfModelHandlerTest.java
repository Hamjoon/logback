package ch.qos.logback.core.model.processor.conditional;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusListener;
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
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link IfModelHandler}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Construction and factory method.</li>
 *   <li>Normal condition evaluation (true / false).</li>
 *   <li>Edge cases: empty condition, presence of the forbidden {@code new} operator,
 *       mismatched model on the stack, empty model stack.</li>
 *   <li>Verification that the correct {@link BranchState} is set on the {@link IfModel}
 *       and that appropriate status messages are recorded.</li>
 * </ul>
 *
 * <p>Only the APIs listed in the problem statement are used.  No external mocking
 * framework is employed – a tiny in‑memory {@link Context} implementation and a
 * simple {@link StatusManager} are provided for the purpose of the tests.
 */
public class IfModelHandlerTest {

    /** Minimal {@link StatusManager} that records the statuses that are added. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        List<Status> getStatusList() {
            return statusList;
        }

        // The remaining methods of the interface are not needed for the tests.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public void clear() { statusList.clear(); }
        @Override public void add(Status status, int i, int j) {}
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int i) {}
        @Override public void addListener(StatusListener listener) {}
        @Override public void removeListener(StatusListener listener) {}
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return Collections.emptyList(); }
    }

    /** Very small {@link Context} implementation sufficient for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simpleContext"; }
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

    private Context context;
    private ModelInterpretationContext mic;
    private IfModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        handler = new IfModelHandler(context);
    }

    /** Helper that creates an {@link IfModel} with the given condition string. */
    private IfModel createIfModel(String condition) {
        IfModel model = new IfModel();
        model.setCondition(condition);
        // line number is used only for diagnostics – any positive number is fine.
        model.setLineNumber(42);
        return model;
    }

    @Test
    public void testMakeInstanceFactoryMethod() {
        ModelHandlerBase instance = IfModelHandler.makeInstance(context, mic);
        assertNotNull(instance);
        assertTrue(instance instanceof IfModelHandler);
    }

    @Test
    public void testHandleTrueCondition() throws Exception {
        IfModel model = createIfModel("true");
        handler.handle(mic, model);
        assertEquals(BranchState.IF_BRANCH, model.getBranchState());
    }

    @Test
    public void testHandleFalseCondition() throws Exception {
        IfModel model = createIfModel("false");
        handler.handle(mic, model);
        assertEquals(BranchState.ELSE_BRANCH, model.getBranchState());
    }

    @Test
    public void testHandleEmptyConditionDoesNotChangeBranchState() throws Exception {
        IfModel model = createIfModel("");
        handler.handle(mic, model);
        // No branch state should be set – the default is null.
        assertNull(model.getBranchState());
    }

    @Test
    public void testHandleConditionWithNewOperatorIsRejected() throws Exception {
        IfModel model = createIfModel("new Object()");
        handler.handle(mic, model);
        // The handler should abort before setting a branch state.
        assertNull(model.getBranchState());

        // Verify that an error was recorded.
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertTrue(sm.getStatusList().stream()
                .anyMatch(s -> s.getMessage().contains(IfModelHandler.NEW_OPERATOR_DISALLOWED_MSG)));
    }

    @Test
    public void testPostHandleCorrectModelIsPopped() throws Exception {
        IfModel model = createIfModel("true");
        mic.pushModel(model);               // simulate the push performed in handle()
        handler.postHandle(mic, model);
        assertTrue(mic.isModelStackEmpty());
    }

    @Test
    public void testPostHandleEmptyStackAddsError() throws Exception {
        // Ensure the stack is empty before calling postHandle.
        assertTrue(mic.isModelStackEmpty());

        handler.postHandle(mic, new IfModel());

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertTrue(sm.getStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("Unexpected unexpected empty model stack")));
    }

    @Test
    public void testPostHandleMismatchedModelAddsWarning() throws Exception {
        IfModel expected = createIfModel("true");
        Model other = new Model();  // a different model instance

        mic.pushModel(expected);    // push the expected one first
        mic.pushModel(other);        // then push a different model on top

        handler.postHandle(mic, expected);

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertTrue(sm.getStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("The object [")));

        // The mismatched model should still be on the stack.
        assertFalse(mic.isModelStackEmpty());
        assertSame(other, mic.peekModel());
    }
}
