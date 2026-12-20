package ch.qos.logback.core.model.processor.conditional;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ElseModelHandlerTest {

    /** -----------------------------------------------------------------
     *  Minimal stub implementation of the {@link Context} interface.
     *  Only the methods that are required for the tests are given a
     *  simple, non‑null implementation.
     *  ----------------------------------------------------------------- */
    private static class TestContext implements Context {

        private final Map<String, String> properties = new HashMap<>();
        private final ReentrantLock lock = new ReentrantLock();
        private final ScheduledExecutorService scheduledExecutor = Executors.newSingleThreadScheduledExecutor();
        private final ExecutorService executor = Executors.newSingleThreadExecutor();
        private final StatusManager statusManager = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return lock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return scheduledExecutor; }
        @Override public ExecutorService getExecutorService() { return executor; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /** -----------------------------------------------------------------
     *  Very small {@link StatusManager} stub – it merely stores the
     *  statuses in a list so that the test can inspect them if needed.
     *  ----------------------------------------------------------------- */
    private static class TestStatusManager implements StatusManager {
        private final java.util.List<Status> statuses = new java.util.ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public java.util.List<Status> getCopyOfStatusList() { return new java.util.ArrayList<>(statuses); }
        // The remaining methods of the interface are not required for the current tests.
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void add(Status status, int level) { }
        @Override public void addInfo(Status status) { }
        @Override public void addWarn(Status status) { }
        @Override public void addError(Status status) { }
        @Override public void add(Status status, int level, long timestamp) { }
        @Override public void addInfo(Status status, long timestamp) { }
        @Override public void addWarn(Status status, long timestamp) { }
        @Override public void addError(Status status, long timestamp) { }
        @Override public void add(Status status, long timestamp) { }
        @Override public void addInfo(Status status, long timestamp, long timeStamp) { }
        @Override public void addWarn(Status status, long timestamp, long timeStamp) { }
        @Override public void addError(Status status, long timestamp, long timeStamp) { }
        @Override public void add(Status status, int level, long timestamp, long timeStamp) { }
        @Override public void addInfo(String msg, Throwable ex, long timestamp) { }
        @Override public void addWarn(String msg, Throwable ex, long timestamp) { }
        @Override public void addError(String msg, Throwable ex, long timestamp) { }
        @Override public void addInfo(String msg, long timestamp) { }
        @Override public void addWarn(String msg, long timestamp) { }
        @Override public void addError(String msg, long timestamp) { }
        @Override public void addInfo(Status status, long timestamp, long timeStamp) { }
        @Override public void addWarn(Status status, long timestamp, long timeStamp) { }
        @Override public void addError(Status status, long timestamp, long timeStamp) { }
        @Override public void add(Status status, int level, long timestamp, long timeStamp, long time) { }
        @Override public void addInfo(String msg, long timestamp, long time) { }
        @Override public void addWarn(String msg, long timestamp, long time) { }
        @Override public void addError(String msg, long timestamp, long time) { }
        @Override public void addInfo(Status status, long timestamp, long time) { }
        @Override public void addWarn(Status status, long timestamp, long time) { }
        @Override public void addError(Status status, long timestamp, long time) { }
        @Override public void addInfo(Status status, long timestamp, long timeStamp, long time) { }
        @Override public void addWarn(Status status, long timestamp, long timeStamp, long time) { }
        @Override public void addError(Status status, long timestamp, long timeStamp, long time) { }
        @Override public void add(Status status, int level, long timestamp, long timeStamp, long time, long timeStamp2) { }
        @Override public void addInfo(Status status, long timestamp, long timeStamp, long time, long timeStamp2) { }
        @Override public void addWarn(Status status, long timestamp, long timeStamp, long time, long timeStamp2) { }
        @Override public void addError(Status status, long timestamp, long timeStamp, long time, long timeStamp2) { }
        @Override public void addInfo(String msg, Throwable ex, long timestamp, long timeStamp) { }
        @Override public void addWarn(String msg, Throwable ex, long timestamp, long timeStamp) { }
        @Override public void addError(String msg, Throwable ex, long timestamp, long timeStamp) { }
        @Override public void addInfo(String msg, Throwable ex, long timestamp, long timeStamp, long time) { }
        @Override public void addWarn(String msg, Throwable ex, long timestamp, long timeStamp, long time) { }
        @Override public void addError(String msg, Throwable ex, long timestamp, long timeStamp, long time) { }
        @Override public void addInfo(String msg, Throwable ex, long timestamp, long timeStamp, long time, long timeStamp2) { }
        @Override public void addWarn(String msg, Throwable ex, long timestamp, long timeStamp, long time, long timeStamp2) { }
        @Override public void addError(String msg, Throwable ex, long timestamp, long timeStamp, long time, long timeStamp2) { }
        @Override public boolean isErrorFree() { return true; }
        @Override public void addInfo(Status status, long timestamp, long timeStamp, long time, long timeStamp2, long time2) { }
        @Override public void addWarn(Status status, long timestamp, long timeStamp, long time, long timeStamp2, long time2) { }
        @Override public void addError(Status status, long timestamp, long timeStamp, long time, long timeStamp2, long time2) { }
        @Override public void addInfo(Status status, long timestamp, long timeStamp, long time, long timeStamp2, long time2, long time3) { }
        @Override public void addWarn(Status status, long timestamp, long timeStamp, long time, long timeStamp2, long time2, long time3) { }
        @Override public void addError(Status status, long timestamp, long timeStamp, long time, long timeStamp2, long time2, long time3) { }
    }

    /** -----------------------------------------------------------------
     *  Helper subclass that makes the protected {@code getSupportedModelClass}
     *  method publicly accessible for verification.
     *  ----------------------------------------------------------------- */
    private static class ExposedElseModelHandler extends ElseModelHandler {
        public ExposedElseModelHandler(Context context) {
            super(context);
        }
        @Override
        public Class<ElseModel> getSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    /** -----------------------------------------------------------------
     *  1. Verify that the public constructor creates a non‑null instance.
     *  ----------------------------------------------------------------- */
    @Test
    public void testConstructorCreatesInstance() {
        Context ctx = new TestContext();
        ElseModelHandler handler = new ElseModelHandler(ctx);
        assertNotNull("Handler should be instantiated", handler);
    }

    /** -----------------------------------------------------------------
     *  2. Verify that the static factory returns an instance of this handler.
     *  ----------------------------------------------------------------- */
    @Test
    public void testMakeInstanceReturnsElseModelHandler() {
        Context ctx = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase mhb = ElseModelHandler.makeInstance(ctx, mic);
        assertTrue("Factory should return an ElseModelHandler",
                mhb instanceof ElseModelHandler);
    }

    /** -----------------------------------------------------------------
     *  3. Verify that the handler reports the correct supported model class.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetSupportedModelClass() {
        Context ctx = new TestContext();
        ExposedElseModelHandler handler = new ExposedElseModelHandler(ctx);
        assertEquals("Supported model class must be ElseModel",
                ElseModel.class, handler.getSupportedModelClass());
    }

    /** -----------------------------------------------------------------
     *  4. When the parent model is *not* an {@code IfModel},
     *     the handler must mark the {@code ElseModel} as skipped.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleWithNonIfParentMarksSkipped() throws ModelHandlerException {
        Context ctx = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Push a generic Model (not an IfModel) onto the stack.
        Model genericParent = new Model();
        mic.pushModel(genericParent);

        ElseModel elseModel = new ElseModel();
        ElseModelHandler handler = new ElseModelHandler(ctx);
        handler.handle(mic, elseModel);

        assertTrue("ElseModel should be marked as skipped when parent is not IfModel",
                elseModel.isSkipped());
    }

    /** -----------------------------------------------------------------
     *  5. Parent is an {@code IfModel} but its branch state is NOT
     *     {@code ELSE_BRANCH}. The handler must deep‑mark the else model
     *     as skipped.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleIfParentNotElseBranchDeepMarksSkipped() throws ModelHandlerException {
        Context ctx = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        IfModel ifModel = new IfModel();
        // Simulate a branch that is *not* the else branch.
        ifModel.setBranchState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();
        ElseModelHandler handler = new ElseModelHandler(ctx);
        handler.handle(mic, elseModel);

        assertTrue("ElseModel should be deep‑marked as skipped when branch state is not ELSE_BRANCH",
                elseModel.isSkipped());
    }

    /** -----------------------------------------------------------------
     *  6. Parent is an {@code IfModel} *and* its branch state is
     *     {@code ELSE_BRANCH}. In this case the else model must **not**
     *     be marked as skipped.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleIfParentElseBranchDoesNotSkip() throws ModelHandlerException {
        Context ctx = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();
        ElseModelHandler handler = new ElseModelHandler(ctx);
        handler.handle(mic, elseModel);

        assertFalse("ElseModel should NOT be marked as skipped when branch state is ELSE_BRANCH",
                elseModel.isSkipped());
    }

    /** -----------------------------------------------------------------
     *  7. Edge case: passing a model that is not an {@code ElseModel}
     *     should result in a {@link ClassCastException}. This is
     *     defensive – the contract of the handler expects an ElseModel.
     *  ----------------------------------------------------------------- */
    @Test(expected = ClassCastException.class)
    public void testHandleWithWrongModelTypeThrowsClassCastException() throws ModelHandlerException {
        Context ctx = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Proper parent – an IfModel with ELSE_BRANCH so the code reaches the cast.
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        // Pass a generic Model instead of ElseModel.
        Model notElse = new Model();
        ElseModelHandler handler = new ElseModelHandler(ctx);
        handler.handle(mic, notElse); // should throw ClassCastException
    }
}
