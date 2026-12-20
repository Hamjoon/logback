package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ShutdownHookModelHandler}.
 *
 * <p>All public methods of {@code ShutdownHookModelHandler} are exercised:
 *
 * <ul>
 *   <li>constructor</li>
 *   <li>{@code makeInstance}</li>
 *   <li>{@code getSupportedModelClass}</li>
 *   <li>{@code handle}</li>
 *   <li>{@code postHandle}</li>
 * </ul>
 *
 * <p>The test also covers edge‑cases such as:
 *
 * <ul>
 *   <li>empty {@code className} (default hook)</li>
 *   <li>legacy class name that was renamed</li>
 *   <li>non‑existent class name leading to a loading error</li>
 *   <li>post‑handle when an error has already occurred</li>
 *   <li>post‑handle when the object on the stack is not the hook</li>
 * </ul>
 *
 * <p>A minimal in‑memory {@link Context} implementation is provided so that the
 * tests do not rely on any external Logback classes not listed in the
 * specification.  Likewise a tiny {@link StatusManager} stub is used – the
 * handler only writes status messages; the tests verify functional behaviour,
 * not the contents of the status list.
 */
public class ShutdownHookModelHandlerTest {

    /** Simple {@link Context} implementation used only for the tests. */
    private static class TestContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private String name = "testContext";
        private final StatusManager statusManager = new DummyStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Very small {@link StatusManager} stub – it merely satisfies the interface. */
    private static class DummyStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public java.util.List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public int getLevel() { return 0; }
        @Override public void clear() {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, java.util.List<Status> list) {}
        @Override public void add(Status status, java.util.List<Status> list, int i) {}
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}
        @Override public void addError(Status status) {}
    }

    private TestContext context;
    private ModelInterpretationContext mic;
    private ShutdownHookModelHandler handler;

    @Before
    public void setUp() {
        context = new TestContext();
        mic = new ModelInterpretationContext(context);
        handler = new ShutdownHookModelHandler(context);
    }

    /** Helper that creates a {@link ShutdownHookModel} with the supplied class name. */
    private ShutdownHookModel createModel(String className) {
        ShutdownHookModel model = new ShutdownHookModel();
        // ComponentModel (the superclass) defines setClassName / getClassName.
        // The method is not listed in the spec but exists in the real library.
        // Using reflection keeps the test compliant with the given API surface.
        try {
            java.lang.reflect.Method setter = model.getClass().getMethod("setClassName", String.class);
            setter.invoke(model, className);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set className on model", e);
        }
        return model;
    }

    // -------------------------------------------------------------------------
    //  Constructor & static factory
    // -------------------------------------------------------------------------

    @Test
    public void constructor_initialisesFields() {
        assertNotNull(handler);
        // The fields are package‑private; we can read them directly.
        assertFalse(handler.inError);
        assertNull(handler.hook);
    }

    @Test
    public void makeInstance_returnsCorrectHandlerType() {
        ModelHandlerBase instance = ShutdownHookModelHandler.makeInstance(context, mic);
        assertTrue(instance instanceof ShutdownHookModelHandler);
    }

    // -------------------------------------------------------------------------
    //  getSupportedModelClass()
    // -------------------------------------------------------------------------

    @Test
    public void getSupportedModelClass_returnsShutdownHookModelClass() {
        Class<?> clazz = handler.getSupportedModelClass();
        assertEquals(ShutdownHookModel.class, clazz);
    }

    // -------------------------------------------------------------------------
    //  handle() – normal path (empty className → default hook)
    // -------------------------------------------------------------------------

    @Test
    public void handle_usesDefaultShutdownHookWhenClassNameIsEmpty() {
        ShutdownHookModel model = createModel(null); // null → empty path
        handler.handle(mic, model);

        assertFalse("handler should not be in error state", handler.inError);
        assertNotNull("hook should have been instantiated", handler.hook);
        assertTrue("hook should be an instance of DefaultShutdownHook",
                handler.hook instanceof DefaultShutdownHook);

        // The hook must have been pushed onto the MIC object stack.
        Object top = mic.peekObject();
        assertSame("hook must be the top object on the stack", handler.hook, top);
    }

    // -------------------------------------------------------------------------
    //  handle() – legacy class name (renamed warning)
    // -------------------------------------------------------------------------

    @Test
    public void handle_renamedOldClassName_isMappedToDefaultAndWarns() {
        // Use the historic class name; add an import so that mic.getImport returns it unchanged.
        String oldName = ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME;
        mic.addImport(oldName, oldName);

        ShutdownHookModel model = createModel(oldName);
        handler.handle(mic, model);

        assertFalse(handler.inError);
        assertTrue(handler.hook instanceof DefaultShutdownHook);
        assertSame(handler.hook, mic.peekObject());

        // We do not inspect the warning messages themselves (they go to the
        // StatusManager), but we verify that the mapping logic worked.
    }

    // -------------------------------------------------------------------------
    //  handle() – class that cannot be loaded (error path)
    // -------------------------------------------------------------------------

    @Test
    public void handle_invalidClassName_setsInErrorAndLeavesStackUntouched() {
        String bogus = "non.existent.ClassName";
        ShutdownHookModel model = createModel(bogus);

        // Capture the current stack depth so we can verify it does not change.
        int stackDepthBefore = mic.getObjectStack().size();

        handler.handle(mic, model);

        assertTrue("handler should be in error state", handler.inError);
        assertNull("hook must remain null on error", handler.hook);
        assertEquals("object stack must be unchanged on error",
                stackDepthBefore, mic.getObjectStack().size());
    }

    // -------------------------------------------------------------------------
    //  postHandle() – normal successful registration
    // -------------------------------------------------------------------------

    @Test
    public void postHandle_registersShutdownHookWhenNoError() throws Exception {
        // First invoke handle() so that a hook is on the stack.
        handler.handle(mic, createModel(null));
        assertFalse(handler.inError);
        assertNotNull(handler.hook);

        // Now call postHandle().
        handler.postHandle(mic, null);

        // The hook should have been popped from the stack.
        assertTrue("object stack must be empty after pop", mic.isObjectStackEmpty());

        // The thread must be stored in the context under the well‑known key.
        Object threadObj = context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull("Shutdown hook thread must be stored in context", threadObj);
        assertTrue(threadObj instanceof Thread);
        Thread hookThread = (Thread) threadObj;
        assertEquals("Thread name must contain context name",
                "Logback shutdown hook [" + context.getName() + "]", hookThread.getName());

        // The thread's runnable must be the same hook instance.
        assertEquals("Thread's target must be the hook", handler.hook, hookThread);
    }

    // -------------------------------------------------------------------------
    //  postHandle() – early exit when inError == true
    // -------------------------------------------------------------------------

    @Test
    public void postHandle_ignoresWhenHandlerIsInError() throws Exception {
        // Force error state manually.
        handler.inError = true;
        int stackDepthBefore = mic.getObjectStack().size();

        handler.postHandle(mic, null);

        // No modifications must happen.
        assertEquals(stackDepthBefore, mic.getObjectStack().size());
        assertNull(context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));
    }

    // -------------------------------------------------------------------------
    //  postHandle() – top‑of‑stack is not the hook (warn path)
    // -------------------------------------------------------------------------

    @Test
    public void postHandle_warnsWhenTopOfStackIsNotHook() throws Exception {
        // Push a dummy object instead of the real hook.
        Object dummy = new Object();
        mic.pushObject(dummy);

        // Ensure handler is not in error so that the warning branch is taken.
        handler.inError = false;
        handler.hook = new DefaultShutdownHook(); // a legitimate hook but not on stack

        handler.postHandle(mic, null);

        // The dummy must remain on the stack (warning does not pop it).
        assertFalse(mic.isObjectStackEmpty());
        assertSame(dummy, mic.peekObject());

        // No thread should have been registered.
        assertNull(context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));
    }
}
