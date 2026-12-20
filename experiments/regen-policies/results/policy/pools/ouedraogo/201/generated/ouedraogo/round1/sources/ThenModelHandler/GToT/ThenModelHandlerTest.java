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
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class ThenModelHandlerTest {

    /** -----------------------------------------------------------------
     *  Minimal stub implementation of {@link Context}. The real Logback
     *  library provides many concrete Context implementations, but for the
     *  purpose of unit‑testing {@code ThenModelHandler} we only need the
     *  methods that are invoked indirectly via {@link ModelInterpretationContext}
     *  and {@link ContextAwareBase}. All methods return harmless defaults.
     *  ----------------------------------------------------------------- */
    private static class StubContext implements Context {

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** -----------------------------------------------------------------
     *  Helper to create a fresh {@link ModelInterpretationContext} with a
     *  clean stack.
     *  ----------------------------------------------------------------- */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new StubContext());
    }

    /** -----------------------------------------------------------------
     *  1. Verify that the public constructor simply creates an instance.
     *  ----------------------------------------------------------------- */
    @Test
    public void testConstructor() {
        StubContext ctx = new StubContext();
        ThenModelHandler handler = new ThenModelHandler(ctx);
        assertNotNull(handler);
        assertSame(ctx, handler.getContext());
    }

    /** -----------------------------------------------------------------
     *  2. Verify the static factory method returns a new instance of the
     *     handler class.
     *  ----------------------------------------------------------------- */
    @Test
    public void testMakeInstance() {
        StubContext ctx = new StubContext();
        ModelInterpretationContext mic = newMic();
        ModelHandlerBase handler = ThenModelHandler.makeInstance(ctx, mic);
        assertTrue(handler instanceof ThenModelHandler);
        assertSame(ctx, handler.getContext());
    }

    /** -----------------------------------------------------------------
     *  3. The handler must report {@link ThenModel} as the supported model.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetSupportedModelClass() {
        ThenModelHandler handler = new ThenModelHandler(new StubContext());
        assertEquals(ThenModel.class, handler.getSupportedModelClass());
    }

    /** -----------------------------------------------------------------
     *  4. When the model stack is empty, the handler must add an error,
     *     mark the {@code ThenModel} as skipped and return without further
     *     processing.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandle_EmptyModelStack() throws ModelHandlerException {
        ThenModelHandler handler = new ThenModelHandler(new StubContext());
        ModelInterpretationContext mic = newMic(); // empty stack
        ThenModel thenModel = new ThenModel();

        // pre‑condition
        assertTrue(mic.isModelStackEmpty());
        assertFalse(thenModel.isSkipped());

        handler.handle(mic, thenModel);

        // post‑condition
        assertTrue(thenModel.isSkipped());
        // No exception should be thrown; the error is logged via addError()
        // (we cannot inspect the StatusManager in this stub, but the state change is enough)
    }

    /** -----------------------------------------------------------------
     *  5. When the parent on the stack is **not** an {@link IfModel},
     *     the handler must add an error and mark the {@code ThenModel}
     *     as skipped.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandle_ParentNotIfModel() throws ModelHandlerException {
        ThenModelHandler handler = new ThenModelHandler(new StubContext());
        ModelInterpretationContext mic = newMic();

        // Push a generic Model (not an IfModel) as parent
        Model genericParent = new Model() {}; // anonymous concrete subclass
        mic.pushModel(genericParent);

        ThenModel thenModel = new ThenModel();

        handler.handle(mic, thenModel);

        assertTrue(thenModel.isSkipped());
    }

    /** -----------------------------------------------------------------
     *  6. When the parent is an {@link IfModel} but its branch state is
     *     **not** {@code IF_BRANCH}, the handler must deep‑mark the then‑model
     *     as skipped (i.e. the then‑model and all its children become skipped).
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandle_BranchStateNotIfBranch() throws ModelHandlerException {
        ThenModelHandler handler = new ThenModelHandler(new StubContext());
        ModelInterpretationContext mic = newMic();

        // Prepare an IfModel whose branch state is ELSE_BRANCH
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        // Create a ThenModel with a child model to verify deep skip
        ThenModel thenModel = new ThenModel();
        Model child = new Model() {}; // simple child
        thenModel.addSubModel(child);

        // Preconditions
        assertFalse(thenModel.isSkipped());
        assertFalse(child.isSkipped());

        handler.handle(mic, thenModel);

        // ThenModel and its child must be marked as skipped
        assertTrue(thenModel.isSkipped());
        assertTrue(child.isSkipped());
    }

    /** -----------------------------------------------------------------
     *  7. When the parent is an {@link IfModel} and the branch state **is**
     *     {@code IF_BRANCH}, the handler must leave the then‑model untouched.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandle_BranchStateIfBranch() throws ModelHandlerException {
        ThenModelHandler handler = new ThenModelHandler(new StubContext());
        ModelInterpretationContext mic = newMic();

        // Prepare an IfModel with IF_BRANCH state
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();

        // Preconditions
        assertFalse(thenModel.isSkipped());

        handler.handle(mic, thenModel);

        // No skipping should happen
        assertFalse(thenModel.isSkipped());
    }

    /** -----------------------------------------------------------------
     *  8. Verify that calling {@code handle} does **not** throw an exception
     *     for any of the valid scenarios exercised above.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandle_NoExceptionThrown() {
        ThenModelHandler handler = new ThenModelHandler(new StubContext());

        // Scenario 1: empty stack
        ModelInterpretationContext mic1 = newMic();
        ThenModel then1 = new ThenModel();
        try {
            handler.handle(mic1, then1);
        } catch (Exception e) {
            fail("Exception should not be thrown for empty stack scenario: " + e);
        }

        // Scenario 2: parent not IfModel
        ModelInterpretationContext mic2 = newMic();
        mic2.pushModel(new Model() {});
        ThenModel then2 = new ThenModel();
        try {
            handler.handle(mic2, then2);
        } catch (Exception e) {
            fail("Exception should not be thrown for non‑IfModel parent: " + e);
        }

        // Scenario 3: parent IfModel with ELSE_BRANCH
        ModelInterpretationContext mic3 = newMic();
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic3.pushModel(ifModel);
        ThenModel then3 = new ThenModel();
        try {
            handler.handle(mic3, then3);
        } catch (Exception e) {
            fail("Exception should not be thrown for ELSE_BRANCH state: " + e);
        }

        // Scenario 4: parent IfModel with IF_BRANCH
        ModelInterpretationContext mic4 = newMic();
        IfModel ifModel2 = new IfModel();
        ifModel2.setBranchState(BranchState.IF_BRANCH);
        mic4.pushModel(ifModel2);
        ThenModel then4 = new ThenModel();
        try {
            handler.handle(mic4, then4);
        } catch (Exception e) {
            fail("Exception should not be thrown for IF_BRANCH state: " + e);
        }
    }
}
