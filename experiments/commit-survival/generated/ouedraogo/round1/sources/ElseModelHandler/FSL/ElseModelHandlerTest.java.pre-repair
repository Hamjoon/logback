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

import java.util.*;

import static org.junit.Assert.*;

public class ElseModelHandlerTest {

    /** Minimal {@link Context} implementation that records error messages via a {@link TestStatusManager}. */
    private static class TestContext implements Context {
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link StatusManager} that captures the messages of added {@link Status} objects. */
    private static class TestStatusManager implements StatusManager {
        private final List<String> messages = new ArrayList<>();

        @Override public void add(Status status) {
            // Status in Logback has a getMessage() method.
            messages.add(status.getMessage());
        }

        // The remaining methods are not needed for the tests – provide no‑op implementations.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public int getLevel() { return 0; }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void reset() {}
        @Override public void setLevel(int level) {}

        List<String> getMessages() {
            return messages;
        }
    }

    /** Helper to create a fresh {@link ModelInterpretationContext} for each test. */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new TestContext());
    }

    @Test
    public void testMakeInstanceReturnsElseModelHandler() {
        Context ctx = new TestContext();
        ModelHandlerBase handler = ElseModelHandler.makeInstance(ctx, null);
        assertTrue(handler instanceof ElseModelHandler);
    }

    @Test
    public void testHandleWhenParentIsNotIfModel() throws Exception {
        ModelInterpretationContext mic = newMic();

        // Push a generic Model (not an IfModel) as the parent.
        Model genericParent = new Model() { };
        mic.pushModel(genericParent);

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = new ElseModelHandler(new TestContext());
        handler.handle(mic, elseModel);

        // The elseModel should be marked as skipped because the parent type is unexpected.
        assertTrue("ElseModel should be marked as skipped", elseModel.isSkipped());

        // Verify that an error message was recorded.
        TestStatusManager sm = (TestStatusManager) ((TestContext) handler.getContext()).getStatusManager();
        assertFalse("StatusManager should contain at least one message", sm.getMessages().isEmpty());
        String recordedMsg = sm.getMessages().get(0);
        assertTrue("Error message should mention Unexpected type for parent model",
                recordedMsg.contains("Unexpected type for parent model"));
    }

    @Test
    public void testHandleWhenParentIfModelBranchStateIsElseBranch() throws Exception {
        ModelInterpretationContext mic = newMic();

        // Create an IfModel whose branch state is ELSE_BRANCH.
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = new ElseModelHandler(new TestContext());
        handler.handle(mic, elseModel);

        // In this situation the ElseModel must NOT be skipped.
        assertFalse("ElseModel should NOT be marked as skipped", elseModel.isSkipped());

        // No error should have been recorded.
        TestStatusManager sm = (TestStatusManager) ((TestContext) handler.getContext()).getStatusManager();
        assertTrue("No error messages should be recorded", sm.getMessages().isEmpty());
    }

    @Test
    public void testHandleWhenParentIfModelBranchStateIsNotElseBranch() throws Exception {
        ModelInterpretationContext mic = newMic();

        // Create an IfModel whose branch state is IF_BRANCH (any state other than ELSE_BRANCH).
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = new ElseModelHandler(new TestContext());
        handler.handle(mic, elseModel);

        // The handler should deep‑mark the ElseModel as skipped.
        assertTrue("ElseModel should be deep‑marked as skipped", elseModel.isSkipped());

        // No error message should be added for this path.
        TestStatusManager sm = (TestStatusManager) ((TestContext) handler.getContext()).getStatusManager();
        assertTrue("No error messages should be recorded", sm.getMessages().isEmpty());
    }

    @Test
    public void testHandleWhenParentIsNull() throws Exception {
        ModelInterpretationContext mic = newMic();

        // Explicitly push a null parent onto the stack.
        mic.pushModel(null);

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = new ElseModelHandler(new TestContext());
        handler.handle(mic, elseModel);

        // The elseModel should be marked as skipped because the parent is not an IfModel.
        assertTrue("ElseModel should be marked as skipped when parent is null", elseModel.isSkipped());

        // Verify that an error message mentioning Unexpected type is recorded.
        TestStatusManager sm = (TestStatusManager) ((TestContext) handler.getContext()).getStatusManager();
        assertFalse(sm.getMessages().isEmpty());
        assertTrue(sm.getMessages().get(0).contains("Unexpected type for parent model"));
    }
}
