package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Stack;

import static org.junit.Assert.*;

public class ShutdownHookModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Simple no‑op implementation of {@link StatusManager}.  The real
     *  implementation is not needed for the behaviour we verify – we only
     *  need a non‑null object so that {@link ContextAwareBase} does not NPE.
     *  ----------------------------------------------------------------- */
    static class NoOpStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public int getCount() { return 0; }
        @Override public void reset() {}
        @Override public boolean isReset() { return false; }
    }

    /** --------------------------------------------------------------------
     *  Minimal {@link Context} implementation used by the tests.
     *  Only the methods exercised by {@code ShutdownHookModelHandler}
     *  are fully implemented; everything else returns a benign default.
     *  ----------------------------------------------------------------- */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final NoOpStatusManager statusManager = new NoOpStatusManager();
        private String name = "test-context";

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return null; }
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

    /** --------------------------------------------------------------------
     *  Helper to set the (package‑private) {@code className} field of
     *  {@link ShutdownHookModel}.  The actual field lives in the superclass
     *  {@code ComponentModel}, therefore we walk the class hierarchy until we
     *  find it.
     *  ----------------------------------------------------------------- */
    private void setModelClassName(ShutdownHookModel model, String className) throws Exception {
        Class<?> cls = model.getClass();
        Field f = null;
        while (cls != null && f == null) {
            try {
                f = cls.getDeclaredField("className");
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (f == null) {
            throw new IllegalStateException("Unable to locate className field on model");
        }
        f.setAccessible(true);
        f.set(model, className);
    }

    /** --------------------------------------------------------------------
     *  Access the private {@code hook} field of the handler for assertions.
     *  ----------------------------------------------------------------- */
    private ShutdownHookBase getHandlerHook(ShutdownHookModelHandler handler) throws Exception {
        Field f = ShutdownHookModelHandler.class.getDeclaredField("hook");
        f.setAccessible(true);
        return (ShutdownHookBase) f.get(handler);
    }

    /** --------------------------------------------------------------------
     *  Access the private {@code inError} flag of the handler.
     *  ----------------------------------------------------------------- */
    private boolean isHandlerInError(ShutdownHookModelHandler handler) throws Exception {
        Field f = ShutdownHookModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        return (boolean) f.get(handler);
    }

    /** --------------------------------------------------------------------
     *  1. Default handling – no class name supplied.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleWithDefaultClassName() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ShutdownHookModel model = new ShutdownHookModel(); // className == null

        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        handler.handle(mic, model);

        // after handling the hook must be on the object stack
        Object top = mic.peekObject();
        assertNotNull("Hook should have been pushed onto the stack", top);
        assertTrue("Pushed object must be a ShutdownHookBase", top instanceof ShutdownHookBase);
        assertTrue("It must be an instance of DefaultShutdownHook", top instanceof DefaultShutdownHook);

        // internal flag must be false
        assertFalse(isHandlerInError(handler));
    }

    /** --------------------------------------------------------------------
     *  2. Handling with a fully‑qualified valid class name (different from the
     *     default) – we use the default class but via an import to exercise the
     *     import resolution logic.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleWithImportedClassName() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // map short name "myHook" to the real class name
        mic.addImport("myHook", DefaultShutdownHook.class.getName());

        ShutdownHookModel model = new ShutdownHookModel();
        setModelClassName(model, "myHook"); // short name, will be resolved by mic

        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertNotNull(top);
        assertTrue(top instanceof DefaultShutdownHook);
        assertFalse(isHandlerInError(handler));
    }

    /** --------------------------------------------------------------------
     *  3. Handling the old (renamed) shutdown‑hook class name – a warning must
     *     be emitted and the default implementation used.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleWithRenamedOldClassName() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        ShutdownHookModel model = new ShutdownHookModel();
        setModelClassName(model, ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME);

        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertNotNull(top);
        assertTrue(top instanceof DefaultShutdownHook);
        assertFalse(isHandlerInError(handler));
    }

    /** --------------------------------------------------------------------
     *  4. Handling an invalid class name – the handler must record an error,
     *     set {@code inError=true} and must **not** push anything onto the
     *     MIC stack.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleWithInvalidClassName() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        ShutdownHookModel model = new ShutdownHookModel();
        setModelClassName(model, "non.existent.ClassName");

        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        handler.handle(mic, model);

        assertTrue("Handler should be in error state", isHandlerInError(handler));
        assertTrue("Object stack must be empty after failure", mic.isObjectStackEmpty());
    }

    /** --------------------------------------------------------------------
     *  5. Successful {@code postHandle} – the hook thread must be registered
     *     in the context and the object must be removed from the MIC stack.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPostHandleSuccess() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ctx.setName("my-context");
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // use the default handling path
        ShutdownHookModel model = new ShutdownHookModel();
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        handler.handle(mic, model);

        // now invoke postHandle
        handler.postHandle(mic, model);

        // the stack must be empty
        assertTrue("Stack should be empty after postHandle", mic.isObjectStackEmpty());

        // a thread must be stored under the well‑known key
        Object stored = ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull("Shutdown hook thread should be stored in context", stored);
        assertTrue(stored instanceof Thread);
        Thread hookThread = (Thread) stored;

        // thread name must contain the context name
        assertTrue("Thread name must contain context name",
                hookThread.getName().contains("my-context"));

        // the runnable target must be the same instance that was pushed earlier
        ShutdownHookBase expectedHook = getHandlerHook(handler);
        assertSame("Thread runnable must be the instantiated hook", expectedHook, hookThread);
    }

    /** --------------------------------------------------------------------
     *  6. {@code postHandle} when the top object on the stack is *not* the
     *     hook – a warning should be emitted and the stack must stay unchanged.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPostHandleWithMismatchedTopObject() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Successful handle first
        ShutdownHookModel model = new ShutdownHookModel();
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        handler.handle(mic, model);

        // Replace the top of the stack with a dummy object
        mic.popObject(); // remove the real hook
        mic.pushObject(new Object()); // push dummy

        // Invoke postHandle – should log a warning but not throw
        handler.postHandle(mic, model);

        // The dummy object should still be on the stack
        assertFalse("Stack must not be empty", mic.isObjectStackEmpty());
        assertTrue("Top of stack must be the dummy object",
                mic.peekObject() instanceof Object && !(mic.peekObject() instanceof ShutdownHookBase));
    }

    /** --------------------------------------------------------------------
     *  7. {@code postHandle} when the handler is already in error – it must
     *     return immediately without touching the MIC stack or the context.
     *  ----------------------------------------------------------------- */
    @Test
    public void testPostHandleWhenInError() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Force an error state by handling an invalid class name
        ShutdownHookModel badModel = new ShutdownHookModel();
        setModelClassName(badModel, "bad.ClassName");
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        handler.handle(mic, badModel);
        assertTrue(isHandlerInError(handler));

        // Ensure the stack is empty before postHandle
        assertTrue(mic.isObjectStackEmpty());

        // Call postHandle – nothing should happen
        handler.postHandle(mic, badModel);

        // Still empty and no thread stored in the context
        assertTrue(mic.isObjectStackEmpty());
        assertNull(ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));
    }
}
