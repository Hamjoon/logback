package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ContextAwareBase;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link StatusListenerModelHandler}.
 * <p>
 * The tests use only the public API shown in the problem statement and
 * concrete helper classes defined inside the test file (no external mocking
 * frameworks).  All edge‑cases required by the specification are covered.
 */
public class StatusListenerModelHandlerTest {

    /* -------------------------------------------------------------
     * Helper classes that implement the required Logback interfaces
     * ------------------------------------------------------------- */

    /** Minimal {@link Context} implementation used by the tests. */
    static class SimpleContext implements Context {

        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        // -----------------------------------------------------------------
        // The remaining Context methods are not needed for the tests.
        // They simply throw {@link UnsupportedOperationException}.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simpleContext"; }
        @Override public void setName(String name) { throw new UnsupportedOperationException(); }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { throw new UnsupportedOperationException(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /** Minimal {@link StatusManager} that records added listeners. */
    static class SimpleStatusManager implements StatusManager {

        private boolean added = false;

        /** Returns {@code true} to indicate the listener was added. */
        public Boolean add(StatusListener listener) {
            added = true;
            return Boolean.TRUE;
        }

        public boolean wasAdded() {
            return added;
        }

        // The remaining methods are not required for the tests.
        @Override public void add(Status status) { }
        @Override public void add(Status status, int i) { }
        @Override public int getCount() { return 0; }
        @Override public java.util.List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public java.util.List<Status> getLevelFilteredStatusList(int level) { return Collections.emptyList(); }
        @Override public void addListener(StatusListener listener) { }
        @Override public void removeListener(StatusListener listener) { }
    }

    /** A {@link StatusListener} that also implements {@link LifeCycle} and {@link ContextAware}. */
    public static class TestStatusListener extends ContextAwareBase implements StatusListener, LifeCycle {

        private boolean started = false;

        @Override public void addStatusEvent(Status status) { /* no‑op */ }

        @Override public void start() { started = true; }

        @Override public void stop() { started = false; }

        @Override public boolean isStarted() { return started; }

        public boolean isStartedFlag() { return started; }
    }

    /** A {@link StatusListener} that does **not** implement {@link LifeCycle}. */
    public static class TestStatusListenerNoLifecycle extends ContextAwareBase implements StatusListener {
        @Override public void addStatusEvent(Status status) { /* no‑op */ }
    }

    /** Subclass of the handler that captures calls to {@code addWarn}. */
    static class WarnCapturingHandler extends StatusListenerModelHandler {

        String capturedWarnMessage = null;

        WarnCapturingHandler(Context context) {
            super(context);
        }

        @Override
        public void addWarn(String msg) {
            this.capturedWarnMessage = msg;
            // still delegate to super to keep normal behaviour (adds a Status)
            super.addWarn(msg);
        }
    }

    /* -------------------------------------------------------------
     * Utility methods for accessing package‑private fields via reflection
     * ------------------------------------------------------------- */

    private static boolean getInError(StatusListenerModelHandler handler) throws Exception {
        Field f = StatusListenerModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        return f.getBoolean(handler);
    }

    private static Boolean getEffectivelyAdded(StatusListenerModelHandler handler) throws Exception {
        Field f = StatusListenerModelHandler.class.getDeclaredField("effectivelyAdded");
        f.setAccessible(true);
        return (Boolean) f.get(handler);
    }

    private static StatusListener getStatusListener(StatusListenerModelHandler handler) throws Exception {
        Field f = StatusListenerModelHandler.class.getDeclaredField("statusListener");
        f.setAccessible(true);
        return (StatusListener) f.get(handler);
    }

    private static void setClassName(StatusListenerModel model, String className) throws Exception {
        // ComponentModel (super‑class of StatusListenerModel) stores the class name
        // in a private field called "className".  Use reflection to set it.
        Field f = model.getClass().getSuperclass().getDeclaredField("className");
        f.setAccessible(true);
        f.set(model, className);
    }

    /* -------------------------------------------------------------
     * Actual test cases
     * ------------------------------------------------------------- */

    @Test
    public void testMakeInstanceReturnsCorrectHandler() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(ctx, mic);
        assertTrue(handler instanceof StatusListenerModelHandler);
    }

    @Test
    public void testHandleWithEmptyClassNameSetsInError() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);

