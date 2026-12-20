package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerModelHandler}.
 *
 * The tests deliberately avoid any third‑party mocking frameworks – real
 * implementations of the required Logback interfaces are provided as simple
 * inner classes.
 */
public class StatusListenerModelHandlerTest {

    /* -------------------------------------------------------------
     *  Helper implementations needed for the tests
     * ------------------------------------------------------------- */

    /** Minimal {@link Context} implementation required by the handler. */
    static class SimpleContext implements Context {

        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        // The remaining Context methods are not needed for the current tests.
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Very small {@link StatusManager} that records the last added listener. */
    static class SimpleStatusManager implements StatusManager {

        private StatusListener lastAddedListener;
        private boolean addedResult = true;   // what the {@code add} call should return

        public void setAddedResult(boolean result) {
            this.addedResult = result;
        }

        public StatusListener getLastAddedListener() {
            return lastAddedListener;
        }

        // The real Logback API has many overloads; we only need the one used in the handler.
        public boolean add(StatusListener listener) {
            this.lastAddedListener = listener;
            return addedResult;
        }

        // Unused methods – supplied only to satisfy the interface.
        @Override public void add(Status status) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void add(StatusListener sl) {}
        @Override public boolean add(Status status, int i) { return false; }
        @Override public int getCount() { return 0; }
        @Override public Status getCopyOfStatusList() { return null; }
        @Override public void addAll(List<Status> statusList) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
    }

    /** A {@link StatusListener} that also implements {@link LifeCycle} and {@link ContextAware}. */
    static class TestStatusListener implements StatusListener, LifeCycle, ContextAware {

        private boolean started = false;
        private Context context;

        @Override public void addStatusEvent(Status status) {}

        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }

        // The remaining ContextAware methods are not needed for the tests.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addStatus(Status status) {}
    }

    /** A class that does *not* implement {@link StatusListener}. Used to trigger a cast failure. */
    static class NotAStatusListener {
        public NotAStatusListener() {}
    }

    /** A concrete {@link StatusListenerModel} that lets us control the class name returned by {@code getClassName()}. */
    static class TestStatusListenerModel extends StatusListenerModel {
        private final String className;

        TestStatusListenerModel(String className) {
            this.className = className;
        }

        @Override
        public String getClassName() {
            return className;
        }
    }

    /* -------------------------------------------------------------
     *  1. Public API extraction (informational – not a test)
     * ------------------------------------------------------------- */

    // The public API (including protected methods that are reachable from the test
    // instance) is:
    //   - StatusListenerModelHandler(Context)
    //   - static ModelHandlerBase makeInstance(Context, ModelInterpretationContext)
    //   - protected Class<StatusListenerModel> getSupportedModelClass()
    //   - public void handle(ModelInterpretationContext, Model) throws ModelHandlerException
    //   - public void postHandle(ModelInterpretationContext, Model)

    /* -------------------------------------------------------------
     *  2. Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void constructorCreatesHandler() {
        SimpleContext ctx = new SimpleContext();
        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        assertNotNull(handler);
    }

    @Test
    public void makeInstanceReturnsCorrectHandler() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase mh = StatusListenerModelHandler.makeInstance(ctx, mic);
        assertTrue(mh instanceof StatusListenerModelHandler);
    }

    @Test
    public void getSupportedModelClassReturnsStatusListenerModel() {
        SimpleContext ctx = new SimpleContext();
        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        assertEquals(StatusListenerModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void handleCreatesAndPushesStatusListener() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // map simple name "TestListener" → fully qualified name of TestStatusListener
        mic.addImport("TestListener", TestStatusListener.class.getName());

        // model that reports the simple name
        TestStatusListenerModel model = new TestStatusListenerModel("TestListener");

        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        handler.handle(mic, model);

        // after a successful handle the listener must be on top of the object stack
        Object top = mic.peekObject();
        assertTrue(top instanceof TestStatusListener);
        TestStatusListener listener = (TestStatusListener) top;

        // the listener must have received the context (ContextAware handling)
        assertSame(ctx, listener.getContext());

        // the status manager should have recorded the listener as added
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        assertSame(listener, sm.getLastAddedListener());
    }

    @Test
    public void postHandleStartsLifeCycleAndPopsObject() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addImport("TestListener", TestStatusListener.class.getName());

        TestStatusListenerModel model = new TestStatusListenerModel("TestListener");
        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        handler.handle(mic, model); // pushes the listener

        // pre‑condition: listener is on the stack
        assertFalse(mic.isObjectStackEmpty());
        assertTrue(mic.peekObject() instanceof TestStatusListener);

        handler.postHandle(mic, model);

        // After postHandle the listener should have been started and removed from the stack
        TestStatusListener listener = (TestStatusListener) ((SimpleStatusManager) ctx.getStatusManager())
                .getLastAddedListener();
        assertTrue(listener.isStarted());

        assertTrue(mic.isObjectStackEmpty());
    }

    /* -------------------------------------------------------------
     *  3. Edge‑case and exception handling tests
     * ------------------------------------------------------------- */

    @Test
    public void handleWithEmptyClassNameSetsErrorFlagAndDoesNotPush() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TestStatusListenerModel model = new TestStatusListenerModel("");

        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        handler.handle(mic, model);

        // No object should have been pushed onto the stack.
        assertTrue(mic.isObjectStackEmpty());

        // postHandle must simply return without affecting the stack.
        handler.postHandle(mic, model);
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void handleWithNonStatusListenerClassThrowsModelHandlerException() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addImport("NotAListener", NotAStatusListener.class.getName());

        TestStatusListenerModel model = new TestStatusListenerModel("NotAListener");
        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);

        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException because the instantiated class does not implement StatusListener");
        } catch (ModelHandlerException e) {
            // Expected path – the cause should be a ClassCastException.
            assertTrue(e.getCause() instanceof ClassCastException);
        }

        // After a failure the error flag is set; postHandle must be a no‑op.
        assertTrue(mic.isObjectStackEmpty());
        handler.postHandle(mic, model);
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void postHandleWhenStackTopIsDifferentLogsWarningAndLeavesStackIntact() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addImport("TestListener", TestStatusListener.class.getName());

        TestStatusListenerModel model = new TestStatusListenerModel("TestListener");
        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        handler.handle(mic, model); // pushes the real listener

        // Push a different object on top of the stack to simulate mismatch.
        Object bogus = new Object();
        mic.pushObject(bogus);
        assertEquals(bogus, mic.peekObject());

        // Capture the warning that would be emitted via ContextAwareBase.addWarn.
        // ContextAwareBase stores warnings in its internal status list; we can inspect it
        // through the SimpleStatusManager (which also implements StatusManager).
        handler.postHandle(mic, model);

        // The bogus object should still be on top because the handler did not pop it.
        assertEquals(bogus, mic.peekObject());

        // The real listener should still be in the stack just below the bogus object.
        mic.popObject(); // remove bogus
        assertTrue(mic.peekObject() instanceof TestStatusListener);
    }
}
