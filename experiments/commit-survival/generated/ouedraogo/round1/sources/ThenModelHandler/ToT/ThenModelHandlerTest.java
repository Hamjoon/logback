package ch.qos.logback.core.model.processor.conditional;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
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

import java.util.Map;
import java.util.Properties;
import java.util.List;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ThenModelHandlerTest {

    /**
     * Very small stub implementation of {@link Context}. Only the methods that are
     * exercised by {@link ModelInterpretationContext} and {@link ThenModelHandler}
     * are given concrete (no‑op) implementations.
     */
    private static class StubContext implements Context {
        @Override public StatusManager getStatusManager() { return new StubStatusManager(); }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /**
     * Minimal {@link StatusManager} stub – it simply discards all statuses.
     */
    private static class StubStatusManager implements StatusManager {
        @Override public void add(Status status) { }
        @Override public void add(Status status, int i) { }
        @Override public List<Status> getCopyOfStatusList() { return null; }
        @Override public List<Status> getCopyOfStatusList(int i) { return null; }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void addInfo(Status status) { }
        @Override public void addWarn(Status status) { }
        @Override public void addError(Status status) { }
        @Override public void add(Status status, int i, String s) { }
    }

    /**
     * Helper that creates a fresh {@link ModelInterpretationContext} backed by the
     * stub context.
     */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new StubContext());
    }

    @Test
    public void testHandleWhenModelStackIsEmpty() throws Exception {
        ModelInterpretationContext mic = newMic(); // stack is empty
        ThenModel thenModel = new ThenModel();
        ThenModelHandler handler = new ThenModelHandler(new StubContext());

        handler.handle(mic, thenModel);

        assertTrue("ThenModel must be marked as skipped when the model stack is empty", thenModel.isSkipped());
    }

    @Test
    public void testHandleWhenParentIsNotIfModel() throws Exception {
        ModelInterpretationContext mic = newMic();
        // push a generic Model (not an IfModel) onto the stack
        Model genericParent = new Model();
        mic.pushModel(genericParent);

        ThenModel thenModel = new ThenModel();
        ThenModelHandler handler = new ThenModelHandler(new StubContext());

        handler.handle(mic, thenModel);

        assertTrue("ThenModel must be marked as skipped when parent is not an IfModel", thenModel.isSkipped());
    }

    @Test
    public void testHandleWhenIfModelBranchStateIsElse() throws Exception {
        ModelInterpretationContext mic = newMic();
        IfModel ifModel = new IfModel();
        // simulate an ELSE branch – not IF_BRANCH
        ifModel.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();
        ThenModelHandler handler = new ThenModelHandler(new StubContext());

        handler.handle(mic, thenModel);

        // deepMarkAsSkipped also results in isSkipped() == true
        assertTrue("ThenModel must be deep‑marked as skipped when IfModel is not in IF_BRANCH", thenModel.isSkipped());
    }

    @Test
    public void testHandleWhenIfModelBranchStateIsIf() throws Exception {
        ModelInterpretationContext mic = newMic();
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(IfModel.BranchState.IF_BRANCH);
        mic.pushModel(ifModel);

        ThenModel thenModel = new ThenModel();
        ThenModelHandler handler = new ThenModelHandler(new StubContext());

        handler.handle(mic, thenModel);

        assertFalse("ThenModel must NOT be skipped when IfModel is in IF_BRANCH", thenModel.isSkipped());
    }

    @Test
    public void testMakeInstanceFactoryMethod() {
        StubContext ctx = new StubContext();
        ModelHandlerBase handler = ThenModelHandler.makeInstance(ctx, new ModelInterpretationContext(ctx));
        assertNotNull("Factory method makeInstance must return a non‑null handler", handler);
        assertTrue("Factory method must return an instance of ThenModelHandler",
                handler instanceof ThenModelHandler);
    }
}
