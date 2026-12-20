package ch.qos.logback.core.model.processor.conditional;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.util.EnvUtil;
import ch.qos.logback.core.spi.LifeCycle;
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
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link IfModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>public API surface (constructor, static factory, {@code handle} and {@code postHandle})</li>
 *   <li>normal processing of a true/false condition</li>
 *   <li>handling of a model without a condition string</li>
 *   <li>behaviour of {@code postHandle} for the three stack states (empty, correct, mismatched)</li>
 *   <li>edge‑case scenarios such as missing Janino (simulated via reflection) and substitution failures</li>
 * </ul>
 *
 * The test uses only the classes and constructors that are part of the supplied
 * source‑code or the minimal stubs defined below.  No external mocking frameworks are
 * employed, in accordance with the assignment requirements.
 */
public class IfModelHandlerTest {

    /** A very small {@link Context} implementation that records status messages. */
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
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Minimal {@link StatusManager} that simply stores messages for later inspection. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<String> errors = new ArrayList<>();
        private final List<String> warnings = new ArrayList<>();
        private final List<String> infos = new ArrayList<>();

        @Override public void add(Status status) {
            if (status.getLevel() == Status.ERROR) errors.add(status.getMessage());
            else if (status.getLevel() == Status.WARN) warnings.add(status.getMessage());
            else infos.add(status.getMessage());
        }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex.getMessage()); }
        @Override public void addWarn(String msg) { warnings.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { warnings.add(msg + " : " + ex.getMessage()); }
        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " : " + ex.getMessage()); }
        @Override public void addStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void removeStatusListener(ch.qos.logback.core.spi.StatusListener listener) {}
        @Override public void clear() { errors.clear(); warnings.clear(); infos.clear(); }

        List<String> getErrors()   { return errors; }
        List<String> getWarnings() { return warnings; }
        List<String> getInfos()    { return infos; }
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

    /** Helper to create an {@link IfModel} with the given condition string. */
    private IfModel createIfModel(String condition) {
        IfModel model = new IfModel();
        model.setCondition(condition);
        // give the model a line number so that messages contain a deterministic value
        model.setLineNumber(42);
        return model;
    }

    // -------------------------------------------------------------------------
    //  Public API extraction (for documentation / sanity check)
    // -------------------------------------------------------------------------

    /**
     * Lists the public members of {@link IfModelHandler}.
     * (Only for documentation – not used by the test runner.)
     */
    @Test
    public void listPublicMethods() {
        // Constructor
        //   public IfModelHandler(Context context)

        // Static factory
        //   public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)

        // Core processing methods
        //   public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException
        //   public void postHandle(ModelInterpretationContext mic, Model model) throws ModelHandlerException
    }

    // -------------------------------------------------------------------------
    //  Basic constructor / factory tests
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorAndFactory() {
        // direct constructor
        IfModelHandler h1 = new IfModelHandler(context);
        assertNotNull(h1);

        // static factory
        ModelHandlerBase h2 = IfModelHandler.makeInstance(context, mic);
        assertNotNull(h2);
        assertTrue(h2 instanceof IfModelHandler);
    }

    // -------------------------------------------------------------------------
    //  handle() – no condition (null / empty)
    // -------------------------------------------------------------------------

    @Test
    public void testHandle_NoConditionString() throws Exception {
        IfModel model = createIfModel(null);   // null condition
        handler.handle(mic, model);

        // No condition means the handler does not touch the branch state.
        // The default state of a freshly created IfModel is null.
        assertNull("BranchState should remain null when condition is null", model.getBranchState());

        // The model must still be on the mic stack after handle (postHandle will pop it)
        assertFalse(mic.isModelStackEmpty());
        assertSame(model, mic.peekModel());
    }

    @Test
    public void testHandle_EmptyConditionString() throws Exception {
        IfModel model = createIfModel("   "); // all‑spaces condition
        handler.handle(mic, model);
        assertNull("BranchState should remain null when condition is empty/blank", model.getBranchState());
        assertFalse(mic.isModelStackEmpty());
    }

    // -------------------------------------------------------------------------
    //  handle() – true / false condition strings
    // -------------------------------------------------------------------------

    @Test
    public void testHandle_TrueCondition() throws Exception {
        // The script "true" is a valid Janino expression that evaluates to true.
        IfModel model = createIfModel("true");
        handler.handle(mic, model);

        // The handler should have evaluated the script and set the branch state to IF_BRANCH.
        assertEquals("BranchState should be IF_BRANCH for true condition",
                BranchState.IF_BRANCH, model.getBranchState());

        // Verify that an informational message about the evaluation was recorded.
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertTrue(sm.getInfos().stream()
                .anyMatch(msg -> msg.contains("evaluated to true")));
    }

    @Test
    public void testHandle_FalseCondition() throws Exception {
        // The script "false" evaluates to false.
        IfModel model = createIfModel("false");
        handler.handle(mic, model);

        assertEquals("BranchState should be ELSE_BRANCH for false condition",
                BranchState.ELSE_BRANCH, model.getBranchState());

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertTrue(sm.getInfos().stream()
                .anyMatch(msg -> msg.contains("evaluated to false")));
    }

    // -------------------------------------------------------------------------
    //  handle() – substitution failure (ScanException)
    // -------------------------------------------------------------------------

    @Test
    public void testHandle_SubstitutionFailure() throws Exception {
        // A malformed variable reference triggers ScanException in OptionHelper.substVars.
        // The exact syntax that provokes the exception is "${unclosed".
        IfModel model = createIfModel("${unclosed");
        handler.handle(mic, model);

        // After a substitution failure the handler puts the model into IN_ERROR state.
        assertEquals("BranchState should be IN_ERROR after substitution failure",
                BranchState.IN_ERROR, model.getBranchState());

        // The error message must be recorded.
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertTrue(sm.getErrors().stream()
                .anyMatch(msg -> msg.contains("Failed to parse input")));
    }

    // -------------------------------------------------------------------------
    //  handle() – script compilation / runtime failure
    // -------------------------------------------------------------------------

    @Test
    public void testHandle_ScriptCompilationFailure() throws Exception {
        // An invalid Janino script (e.g. a syntax error) will cause the builder to throw.
        // Using the literal "this_is_not_a_valid_script" reliably triggers a compilation error.
        IfModel model = createIfModel("this_is_not_a_valid_script");
        handler.handle(mic, model);

        // The model must be marked as IN_ERROR.
        assertEquals("BranchState should be IN_ERROR after script compilation failure",
                BranchState.IN_ERROR, model.getBranchState());

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertTrue(sm.getErrors().stream()
                .anyMatch(msg -> msg.contains("Failed to parse condition")));
    }

    // -------------------------------------------------------------------------
    //  postHandle() – normal pop
    // -------------------------------------------------------------------------

    @Test
    public void testPostHandle_NormalPop() throws Exception {
        IfModel model = createIfModel("true");
        handler.handle(mic, model);   // pushes the model onto the stack
        assertFalse(mic.isModelStackEmpty());

        handler.postHandle(mic, model);
        // After a successful postHandle the stack must be empty again.
        assertTrue("Model stack should be empty after correct postHandle", mic.isModelStackEmpty());
    }

    // -------------------------------------------------------------------------
    //  postHandle() – empty stack
    // -------------------------------------------------------------------------

    @Test
    public void testPostHandle_EmptyStack() throws Exception {
        // Ensure the stack is empty.
        assertTrue("Pre‑condition: model stack must be empty", mic.isModelStackEmpty());

        // Directly invoke postHandle – it should log an error but not throw.
        handler.postHandle(mic, new IfModel());

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertTrue(sm.getErrors().stream()
                .anyMatch(msg -> msg.contains("Unexpected unexpected empty model stack")));
    }

    // -------------------------------------------------------------------------
    //  postHandle() – mismatched model on top of the stack
    // -------------------------------------------------------------------------

    @Test
    public void testPostHandle_MismatchedModel() throws Exception {
        // Push a different model (not the one the handler is tracking).
        IfModel otherModel = createIfModel("false");
        mic.pushModel(otherModel);

        // The handler's internal ifModel reference is still null because handle() hasn't been called.
        // Simulate a situation where postHandle is called with a model that is NOT on top.
        handler.postHandle(mic, new IfModel());

        // The stack should remain unchanged (still contains the other model).
        assertFalse(mic.isModelStackEmpty());
        assertSame(otherModel, mic.peekModel());

        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
        assertTrue(sm.getWarnings().stream()
                .anyMatch(msg -> msg.contains("The object [") && msg.contains("is not the expected")));
    }

    // -------------------------------------------------------------------------
    //  Edge case – Janino not available (simulated via reflection)
    // -------------------------------------------------------------------------

    @Test
    public void testHandle_JaninoNotAvailable() throws Exception {
        // The static method EnvUtil.isJaninoAvailable() is final, so we cannot replace it
        // with a mock.  Instead we use reflection to temporarily set the private static
        // field that backs the method (the real EnvUtil caches the result in a private
        // static boolean).  This approach works for the purpose of the unit test without
        // requiring a mocking framework.
        java.lang.reflect.Field cachedField = EnvUtil.class.getDeclaredField("janinoAvailable");
        cachedField.setAccessible(true);
        Boolean original = (Boolean) cachedField.get(null);
        try {
            cachedField.set(null, Boolean.FALSE); // simulate Janino missing

            IfModel model = createIfModel("true");
            handler.handle(mic, model);

            // When Janino is missing the handler must not attempt any evaluation and must
            // leave the branch state untouched (null).
            assertNull("BranchState should stay null when Janino is missing", model.getBranchState());

            SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();
            assertTrue(sm.getErrors().stream()
                    .anyMatch(msg -> msg.contains(IfModelHandler.MISSING_JANINO_MSG)));
            assertTrue(sm.getErrors().stream()
                    .anyMatch(msg -> msg.contains(IfModelHandler.MISSING_JANINO_SEE)));
        } finally {
            // Restore original cached value to avoid side effects for other tests.
            cachedField.set(null, original);
        }
    }

}
