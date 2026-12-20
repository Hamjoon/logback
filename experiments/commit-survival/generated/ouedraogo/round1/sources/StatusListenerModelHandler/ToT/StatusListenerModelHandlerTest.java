package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusListenerModelHandler}.
 *
 * <p>The tests deliberately avoid any third‑party mocking framework.
 * All collaborators are realised by tiny concrete implementations that
 * fulfil the required interfaces using only the public API described
 * in the task statement.</p>
 */
public class StatusListenerModelHandlerTest {

    /** Simple {@link Context} implementation used by the tests. */
    private static class SimpleContext implements Context {

        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Very small {@link StatusManager} that records added listeners and statuses. */
    private static class SimpleStatusManager implements ch.qos.logback.core.status.StatusManager {

        private final List<StatusListener> listeners = new ArrayList<>();
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void add(StatusListener listener) { listeners.add(listener); }
        @Override public boolean add(StatusListener listener, boolean effectivelyAdded) { listeners.add(listener); return effectivelyAdded; }
        @Override public boolean add(StatusListener listener) { listeners.add(listener); return true; }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return new ArrayList<>(listeners); }
        @Override public void remove(StatusListener listener) { listeners.remove(listener); }
        @Override public void clear() { listeners.clear(); statuses.clear(); }
    }

    /** Minimal {@link StatusListener} with no behaviour. */
    public static class DummyStatusListener implements StatusListener {
        @Override public void addStatusEvent(Status status) { /* no‑op */ }
    }

    /** Implements {@link LifeCycle} so we can verify that {@code start()} is invoked. */
    public static class DummyLifecycleListener implements StatusListener, LifeCycle {
        boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }
        @Override public void addStatusEvent(Status status) {}
    }

    /** Constructor throws an exception – used to test the error‑handling path of {@code handle}. */
    public static class BadStatusListener implements StatusListener {
        public BadStatusListener() {
            throw new RuntimeException("boom");
        }
        @Override public void addStatusEvent(Status status) {}
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private StatusListenerModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        handler = new StatusListenerModelHandler(context);
    }

    /** Helper to create a {@link StatusListenerModel} with the supplied class name. */
    private StatusListenerModel makeModel(String className) {
        StatusListenerModel model = new StatusListenerModel();
        // The real Logback model exposes a setter; if it does not exist we fall back to reflection.
        try {
            model.getClass().getMethod("setClassName", String.class).invoke(model, className);
        } catch (Exception e) {
            // reflection fallback – the field is called "className" in the real source.
            try {
                java.lang.reflect.Field f = model.getClass().getDeclaredField("className");
                f.setAccessible(true);
                f.set(model, className);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to set class name on model", ex);
            }
        }
        return model;
    }

    @Test
    public void testGetSupportedModelClass() {
        assertEquals(StatusListenerModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleWithValidListener() throws Exception {
        StatusListenerModel model = makeModel(DummyStatusListener.class.getName());

        handler.handle(mic, model);

        // Verify internal state via reflection (private fields)
        java.lang.reflect.Field fListener = handler.getClass().getDeclaredField("statusListener");
        fListener.setAccessible(true);
        Object listener = fListener.get(handler);
        assertTrue(listener instanceof DummyStatusListener);

        java.lang.reflect.Field fError = handler.getClass().getDeclaredField("inError");
        fError.setAccessible(true);
        assertFalse((Boolean) fError.get(handler));

        // The listener must be on top of the MIC object stack
        assertSame(listener, mic.peekObject());
    }

    @Test
    public void testHandleEmptyClassNameSetsErrorFlag() throws Exception {
        StatusListenerModel model = makeModel(""); // empty string

        handler.handle(mic, model);

        java.lang.reflect.Field fError = handler.getClass().getDeclaredField("inError");
        fError.setAccessible(true);
        assertTrue((Boolean) fError.get(handler));

        // No object should have been pushed onto the stack
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testHandleInstantiationExceptionResultsInModelHandlerException() throws Exception {
        StatusListenerModel model = makeModel(BadStatusListener.class.getName());

        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException");
        } catch (ModelHandlerException ex) {
            // expected – the handler should have set the error flag
            java.lang.reflect.Field fError = handler.getClass().getDeclaredField("inError");
            fError.setAccessible(true);
            assertTrue((Boolean) fError.get(handler));
        }
    }

    @Test
    public void testPostHandleStartsLifeCycleWhenEffectivelyAdded() throws Exception {
        // Use a listener that also implements LifeCycle
        StatusListenerModel model = makeModel(DummyLifecycleListener.class.getName());
        handler.handle(mic, model);

        // sanity check – listener is on the stack
        Object listener = mic.peekObject();
        assertTrue(listener instanceof DummyLifecycleListener);
        DummyLifecycleListener dl = (DummyLifecycleListener) listener;

        // invoke postHandle
        handler.postHandle(mic, model);

        assertTrue("LifeCycle.start() should have been called", dl.isStarted());

        // after postHandle the listener must have been popped
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleWarnsWhenStackMismatched() throws Exception {
        StatusListenerModel model = makeModel(DummyStatusListener.class.getName());
        handler.handle(mic, model);

        // push a different object to corrupt the stack
        Object stray = new Object();
        mic.pushObject(stray);

        // capture statuses added to the context's status manager
        SimpleStatusManager sm = (SimpleStatusManager) context.getStatusManager();

        handler.postHandle(mic, model);

        // The warning should have been recorded
        List<Status> recorded = sm.getCopyOfStatusList();
        assertThat(recorded, hasSize(greaterThanOrEqualTo(1)));
        boolean foundWarn = recorded.stream()
                .anyMatch(s -> s.getMessage().contains("The object at the of the stack is not the statusListener"));
        assertTrue("Expected warning about stack mismatch", foundWarn);

        // The original listener should still be on the stack (because pop did not happen)
        assertSame(handler.getClass().getDeclaredField("statusListener").get(handler), mic.peekObject());
    }

    @Test
    public void testMakeInstanceFactoryMethod() {
        ModelHandlerBase instance = StatusListenerModelHandler.makeInstance(context, mic);
        assertTrue(instance instanceof StatusListenerModelHandler);
        assertSame(context, ((StatusListenerModelHandler) instance).getContext());
    }
}
