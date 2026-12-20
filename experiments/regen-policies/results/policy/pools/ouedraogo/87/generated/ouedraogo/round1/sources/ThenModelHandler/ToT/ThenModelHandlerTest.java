package ch.qos.logback.core.model.processor.conditional;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ErrorCodes;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class ThenModelHandlerTest {

    /**
     * Minimal {@link Context} implementation used only for the purpose of the tests.
     * It supplies a no‑op {@link StatusManager} so that calls to {@code addError(...)}
     * inside {@link ThenModelHandler} do not throw {@code NullPointerException}.
     */
    private static class SimpleContext implements Context {

        private final SimpleStatusManager statusManager = new SimpleStatusManager();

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
            return Collections.emptyMap();
        }

        @Override
        public String getName() {
            return "simple-context";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return 0L;
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return new ReentrantLock();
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
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /**
     * Minimal {@link StatusManager} implementation – it simply records the messages
     * it receives.  The test suite does not assert on the recorded messages,
     * but keeping them allows future extensions without changing the test code.
     */
    private static class SimpleStatusManager implements StatusManager {

        private final StringBuilder log = new StringBuilder();

        @Override
        public void add(Status status) {
            log.append(status).append('\n');
        }

        @Override
        public void addInfo(String msg) {
            log.append("[INFO] ").append(msg).append('\n');
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            log.append("[INFO] ").append(msg).append(" : ").append(ex).append('\n');
        }

        @Override
        public void addWarn(String msg) {
            log.append("[WARN] ").append(msg).append('\n');
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            log.append("[WARN] ").append(msg).append(" : ").append(ex).append('\n');
        }

        @Override
        public void addError(String msg) {
            log.append("[ERROR] ").append(msg).append('\n');
        }

        @Override
        public void addError(String msg, Throwable ex) {
            log.append("[ERROR] ").append(msg).append(" : ").append(ex).append('\n');
        }

        @Override
        public int getCount() {
            return 0;
        }

        @Override
        public void add(Status status, int i) {
            // not needed for the tests
        }

        @Override
        public void add(Status status, long timestamp) {
            // not needed for the tests
        }

        @Override
        public void add(Status status, long timestamp, int i) {
            // not needed for the tests
        }

        @Override
        public void addInfo(String msg, long timestamp) {
            // not needed for the tests
        }

        @Override
        public void addInfo(String msg, long timestamp, int i) {
            // not needed for the tests
        }

        @Override
        public void addInfo(String msg, Throwable ex, long timestamp) {
            // not needed for the tests
        }

        @Override
        public void addWarn(String msg, long timestamp) {
            // not needed for the tests
        }

        @Override
        public void addWarn(String msg, long timestamp, int i) {
            // not needed for the tests
        }

        @Override
        public void addWarn(String msg, Throwable ex, long timestamp) {
            // not needed for the tests
        }

        @Override
        public void addError(String msg, long timestamp) {
            // not needed for the tests
        }

        @Override
        public void addError(String msg, long timestamp, int i) {
            // not needed for the tests
        }

        @Override
        public void addError(String msg, Throwable ex, long timestamp) {
            // not needed for the tests
        }

        @Override
        public void addInfo(String msg, long timestamp, Throwable ex) {
            // not needed for the tests
        }

        @Override
        public void addWarn(String msg, long timestamp, Throwable ex) {
            // not needed for the tests
        }

        @Override
        public void addError(String msg, long timestamp, Throwable ex) {
            // not needed for the tests
        }

        @Override
        public void addInfo(String msg, Throwable ex, long timestamp, int i) {
            // not needed for the tests
        }

        @Override
        public void addWarn(String msg, Throwable ex, long timestamp, int i) {
            // not needed for the tests
        }

        @Override
        public void addError(String msg, Throwable ex, long timestamp, int i) {
            // not needed for the tests
        }

        @Override
        public void addInfo(String msg, Throwable ex, long timestamp, int i, int j) {
            // not needed for the tests
        }

        @Override
        public void addWarn(String msg, Throwable ex, long timestamp, int i, int j) {
            // not needed for the tests
        }

        @Override
        public void addError(String msg, Throwable ex, long timestamp, int i, int j) {
            // not needed for the tests
        }

        @Override
        public void addInfo(String msg, Throwable ex, long timestamp, int i, int j, int k) {
            // not needed for the tests
        }

        @Override
        public void addWarn(String msg, Throwable ex, long timestamp, int i, int j, int k) {
            // not needed for the tests
        }

        @Override
        public void addError(String msg, Throwable ex, long timestamp, int i, int j, int k) {
            // not needed for the tests
        }

        @Override
        public void addInfo(String msg, long timestamp, Throwable ex, int i) {
            // not needed for the tests
        }

        @Override
        public void addWarn(String msg, long timestamp, Throwable ex, int i) {
            // not needed for the tests
        }

        @Override
        public void addError(String msg, long timestamp, Throwable ex, int i) {
            // not needed for the tests
        }

        @Override
        public void addInfo(String msg, long timestamp, Throwable ex, int i, int j) {
            // not needed for the tests
        }

        @Override
        public void addWarn(String msg, long timestamp, Throwable ex, int i, int j) {
            // not needed for the tests
        }

        @Override
        public void addError(String msg, long timestamp, Throwable ex, int i, int j) {
            // not needed for the tests
        }

        @Override
        public void addInfo(String msg, long timestamp, Throwable ex, int i, int j, int k) {
            // not needed for the tests
        }

        @Override
        public void addWarn(String msg, long timestamp, Throwable ex, int i, int j, int k) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, long timestamp, Throwable ex, int i, int j, int k) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg, Throwable ex, int i) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg, Throwable ex, int i) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, Throwable ex, int i) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg, Throwable ex, int i, int j) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg, Throwable ex, int i, int j) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, Throwable ex, int i, int j) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg, Throwable ex, int i, int j, int k) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg, Throwable ex, int i, int j, int k) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, Throwable ex, int i, int j, int k) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg, Throwable ex, long timestamp, int i, int j, int k, int l) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg, Throwable ex, long timestamp, int i, int j, int k, int l) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, Throwable ex, long timestamp, int i, int j, int k, int l) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg, long timestamp, int i) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg, long timestamp, int i) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, long timestamp, int i) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg, long timestamp, int i, int j) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg, long timestamp, int i, int j) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, long timestamp, int i, int j) {
            // no‑op for test
        }

        @Override
        public void addInfo(String msg, long timestamp, int i, int j, int k) {
            // no‑op for test
        }

        @Override
        public void addWarn(String msg, long timestamp, int i, int j, int k) {
            // no‑op for test
        }

        @Override
        public void addError(String msg, long timestamp, int i, int j, int k) {
            // no‑op for test
        }

        // The real StatusManager interface contains many overloads; for the purpose of this test
        // we only need the simple addError(String) used by ThenModelHandler.  The remaining
        // methods are implemented as no‑ops to satisfy the compiler.
    }

    /**
     * Helper to create a fresh {@link ModelInterpretationContext} backed by a {@link SimpleContext}.
     */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    @Test
    public void makeInstance_returnsThenModelHandler() {
        Context ctx = new SimpleContext();
        ModelHandlerBase handler = ThenModelHandler.makeInstance(ctx, null);
        assertNotNull(handler);
        assertTrue(handler instanceof ThenModelHandler);
    }

    @Test
    public void getSupportedModelClass_returnsThenModelClass() {
        ThenModelHandler handler = new ThenModelHandler(new SimpleContext());
        assertEquals(ThenModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void handle_whenModelStackIsEmpty_marksThenModelAsSkipped() throws ModelHandlerException {
        ModelInterpretationContext mic = newMic(); // stack is empty
        ThenModel thenModel = new ThenModel();

        ThenModelHandler handler = new ThenModelHandler(new SimpleContext());
        handler.handle(mic, thenModel);

        assertTrue("ThenModel should be marked as skipped when stack is empty", thenModel.isSkipped());
    }

    @Test
    public void handle_whenParentIsNotIfModel_marksThenModelAsSkipped() throws ModelHandlerException {
        ModelInterpretationContext mic = newMic();
        // push a generic Model (not an IfModel) as parent
        Model genericParent = new Model() {};
        mic.pushModel(genericParent);

        ThenModel thenModel = new ThenModel();

        ThenModelHandler handler = new ThenModelHandler(new SimpleContext());
        handler.handle(mic, thenModel);

        assertTrue("ThenModel should be marked as skipped when parent is not an IfModel", thenModel.isSkipped());
    }

    @Test
    public void handle_whenParentIfModelBranchIsNotIfBranch_deepMarksThenModelAsSkipped() throws ModelHandlerException {
        ModelInterpretationContext mic = newMic();

        // Prepare an IfModel whose branch state is ELSE_BRANCH (i.e. not IF_BRANCH)
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();

        ThenModelHandler handler = new ThenModelHandler(new SimpleContext());
        handler.handle(mic, thenModel);

        assertTrue("ThenModel should be deep‑marked as skipped when parent IfModel is not in IF_BRANCH state",
                thenModel.isSkipped());
    }

    @Test
    public void handle_whenParentIfModelIsIfBranch_doesNotSkipThenModel() throws ModelHandlerException {
        ModelInterpretationContext mic = newMic();

        // Prepare an IfModel whose branch state is IF_BRANCH (the normal case)
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(IfModel.BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();

        ThenModelHandler handler = new ThenModelHandler(new SimpleContext());
        handler.handle(mic, thenModel);

        assertFalse("ThenModel should NOT be marked as skipped when parent IfModel is in IF_BRANCH state",
                thenModel.isSkipped());
    }
}
