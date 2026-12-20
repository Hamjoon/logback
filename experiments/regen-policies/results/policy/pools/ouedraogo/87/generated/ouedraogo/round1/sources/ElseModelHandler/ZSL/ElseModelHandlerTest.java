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
import ch.qos.logback.core.status.Status;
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

public class ElseModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Minimal stub implementations needed for the tests.
     *  ----------------------------------------------------------------- */

    /** Simple StatusManager that records every Status added to it. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        public List<Status> getStatuses() {
            return statusList;
        }

        // The remaining methods of the interface are not needed for the tests.
        // Providing empty implementations satisfies the compiler.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public void clear() { statusList.clear(); }
    }

    /** Very small Context implementation that only returns a StatusManager. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        // All other Context methods are irrelevant for our tests – they throw
        // UnsupportedOperationException to make any accidental usage obvious.
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public Map<String, String> getCopyOfPropertyMap() { throw new UnsupportedOperationException(); }
        @Override public String getName() { throw new UnsupportedOperationException(); }
        @Override public void setName(String name) { throw new UnsupportedOperationException(); }
        @Override public long getBirthTime() { throw new UnsupportedOperationException(); }
        @Override public ReentrantLock getConfigurationLock() { throw new UnsupportedOperationException(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /** --------------------------------------------------------------------
     *  Helper to create a fresh ModelInterpretationContext for each test.
     *  ----------------------------------------------------------------- */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    /** --------------------------------------------------------------------
     *  Tests for the static factory method.
     *  ----------------------------------------------------------------- */
    @Test
    public void testMakeInstanceReturnsElseModelHandler() {
        SimpleContext context = new SimpleContext();
        ModelHandlerBase handler = ElseModelHandler.makeInstance(context, newMic());
        assertNotNull(handler);
        assertTrue(handler instanceof ElseModelHandler);
    }

    /** --------------------------------------------------------------------
     *  Test that the supported model class is ElseModel.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetSupportedModelClass() throws Exception {
        ElseModelHandler handler = new ElseModelHandler(new SimpleContext());
        // Use reflection to invoke the protected method.
        java.lang.reflect.Method m = ModelHandlerBase.class.getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        Class<?> clazz = (Class<?>) m.invoke(handler);
        assertEquals(ElseModel.class, clazz);
    }

    /** --------------------------------------------------------------------
     *  Scenario 1: parent model is NOT an IfModel.
     *  Expected: an error is logged and the ElseModel is marked as skipped.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleParentNotIfModel() throws Exception {
        ModelInterpretationContext mic = newMic();
        // Push a generic Model (not an IfModel) onto the stack.
        Model genericParent = new Model();
        mic.pushModel(genericParent);

        ElseModel elseModel = new ElseModel();
        ElseModelHandler handler = new ElseModelHandler(((SimpleContext) mic.getContext()));

        // Ensure the model starts un‑skipped.
        assertFalse(elseModel.isSkipped());

        handler.handle(mic, elseModel);

        // The ElseModel must be marked as skipped.
        assertTrue(elseModel.isSkipped());

        // The status manager must contain at least one error status.
        SimpleStatusManager sm = (SimpleStatusManager) mic.getContext().getStatusManager();
        assertFalse("No status recorded", sm.getStatuses().isEmpty());

        // Verify that the recorded status is indeed an error (its class name contains "Error").
        boolean hasError = sm.getStatuses().stream()
                .anyMatch(s -> s.getClass().getSimpleName().toLowerCase().contains("error"));
        assertTrue("Expected an error status", hasError);
    }

    /** --------------------------------------------------------------------
     *  Scenario 2: parent is an IfModel but its branch state is NOT ELSE_BRANCH.
     *  Expected: the ElseModel is deep‑marked as skipped (isSkipped becomes true)
     *            but no error is logged.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleIfModelWrongBranch() throws Exception {
        ModelInterpretationContext mic = newMic();

        IfModel ifParent = new IfModel();
        ifParent.setBranchState(BranchState.IF_BRANCH); // NOT ELSE_BRANCH
        mic.pushModel(ifParent);

        ElseModel elseModel = new ElseModel();
        ElseModelHandler handler = new ElseModelHandler(((SimpleContext) mic.getContext()));

        // Pre‑condition: not skipped.
        assertFalse(elseModel.isSkipped());

        handler.handle(mic, elseModel);

        // After handling the model must be skipped.
        assertTrue(elseModel.isSkipped());

        // No error should have been added.
        SimpleStatusManager sm = (SimpleStatusManager) mic.getContext().getStatusManager();
        assertTrue("Unexpected error status recorded", sm.getStatuses().isEmpty());
    }

    /** --------------------------------------------------------------------
     *  Scenario 3: parent is an IfModel with branch state ELSE_BRANCH.
     *  Expected: the ElseModel remains untouched (not skipped) and no error.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleIfModelElseBranch() throws Exception {
        ModelInterpretationContext mic = newMic();

        IfModel ifParent = new IfModel();
        ifParent.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifParent);

        ElseModel elseModel = new ElseModel();
        ElseModelHandler handler = new ElseModelHandler(((SimpleContext) mic.getContext()));

        // Pre‑condition: not skipped.
        assertFalse(elseModel.isSkipped());

        handler.handle(mic, elseModel);

        // Model must stay un‑skipped.
        assertFalse(elseModel.isSkipped());

        // No error status must be present.
        SimpleStatusManager sm = (SimpleStatusManager) mic.getContext().getStatusManager();
        assertTrue(sm.getStatuses().isEmpty());
    }
}
