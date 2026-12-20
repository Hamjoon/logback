package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class ElseModelHandlerTest {

    /**
     * Minimal {@link StatusManager} implementation that records all added {@link Status}
     * objects in a list so that tests can inspect them.
     */
    private static class RecordingStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override
        public void add(Status status) {
            statuses.add(status);
        }

        @Override
        public void add(Status status, int i) {
            statuses.add(status);
        }

        @Override
        public void addInfo(String msg) {
            // not needed for assertions
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // not needed for assertions
        }

        @Override
        public void addWarn(String msg) {
            // not needed for assertions
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // not needed for assertions
        }

        @Override
        public void addError(String msg) {
            // not needed for assertions
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // not needed for assertions
        }

        @Override
        public void addStatus(Status status) {
            statuses.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statuses);
        }

        @Override
        public void addInfo(Status status) {
            statuses.add(status);
        }

        @Override
        public void addWarn(Status status) {
            statuses.add(status);
        }

        @Override
        public void addError(Status status) {
            statuses.add(status);
        }

        @Override
        public void addInfo(Status status, int i) {
            statuses.add(status);
        }

        @Override
        public void addWarn(Status status, int i) {
            statuses.add(status);
        }

        @Override
        public void addError(Status status, int i) {
            statuses.add(status);
        }

        @Override
        public void add(Status status, int i, int i1) {
            statuses.add(status);
        }

        @Override
        public void addInfo(String s) {
            // no‑op
        }

        @Override
        public void addInfo(String s, Throwable throwable) {
            // no‑op
        }

        @Override
        public void addWarn(String s) {
            // no‑op
        }

        @Override
        public void addWarn(String s, Throwable throwable) {
            // no‑op
        }

        @Override
        public void addError(String s) {
            // no‑op
        }

        @Override
        public void addError(String s, Throwable throwable) {
            // no‑op
        }
    }

    /**
     * Minimal {@link Context} implementation that supplies a {@link RecordingStatusManager}
     * and provides harmless defaults for the remaining methods.
     */
    private static class SimpleContext implements Context {
        private final RecordingStatusManager statusManager = new RecordingStatusManager();
        private final AtomicLong birthTime = new AtomicLong(System.currentTimeMillis());

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public void putObject(String key, Object value) {
            // no‑op
        }

        @Override
        public String getProperty(String key) {
            return null;
        }

        @Override
        public void putProperty(String key, String value) {
            // no‑op
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return null;
        }

        @Override
        public String getName() {
            return "SimpleContext";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return birthTime.get();
        }

        @Override
        public Object getConfigurationLock() {
            return new Object();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(ch.qos.logback.core.spi.LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /**
     * Helper that creates a fresh {@link ModelInterpretationContext} backed by a
     * {@link SimpleContext}.
     */
    private ModelInterpretationContext createMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    /**
     * Test that {@code ElseModelHandler.handle} correctly reacts when the parent
     * model on the stack is **not** an {@link IfModel}. In this situation the
     * handler must log an error and mark the {@link ElseModel} as skipped.
     */
    @Test
    public void testHandleWhenParentIsNotIfModel() throws Exception {
        // Arrange
        SimpleContext context = new SimpleContext();
        ElseModelHandler handler = new ElseModelHandler(context);
        ModelInterpretationContext mic = new ModelInterpretContext(context);
        // push a generic Model (not an IfModel) as the parent
        Model genericParent = new Model();
        mic.pushModel(genericParent);

        ElseModel elseModel = new ElseModel();

        // Act
        handler.handle(mic, elseModel);

        // Assert
        // The else model must be marked as skipped
        assertTrue("ElseModel should be marked as skipped when parent is not IfModel", elseModel.isSkipped());

        // An error status should have been added to the context's status manager
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertFalse("At least one status should have been recorded", statuses.isEmpty());
        boolean foundErrorMessage = statuses.stream()
                .anyMatch(s -> s.getMessage() != null && s.getMessage().contains("Unexpected type for parent model"));
        assertTrue("An error message about unexpected parent type should be present", foundErrorMessage);
    }

    /**
     * Test that when the parent is an {@link IfModel} but its {@link BranchState}
     * is **not** {@code ELSE_BRANCH}, the handler invokes {@code deepMarkAsSkipped()}
     * on the {@link ElseModel}.
     */
    @Test
    public void testHandleWhenParentIfModelNotElseBranch() throws Exception {
        // Arrange
        SimpleContext context = new SimpleContext();
        ElseModelHandler handler = new ElseModelHandler(context);
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Create an IfModel with a branch state other than ELSE_BRANCH
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH); // explicitly set to IF_BRANCH
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        // Act
        handler.handle(mic, elseModel);

        // Assert
        // The else model should be marked as skipped (deepMarkAsSkipped also marks the model itself)
        assertTrue("ElseModel should be deep‑marked as skipped when parent IfModel is not in ELSE_BRANCH", elseModel.isSkipped());

        // No error should have been logged in this path
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertTrue("No error status should be recorded when parent is an IfModel", statuses.isEmpty());
    }

    /**
     * Test the normal (non‑error) path where the parent is an {@link IfModel}
     * whose branch state **is** {@code ELSE_BRANCH}. The handler must leave the
     * {@link ElseModel} untouched (i.e., not marked as skipped).
     */
    @Test
    public void testHandleWhenParentIfModelElseBranch() throws Exception {
        // Arrange
        SimpleContext context = new SimpleContext();
        ElseModelHandler handler = new ElseModelHandler(context);
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Create an IfModel whose branch state is ELSE_BRANCH
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        // Act
        handler.handle(mic, elseModel);

        // Assert
        // The else model must remain unskipped
        assertFalse("ElseModel should NOT be marked as skipped when parent IfModel is in ELSE_BRANCH", elseModel.isSkipped());

        // No error status should have been recorded
        List<Status> statuses = context.getStatusManager().getCopyOfStatusList();
        assertTrue("No error status should be recorded for successful handling", statuses.isEmpty());
    }

    /**
     * Verify that the static factory method {@code makeInstance} returns a new
     * {@link ElseModelHandler} instance that is correctly wired with the supplied
     * {@link Context}.
     */
    @Test
    public void testMakeInstanceFactoryMethod() {
        // Arrange
        SimpleContext context = new SimpleContext();

        // Act
        ModelHandlerBase handler = ElseModelHandler.makeInstance(context, null);

        // Assert
        assertNotNull("Factory method must not return null", handler);
        assertTrue("Factory method must return an instance of ElseModelHandler", handler instanceof ElseModelHandler);
        assertEquals("Handler's context must be the one supplied to the factory", context, handler.getContext());
    }

    /**
     * Helper class that exposes the protected {@code getSupportedModelClass}
     * method for verification.
     */
    @Test
    public void testSupportedModelClass() {
        SimpleContext context = new SimpleContext();
        ElseModelHandler handler = new ElseModelHandler(context);
        Class<? extends Model> supported = handler.getSupportedModelClass();
        assertEquals("ElseModelHandler must support ElseModel class", ElseModel.class, supported);
    }

    // -------------------------------------------------------------------------
    // Minimal concrete subclasses for abstract types used only for testing.
    // -------------------------------------------------------------------------

    /**
     * Concrete subclass of {@link ModelInterpretationContext} that simply forwards
     * the constructor to the superclass. This allows us to instantiate the class
     * without pulling in any additional behaviour.
     */
    private static class ModelInterpretContext extends ModelInterpretationContext {
        ModelInterpretContext(Context context) {
            super(context);
        }
    }
}
