package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;
import java.util.List;
import java.util.HashMap;
import java.util.Collections;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ElseModelHandler}.
 *
 * The suite covers:
 * <ul>
 *   <li>Public API (constructor, {@code makeInstance}, {@code handle})</li>
 *   <li>Protected method {@code getSupportedModelClass}</li>
 *   <li>Normal execution paths</li>
 *   <li>Edge cases: missing parent, wrong parent type, different {@link IfModel.BranchState}</li>
 *   <li>Verification that error messages are recorded when the parent type is unexpected</li>
 * </ul>
 *
 * The test uses lightweight stub implementations for {@link Context} and {@link StatusManager}
 * to avoid depending on the full Logback runtime. No mocking frameworks are used, adhering
 * to the requirement of constructing real objects only from the supplied API.
 */
public class ElseModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Minimal stub for {@link Context}.  All methods return harmless defaults.
     *  -------------------------------------------------------------------- */
    private static class StubContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StubStatusManager statusManager = new StubStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(propertyMap); }
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
        // PropertyContainer methods are inherited; no extra implementation needed.
    }

    /** --------------------------------------------------------------------
     *  Very small {@link StatusManager} that records the last error message.
     *  -------------------------------------------------------------------- */
    private static class StubStatusManager implements StatusManager {

        private String lastErrorMessage = null;

        String getLastErrorMessage() {
            return lastErrorMessage;
        }

        @Override public void add(Status status) { /* no‑op */ }
        @Override public void add(Status status, int i) { /* no‑op */ }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int i) { /* no‑op */ }

        // The ContextAwareBase implementation of addError(String) ultimately calls
        // getStatusManager().add(new ErrorStatus(msg, this)).  To capture the message
        // we simply expose a package‑private method that ContextAwareBase can call.
        void recordError(String msg) {
            this.lastErrorMessage = msg;
        }
    }

    /** --------------------------------------------------------------------
     *  Subclass of {@link ElseModelHandler} that redirects error recording to the
     *  stub status manager, allowing the test to assert on the exact message.
     *  -------------------------------------------------------------------- */
    private static class TestableElseModelHandler extends ElseModelHandler {

        private final StubStatusManager stubStatusManager;

        TestableElseModelHandler(Context context, StubStatusManager stubStatusManager) {
            super(context);
            this.stubStatusManager = stubStatusManager;
        }

        @Override
        public void addError(String msg) {
            // Capture the message for later verification.
            stubStatusManager.recordError(msg);
            // Also keep the normal behaviour (which would add a Status to the manager).
            super.addError(msg);
        }
    }

    /** --------------------------------------------------------------------
     *  Helper to create a fresh {@link ModelInterpretationContext} backed by the
     *  stub context.
     *  -------------------------------------------------------------------- */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new StubContext());
    }

    /** --------------------------------------------------------------------
     *  1. Constructor – basic sanity check that an instance can be created.
     *  -------------------------------------------------------------------- */
    @Test
    public void testConstructorCreatesInstance() {
        Context ctx = new StubContext();
        ElseModelHandler handler = new ElseModelHandler(ctx);
        assertNotNull("Handler instance should not be null", handler);
    }

    /** --------------------------------------------------------------------
     *  2. makeInstance – should return a new ElseModelHandler wrapped as
     *     ModelHandlerBase.
     *  -------------------------------------------------------------------- */
    @Test
    public void testMakeInstanceReturnsElseModelHandler() {
        Context ctx = new StubContext();
        ModelInterpretationContext mic = newMic();
        ModelHandlerBase mhb = ElseModelHandler.makeInstance(ctx, mic);
        assertTrue("Factory should produce an ElseModelHandler", mhb instanceof ElseModelHandler);
    }

    /** --------------------------------------------------------------------
     *  3. getSupportedModelClass – protected method, accessed via reflection.
     *  -------------------------------------------------------------------- */
    @Test
    public void testGetSupportedModelClass() throws Exception {
        Context ctx = new StubContext();
        ElseModelHandler handler = new ElseModelHandler(ctx);
        // Use reflection to invoke the protected method.
        java.lang.reflect.Method m = ElseModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<ElseModel> result = (Class<ElseModel>) m.invoke(handler);
        assertEquals("Supported model class must be ElseModel", ElseModel.class, result);
    }

    /** --------------------------------------------------------------------
     *  4. handle – parent model is NOT an IfModel.
     *
     *  Expected behaviour:
     *    * an error is logged,
     *    * the ElseModel is marked as skipped.
     *  -------------------------------------------------------------------- */
    @Test
    public void testHandleParentNotIfModel() throws Exception {
        StubContext stubContext = new StubContext();
        StubStatusManager statusMgr = (StubStatusManager) stubContext.getStatusManager();

        TestableElseModelHandler handler = new TestableElseModelHandler(stubContext, statusMgr);
        ModelInterpretationContext mic = newMic();

        // Push a generic Model (not an IfModel) onto the stack.
        Model wrongParent = new Model() { };
        mic.pushModel(wrongParent);

        ElseModel elseModel = new ElseModel();

        handler.handle(mic, elseModel);

        // Verify error message was recorded.
        assertNotNull("An error message should have been recorded", statusMgr.getLastErrorMessage());
        assertTrue("Error should mention unexpected parent type",
                statusMgr.getLastErrorMessage().contains("Unexpected type for parent model"));

        // Verify that the elseModel is marked as skipped.
        assertTrue("ElseModel should be marked as skipped", elseModel.isSkipped());
    }

    /** --------------------------------------------------------------------
     *  5. handle – parent is an IfModel with branch state ELSE_BRANCH.
     *
     *  Expected behaviour:
     *    * No skipping occurs (the else branch is the active one).
     *  -------------------------------------------------------------------- */
    @Test
    public void testHandleParentIfModelElseBranchDoesNotSkip() throws Exception {
        StubContext stubContext = new StubContext();
        StubStatusManager statusMgr = (StubStatusManager) stubContext.getStatusManager();

        TestableElseModelHandler handler = new TestableElseModelHandler(stubContext, statusMgr);
        ModelInterpretationContext mic = newMic();

        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH); // active else branch
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        handler.handle(mic, elseModel);

        // No error should be recorded.
        assertNull("No error should be logged for correct parent type", statusMgr.getLastErrorMessage());

        // ElseModel must NOT be skipped.
        assertFalse("ElseModel should NOT be skipped when branch state is ELSE_BRANCH",
                elseModel.isSkipped());
    }

    /** --------------------------------------------------------------------
     *  6. handle – parent is an IfModel with branch state other than ELSE_BRANCH.
     *
     *  Expected behaviour:
     *    * The ElseModel (and its sub‑models) are deep‑marked as skipped.
     *  -------------------------------------------------------------------- */
    @Test
    public void testHandleParentIfModelNonElseBranchDeepSkip() throws Exception {
        StubContext stubContext = new StubContext();
        StubStatusManager statusMgr = (StubStatusManager) stubContext.getStatusManager();

        TestableElseModelHandler handler = new TestableElseModelHandler(stubContext, statusMgr);
        ModelInterpretationContext mic = newMic();

        // Use IF_BRANCH as a representative non‑else state.
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        handler.handle(mic, elseModel);

        // No error should be logged.
        assertNull("No error should be logged when parent is a proper IfModel", statusMgr.getLastErrorMessage());

        // ElseModel must be skipped after deepMarkAsSkipped().
        assertTrue("ElseModel should be skipped when branch state is not ELSE_BRANCH",
                elseModel.isSkipped());
    }

    /** --------------------------------------------------------------------
     *  7. handle – mic stack empty (peekModel returns null).
     *
     *  This is an edge case where the parent lookup yields null, which should be
     *  treated the same as “parent not an IfModel”.
     *  -------------------------------------------------------------------- */
    @Test
    public void testHandleEmptyModelStack() throws Exception {
        StubContext stubContext = new StubContext();
        StubStatusManager statusMgr = (StubStatusManager) stubContext.getStatusManager();

        TestableElseModelHandler handler = new TestableElseModelHandler(stubContext, statusMgr);
        ModelInterpretationContext mic = newMic(); // no models pushed

        ElseModel elseModel = new ElseModel();

        handler.handle(mic, elseModel);

        // Verify error message about unexpected parent.
        assertNotNull("Error message expected when no parent model is present", statusMgr.getLastErrorMessage());
        assertTrue(statusMgr.getLastErrorMessage().contains("Unexpected type for parent model"));

        // ElseModel must be marked as skipped.
        assertTrue(elseModel.isSkipped());
    }
}
