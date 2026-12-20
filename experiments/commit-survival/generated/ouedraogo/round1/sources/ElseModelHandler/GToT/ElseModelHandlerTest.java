package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

/**
 * Minimal stub implementation of {@link Context}.  Only the methods required for the
 * tests are implemented; the others return {@code null} or harmless defaults.
 */
class MinimalContext implements Context {
    private final Map<String, Object> objectMap = new HashMap<>();
    private final Map<String, String> propertyMap = new HashMap<>();
    private final StatusManager statusManager = new StatusManager() {
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
    };
    private String name = "minimal";
    @Override public StatusManager getStatusManager() { return statusManager; }
    @Override public Object getObject(String key) { return objectMap.get(key); }
    @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
    @Override public String getProperty(String key) { return propertyMap.get(key); }
    @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
    @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
    @Override public String getName() { return name; }
    @Override public void setName(String name) { this.name = name; }
    @Override public long getBirthTime() { return System.currentTimeMillis(); }
    @Override public Object getConfigurationLock() { return this; }
    @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
    @Override public ExecutorService getExecutorService() { return null; }
    @Override public ExecutorService getAlternateExecutorService() { return null; }
    @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
    @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
    @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
    @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
    @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
    @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
}

/**
 * JUnit‑4 test suite for {@link ElseModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction and basic sanity checks.</li>
 *   <li>Normal execution paths of {@code handle(...)}.</li>
 *   <li>Edge‑case scenarios such as missing or wrong parent model types.</li>
 *   <li>Branch‑state specific behaviour.</li>
 * </ul>
 */
public class ElseModelHandlerTest {

    /** Helper to create a fresh handler for each test. */
    private ElseModelHandler newHandler() {
        return new ElseModelHandler(new MinimalContext());
    }

    /** Helper to create a fresh MIC with an empty model stack. */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new MinimalContext());
    }

    // -------------------------------------------------------------------------
    // 1.  Public method signatures (extracted for documentation)
    // -------------------------------------------------------------------------
    // public ElseModelHandler(Context context)
    // public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
    // protected Class<ElseModel> getSupportedModelClass()
    // public void handle(ModelInterpretationContext mic, Model model) throws ModelHandlerException

    // -------------------------------------------------------------------------
    // 2.  Basic sanity tests for the public API
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorCreatesInstance() {
        ElseModelHandler handler = new ElseModelHandler(new MinimalContext());
        assertNotNull("Handler should be instantiated", handler);
    }

    @Test
    public void testMakeInstanceReturnsElseModelHandler() {
        ModelHandlerBase mhb = ElseModelHandler.makeInstance(new MinimalContext(), newMic());
        assertTrue("Factory should return an ElseModelHandler", mhb instanceof ElseModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        ElseModelHandler handler = newHandler();
        assertEquals("Supported model class must be ElseModel",
                ElseModel.class, handler.getSupportedModelClass());
    }

    // -------------------------------------------------------------------------
    // 3.  Behavioural tests for {@code handle(...)}
    // -------------------------------------------------------------------------

    /**
     * Scenario: the parent model on the MIC stack is **not** an {@link IfModel}.
     * Expected behaviour: the {@link ElseModel} is marked as skipped.
     */
    @Test
    public void testHandleWhenParentIsNotIfModel() throws ModelHandlerException {
        ModelInterpretationContext mic = newMic();

        // Push a generic Model (not an IfModel) as the parent.
        Model genericParent = new Model();
        mic.pushModel(genericParent);

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = newHandler();
        handler.handle(mic, elseModel);

        assertTrue("ElseModel should be marked as skipped when parent is not IfModel",
                elseModel.isSkipped());
    }

    /**
     * Scenario: the parent model is an {@link IfModel} whose branch state is
     * {@code IF_BRANCH}.  According to the implementation the {@link ElseModel}
     * must be deep‑marked as skipped.
     */
    @Test
    public void testHandleWhenIfModelBranchIsNotElse() throws ModelHandlerException {
        ModelInterpretationContext mic = newMic();

        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH); // NOT ELSE_BRANCH
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = newHandler();
        handler.handle(mic, elseModel);

        assertTrue("ElseModel should be deep‑marked as skipped when IF_MODEL branch is not ELSE_BRANCH",
                elseModel.isSkipped());
    }

    /**
     * Scenario: the parent is an {@link IfModel} whose branch state is
     * {@code ELSE_BRANCH}.  In this case the handler must **not** mark the
     * {@link ElseModel} as skipped.
     */
    @Test
    public void testHandleWhenIfModelBranchIsElse() throws ModelHandlerException {
        ModelInterpretationContext mic = newMic();

        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = newHandler();
        handler.handle(mic, elseModel);

        assertFalse("ElseModel must remain un‑skipped when IF_MODEL branch state is ELSE_BRANCH",
                elseModel.isSkipped());
    }

    /**
     * Edge case: the model stack is empty (i.e. {@code peekModel()} returns {@code null}).
     * The handler should behave the same as with a wrong parent type – it must
     * mark the {@link ElseModel} as skipped.
     */
    @Test
    public void testHandleWhenModelStackIsEmpty() throws ModelHandlerException {
        ModelInterpretationContext mic = newMic(); // empty stack

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = newHandler();
        handler.handle(mic, elseModel);

        assertTrue("ElseModel should be skipped when there is no parent model",
                elseModel.isSkipped());
    }

    // -------------------------------------------------------------------------
    // 4.  Exception handling – the handle method declares ModelHandlerException
    // -------------------------------------------------------------------------

    /**
     * The current implementation never throws a {@link ModelHandlerException},
     * but the test ensures that if a subclass were to throw it, the test harness
     * would capture it correctly.
     */
    @Test
    public void testHandleDoesNotThrowException() {
        ModelInterpretationContext mic = newMic();
        mic.pushModel(new IfModel()); // any valid parent

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = newHandler();

        try {
            handler.handle(mic, elseModel);
        } catch (ModelHandlerException e) {
            fail("handle() should not throw ModelHandlerException in current implementation");
        }
    }
}
