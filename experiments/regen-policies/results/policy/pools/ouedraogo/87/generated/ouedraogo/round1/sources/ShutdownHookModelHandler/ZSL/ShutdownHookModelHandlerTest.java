package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class ShutdownHookModelHandlerTest {

    /**
     * Minimal {@link Context} implementation – only the methods used by the handler are
     * required. All other methods return harmless defaults.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Very small {@link StatusManager} that only records the textual representation of
     * {@link Status} objects. This allows us to assert that the handler emitted the
     * expected warnings/info/errors without needing the full Logback implementation.
     */
    private static class SimpleStatusManager implements StatusManager {
        final List<String> messages = new ArrayList<>();

        @Override public void add(Status status) { messages.add(status.getMessage()); }
        // The remaining methods are not required for the tests – they are left as no‑ops.
        @Override public void addInfo(String msg) { messages.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { messages.add(msg + " - " + ex.getMessage()); }
        @Override public void addWarn(String msg) { messages.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { messages.add(msg + " - " + ex.getMessage()); }
        @Override public void addError(String msg) { messages.add(msg); }
        @Override public void addError(String msg, Throwable ex) { messages.add(msg + " - " + ex.getMessage()); }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public List<Status> getCopyOfStatusList(int i) { return Collections.emptyList(); }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int i) { }
        @Override public void clear() { messages.clear(); }
    }

    /**
     * Subclass of {@link ShutdownHookModelHandler} that captures the messages that would
     * normally be sent to the {@link StatusManager}. This makes it easy to assert on the
     * internal logging behaviour.
     */
    private static class TestableShutdownHookModelHandler extends ShutdownHookModelHandler {
        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        TestableShutdownHookModelHandler(Context context) {
            super(context);
        }

        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " - " + ex.getMessage()); }
        @Override public void addWarn(String msg) { warns.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { warns.add(msg + " - " + ex.getMessage()); }
        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " - " + ex.getMessage()); }
    }

    /**
     * Helper that creates a {@link ShutdownHookModel} and sets its class name via
     * reflection (the public API of {@code ComponentModel} is not part of the supplied
     * stubbed signatures).
     */
    private static ShutdownHookModel createModelWithClassName(String className) throws Exception {
        ShutdownHookModel model = new ShutdownHookModel();
        try {
            // Prefer a public setter if it exists.
            model.getClass().getMethod("setClassName", String.class).invoke(model, className);
        } catch (NoSuchMethodException e) {
            // Fallback to direct field access.
            java.lang.reflect.Field f = model.getClass().getDeclaredField("className");
            f.setAccessible(true);
            f.set(model, className);
        }
        return model;
    }

    @Test
    public void testMakeInstance() {
        Context ctx = new SimpleContext();
        ModelHandlerBase handler = ShutdownHookModelHandler.makeInstance(ctx, new ModelInterpretationContext(ctx));
        assertTrue(handler instanceof ShutdownHookModelHandler);
        assertEquals(ctx, handler.getContext());
    }

    @Test
    public void testGetSupportedModelClass() {
        Context ctx = new SimpleContext();
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        assertEquals(ShutdownHookModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleWithDefaultClassName() throws Exception {
        Context ctx = new SimpleContext();
        TestableShutdownHookModelHandler handler = new TestableShutdownHookModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ShutdownHookModel model = createModelWithClassName(null); // null triggers default

        handler.handle(mic, model);

        // Verify that the default class name was assumed
        assertTrue(handler.infos.stream().anyMatch(s -> s.contains("Assuming className")));
        // The instantiated hook must be a DefaultShutdownHook
        assertNotNull(handler.hook);
        assertTrue(handler.hook instanceof DefaultShutdownHook);
        // The hook must be on top of the MIC stack
        assertEquals(handler.hook, mic.peekObject());
    }

    @Test
    public void testHandleWithOldClassNameTriggersRenameWarning() throws Exception {
        Context ctx = new SimpleContext();
        TestableShutdownHookModelHandler handler = new TestableShutdownHookModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Register the old name in the import map so that mic.getImport returns it unchanged.
        mic.addImport(ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME,
                      ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME);
        ShutdownHookModel model = createModelWithClassName(ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME);

        handler.handle(mic, model);

        // Two warnings are expected: the rename warning and the “Please use the new class name”.
        assertThat(handler.warns.size(), org.hamcrest.Matchers.greaterThanOrEqualTo(2));
        assertTrue(handler.warns.stream().anyMatch(s -> s.contains(ShutdownHookModelHandler.RENAME_WARNING)));
        assertTrue(handler.warns.stream().anyMatch(s -> s.contains("Please use the new class name")));

        // The resulting hook must be the default one.
        assertNotNull(handler.hook);
        assertTrue(handler.hook instanceof DefaultShutdownHook);
    }

    @Test
    public void testHandleWhenInstantiationFails() throws Exception {
        Context ctx = new SimpleContext();
        TestableShutdownHookModelHandler handler = new TestableShutdownHookModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Use a class name that does not exist – OptionHelper will throw a DynamicClassLoadingException.
        String bogusClass = "non.existent.ShutdownHookImpl";
        mic.addImport(bogusClass, bogusClass);
        ShutdownHookModel model = createModelWithClassName(bogusClass);

        handler.handle(mic, model);

        // An error must have been recorded and the handler must be in error state.
        assertTrue(handler.errors.stream().anyMatch(s -> s.contains("Could not create a shutdown hook")));
        assertTrue(handler.inError);
        assertNull(handler.hook);
        // Nothing should have been pushed onto the stack.
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleSuccessPopsHook() throws Exception {
        Context ctx = new SimpleContext();
        TestableShutdownHookModelHandler handler = new TestableShutdownHookModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ShutdownHookModel model = createModelWithClassName(DefaultShutdownHook.class.getName());

        // Normal handling – should push the hook.
        handler.handle(mic, model);
        assertEquals(handler.hook, mic.peekObject());

        // Post‑handle should pop the hook and leave the stack empty.
        handler.postHandle(mic, model);
        assertTrue(mic.isObjectStackEmpty());
        // No warning about mismatched object must be emitted.
        assertTrue(handler.warns.isEmpty());
    }

    @Test
    public void testPostHandleWarnsWhenTopObjectIsNotHook() throws Exception {
        Context ctx = new SimpleContext();
        TestableShutdownHookModelHandler handler = new TestableShutdownHookModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ShutdownHookModel model = createModelWithClassName(DefaultShutdownHook.class.getName());

        // Normal handling – push the hook.
        handler.handle(mic, model);
        // Push a dummy object on top of the hook.
        Object dummy = new Object();
        mic.pushObject(dummy);
        assertEquals(dummy, mic.peekObject());

        // Invoke postHandle – should emit a warning and **not** pop the original hook.
        handler.postHandle(mic, model);
        assertTrue(handler.warns.stream()
                .anyMatch(s -> s.contains("The object on the top the of the stack is not the hook object")));
        // The stack still contains the dummy object on top.
        assertEquals(dummy, mic.peekObject());
    }

    @Test
    public void testPostHandleDoesNothingWhenInError() throws Exception {
        Context ctx = new SimpleContext();
        TestableShutdownHookModelHandler handler = new TestableShutdownHookModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Force an error condition.
        java.lang.reflect.Field errorField = ShutdownHookModelHandler.class.getDeclaredField("inError");
        errorField.setAccessible(true);
        errorField.set(handler, true);

        // The stack is empty – postHandle should simply return without exception.
        handler.postHandle(mic, null);
        assertTrue(mic.isObjectStackEmpty());
        // No additional warnings must be added.
        assertTrue(handler.warns.isEmpty());
    }
}
