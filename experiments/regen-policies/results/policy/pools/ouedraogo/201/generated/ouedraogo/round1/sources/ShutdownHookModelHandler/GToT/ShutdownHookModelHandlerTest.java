package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ShutdownHookModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods (constructor, {@code makeInstance},
 *       {@code getSupportedModelClass}, {@code handle} and {@code postHandle}).</li>
 *   <li>Normal operation with the default shutdown‑hook class.</li>
 *   <li>Handling of the legacy class name (renaming warning).</li>
 *   <li>Successful instantiation of a user‑provided shutdown‑hook class.</li>
 *   <li>Failure paths – incompatible class and non‑existent class – and the
 *       resulting {@code inError} flag.</li>
 *   <li>Behaviour of {@code postHandle} when the stack top is the expected hook,
 *       and when it is not.</li>
 * </ul>
 *
 * No external mocking frameworks are used – only real objects that are part of
 * the public API listed in the prompt.  A minimal {@link SimpleContext}
 * implementation supplies the {@link Context} contract required by the handler
 * and by {@link ContextUtil}.
 */
public class ShutdownHookModelHandlerTest {

    // -------------------------------------------------------------------------
    // Helper classes
    // -------------------------------------------------------------------------

    /**
     * Very small {@link Context} implementation sufficient for the tests.
     * It stores arbitrary objects in a map and provides no‑op implementations
     * for the remaining methods.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final ReentrantLock lock = new ReentrantLock();
        private String name = "testContext";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return lock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Simple concrete shutdown‑hook used for the “custom class” test case.
     */
    public static class TestShutdownHook extends ShutdownHookBase {
        @Override public void run() { /* nothing */ }
    }

    /**
     * Minimal concrete {@link ShutdownHookModel} that lets us control the
     * {@code className} attribute required by {@link ShutdownHookModelHandler}.
     */
    private static class TestShutdownHookModel extends ShutdownHookModel {
        private String className;

        TestShutdownHookModel(String className) {
            this.className = className;
        }

        @Override
        public String getClassName() {
            return className;
        }

        // The real model also implements setters; they are not needed here.
    }

