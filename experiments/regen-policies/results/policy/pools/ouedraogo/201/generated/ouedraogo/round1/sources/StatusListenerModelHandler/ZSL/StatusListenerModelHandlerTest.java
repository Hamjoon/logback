package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class StatusListenerModelHandlerTest {

    /* --------------------------------------------------------------------- */
    /* Helper implementations that mimic the Logback runtime environment       */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link StatusManager} implementation – only the {@code add} method is required. */
    private static class SimpleStatusManager implements StatusManager {
        private boolean lastAdded = false;

        @Override
        public boolean add(StatusListener listener) {
            lastAdded = true;
            return true;               // simulate “effectively added”
        }

        // the real interface contains many other methods – we provide no‑op stubs
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void add(Status status, int i, String s) {}
        @Override public void addError(String msg, int i) {}
        @Override public void addInfo(String msg, int i) {}
        @Override public void addWarn(String msg, int i) {}
        @Override public void add(Status status, int i, Throwable t) {}
        @Override public void add(Status status, Throwable t) {}
        @Override public void addInfo(String msg, Throwable t) {}
        @Override public void addWarn(String msg, Throwable t) {}
        @Override public void addError(String msg, Throwable t) {}
        @Override public void add(Status status, String s) {}
        @Override public void addError(String msg, String s) {}
        @Override public void addInfo(String msg, String s) {}
        @Override public void addWarn(String msg, String s) {}
        @Override public void add(Status status, String s, Throwable t) {}
        @Override public void addInfo(String msg, String s, Throwable t) {}
        @Override public void addWarn(String msg, String s, Throwable t) {}
        @Override public void addError(String msg, String s, Throwable t) {}
    }

    /** Minimal {@link Context} implementation – only {@link #getStatusManager()} is required. */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        // -----------------------------------------------------------------
        // All other methods are irrelevant for the tests – they return
        // harmless defaults or throw UnsupportedOperationException.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** A concrete {@link StatusListener} that also implements {@link LifeCycle} and {@link ContextAware}. */
    public static class TestStatusListener implements StatusListener, LifeCycle, ContextAware {
        private boolean started = false;
        private Context context;

        @Override public void addStatusEvent(Status status) {}

        // LifeCycle -------------------------------------------------------
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        // ContextAware ----------------------------------------------------
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** Subclass of the handler that records messages emitted via the ContextAwareBase methods. */
    private static class RecordingHandler extends StatusListenerModelHandler {
        String lastInfo;
        String lastWarn;
        String lastError;

        RecordingHandler(Context ctx) { super(ctx); }

        @Override public void addInfo(String msg) { lastInfo = msg; }
        @Override public void addWarn(String msg) { lastWarn = msg; }
        @Override public void addError(String msg) { lastError = msg; }
        @Override public void addError(String msg, Throwable ex) { lastError = msg + " : " + ex.getMessage(); }
    }

    /** Utility to create a {@link StatusListenerModel} and inject the class name via reflection. */
    private StatusListenerModel createModelWithClassName(String className) throws Exception {
        StatusListenerModel model = new StatusListenerModel();

        // The real Logback model exposes a public setter; if it is not present we fall back to reflection.
        try {
            java.lang.reflect.Method setter = model.getClass().getMethod("setClassName", String.class);
            setter.invoke(model, className);
        } catch (NoSuchMethodException e) {
            java.lang.reflect.Field f = model.getClass().getDeclaredField("className");
            f.setAccessible(true);
            f.set(model, className);
        }
        return model;
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHandleWithEmptyClassNameSetsError() throws Exception {
        SimpleContext ctx = new SimpleContext();
        RecordingHandler handler = new RecordingHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        StatusListenerModel model = createModelWithClassName(""); // empty name

        handler.handle(mic, model);

        // Verify that the handler recorded an error and entered error state.
        assertNotNull("Error message must be recorded", handler.lastError);
        assertTrue("Handler must be in error state", (Boolean) java.lang.reflect.Field.class
                .getDeclaredField("inError")
                .get(handler));
    }

    @Test
    public void testHandleAddsStatusListenerAndPushesOnStack() throws Exception {
        SimpleContext ctx = new SimpleContext();
        RecordingHandler handler = new RecordingHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        String fqcn = TestStatusListener.class.getName();
        StatusListenerModel model = createModelWithClassName(fqcn);

        handler.handle(mic, model);

        // The listener should be on top of the MIC stack.
        Object top = mic.peekObject();
        assertTrue("Top of stack must be the created listener", top instanceof TestStatusListener);

        // The handler must have recorded an info message.
        assertNotNull(handler.lastInfo);
        assertTrue(handler.lastInfo.contains(fqcn));
    }

    @Test
    public void testPostHandleStartsLifeCycleListener() throws Exception {
        SimpleContext ctx = new SimpleContext();
        RecordingHandler handler = new RecordingHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        String fqcn = TestStatusListener.class.getName();
        StatusListenerModel model = createModelWithClassName(fqcn);

        // Normal handling – listener is pushed.
        handler.handle(mic, model);
        // Post‑handle – should start the listener because it implements LifeCycle.
        handler.postHandle(mic, model);

        // Retrieve the listener (it has been popped) and verify it was started.
        TestStatusListener listener = (TestStatusListener) java.lang.reflect.Field.class
                .getDeclaredField("statusListener")
                .get(handler);
        assertTrue("Listener must have been started", listener.isStarted());

        // Stack must be empty after postHandle.
        assertTrue("Object stack must be empty after postHandle", mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleWhenNotLifeCycleDoesNotStart() throws Exception {
        // Listener that does **not** implement LifeCycle
        class NoLifeCycleListener implements StatusListener, ContextAware {
            @Override public void addStatusEvent(Status status) {}
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return null; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        }

        SimpleContext ctx = new SimpleContext();
        RecordingHandler handler = new RecordingHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        String fqcn = NoLifeCycleListener.class.getName();
        StatusListenerModel model = createModelWithClassName(fqcn);

        handler.handle(mic, model);
        handler.postHandle(mic, model);

        // The internal statusListener field should hold an instance of NoLifeCycleListener.
        Object internal = java.lang.reflect.Field.class
                .getDeclaredField("statusListener")
                .get(handler);
        assertTrue(internal instanceof NoLifeCycleListener);

        // No warning about stack mismatch must have been emitted.
        assertNull("No warning should be recorded", handler.lastWarn);
        // Stack must be empty.
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleWhenInErrorDoesNothing() throws Exception {
        SimpleContext ctx = new SimpleContext();
        RecordingHandler handler = new RecordingHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Force error state by handling a model with empty class name.
        StatusListenerModel errorModel = createModelWithClassName("");
        handler.handle(mic, errorModel);

        // Ensure error flag is true.
        assertTrue((Boolean) java.lang.reflect.Field.class
                .getDeclaredField("inError")
                .get(handler));

        // Push a dummy object onto the stack to detect unwanted pop.
        mic.pushObject(new Object());

        // Invoke postHandle – it must return early without touching the stack.
        handler.postHandle(mic, errorModel);
        assertEquals("Stack size must remain unchanged", 1, mic.getObjectStack().size());
        assertNull("No warning should be recorded", handler.lastWarn);
    }

    @Test
    public void testPostHandleWarnsWhenStackTopIsDifferent() throws Exception {
        SimpleContext ctx = new SimpleContext();
        RecordingHandler handler = new RecordingHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        String fqcn = TestStatusListener.class.getName();
        StatusListenerModel model = createModelWithClassName(fqcn);

        // Normal handling – pushes the correct listener.
        handler.handle(mic, model);
        // Replace the top of the stack with a different object.
        mic.popObject();
        mic.pushObject(new Object());

        // Post‑handle – should detect the mismatch and log a warning.
        handler.postHandle(mic, model);
        assertNotNull("A warning must have been recorded", handler.lastWarn);
        assertTrue(handler.lastWarn.contains("not the statusListener"));
        // The original listener must still be on the stack (it was not popped).
        assertFalse("Stack should still contain the original listener", mic.isObjectStackEmpty());
    }
}
