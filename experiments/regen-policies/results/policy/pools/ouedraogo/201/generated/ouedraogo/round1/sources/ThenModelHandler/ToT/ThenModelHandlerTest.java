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
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ThenModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>handling when the model stack is empty</li>
 *   <li>handling when the parent model is not an {@code IfModel}</li>
 *   <li>handling when the parent {@code IfModel} is in a non‑IF branch (ELSE or IN_ERROR)</li>
 *   <li>handling when the parent {@code IfModel} is in the IF branch</li>
 *   <li>verification that {@code deepMarkAsSkipped()} propagates the skip flag to sub‑models</li>
 * </ul>
 *
 * No external mocking frameworks are used; all objects are created through the
 * public constructors supplied by the library. A minimal {@code Context}
 * implementation is provided solely to satisfy the {@code ModelInterpretationContext}
 * constructor – the handler does not depend on any {@code Context} behaviour.
 */
public class ThenModelHandlerTest {

    /** Minimal {@code Context} implementation – all methods return harmless defaults. */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Helper to create a fresh handler with a dummy context. */
    private ThenModelHandler newHandler() {
        return new ThenModelHandler(new SimpleContext());
    }

    /** Helper to create a fresh ModelInterpretationContext with a dummy context. */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new SimpleContext());
    }

    /**
     * Scenario 1 – the model stack is empty.
     * Expected outcome: the {@code ThenModel} is marked as skipped and the handler returns early.
     */
    @Test
    public void testHandleWhenModelStackEmpty() throws Exception {
        ModelInterpretationContext mic = newMic();          // stack is empty
        ThenModel thenModel = new ThenModel();

        ThenModelHandler handler = newHandler();
        handler.handle(mic, thenModel);

        assertTrue("ThenModel should be marked as skipped when stack is empty", thenModel.isSkipped());
    }

    /**
     * Scenario 2 – the parent model exists but is not an {@code IfModel}.
     * Expected outcome: the {@code ThenModel} is marked as skipped (via {@code markAsSkipped}).
     */
    @Test
    public void testHandleWithNonIfParent() throws Exception {
        ModelInterpretationContext mic = newMic();
        Model genericParent = new Model();                 // a plain Model, not an IfModel
        mic.pushModel(genericParent);

        ThenModel thenModel = new ThenModel();

        ThenModelHandler handler = newHandler();
        handler.handle(mic, thenModel);

        assertTrue("ThenModel should be marked as skipped when parent is not an IfModel", thenModel.isSkipped());
    }

    /**
     * Scenario 3 – the parent is an {@code IfModel} but its branch state is NOT {@code IF_BRANCH}
     * (e.g., {@code ELSE_BRANCH} or {@code IN_ERROR}).
     * Expected outcome: the handler invokes {@code deepMarkAsSkipped()}, which marks the model
     * and all its children as skipped.
     */
    @Test
    public void testHandleWhenIfParentInElseBranch() throws Exception {
        ModelInterpretationContext mic = newMic();
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);   // not IF_BRANCH
        mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();

        // Add a child model to verify deep marking
        Model child = new Model();
        thenModel.addSubModel(child);

        ThenModelHandler handler = newHandler();
        handler.handle(mic, thenModel);

        assertTrue("ThenModel should be skipped when IF branch is not active", thenModel.isSkipped());
        assertTrue("Child model should also be skipped due to deepMarkAsSkipped()", child.isSkipped());
    }

    /**
     * Scenario 4 – the parent is an {@code IfModel} with branch state {@code IF_BRANCH}.
     * Expected outcome: the {@code ThenModel} remains active (not skipped) and its children
     * are untouched.
     */
    @Test
    public void testHandleWhenIfParentInIfBranch() throws Exception {
        ModelInterpretationContext mic = newMic();
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH);    // active IF branch
        mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();

        // Add a child model – it should stay unskipped
        Model child = new Model();
        thenModel.addSubModel(child);

        ThenModelHandler handler = newHandler();
        handler.handle(mic, thenModel);

        assertFalse("ThenModel should NOT be skipped when IF branch is active", thenModel.isSkipped());
        assertFalse("Child model should also remain unskipped", child.isSkipped());
    }

    /**
     * Additional sanity check – verify that the handler reports the correct supported model class.
     */
    @Test
    public void testSupportedModelClass() {
        ThenModelHandler handler = newHandler();
        assertEquals("Handler should support ThenModel class",
                ThenModel.class, handler.getSupportedModelClass());
    }
}
