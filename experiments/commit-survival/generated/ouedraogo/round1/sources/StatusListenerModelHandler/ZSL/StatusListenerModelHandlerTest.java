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
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerModelHandler}.
 *
 * <p>
 * The test creates lightweight concrete implementations of the Logback
 * interfaces (Context, StatusManager, etc.) because the instructions forbid the
 * use of mocks for library classes.  A small subclass of {@link
 * StatusListenerModelHandler} is used to expose internal state and to capture
 * the messages produced by {@code addInfo}/{@code addWarn}/{@code addError}.
 * </p>
 */
public class StatusListenerModelHandlerTest {

    /* --------------------------------------------------------------------- */
    /* Helper concrete implementations of Logback interfaces                */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link StatusManager} that records added listeners. */
    static class SimpleStatusManager implements StatusManager {
        final List<StatusListener> addedListeners = new ArrayList<>();

        @Override
        public boolean add(StatusListener listener) {
            addedListeners.add(listener);
            // For the purpose of the test we always return true (i.e. effectively added)
            return true;
        }

        // The remaining methods of StatusManager are not used by the handler.
        @Override public void add(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public int getCount() { return addedListeners.size(); }
        @Override public List<Status> getCopyOfStatusList(String filter) { return Collections.emptyList(); }
    }

    /** Minimal {@link Context} implementation. Only the methods used by the
     *  handler are provided. */
    static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link StatusListener} implementation that also implements
     *  {@link LifeCycle} and {@link ContextAware} so that all code paths are
     *  exercised. */
    public static class TestStatusListener implements StatusListener, LifeCycle, ContextAware {
        private boolean started = false;
        private Context context;

        @Override public void addStatusEvent(Status status) {}

        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** A {@link StatusListener} whose constructor deliberately throws an
     *  exception – used to test the error‑handling path in {@code handle}. */
    public static class BadStatusListener implements StatusListener {
        public BadStatusListener() {
            throw new RuntimeException("construction failure");
        }
        @Override public void addStatusEvent(Status status) {}
    }

    /** Minimal concrete {@link StatusListenerModel} that allows us to set the
     *  class name used by the handler. */
    static class TestStatusListenerModel extends StatusListenerModel {
        private String className;

        TestStatusListenerModel(String className) {
            this.className = className;
        }

        public String getClassName() {
            return className;
        }
    }

    /** Subclass of {@link StatusListenerModelHandler} that exposes internal
     *  state and captures messages emitted via the {@code add*} methods. */
    static class ExposedHandler extends StatusListenerModelHandler {
        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        ExposedHandler(Context context) {
            super(context);
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
            infos.add(msg + " :: " + ex.getMessage());
        }

        @Override
        public void addWarn(String msg) {
            warns.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warns.add(msg + " :: " + ex.getMessage());
        }

        @Override
        public void addError(String msg) {
            errors.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg + " :: " + ex.getMessage());
        }

        // getters for the private fields of the super‑class
        boolean isInError() { return inError; }
        Boolean getEffectivelyAdded() { return effectivelyAdded; }
        StatusListener getStatusListener() { return statusListener; }
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                          */
    /* --------------------------------------------------------------------- */

    /** Verify that an empty class name causes the handler to record an error
     *  and set the {@code inError} flag. */
    @Test
    public void testHandleEmptyClassName() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        ExposedHandler handler = new ExposedHandler(context);

        TestStatusListenerModel model = new TestStatusListenerModel("");

        handler.handle(mic, model);

        assertTrue("Handler should be in error state for empty class name", handler.isInError());
        assertTrue("No status listener should have been created", handler.getStatusListener() == null);
        assertTrue("Error message must have been recorded", handler.errors.stream()
                .anyMatch(msg -> msg.contains("Empty class name")));
    }

    /** Successful handling: the listener is instantiated, added to the status
     *  manager, pushed on the MIC stack and started during {@code postHandle}. */
    @Test
    public void testHandleSuccessAndPostHandle() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        ExposedHandler handler = new ExposedHandler(context);

        // Register import: short name -> fully qualified name
        String shortName = "myListener";
        mic.addImport(shortName, TestStatusListener.class.getName());

        TestStatusListenerModel model = new TestStatusListenerModel(shortName);

        // ---- handle -------------------------------------------------------
        handler.handle(mic, model);

        // Verify internal state after handle()
        assertFalse("Handler must not be in error state", handler.isInError());
        assertNotNull("StatusListener must have been instantiated", handler.getStatusListener());
        assertTrue("effectivelyAdded should be true", Boolean.TRUE.equals(handler.getEffectivelyAdded()));

        // The listener should be on top of the MIC object stack
        assertSame("Pushed object must be the listener", handler.getStatusListener(), mic.peekObject());

        // ---- postHandle ---------------------------------------------------
        handler.postHandle(mic, model);

        // Listener must have been started (LifeCycle.start called)
        assertTrue("Listener must be started after postHandle",
                ((LifeCycle) handler.getStatusListener()).isStarted());

        // Stack must be clean (listener popped)
        assertTrue("Object stack must be empty after postHandle", mic.isObjectStackEmpty());

        // Verify informational message
        assertTrue("Info about added listener must be recorded",
                handler.infos.stream().anyMatch(msg -> msg.contains("Added status listener")));
    }

    /** Instantiation failure (constructor throws) must result in a
     *  {@link ModelHandlerException} and set the {@code inError} flag. */
    @Test
    public void testHandleInstantiationFailure() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        ExposedHandler handler = new ExposedHandler(context);

        // Register import for the bad listener class
        String shortName = "badListener";
        mic.addImport(shortName, BadStatusListener.class.getName());

        TestStatusListenerModel model = new TestStatusListenerModel(shortName);

        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException due to constructor failure");
        } catch (ModelHandlerException e) {
            // Expected
        }

        assertTrue("Handler must be in error state after failed instantiation", handler.isInError());
        assertTrue("Error message must contain the class name",
                handler.errors.stream().anyMatch(msg -> msg.contains("Could not create an StatusListener")));
    }

    /** When the object on top of the MIC stack is *not* the listener that was
     *  pushed, {@code postHandle} must emit a warning. */
    @Test
    public void testPostHandleStackMismatch() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        ExposedHandler handler = new ExposedHandler(context);

        // Normal successful handling first
        String shortName = "myListener2";
        mic.addImport(shortName, TestStatusListener.class.getName());
        TestStatusListenerModel model = new TestStatusListenerModel(shortName);
        handler.handle(mic, model);

        // Replace the top of the stack with a different object
        mic.popObject();                     // remove the correctly pushed listener
        mic.pushObject(new Object());        // push a wrong object

        // Now invoke postHandle – it should detect the mismatch and warn
        handler.postHandle(mic, model);

        assertTrue("A warning must have been recorded for stack mismatch",
                handler.warns.stream().anyMatch(msg -> msg.contains("not the statusListener")));
        // The wrong object should still be on the stack (handler does not pop it)
        assertFalse("Object stack must not be empty after mismatch", mic.isObjectStackEmpty());
    }

    /** The private helper {@code isEffectivelyAdded()} returns {@code false}
     *  when the internal flag is {@code null}. This is exercised indirectly
     *  by calling {@code postHandle} before any successful {@code handle}. */
    @Test
    public void testPostHandleWithoutPriorHandle() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        ExposedHandler handler = new ExposedHandler(context);

        // No previous handle call – effectivelyAdded is still null
        TestStatusListenerModel dummyModel = new TestStatusListenerModel("doesNotMatter");
        handler.postHandle(mic, dummyModel);

        // No warning or error should be emitted because the handler simply
        // returns when inError is false and effectivelyAdded is null.
        assertTrue("No warnings should be emitted when effectivelyAdded is null",
                handler.warns.isEmpty());
        assertTrue("No errors should be emitted when effectivelyAdded is null",
                handler.errors.isEmpty());
    }
}
