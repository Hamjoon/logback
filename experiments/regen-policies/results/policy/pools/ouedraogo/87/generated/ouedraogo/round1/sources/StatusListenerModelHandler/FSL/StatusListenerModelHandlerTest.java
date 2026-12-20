package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class StatusListenerModelHandlerTest {

    /**
     * Minimal {@link Context} implementation used for the tests.
     * It supplies a {@link TestStatusManager} that records added listeners
     * and status messages.
     */
    static class TestContext implements Context {

        private final TestStatusManager statusManager = new TestStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "testContext";

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        @Override public String getName() { return name; }

        @Override public void setName(String name) { this.name = name; }

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }

        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }

        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }

        @Override public void register(LifeCycle component) { /* no‑op */ }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }

        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /**
     * Simple {@link StatusManager} that records the listeners added
     * and the {@link Status} objects received via {@code addStatus}.
     */
    static class TestStatusManager implements StatusManager {

        private final List<StatusListener> addedListeners = new ArrayList<>();
        private final List<Status> recordedStatuses = new ArrayList<>();

        @Override
        public boolean add(StatusListener listener) {
            addedListeners.add(listener);
            // the real implementation returns true when the listener is effectively added
            return true;
        }

        @Override
        public void add(Status status) {
            recordedStatuses.add(status);
        }

        public List<StatusListener> getAddedListeners() {
            return addedListeners;
        }

        public List<Status> getRecordedStatuses() {
            return recordedStatuses;
        }
    }

    /**
     * A concrete {@link StatusListener} that also implements {@link LifeCycle}
     * and {@link ContextAware}. It records whether {@code start()} has been called.
     */
    static class TestStatusListener extends ContextAwareBase implements StatusListener, LifeCycle {

        private boolean started = false;

        @Override public void addStatusEvent(Status status) { /* no‑op */ }

        @Override public void start() { started = true; }

        @Override public void stop() { /* no‑op */ }

        @Override public boolean isStarted() { return started; }

        public boolean isStartedFlag() { return started; }
    }

    /**
     * Subclass of {@link StatusListenerModel} that lets us inject the
     * class name that the handler will try to instantiate.
     */
    static class DummyStatusListenerModel extends StatusListenerModel {
        private final String className;

        DummyStatusListenerModel(String className) {
            this.className = className;
        }

        public String getClassName() {
            return className;
        }
    }

    /** --------------------------------------------------------------------- **/
    /** 1. Successful handling – the listener is instantiated and pushed on the stack */
    @Test
    public void testHandleAddsListenerSuccessfully() throws Exception {
        TestContext context = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        StatusListenerModelHandler handler = new StatusListenerModelHandler(context);

        DummyStatusListenerModel model = new DummyStatusListenerModel(TestStatusListener.class.getName());

        handler.handle(mic, model);

        // the handler should have stored the listener instance
        assertNotNull("statusListener should be set", handler.statusListener);
        assertTrue("statusListener must be instance of TestStatusListener",
                handler.statusListener instanceof TestStatusListener);

        // effectivelyAdded must be true (OptionHelper returns true from our TestStatusManager)
        assertTrue("effectivelyAdded flag should be true", handler.isEffectivelyAdded());

        // the listener must be on top of the MIC object stack
        assertSame("top of object stack must be the newly created listener",
                handler.statusListener, mic.peekObject());
    }

    /** --------------------------------------------------------------------- **/
    /** 2. postHandle starts the listener when it implements LifeCycle */
    @Test
    public void testPostHandleStartsLifeCycle() throws Exception {
        TestContext context = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        StatusListenerModelHandler handler = new StatusListenerModelHandler(context);

        DummyStatusListenerModel model = new DummyStatusListenerModel(TestStatusListener.class.getName());

        // handle – pushes the listener onto the stack
        handler.handle(mic, model);
        TestStatusListener listener = (TestStatusListener) handler.statusListener;
        assertFalse("listener must not be started before postHandle", listener.isStartedFlag());

        // postHandle – should start the listener and pop it from the stack
        handler.postHandle(mic, model);

        assertTrue("listener should have been started", listener.isStartedFlag());
        assertTrue("object stack must be empty after successful postHandle", mic.isObjectStackEmpty());
    }

    /** --------------------------------------------------------------------- **/
    /** 3. postHandle emits a warning when the object on the stack is not the listener */
    @Test
    public void testPostHandleWarnsOnStackMismatch() throws Exception {
        TestContext context = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        StatusListenerModelHandler handler = new StatusListenerModelHandler(context);

        DummyStatusListenerModel model = new DummyStatusListenerModel(TestStatusListener.class.getName());

        // Normal handling – pushes the listener
        handler.handle(mic, model);

        // Push a different object on top to create a mismatch
        Object foreignObject = new Object();
        mic.pushObject(foreignObject);
        assertSame("top of stack should now be foreignObject", foreignObject, mic.peekObject());

        // invoke postHandle – should emit a warning and NOT pop the foreign object
        handler.postHandle(mic, model);

        // Verify that a warning status was recorded
        List<Status> statuses = ((TestStatusManager) context.getStatusManager()).getRecordedStatuses();
        assertFalse("a warning status should have been recorded", statuses.isEmpty());

        boolean containsExpectedText = statuses.stream()
                .anyMatch(s -> s.getMessage().contains("The object at the of the stack is not the statusListener"));
        assertTrue("warning message should contain the expected text", containsExpectedText);

        // The foreign object must still be on the stack
        assertSame("foreign object should remain on stack after warning", foreignObject, mic.peekObject());
    }

    /** --------------------------------------------------------------------- **/
    /** 4. Empty class name triggers an error and prevents further processing */
    @Test
    public void testHandleEmptyClassNameSetsErrorFlag() throws Exception {
        TestContext context = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        StatusListenerModelHandler handler = new StatusListenerModelHandler(context);

        DummyStatusListenerModel model = new DummyStatusListenerModel("");

        handler.handle(mic, model);

        assertTrue("inError flag must be true for empty class name", handler.inError);
        assertNull("statusListener must remain null", handler.statusListener);
        assertNull("effectivelyAdded must remain null", handler.effectivelyAdded);
        assertTrue("object stack must stay empty", mic.isObjectStackEmpty());

        // a corresponding error status should have been recorded
        List<Status> statuses = ((TestStatusManager) context.getStatusManager()).getRecordedStatuses();
        assertFalse("error status should have been recorded", statuses.isEmpty());

        boolean containsError = statuses.stream()
                .anyMatch(s -> s.getMessage().contains("Empty class name for StatusListener"));
        assertTrue("error message should mention empty class name", containsError);
    }

    /** --------------------------------------------------------------------- **/
    /** 5. Invalid class name results in a ModelHandlerException and sets the error flag */
    @Test
    public void testHandleInvalidClassNameThrowsException() {
        TestContext context = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        StatusListenerModelHandler handler = new StatusListenerModelHandler(context);

        DummyStatusListenerModel model = new DummyStatusListenerModel("non.existent.FooBar");

        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException to be thrown for an unknown class");
        } catch (ModelHandlerException e) {
            // expected path
        }

        assertTrue("inError flag must be true after exception", handler.inError);
        assertNull("statusListener must be null after failure", handler.statusListener);
        assertNull("effectivelyAdded must be null after failure", handler.effectivelyAdded);

        // an error status should have been recorded
        List<Status> statuses = ((TestStatusManager) context.getStatusManager()).getRecordedStatuses();
        assertFalse("error status should have been recorded", statuses.isEmpty());

        boolean containsError = statuses.stream()
                .anyMatch(s -> s.getMessage().contains("Could not create an StatusListener"));
        assertTrue("error message should mention creation failure", containsError);
    }

    /** --------------------------------------------------------------------- **/
    /** Helper to expose the private {@code isEffectivelyAdded()} for assertions */
    private static class ExposedHandler extends StatusListenerModelHandler {
        ExposedHandler(Context ctx) { super(ctx); }
        boolean isEffectivelyAdded() { return super.isEffectivelyAdded(); }
    }
}