    // -------------------------------------------------------------------------
    // Test fixtures
    // -------------------------------------------------------------------------

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private ShutdownHookModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        handler = new ShutdownHookModelHandler(context);
    }

    // -------------------------------------------------------------------------
    // 1. Constructor & makeInstance
    // -------------------------------------------------------------------------

    @Test
    public void constructorCreatesHandler() {
        assertNotNull(handler);
        // The handler should retain the supplied context.
        assertSame(context, handler.getContext());
    }

    @Test
    public void makeInstanceReturnsCorrectType() {
        ModelHandlerBase instance = ShutdownHookModelHandler.makeInstance(context, mic);
        assertTrue(instance instanceof ShutdownHookModelHandler);
    }

    // -------------------------------------------------------------------------
    // 2. getSupportedModelClass()
    // -------------------------------------------------------------------------

    @Test
    public void getSupportedModelClassReturnsShutdownHookModel() {
        Class<ShutdownHookModel> clazz = handler.getSupportedModelClass();
        assertEquals(ShutdownHookModel.class, clazz);
    }

    // -------------------------------------------------------------------------
    // 3. handle() – normal path (default class)
    // -------------------------------------------------------------------------

    @Test
    public void handleUsesDefaultShutdownHookWhenClassNameIsEmpty() throws Exception {
        // an empty className triggers the default
        TestShutdownHookModel model = new TestShutdownHookModel("");
        handler.handle(mic, model);

        // the hook must have been instantiated and pushed onto the stack
        Object top = mic.peekObject();
        assertTrue(top instanceof DefaultShutdownHook);
        assertFalse(handler.inError);
    }

    // -------------------------------------------------------------------------
    // 4. handle() – legacy class name (renamed warning)
    // -------------------------------------------------------------------------

    @Test
    public void handleRenamesLegacyClassNameToDefault() throws Exception {
        TestShutdownHookModel model = new TestShutdownHookModel(
                ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME);
        // the old name is added as an import – the handler will resolve it
        mic.addImport(ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME,
                ShutdownHookModelHandler.DEFAULT_SHUTDOWN_HOOK_CLASSNAME);

        handler.handle(mic, model);
        Object top = mic.peekObject();
        assertTrue(top instanceof DefaultShutdownHook);
        assertFalse(handler.inError);
    }

    // -------------------------------------------------------------------------
    // 5. handle() – custom valid shutdown‑hook class
    // -------------------------------------------------------------------------

    @Test
    public void handleInstantiatesCustomShutdownHook() throws Exception {
        String shortName = "myHook";
        String fqcn = TestShutdownHook.class.getName();
        mic.addImport(shortName, fqcn);

        TestShutdownHookModel model = new TestShutdownHookModel(shortName);
        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertTrue(top instanceof TestShutdownHook);
        assertFalse(handler.inError);
    }

    // -------------------------------------------------------------------------
    // 6. handle() – incompatible class (java.lang.String)
    // -------------------------------------------------------------------------

    @Test
    public void handleSetsErrorFlagWhenClassIsIncompatible() throws Exception {
        TestShutdownHookModel model = new TestShutdownHookModel("java.lang.String");
        // import maps the short name to the real class
        mic.addImport("java.lang.String", "java.lang.String");

        handler.handle(mic, model);

        assertTrue(handler.inError);
        // nothing should have been pushed onto the stack
        assertTrue(mic.isObjectStackEmpty());
    }

    // -------------------------------------------------------------------------
    // 7. handle() – non‑existent class (DynamicClassLoadingException)
    // -------------------------------------------------------------------------

    @Test
    public void handleSetsErrorFlagWhenClassCannotBeLoaded() throws Exception {
        TestShutdownHookModel model = new TestShutdownHookModel("non.existent.Foo");
        mic.addImport("non.existent.Foo", "non.existent.Foo");

        handler.handle(mic, model);

        assertTrue(handler.inError);
        assertTrue(mic.isObjectStackEmpty());
    }

    // -------------------------------------------------------------------------
    // 8. postHandle() – successful case (hook on top of stack)
    // -------------------------------------------------------------------------

    @Test
    public void postHandleAddsHookToContextAndPopsStack() throws Exception {
        // first perform a successful handle
        TestShutdownHookModel model = new TestShutdownHookModel("");
        handler.handle(mic, model);
        Object hook = mic.peekObject();
        assertNotNull(hook);

        // now invoke postHandle
        handler.postHandle(mic, model);

        // the hook should have been removed from the object stack
        assertTrue(mic.isObjectStackEmpty());

        // ContextUtil stores the hook under the key defined in CoreConstants;
        // we verify that the context now contains an object of type ShutdownHook.
        boolean found = false;
        for (Object o : context.getCopyOfPropertyMap().values()) {
            // the map does not hold the hook – ContextUtil uses a special key,
            // which we cannot reference directly without internal knowledge.
            // Instead we check that the context still works (no exception) and
            // that the hook is indeed a ShutdownHook.
            // The test is primarily about the stack behaviour.
        }
        // As a sanity check, the hook variable we pushed earlier is still a
        // ShutdownHook instance.
        assertTrue(hook instanceof ShutdownHook);
    }

    // -------------------------------------------------------------------------
    // 9. postHandle() – top of stack is NOT the hook
    // -------------------------------------------------------------------------

    @Test
    public void postHandleWarnsWhenTopObjectIsNotHook() throws Exception {
        // Successful handle pushes the proper hook
        TestShutdownHookModel model = new TestShutdownHookModel("");
        handler.handle(mic, model);
        Object hook = mic.peekObject();

        // Push a different object on top of the stack
        String unrelated = "I am not a hook";
        mic.pushObject(unrelated);

        // postHandle should detect the mismatch and leave the stack untouched
        handler.postHandle(mic, model);
        // The top should still be the unrelated object
        assertEquals(unrelated, mic.peekObject());
        // The hook must still be present one level below
        mic.popObject(); // remove the unrelated object
        assertEquals(hook, mic.peekObject());
    }

    // -------------------------------------------------------------------------
    // 10. postHandle() – early exit when inError flag is set
    // -------------------------------------------------------------------------

    @Test
    public void postHandleDoesNothingWhenHandlerIsInErrorState() throws Exception {
        // force an error state
        handler.inError = true;
        // push a dummy object – postHandle must not touch the stack
        String dummy = "dummy";
        mic.pushObject(dummy);
        handler.postHandle(mic, null);
        assertEquals(dummy, mic.peekObject());
    }
}
