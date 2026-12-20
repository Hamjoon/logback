package ch.qos.logback.core.model.processor.conditional;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ErrorCodes;
import org.junit.Before;
import org.junit.Test;

import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ThenModelHandler}.
 *
 * <p>Public API of {@code ThenModelHandler} (extracted from the source):
 *
 * <ul>
 *   <li>{@code public ThenModelHandler(Context context)}</li>
 *   <li>{@code public static ModelHandlerBase makeInstance(Context context,
 *        ModelInterpretationContext ic)}</li>
 *   <li>{@code protected Class<ThenModel> getSupportedModelClass()}</li>
 *   <li>{@code public void handle(ModelInterpretationContext mic, Model model)
 *        throws ModelHandlerException}</li>
 * </ul>
 *
 * The tests cover the normal flow as well as the edge‑cases that the
 * implementation explicitly checks for:
 *
 * <ul>
 *   <li>the model stack being empty – an error is logged and the {@link ThenModel}
 *       is marked as skipped;</li>
 *   <li>the parent model not being an {@link IfModel} – an error is logged and the
 *       {@link ThenModel} is marked as skipped;</li>
 *   <li>the parent {@link IfModel} being in a branch other than {@code IF_BRANCH}
 *       – the {@link ThenModel} is deeply marked as skipped;</li>
 *   <li>the normal case where the parent {@link IfModel} is in {@code IF_BRANCH}
 *       – the {@link ThenModel} remains active.</li>
 * </ul>
 *
 * No external mocking frameworks are used; a minimal stub implementation of
 * {@link Context} is provided, and a test‑specific subclass of
 * {@link ThenModelHandler} captures error messages emitted via
 * {@code addError(...)}.
 */
public class ThenModelHandlerTest {

    /** Simple stub that satisfies the {@link Context} contract for the tests. */
    private static class StubContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /**
     * Subclass of {@link ThenModelHandler} that records the last error message
     * passed to {@code addError}.  This allows the tests to verify that the
     * correct error codes / messages are produced without needing a full
     * {@link StatusManager} implementation.
     */
    private static class TestableThenModelHandler extends ThenModelHandler {

        private String lastErrorMessage = null;

        public TestableThenModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addError(String msg) {
            lastErrorMessage = msg;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            lastErrorMessage = msg;
        }

        public String getLastErrorMessage() {
            return lastErrorMessage;
        }
    }

    private StubContext stubContext;
    private ModelInterpretationContext mic;
    private TestableThenModelHandler handler;

    @Before
    public void setUp() {
        stubContext = new StubContext();
        mic = new ModelInterpretationContext(stubContext);
        handler = new TestableThenModelHandler(stubContext);
    }

    /**
     * Helper to create a fresh {@link ThenModel} instance.
     */
    private ThenModel newThenModel() {
        return new ThenModel();
    }

    /**
     * Helper to create a generic {@link Model} (non‑IfModel) instance.
     */
    private Model newGenericModel() {
        return new Model();
    }

    /**
     * Helper to create an {@link IfModel} with the requested {@link BranchState}.
     */
    private IfModel newIfModelWithState(BranchState state) {
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(state);
        return ifModel;
    }

    // -----------------------------------------------------------------
    //  Basic usage tests (normal flow)
    // -----------------------------------------------------------------

    @Test
    public void testHandle_NormalIfBranch_NoSkip() throws Exception {
        // Arrange: push an IfModel that is in IF_BRANCH state, then a ThenModel.
        IfModel ifModel = newIfModelWithState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);
        ThenModel thenModel = newThenModel();

        // Act
        handler.handle(mic, thenModel);

        // Assert: the ThenModel must NOT be marked as skipped.
        assertFalse("ThenModel should remain active when parent IfModel is IF_BRANCH",
                thenModel.isSkipped());
        // No error should have been logged.
        assertNull("No error should be recorded for the normal path", handler.getLastErrorMessage());
    }

    // -----------------------------------------------------------------
    //  Edge‑case tests – model stack empty
    // -----------------------------------------------------------------

    @Test
    public void testHandle_EmptyModelStack_MarksSkippedAndLogsError() throws Exception {
        // Arrange: the ModelInterpretationContext stack is empty.
        ThenModel thenModel = newThenModel();

        // Act
        handler.handle(mic, thenModel);

        // Assert: the ThenModel is marked as skipped.
        assertTrue("ThenModel must be marked as skipped when the model stack is empty",
                thenModel.isSkipped());

        // The error code defined in ErrorCodes must be logged.
        assertEquals("Error code for missing IF on stack should be logged",
                ErrorCodes.MISSING_IF_EMPTY_MODEL_STACK,
                handler.getLastErrorMessage());
    }

    // -----------------------------------------------------------------
    //  Edge‑case tests – parent not an IfModel
    // -----------------------------------------------------------------

    @Test
    public void testHandle_ParentNotIfModel_MarksSkippedAndLogsError() throws Exception {
        // Arrange: push a generic Model (not an IfModel) as the parent.
        Model genericParent = newGenericModel();
        mic.pushModel(genericParent);
        ThenModel thenModel = newThenModel();

        // Act
        handler.handle(mic, thenModel);

        // Assert: the ThenModel is marked as skipped.
        assertTrue("ThenModel must be skipped when parent is not an IfModel",
                thenModel.isSkipped());

        // The error message must contain the unexpected parent description.
        assertNotNull("An error message should have been recorded", handler.getLastErrorMessage());
        assertTrue("Error message should contain the parent's toString() representation",
                handler.getLastErrorMessage().contains(genericParent.toString()));
    }

    // -----------------------------------------------------------------
    //  Edge‑case tests – parent IfModel in non‑IF branch
    // -----------------------------------------------------------------

    @Test
    public void testHandle_ParentIfModelElseBranch_DeepMarkAsSkipped() throws Exception {
        // Arrange: push an IfModel whose branch state is ELSE_BRANCH.
        IfModel ifModel = newIfModelWithState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);
        ThenModel thenModel = newThenModel();

        // Act
        handler.handle(mic, thenModel);

        // Assert: deepMarkAsSkipped should have set the skipped flag.
        assertTrue("ThenModel should be deeply marked as skipped when parent is not IF_BRANCH",
                thenModel.isSkipped());

        // No error message is expected for this path.
        assertNull("No error should be logged when parent IfModel is in ELSE_BRANCH",
                handler.getLastErrorMessage());
    }

    // -----------------------------------------------------------------
    //  Tests for static factory method and constructor visibility
    // -----------------------------------------------------------------

    @Test
    public void testMakeInstance_ReturnsThenModelHandler() {
        ModelHandlerBase instance = ThenModelHandler.makeInstance(stubContext, mic);
        assertNotNull("Factory method must not return null", instance);
        assertTrue("Factory should return an instance of ThenModelHandler",
                instance instanceof ThenModelHandler);
    }

    @Test
    public void testConstructor_SetsContext() {
        ThenModelHandler h = new ThenModelHandler(stubContext);
        assertSame("Context supplied to constructor must be stored",
                stubContext, h.getContext());
    }
}
