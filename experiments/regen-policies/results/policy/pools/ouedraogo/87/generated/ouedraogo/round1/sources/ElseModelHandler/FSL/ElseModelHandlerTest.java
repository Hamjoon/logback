package ch.qos.logback.core.model.processor.conditional;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class ElseModelHandlerTest {

    /**
     * Minimal {@link Context} implementation used only for the purpose of these tests.
     * All methods return harmless defaults – the handler does not rely on any
     * specific {@link Context} behaviour.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    @Test
    public void testMakeInstance() {
        Context ctx = new SimpleContext();
        ModelHandlerBase handler = ElseModelHandler.makeInstance(ctx, new ModelInterpretationContext(ctx));
        assertNotNull(handler);
        assertTrue(handler instanceof ElseModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        Context ctx = new SimpleContext();
        ElseModelHandler handler = new ElseModelHandler(ctx);
        assertEquals(ElseModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleWhenParentIsNotIfModel() throws ModelHandlerException {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // push a generic Model (not an IfModel) as the parent
        Model genericParent = new Model();
        mic.pushModel(genericParent);

        ElseModel elseModel = new ElseModel();
        ElseModelHandler handler = new ElseModelHandler(ctx);

        handler.handle(mic, elseModel);

        // The handler should have marked the else model as skipped
        assertTrue("ElseModel should be marked as skipped when parent is not IfModel", elseModel.isSkipped());
        // The parent on the stack must remain unchanged
        assertSame(genericParent, mic.peekModel());
    }

    @Test
    public void testHandleWhenParentIfModelElseBranch() throws ModelHandlerException {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();
        ElseModelHandler handler = new ElseModelHandler(ctx);

        handler.handle(mic, elseModel);

        // In the ELSE_BRANCH case the else model must NOT be skipped
        assertFalse("ElseModel must remain unskipped when IfModel is in ELSE_BRANCH", elseModel.isSkipped());
    }

    @Test
    public void testHandleWhenParentIfModelNonElseBranch() throws ModelHandlerException {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // IF_BRANCH case – the else block must be deep‑skipped
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        // add a sub‑model to verify deepMarkAsSkipped propagates
        Model subModel = new Model();
        elseModel.addSubModel(subModel);

        ElseModelHandler handler = new ElseModelHandler(ctx);
        handler.handle(mic, elseModel);

        // The else model itself should be skipped
        assertTrue("ElseModel must be skipped when parent IfModel is NOT in ELSE_BRANCH", elseModel.isSkipped());
        // The sub‑model must also be skipped because deepMarkAsSkipped was invoked
        assertTrue("Sub‑model must be skipped as a result of deepMarkAsSkipped", subModel.isSkipped());
    }

    @Test
    public void testHandleWhenParentIfModelInErrorState() throws ModelHandlerException {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // IN_ERROR case – behaviour is identical to non‑ELSE_BRANCH
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(BranchState.IN_ERROR);
        mic.pushModel(ifModel);

        ElseModel elseModel = new ElseModel();

        ElseModelHandler handler = new ElseModelHandler(ctx);
        handler.handle(mic, elseModel);

        assertTrue("ElseModel must be skipped when parent IfModel is IN_ERROR", elseModel.isSkipped());
    }
}
