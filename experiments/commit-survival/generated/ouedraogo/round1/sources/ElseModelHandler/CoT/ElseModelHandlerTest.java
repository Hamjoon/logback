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
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.Map;
import java.util.Properties;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

/**
 * Public methods of {@link ElseModelHandler}:
 *
 * <pre>
 *   public ElseModelHandler(Context context)
 *   public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
 *   protected Class<ElseModel> getSupportedModelClass()
 *   public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException
 * </pre>
 *
 * The test class below verifies the normal behaviour as well as edge‑case handling
 * (wrong parent type, empty model stack, null model, etc.).
 */
public class ElseModelHandlerTest {

    /** Minimal stub implementation of {@link Context}. All methods are no‑ops or return harmless defaults. */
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
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    private Context stubContext;
    private ModelInterpretationContext mic;
    private ElseModelHandler handler;

    @Before
    public void setUp() {
        stubContext = new StubContext();
        mic = new ModelInterpretationContext(stubContext);
        handler = new ElseModelHandler(stubContext);
    }

    /** Test that the constructor creates a non‑null handler. */
    @Test
    public void testConstructor() {
        ElseModelHandler h = new ElseModelHandler(stubContext);
        assertNotNull("Handler should be instantiated", h);
    }

    /** Test the static factory method returns an ElseModelHandler instance. */
    @Test
    public void testMakeInstance() {
        ModelHandlerBase mhb = ElseModelHandler.makeInstance(stubContext, mic);
        assertTrue("Factory should return an ElseModelHandler", mhb instanceof ElseModelHandler);
    }

    /** Verify that the supported model class is ElseModel.class. */
    @Test
    public void testGetSupportedModelClass() {
        Class<ElseModel> clazz = handler.getSupportedModelClass();
        assertEquals("Supported class must be ElseModel", ElseModel.class, clazz);
    }

    /**
     * Scenario: parent model is an {@link IfModel} with branch state {@link BranchState#ELSE_BRANCH}.
     * Expected: the ElseModel is **not** marked as skipped.
     */
    @Test
    public void testHandle_ParentIfModel_ElseBranch() throws ModelHandlerException {
        // arrange
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        // act
        handler.handle(mic, elseModel);

        // assert
        assertFalse("ElseModel should NOT be skipped when parent is IF with ELSE_BRANCH",
                elseModel.isSkipped());
    }

    /**
     * Scenario: parent model is an {@link IfModel} but branch state is NOT {@link BranchState#ELSE_BRANCH}.
     * Expected: the ElseModel is deep‑marked as skipped.
     */
    @Test
    public void testHandle_ParentIfModel_NonElseBranch() throws ModelHandlerException {
        // arrange
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        // act
        handler.handle(mic, elseModel);

        // assert
        assertTrue("ElseModel should be skipped when parent IF is not in ELSE_BRANCH",
                elseModel.isSkipped());
    }

    /**
     * Scenario: parent model is *not* an {@link IfModel} (e.g., a plain {@link Model}).
     * Expected: an error is logged and the ElseModel is marked as skipped via {@code markAsSkipped()}.
     */
    @Test
    public void testHandle_ParentNotIfModel() throws ModelHandlerException {
        // arrange
        Model genericParent = new Model(); // plain Model, not IfModel
        mic.pushModel(genericParent);

        ElseModel elseModel = new ElseModel();

        // act
        handler.handle(mic, elseModel);

        // assert
        assertTrue("ElseModel should be skipped when parent is not an IfModel",
                elseModel.isSkipped());
    }

    /**
     * Edge case: the model stack is empty (peekModel returns null).
     * Expected: the ElseModel is marked as skipped.
     */
    @Test
    public void testHandle_EmptyModelStack() throws ModelHandlerException {
        // No push – stack is empty
        ElseModel elseModel = new ElseModel();

        handler.handle(mic, elseModel);

        assertTrue("ElseModel should be skipped when there is no parent model",
                elseModel.isSkipped());
    }

    /**
     * Edge case: the supplied model is not an {@link ElseModel}.
     * Expected: a {@link ClassCastException} is thrown because the handler casts blindly.
     */
    @Test(expected = ClassCastException.class)
    public void testHandle_WrongModelType() throws ModelHandlerException {
        // arrange
        IfModel wrongModel = new IfModel(); // not an ElseModel
        mic.pushModel(new IfModel()); // parent can be anything; focus on model type

        // act – should throw ClassCastException
        handler.handle(mic, wrongModel);
    }

    /**
     * Edge case: passing {@code null} as the model argument.
     * Expected: a {@link NullPointerException} (the cast to ElseModel will fail).
     */
    @Test(expected = NullPointerException.class)
    public void testHandle_NullModel() throws ModelHandlerException {
        // arrange
        mic.pushModel(new IfModel());

        // act – should throw NPE
        handler.handle(mic, null);
    }

    /**
     * Verify that {@code makeInstance} does not depend on the {@link ModelInterpretationContext}
     * argument (it is ignored) and still returns a proper handler.
     */
    @Test
    public void testMakeInstance_IgnoresMic() {
        ModelInterpretationContext otherMic = new ModelInterpretationContext(stubContext);
        ModelHandlerBase mhb = ElseModelHandler.makeInstance(stubContext, otherMic);
        assertTrue(mhb instanceof ElseModelHandler);
    }
}
