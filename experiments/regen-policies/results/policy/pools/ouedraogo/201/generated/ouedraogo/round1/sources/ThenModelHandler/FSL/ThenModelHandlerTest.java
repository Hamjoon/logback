package ch.qos.logback.core.model.processor.conditional;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.Status;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class ThenModelHandlerTest {

    /** -----------------------------------------------------------------
     *  A very small stub implementation of {@link Context}.  Only the
     *  {@link #getStatusManager()} method is required for the code under test.
     *  All other methods either return harmless defaults or throw
     *  {@link UnsupportedOperationException} if accidentally invoked.
     *  ----------------------------------------------------------------- */
    private static class DummyContext implements Context {

        private final DummyStatusManager statusManager = new DummyStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
    }

    /** -----------------------------------------------------------------
     *  A tiny {@link StatusManager} implementation that simply records the
     *  messages added via {@link #add(Status)}.  The test suite does not
     *  need to inspect the stored statuses, but keeping them makes the
     *  stub useful for future extensions.
     *  ----------------------------------------------------------------- */
    private static class DummyStatusManager implements StatusManager {
        private final java.util.List<Status> statuses = new java.util.ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public java.util.List<Status> getCopyOfStatusList() { return new java.util.ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public void add(Status status) { statuses.add(status); }
    }

    /** -----------------------------------------------------------------
     *  Helper that creates a fresh {@link ThenModelHandler} together with a
     *  {@link ModelInterpretationContext} that uses the {@link DummyContext}.
     *  ----------------------------------------------------------------- */
    private static class TestSetup {
        final DummyContext context = new DummyContext();
        final ModelInterpretationContext mic = new ModelInterpretContextWithDummy(context);
        final ThenModelHandler handler = new ThenModelHandler(context);
    }

    /** -----------------------------------------------------------------
     *  {@link ModelInterpretationContext} does not expose a public constructor
     *  that accepts a {@link Context} without also needing a configurator hint.
     *  The existing public constructor is sufficient, but we wrap it in a
     *  subclass only to keep the code tidy.
     *  ----------------------------------------------------------------- */
    private static class ModelInterpretContextWithDummy extends ModelInterpretationContext {
        ModelInterpretContextWithDummy(Context context) {
            super(context);
        }
    }

    /** -----------------------------------------------------------------
     *  1. When the model stack is empty the handler must report an error,
     *  mark the {@link ThenModel} as skipped and return immediately.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleWhenModelStackIsEmpty() throws ModelHandlerException {
        TestSetup ts = new TestSetup();

        // Ensure the stack is empty – we have not pushed anything onto it.
        assertTrue(ts.mic.isModelStackEmpty());

        ThenModel thenModel = new ThenModel();

        ts.handler.handle(ts.mic, thenModel);

        assertTrue("ThenModel should be marked as skipped when the stack is empty", thenModel.isSkipped());
    }

    /** -----------------------------------------------------------------
     *  2. When the parent model on the stack is *not* an {@link IfModel}
     *  the handler must add an error and mark the {@link ThenModel}
     *  as skipped.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleWhenParentIsNotIfModel() throws ModelHandlerException {
        TestSetup ts = new TestSetup();

        // Push a plain Model (not an IfModel) onto the stack.
        Model genericParent = new Model() { };
        ts.mic.pushModel(genericParent);
        assertFalse(ts.mic.isModelStackEmpty());

        ThenModel thenModel = new ThenModel();

        ts.handler.handle(ts.mic, thenModel);

        assertTrue("ThenModel should be marked as skipped when parent is not IfModel", thenModel.isSkipped());
    }

    /** -----------------------------------------------------------------
     *  3. When the parent is an {@link IfModel} but its branch state is
     *  anything other than {@link BranchState#IF_BRANCH}, the handler must
     *  invoke {@code deepMarkAsSkipped()} on the {@link ThenModel}.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleWhenIfModelBranchIsNotIf() throws ModelHandlerException {
        TestSetup ts = new TestSetup();

        // Prepare an IfModel whose branch state is ELSE_BRANCH.
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        ts.mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();

        ts.handler.handle(ts.mic, thenModel);

        assertTrue("ThenModel should be deep‑skipped when IfModel branch is not IF_BRANCH", thenModel.isSkipped());
    }

    /** -----------------------------------------------------------------
     *  4. When the parent is an {@link IfModel} and its branch state is
     *  {@link BranchState#IF_BRANCH}, the handler must *not* mark the
     *  {@link ThenModel} as skipped.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleWhenIfModelBranchIsIf() throws ModelHandlerException {
        TestSetup ts = new TestSetup();

        // Prepare an IfModel whose branch state is IF_BRANCH.
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH);
        ts.mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();

        ts.handler.handle(ts.mic, thenModel);

        assertFalse("ThenModel should NOT be marked as skipped when IF_BRANCH", thenModel.isSkipped());
    }
}
