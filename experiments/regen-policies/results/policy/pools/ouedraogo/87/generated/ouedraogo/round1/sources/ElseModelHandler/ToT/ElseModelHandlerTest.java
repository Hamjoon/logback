package ch.qos.logback.core.model.processor.conditional;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ElseModelHandlerTest {

    /** -----------------------------------------------------------------
     *  Simple stub implementations required for the tests.
     *  ----------------------------------------------------------------- */

    /** Minimal {@link Context} implementation that supplies a simple
     *  {@link StatusManager} and stores objects / properties in maps. */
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
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Very small {@link StatusManager} that only records added {@link Status}
     *  objects so that the tests can assert on them. */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public void add(Status status, int i) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public boolean contains(Status status) { return statusList.contains(status); }
        @Override public void onReset() { /* no‑op */ }
        @Override public void clear() { statusList.clear(); }
        @Override public void addInfo(String msg) { add(new ch.qos.logback.core.status.InfoStatus(msg, null)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new ch.qos.logback.core.status.InfoStatus(msg, null, ex)); }
        @Override public void addWarn(String msg) { add(new ch.qos.logback.core.status.WarnStatus(msg, null)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new ch.qos.logback.core.status.WarnStatus(msg, null, ex)); }
        @Override public void addError(String msg) { add(new ErrorStatus(msg, null)); }
        @Override public void addError(String msg, Throwable ex) { add(new ErrorStatus(msg, null, ex)); }
    }

    /** Helper to create a fresh handler with a fresh context. */
    private ElseModelHandler newHandler() {
        Context ctx = new SimpleContext();
        return new ElseModelHandler(ctx);
    }

    /** Helper to create a fresh {@link ModelInterpretationContext}. */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    /** -----------------------------------------------------------------
     *  1️⃣  Parent is **not** an {@link IfModel}.
     *      Expected behaviour:
     *        – an error is logged,
     *        – the {@link ElseModel} is marked as skipped,
     *        – processing returns early.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandle_WhenParentIsNotIfModel_ShouldMarkSkippedAndLogError()
            throws ModelHandlerException {

        // Arrange
        ElseModelHandler handler = newHandler();
        ModelInterpretationContext mic = newMic();

        // push a generic Model (not an IfModel) as the current parent
        Model genericParent = new Model() { };
        mic.pushModel(genericParent);

        ElseModel elseModel = new ElseModel();

        // Act
        handler.handle(mic, elseModel);

        // Assert – the ElseModel must be marked as skipped
        assertTrue("ElseModel should be marked as skipped", elseModel.isSkipped());

        // Assert – an error status must have been recorded in the context
        SimpleStatusManager sm = (SimpleStatusManager) ((SimpleContext) mic.getContext()).getStatusManager();
        List<Status> errors = sm.getCopyOfStatusList();
        assertFalse("There should be at least one status entry", errors.isEmpty());
        boolean containsExpectedMessage = errors.stream()
                .anyMatch(s -> s instanceof ErrorStatus && s.getMessage().contains("Unexpected type for parent model"));
        assertTrue("The error message about unexpected parent type must be present", containsExpectedMessage);
    }

    /** -----------------------------------------------------------------
     *  2️⃣  Parent **is** an {@link IfModel} but its {@link BranchState}
     *      is **not** {@code ELSE_BRANCH}.
     *      Expected behaviour:
     *        – the {@link ElseModel} is deep‑marked as skipped.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandle_WhenIfParentNotElseBranch_ShouldDeepMarkSkipped()
            throws ModelHandlerException {

        // Arrange
        ElseModelHandler handler = newHandler();
        ModelInterpretationContext mic = newMic();

        IfModel ifModel = new IfModel();
        // any state other than ELSE_BRANCH, e.g. IF_BRANCH
        ifModel.setBranchState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        // Act
        handler.handle(mic, elseModel);

        // Assert – deepMarkAsSkipped also sets the model itself as skipped
        assertTrue("ElseModel should be marked as skipped by deepMarkAsSkipped",
                elseModel.isSkipped());
    }

    /** -----------------------------------------------------------------
     *  3️⃣  Parent **is** an {@link IfModel} and its {@link BranchState}
     *      **is** {@code ELSE_BRANCH}.
     *      Expected behaviour:
     *        – the handler does **not** mark the {@link ElseModel}
     *          as skipped.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandle_WhenIfParentIsElseBranch_ShouldLeaveModelUnskipped()
            throws ModelHandlerException {

        // Arrange
        ElseModelHandler handler = newHandler();
        ModelInterpretationContext mic = newMic();

        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        // Pre‑condition: model must not be skipped before handling
        assertFalse("Pre‑condition failed – ElseModel should start unskipped", elseModel.isSkipped());

        // Act
        handler.handle(mic, elseModel);

        // Assert – the model remains unskipped
        assertFalse("ElseModel must remain unskipped when parent is in ELSE_BRANCH state",
                elseModel.isSkipped());

        // Also verify that no error status was added
        SimpleStatusManager sm = (SimpleStatusManager) ((SimpleContext) mic.getContext()).getStatusManager();
        assertTrue("No error status should have been logged", sm.getCopyOfStatusList().isEmpty());
    }
}
