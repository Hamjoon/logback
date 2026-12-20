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
import ch.qos.logback.core.status.NopStatusManager;
import org.junit.Test;

import static org.junit.Assert.*;

public class ElseModelHandlerTest {

    /**
     * Minimal {@link Context} implementation required only for the constructor.
     * All methods return harmless defaults; the {@link StatusManager} is a
     * {@link NopStatusManager} which discards any status messages.
     */
    private static class DummyContext implements Context {
        private final StatusManager statusManager = new NopStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // -----------------------------------------------------------------
        // The remaining methods are not used by the code under test.
        // They are implemented only to satisfy the compiler.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return java.util.Collections.emptyMap(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /**
     * Subclass of {@link ElseModelHandler} that disables the {@code addError}
     * call (which would otherwise try to write to a {@link StatusManager}).
     * This allows us to instantiate the handler with a {@code null} context
     * for the tests that do not need status handling.
     */
    private static class TestElseModelHandler extends ElseModelHandler {
        TestElseModelHandler() {
            super(null);
        }

        @Override
        public void addError(String msg) {
            // suppress error logging – not needed for the assertions
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // suppress error logging – not needed for the assertions
        }
    }

    @Test
    public void testMakeInstanceReturnsHandler() {
        Context ctx = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase handler = ElseModelHandler.makeInstance(ctx, mic);
        assertNotNull(handler);
        assertTrue(handler instanceof ElseModelHandler);
    }

    @Test
    public void testHandleWhenParentIsNotIfModel() throws ModelHandlerException {
        // Set‑up a MIC with a generic Model as the current parent.
        ModelInterpretationContext mic = new ModelInterpretContextWithDummyContext();
        Model genericParent = new Model();   // plain Model, not an IfModel
        mic.pushModel(genericParent);

        ElseModel elseModel = new ElseModel();

        // Use the test handler that suppresses addError().
        TestElseModelHandler handler = new TestElseModelHandler();

        handler.handle(mic, elseModel);

        // The handler must have marked the ElseModel as skipped.
        assertTrue("ElseModel should be marked as skipped when parent is not IfModel",
                elseModel.isSkipped());
    }

    @Test
    public void testHandleWhenParentIfModelInElseBranch() throws ModelHandlerException {
        ModelInterpretationContext mic = new ModelInterpretContextWithDummyContext();

        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        TestElseModelHandler handler = new TestElseModelHandler();

        handler.handle(mic, elseModel);

        // In the correct ELSE_BRANCH case the ElseModel must remain un‑skipped.
        assertFalse("ElseModel should NOT be skipped when parent IfModel is in ELSE_BRANCH",
                elseModel.isSkipped());
    }

    @Test
    public void testHandleWhenParentIfModelNotElseBranch() throws ModelHandlerException {
        ModelInterpretationContext mic = new ModelInterpretContextWithDummyContext();

        IfModel ifModel = new IfModel();
        // Any state other than ELSE_BRANCH triggers deepMarkAsSkipped.
        ifModel.setBranchState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        TestElseModelHandler handler = new TestElseModelHandler();

        handler.handle(mic, elseModel);

        // The ElseModel should have been deep‑marked as skipped.
        assertTrue("ElseModel should be skipped when parent IfModel is NOT in ELSE_BRANCH",
                elseModel.isSkipped());
    }

    /**
     * Helper that creates a {@link ModelInterpretationContext} backed by a
     * {@link DummyContext}. This avoids the need to deal with the many
     * optional methods of {@link Context}.
     */
    private static class ModelInterpretContextWithDummyContext extends ModelInterpretationContext {
        ModelInterpretContextWithDummyContext() {
            super(new DummyContext());
        }
    }
}
