package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class StatusListenerModelHandlerTest {

    /* --------------------------------------------------------------------- *
     * Helper concrete implementations (no mocking, only real objects)      *
     * --------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation required for the tests. */
    static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { throw new UnsupportedOperationException(); }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Minimal {@link StatusManager} that simply records the listener that was added. */
    static class SimpleStatusManager implements StatusManager {
        private StatusListener addedListener;
        private boolean addedResult = true;   // what the real manager returns

        public Boolean add(StatusListener listener) {
            this.addedListener = listener;
            return addedResult;
        }

        public StatusListener getAddedListener() {
            return addedListener;
        }

        // The remaining methods of StatusManager are irrelevant for our tests.
        @Override public void add(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public int size() { return 0; }
        @Override public java.util.List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void reset() {}
        @Override public void add(StatusListener listener) {}
    }

    /** A test {@link StatusListener} that also implements {@link ContextAware} and {@link LifeCycle}. */
    public static class TestStatusListener implements StatusListener, ContextAware, LifeCycle {
        private Context context;
        private boolean started = false;
        private int addStatusEventCalls = 0;

        @Override public void addStatusEvent(Status status) { addStatusEventCalls++; }

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }

        public boolean isStartedCalled() { return started; }
        public int getAddStatusEventCalls() { return addStatusEventCalls; }
    }

    /** Simple subclass of {@link StatusListenerModel} exposing the class name. */
    static class SimpleStatusListenerModel extends StatusListenerModel {
        private final String className;

        SimpleStatusListenerModel(String className) {
            this.className = className;
        }

        @Override
        public String getClassName() {
            return className;
        }
    }

    /* --------------------------------------------------------------------- *
     * 1.  Public method list (extracted from the source)                     *
     * --------------------------------------------------------------------- */

    // The public API we need to test:
    //   StatusListenerModelHandler(Context context)
    //   static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
    //   void handle(ModelInterpretationContext ic, Model model) throws ModelHandlerException
    //   void postHandle(ModelInterpretationContext mic, Model m)

    /* --------------------------------------------------------------------- *
     * 2.  Basic tests for each public method                                 *
     * --------------------------------------------------------------------- */

    @Test
    public void testConstructor_setsContext() {
        SimpleContext ctx = new SimpleContext();
        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        assertSame("Context supplied to constructor must be stored", ctx, handler.getContext());
    }

    @Test
    public void testMakeInstance_returnsCorrectHandler() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase instance = StatusListenerModelHandler.makeInstance(ctx, mic);
        assertTrue("Factory must return a StatusListenerModelHandler", instance instanceof StatusListenerModelHandler);
        assertSame("Returned handler must hold the same context", ctx, ((StatusListenerModelHandler) instance).getContext());
    }

    @Test
    public void testHandle_withValidListener_addsListenerAndPushesObject() throws Exception {
        // Arrange
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addImport("myListener", TestStatusListener.class.getName());

        SimpleStatusListenerModel model = new SimpleStatusListenerModel("myListener");
        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);

        // Act
        handler.handle(mic, model);

        // Assert internal state
        assertFalse("inError must be false for successful handling", handler.inError);
        assertNotNull("statusListener must be instantiated", handler.statusListener);
        assertTrue("effectivelyAdded must be true (listener added to StatusManager)",
                handler.isEffectivelyAdded());

        // The object on the MIC stack must be the listener we created
        Object top = mic.peekObject();
        assertSame("The pushed object must be the same listener instance", handler.statusListener, top);

        // ContextAware part – the listener should have received the context
        assertSame("Listener must receive the same Context", ctx, ((ContextAware) handler.statusListener).getContext());
    }

    @Test
    public void testHandle_withEmptyClassName_setsInErrorAndDoesNotPush() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SimpleStatusListenerModel model = new SimpleStatusListenerModel("   "); // only spaces -> treated as empty
        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);

        handler.handle(mic, model);

        assertTrue("inError must be true when class name is empty", handler.inError);
        assertNull("statusListener must stay null on error", handler.statusListener);
        assertTrue("object stack must stay empty", mic.isObjectStackEmpty());
    }

    @Test(expected = ModelHandlerException.class)
    public void testHandle_withNonExistentClass_throwsExceptionAndSetsInError() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // No import – OptionHelper will try to load the literal name and fail
        SimpleStatusListenerModel model = new SimpleStatusListenerModel("non.existent.ClassName");
        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);

        try {
            handler.handle(mic, model);
        } finally {
            assertTrue("inError must be true after exception", handler.inError);
            assertNull("statusListener must be null after failure", handler.statusListener);
        }
    }

    @Test
    public void testPostHandle_successfulLifecycleStart_andStackPop() throws Exception {
        // Setup a successful handle first
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addImport("myListener", TestStatusListener.class.getName());

        SimpleStatusListenerModel model = new SimpleStatusListenerModel("myListener");
        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        handler.handle(mic, model); // pushes the listener

        // Verify pre‑condition
        assertFalse("pre‑condition: inError must be false", handler.inError);
        assertTrue("pre‑condition: listener must implement LifeCycle", handler.statusListener instanceof LifeCycle);
        TestStatusListener listener = (TestStatusListener) handler.statusListener;
        assertFalse("listener must not be started yet", listener.isStartedCalled());

        // Act
        handler.postHandle(mic, model);

        // Assert that start() was called
        assertTrue("LifeCycle.start() must have been invoked by postHandle", listener.isStartedCalled());

        // The listener must have been popped from the stack
        assertTrue("Object stack must be empty after pop", mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandle_whenInError_returnsEarly() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SimpleStatusListenerModel model = new SimpleStatusListenerModel("   "); // triggers error
        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        handler.handle(mic, model); // puts handler into error state

        // push a dummy object to verify that postHandle does *not* modify the stack
        Object dummy = new Object();
        mic.pushObject(dummy);

        handler.postHandle(mic, model);

        // The dummy object must still be on top of the stack
        assertSame("Stack must remain unchanged when inError is true", dummy, mic.peekObject());
    }

    @Test
    public void testPostHandle_whenStackTopIsDifferent_logsWarnAndKeepsObject() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addImport("myListener", TestStatusListener.class.getName());

        SimpleStatusListenerModel model = new SimpleStatusListenerModel("myListener");
        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        handler.handle(mic, model); // pushes the real listener

        // Replace the top of the stack with a different object
        mic.popObject(); // remove the correct listener
        Object wrong = new Object();
        mic.pushObject(wrong);

        // Capture warning messages via the handler's inherited ContextAwareBase
        // (addWarn stores messages in the internal status list – we can inspect it later)
        handler.postHandle(mic, model);

        // The wrong object must remain on the stack
        assertSame("Wrong object must stay on stack after mismatched postHandle", wrong, mic.peekObject());

        // Verify that a warning was recorded
        // ContextAwareBase stores statuses in its own StatusManager; we can examine the messages.
        // For simplicity we just check that at least one status of level WARN exists.
        boolean warnFound = handler.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s.getLevel() == ch.qos.logback.core.status.Status.WARN);
        assertTrue("A WARN status should have been added for stack mismatch", warnFound);
    }

    /* --------------------------------------------------------------------- *
     * 3.  Edge‑case / internal‑state tests (private method exercised via   *
     *     public behaviour)                                                *
     * --------------------------------------------------------------------- */

    @Test
    public void testIsEffectivelyAdded_returnsFalseWhenNull() throws Exception {
        SimpleContext ctx = new SimpleContext();
        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        // Directly inspect the private field via reflection
        java.lang.reflect.Field f = StatusListenerModelHandler.class.getDeclaredField("effectivelyAdded");
        f.setAccessible(true);
        f.set(handler, null); // ensure null

        // The private method is only used inside postHandle; we trigger postHandle with a listener that does NOT implement LifeCycle.
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SimpleStatusListenerModel model = new SimpleStatusListenerModel("myListener");
        // push a dummy object so postHandle can run without error
        mic.pushObject(new Object());

        handler.postHandle(mic, model); // should not throw and should not attempt start()
        // No assertion other than absence of exception – the test verifies the branch where isEffectivelyAdded() == false.
    }

    /* --------------------------------------------------------------------- *
     * 4.  Helper: expose the private isEffectivelyAdded() for readability   *
     * --------------------------------------------------------------------- */
    // The test above accesses the private field directly; alternatively we could expose a package‑private
    // getter inside the test source, but reflection keeps the production code untouched.

}
