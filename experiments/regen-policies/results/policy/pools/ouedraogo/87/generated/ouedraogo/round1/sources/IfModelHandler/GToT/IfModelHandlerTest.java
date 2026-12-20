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
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;

import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Comprehensive JUnit‑4 test suite for {@link IfModelHandler}.
 *
 * The test class follows the step‑by‑step plan described in the task:
 *
 * 1. List public methods of {@code IfModelHandler}.
 * 2. Provide a basic test for each method.
 * 3. Identify edge‑cases / exceptional flows.
 * 4. Add dedicated tests for those edge‑cases.
 * 5. Merge everything into a single test file.
 *
 * Only classes and constructors that appear in the supplied source code
 * (or in the public APIs listed in the prompt) are used – no external
 * mocking frameworks or additional Logback classes are employed.
 */
public class IfModelHandlerTest {

    /* -------------------------------------------------------------
     *  Helper implementations required to create real objects.
     * ------------------------------------------------------------- */

    /**
     * Very small {@link Context} implementation that satisfies the
     * contract required by {@link IfModelHandler}.  All methods that are
     * irrelevant for the tests are implemented as no‑ops.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simpleContext"; }
        @Override public void setName(String name) { /* ignore */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(LifeCycle component) { /* ignore */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* ignore */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* ignore */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* ignore */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* ignore */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* ignore */ }
    }

    /**
     * Minimal {@link StatusManager} implementation that simply stores
     * the received {@link Status} objects in a list.  This allows the
     * test code to inspect error/info/warn messages if needed.
     */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public void addInfo(String msg) { /* ignore */ }
        @Override public void addInfo(String msg, Throwable ex) { /* ignore */ }
        @Override public void addWarn(String msg) { /* ignore */ }
        @Override public void addWarn(String msg, Throwable ex) { /* ignore */ }
        @Override public void addError(String msg) { /* ignore */ }
        @Override public void addError(String msg, Throwable ex) { /* ignore */ }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public boolean isErrorFree() { return true; }
        @Override public void add(Status status, int i) { add(status); }
        @Override public void add(Status status, int i, long l) { add(status); }
        @Override public void add(Status status, int i, long l, boolean b) { add(status); }
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private IfModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        handler = new IfModelHandler(context);
    }

    /* -------------------------------------------------------------
     *  1.  Public method list (for documentation / sanity)
     * -------------------------------------------------------------
     *
     *  - IfModelHandler(Context context)
     *  - static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
     *  - protected Class<IfModel> getSupportedModelClass()
     *  - public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException
     *  - public void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException
     */

    /* -------------------------------------------------------------
     *  2.  Basic test cases – one per public method
     * ------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesInstance() {
        assertNotNull(handler);
        assertSame(context, handler.getContext());
    }

    @Test
    public void testMakeInstanceReturnsIfModelHandler() {
        ModelHandlerBase instance = IfModelHandler.makeInstance(context, mic);
        assertTrue(instance instanceof IfModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        assertEquals(IfModel.class, handler.getSupportedModelClass());
    }

    /* -------------------------------------------------------------
     *  3.  Edge‑case identification
     * -------------------------------------------------------------
     *
     *  a) Janino not available – early return.
     *  b) Condition attribute is null / empty – nothing happens, branch state unchanged.
     *  c) OptionHelper.substVars throws ScanException.
     *  d) PropertyEvalScriptBuilder.build throws any exception.
     *  e) The built Condition is null (should never happen).
     *  f) Condition evaluates to true → IF_BRANCH, false → ELSE_BRANCH.
     *  g) postHandle when model stack is empty.
     *  h) postHandle when top of stack is a different model.
     */

    /* -------------------------------------------------------------
     *  4.  Tests for the identified edge cases
     * ------------------------------------------------------------- */

    /**
     * Helper that creates an {@link IfModel} with the given condition string.
     */
    private IfModel createIfModel(String condition) {
        IfModel ifModel = new IfModel();
        ifModel.setCondition(condition);
        ifModel.setLineNumber(42);               // arbitrary line number for messages
        return ifModel;
    }

    /**
     * Test that when Janino is *not* available the handler records the
     * expected error messages and does **not** modify the branch state.
     *
     * Unfortunately {@code EnvUtil.isJaninoAvailable()} is a static method
     * that cannot be altered without a custom classloader.  The test is
     * therefore guarded – it runs only when Janino is reported as *absent*.
     * In typical Logback test environments Janino *is* present, so this
     * test will be skipped.
     */
    @Test
    public void testHandleWhenJaninoUnavailable() throws Exception {
        // Guard – run only if Janino is reported unavailable.
        if (EnvUtil.isJaninoAvailable()) {
            System.out.println("Janino is available in the test runtime – skipping unavailable‑Janino test.");
            return;
        }

        IfModel model = createIfModel("true");
        handler.handle(mic, model);
        // Branch state must stay at its default (null) because processing stopped.
        assertNull(model.getBranchState());
        // Errors have been added to the status manager – verify at least one entry.
        assertFalse(context.getStatusManager().getCopyOfStatusList().isEmpty());
    }

    @Test
    public void testHandleWithNullOrEmptyConditionLeavesBranchUnchanged() throws Exception {
        IfModel model = createIfModel(null);
        handler.handle(mic, model);
        assertNull(model.getBranchState());

        model = createIfModel("");
        handler.handle(mic, model);
        assertNull(model.getBranchState());

        model = createIfModel("   "); // spaces only
        handler.handle(mic, model);
        assertNull(model.getBranchState());
    }

    @Test
    public void testHandleWhenSubstVarsThrowsScanException() throws Exception {
        // Set a condition that references an undefined variable; OptionHelper.substVars will
        // throw a ScanException because it cannot resolve the variable.
        String condition = "${UNDEFINED_VAR}";
        IfModel model = createIfModel(condition);
        // Ensure the variable is *not* defined in the MIC.
        assertNull(mic.getProperty("UNDEFINED_VAR"));

        handler.handle(mic, model);
        // The handler must set the branch state to IN_ERROR.
        assertEquals(BranchState.IN_ERROR, model.getBranchState());
        // An error status must have been recorded.
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertTrue(statuses.stream().anyMatch(s -> s.getMessage().contains("Failed to parse input")));
    }

    @Test
    public void testHandleWhenBuildThrowsException() throws Exception {
        // Provide a syntactically invalid script to force a compile exception.
        String badScript = "this is not a valid script";
        IfModel model = createIfModel(badScript);
        handler.handle(mic, model);
        // The failure should be recorded and branch set to IN_ERROR.
        assertEquals(BranchState.IN_ERROR, model.getBranchState());
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertTrue(statuses.stream().anyMatch(s -> s.getMessage().contains("Failed to parse condition")));
    }

    @Test
    public void testHandleConditionEvaluatesTrue() throws Exception {
        // Simple boolean script that Janino can compile.
        IfModel model = createIfModel("true");
        handler.handle(mic, model);
        assertEquals(BranchState.IF_BRANCH, model.getBranchState());
    }

    @Test
    public void testHandleConditionEvaluatesFalse() throws Exception {
        IfModel model = createIfModel("false");
        handler.handle(mic, model);
        assertEquals(BranchState.ELSE_BRANCH, model.getBranchState());
    }

    @Test
    public void testPostHandleNormalBehaviour() throws Exception {
        IfModel model = createIfModel("true");
        handler.handle(mic, model);
        // At this point the model is on the MIC stack.
        assertFalse(mic.isModelStackEmpty());

        handler.postHandle(mic, model);
        // After postHandle the stack must be empty.
        assertTrue(mic.isModelStackEmpty());
    }

    @Test
    public void testPostHandleWhenStackEmpty() throws Exception {
        // Ensure the stack is empty.
        assertTrue(mic.isModelStackEmpty());

        // Call postHandle – it should add an error but not throw.
        handler.postHandle(mic, new IfModel());
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertTrue(statuses.stream().anyMatch(s -> s.getMessage().contains("Unexpected unexpected empty model stack")));
    }

    @Test
    public void testPostHandleWithMismatchedTopModel() throws Exception {
        // Push a *different* model onto the stack.
        Model otherModel = new Model() {}; // anonymous concrete subclass
        mic.pushModel(otherModel);

        IfModel ifModel = createIfModel("true");
        // The handler's internal ifModel reference is still null because handle() hasn't been called.
        // Directly invoke postHandle to trigger the warning path.
        handler.postHandle(mic, ifModel);

        // The warning should have been recorded.
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertTrue(statuses.stream().anyMatch(s -> s.getMessage().contains("The object [")));
        // The stack should still contain the original model (no pop occurred).
        assertFalse(mic.isModelStackEmpty());
        assertSame(otherModel, mic.peekModel());
    }

    /* -------------------------------------------------------------
     *  5.  All tests merged – end of file.
     * ------------------------------------------------------------- */
}
