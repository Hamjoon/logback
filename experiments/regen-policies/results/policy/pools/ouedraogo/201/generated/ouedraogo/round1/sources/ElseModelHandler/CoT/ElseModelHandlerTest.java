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
import org.junit.Test;

import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ElseModelHandler}.
 *
 * The tests create real instances of the required Logback classes
 * (or very small stub implementations) – no mocking frameworks are used,
 * as required by the task description.
 */
public class ElseModelHandlerTest {

    /** Minimal {@link Context} implementation used only for the tests. */
    private static class TestContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Helper to create a fresh {@link ModelInterpretationContext} for each test. */
    private ModelInterpretationContext createMic() {
        return new ModelInterpretationContext(new TestContext());
    }

    /** Helper to create a simple {@link ElseModel} instance. */
    private ElseModel createElseModel() {
        return new ElseModel();
    }

    /** Helper to create a simple {@link IfModel} instance. */
    private IfModel createIfModel() {
        return new IfModel();
    }

    /**
     * Verify that the public constructor creates a non‑null instance and that the
     * static factory method returns an object of the correct concrete type.
     */
    @Test
    public void testConstructorAndFactoryMethod() {
        TestContext ctx = new TestContext();
        ElseModelHandler handler = new ElseModelHandler(ctx);
        assertNotNull("Handler should be created", handler);

        ModelInterpretationContext mic = createMic();
        ModelHandlerBase factoryResult = ElseModelHandler.makeInstance(ctx, mic);
        assertTrue("Factory should return an ElseModelHandler",
                factoryResult instanceof ElseModelHandler);
    }

    /**
     * The protected {@code getSupportedModelClass()} method must return {@link ElseModel}.#class.
     * Use reflection to access the method.
     */
    @Test
    public void testGetSupportedModelClass() throws Exception {
        ElseModelHandler handler = new ElseModelHandler(new TestContext());
        java.lang.reflect.Method m = ModelHandlerBase.class
                .getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<? extends Model> clazz = (Class<? extends Model>) m.invoke(handler);
        assertEquals("Supported model class must be ElseModel",
                ElseModel.class, clazz);
    }

    /**
     * Scenario: the parent model on the stack is NOT an {@link IfModel}.
     * The handler must log an error and mark the {@link ElseModel} as skipped.
     */
    @Test
    public void testHandleParentNotIfModel() throws Exception {
        ModelInterpretationContext mic = createMic();

        // push a generic Model (not an IfModel) as the parent
        Model genericParent = new Model() {};
        mic.pushModel(genericParent);

        ElseModel elseModel = createElseModel();

        ElseModelHandler handler = new ElseModelHandler(new TestContext());
        handler.handle(mic, elseModel);

        // The else model must be marked as skipped
        assertTrue("ElseModel should be marked as skipped when parent is not IfModel",
                elseModel.isSkipped());
    }

    /**
     * Scenario: parent is an {@link IfModel} but its branch state is NOT {@code ELSE_BRANCH}.
     * The handler must deep‑mark the {@link ElseModel} as skipped.
     */
    @Test
    public void testHandleIfModelWrongBranch() throws Exception {
        ModelInterpretationContext mic = createMic();

        IfModel ifModel = createIfModel();
        // set a branch state other than ELSE_BRANCH (e.g., IF_BRANCH)
        ifModel.setBranchState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = createElseModel();

        ElseModelHandler handler = new ElseModelHandler(new TestContext());
        handler.handle(mic, elseModel);

        assertTrue("ElseModel should be deep‑marked as skipped when IfModel branch is not ELSE_BRANCH",
                elseModel.isSkipped());
    }

    /**
     * Scenario: parent is an {@link IfModel} whose branch state IS {@code ELSE_BRANCH}.
     * The handler must NOT skip the {@link ElseModel}.
     */
    @Test
    public void testHandleIfModelElseBranch() throws Exception {
        ModelInterpretationContext mic = createMic();

        IfModel ifModel = createIfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = createElseModel();

        ElseModelHandler handler = new ElseModelHandler(new TestContext());
        handler.handle(mic, elseModel);

        assertFalse("ElseModel should NOT be marked as skipped when parent IfModel is in ELSE_BRANCH",
                elseModel.isSkipped());
    }

    /**
     * Edge case: passing {@code null} as the model should result in a
     * {@link NullPointerException}. The method signature does not declare a
     * checked exception for this situation, so the runtime exception is expected.
     */
    @Test(expected = NullPointerException.class)
    public void testHandleNullModel() throws Exception {
        ModelInterpretationContext mic = createMic();
        ElseModelHandler handler = new ElseModelHandler(new TestContext());
        handler.handle(mic, null); // should throw NPE
    }

    /**
     * Edge case: the interpretation context has an empty model stack.
     * In this situation {@code peekModel()} returns {@code null},
     * which is not an {@link IfModel}. The handler should behave like the
     * “parent not IfModel” case and mark the else model as skipped.
     */
    @Test
    public void testHandleEmptyModelStack() throws Exception {
        ModelInterpretationContext mic = createMic(); // empty stack
        ElseModel elseModel = createElseModel();

        ElseModelHandler handler = new ElseModelHandler(new TestContext());
        handler.handle(mic, elseModel);

        assertTrue("ElseModel should be marked as skipped when the model stack is empty",
                elseModel.isSkipped());
    }
}
