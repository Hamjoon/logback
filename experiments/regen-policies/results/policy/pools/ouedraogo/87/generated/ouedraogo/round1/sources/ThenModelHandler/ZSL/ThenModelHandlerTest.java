package ch.qos.logback.core.model.processor.conditional;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class ThenModelHandlerTest {

    /**
     * Minimal {@link Context} implementation required for the tests.
     */
    private static class TestContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
        // The default method from Context is fine; no need to override.
    }

    /**
     * Minimal {@link StatusManager} that records added {@link Status} objects.
     */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public int getCount() { return statuses.size(); }

        // Simple Status implementation – sufficient for the test suite.
        private static class SimpleStatus implements Status {
            private final String message;
            private final Throwable throwable;

            SimpleStatus(String message) { this(message, null); }
            SimpleStatus(String message, Throwable throwable) {
                this.message = message;
                this.throwable = throwable;
            }
            @Override public String getMessage() { return message; }
            @Override public Throwable getThrowable() { return throwable; }
            @Override public int getLevel() { return 0; }
            @Override public long getTimestamp() { return System.currentTimeMillis(); }
            @Override public String getOrigin() { return null; }
            @Override public void add(Status status) { /* no‑op */ }
        }
    }

    /** Helper to create a fresh {@link ModelInterpretationContext} for each test. */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new TestContext());
    }

    @Test
    public void testMakeInstanceReturnsHandler() {
        Context ctx = new TestContext();
        ModelHandlerBase handler = ThenModelHandler.makeInstance(ctx, null);
        assertNotNull(handler);
        assertTrue(handler instanceof ThenModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        ThenModelHandler handler = new ThenModelHandler(new TestContext());
        assertEquals(ThenModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleWhenModelStackIsEmpty() throws Exception {
        ModelInterpretationContext mic = newMic();
        ThenModel thenModel = new ThenModel();

        // Stack is empty at this point.
        ThenModelHandler handler = new ThenModelHandler(new TestContext());
        handler.handle(mic, thenModel);

        assertTrue("ThenModel should be marked as skipped when stack is empty", thenModel.isSkipped());

        // Verify that an error status with the expected error code was recorded.
        List<Status> statuses = ((TestContext) mic.getContext()).getStatusManager().getCopyOfStatusList();
        assertFalse("At least one status should have been added", statuses.isEmpty());
        boolean containsCode = statuses.stream()
                .anyMatch(s -> s.getMessage() != null && s.getMessage().contains(String.valueOf(ErrorCodes.MISSING_IF_EMPTY_MODEL_STACK)));
        assertTrue("Error message should contain MISSING_IF_EMPTY_MODEL_STACK code", containsCode);
    }

    @Test
    public void testHandleWithNonIfParent() throws Exception {
        ModelInterpretationContext mic = newMic();
        ThenModel thenModel = new ThenModel();

        // Push a generic Model (not an IfModel) as parent.
        Model genericParent = new Model();
        mic.pushModel(genericParent);

        ThenModelHandler handler = new ThenModelHandler(new TestContext());
        handler.handle(mic, thenModel);

        assertTrue("ThenModel should be marked as skipped when parent is not IfModel", thenModel.isSkipped());

        List<Status> statuses = ((TestContext) mic.getContext()).getStatusManager().getCopyOfStatusList();
        assertFalse("An error status should have been recorded for unexpected parent type", statuses.isEmpty());
        boolean containsUnexpected = statuses.stream()
                .anyMatch(s -> s.getMessage() != null && s.getMessage().contains("Unexpected type for parent model"));
        assertTrue("Error message should mention unexpected parent model", containsUnexpected);
    }

    @Test
    public void testHandleWhenIfParentNotInIfBranch() throws Exception {
        ModelInterpretationContext mic = newMic();
        ThenModel thenModel = new ThenModel();

        // Configure an IfModel whose branch state is ELSE_BRANCH.
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        ThenModelHandler handler = new ThenModelHandler(new TestContext());
        handler.handle(mic, thenModel);

        assertTrue("ThenModel should be deep‑marked as skipped when IF branch state is not IF_BRANCH", thenModel.isSkipped());
        // No explicit error is added in this branch, but we can still verify that no extra error was logged.
        List<Status> statuses = ((TestContext) mic.getContext()).getStatusManager().getCopyOfStatusList();
        assertTrue("No error status should be added for non‑IF branch state", statuses.isEmpty());
    }

    @Test
    public void testHandleWhenIfParentInIfBranch() throws Exception {
        ModelInterpretationContext mic = newMic();
        ThenModel thenModel = new ThenModel();

        // Configure an IfModel whose branch state is IF_BRANCH.
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(IfModel.BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ThenModelHandler handler = new ThenModelHandler(new TestContext());
        handler.handle(mic, thenModel);

        assertFalse("ThenModel should NOT be marked as skipped when IF branch state is IF_BRANCH", thenModel.isSkipped());

        // No error should be recorded.
        List<Status> statuses = ((TestContext) mic.getContext()).getStatusManager().getCopyOfStatusList();
        assertTrue("No error status should be recorded for correct IF branch handling", statuses.isEmpty());
    }
}