        StatusListenerModel model = new StatusListenerModel();
        setClassName(model, "   "); // empty / whitespace only

        handler.handle(mic, model);

        assertTrue("handler should be in error state", getInError(handler));
        assertTrue("object stack must stay empty after error", mic.isObjectStackEmpty());
    }

    @Test
    public void testHandleCreatesListenerAndPushesIt() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // add an import mapping so that the handler resolves the short name
        mic.addImport("testListener", TestStatusListener.class.getName());

        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        StatusListenerModel model = new StatusListenerModel();
        setClassName(model, "testListener");

        handler.handle(mic, model);

        // verify no error flag
        assertFalse(getInError(handler));

        // verify effectivelyAdded == true
        assertTrue(getEffectivelyAdded(handler));

        // the object on top of the stack must be the instantiated listener
        Object top = mic.peekObject();
        assertTrue(top instanceof TestStatusListener);
        assertSame(top, getStatusListener(handler));
    }

    @Test
    public void testPostHandleStartsLifeCycleAndPopsStack() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addImport("testListener", TestStatusListener.class.getName());

        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        StatusListenerModel model = new StatusListenerModel();
        setClassName(model, "testListener");

        // first handle – pushes the listener onto the stack
        handler.handle(mic, model);
        TestStatusListener listener = (TestStatusListener) mic.peekObject();

        // now postHandle – should start the lifecycle and pop the listener
        handler.postHandle(mic, model);

        assertTrue("listener.start() should have been invoked", listener.isStartedFlag());
        assertTrue("object stack must be empty after postHandle", mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleWarnsWhenStackMismatched() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addImport("testListener", TestStatusListener.class.getName());

        WarnCapturingHandler handler = new WarnCapturingHandler(ctx);
        StatusListenerModel model = new StatusListenerModel();
        setClassName(model, "testListener");

        // handle pushes the listener
        handler.handle(mic, model);
        TestStatusListener listener = (TestStatusListener) mic.peekObject();

        // push a dummy object afterwards – now the top of the stack is *not* the listener
        Object dummy = new Object();
        mic.pushObject(dummy);

        // invoke postHandle
        handler.postHandle(mic, model);

        // verify warning was recorded
        assertNotNull("handler should have captured a warning", handler.capturedWarnMessage);
        assertTrue(handler.capturedWarnMessage.contains("not the statusListener"));

        // the dummy object should still be on top of the stack
        assertSame("stack top must be the dummy object", dummy, mic.peekObject());

        // but the listener should still have been started
        assertTrue("listener.start() should still be invoked", listener.isStartedFlag());
    }

    @Test
    public void testPostHandleDoesNotStartWhenListenerIsNotLifeCycle() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addImport("noLifecycle", TestStatusListenerNoLifecycle.class.getName());

        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        StatusListenerModel model = new StatusListenerModel();
        setClassName(model, "noLifecycle");

        handler.handle(mic, model);
        // no LifeCycle → postHandle must not throw and must simply pop
        handler.postHandle(mic, model);
        assertTrue("object stack must be empty after postHandle", mic.isObjectStackEmpty());
    }

    @Test
    public void testHandleWithNonExistentClassThrowsModelHandlerException() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        StatusListenerModel model = new StatusListenerModel();
        setClassName(model, "non.existent.FooBar");

        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException because class cannot be loaded");
        } catch (ModelHandlerException e) {
            // expected – verify that the handler is now in error state
            assertTrue(getInError(handler));
        }
    }
}
