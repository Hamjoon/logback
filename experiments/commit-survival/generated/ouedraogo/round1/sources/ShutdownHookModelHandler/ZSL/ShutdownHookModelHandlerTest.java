package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusListener;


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
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.*;

public class ShutdownHookModelHandlerTest {

    /** -----------------------------------------------------------------
     *  Minimal stub implementation of {@link Context} that records objects,
     *  properties and status messages.
     *  ----------------------------------------------------------------- */
    private static class SimpleContext extends ContextAwareBase implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private String name = "testContext";

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return propertyMap.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            propertyMap.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(propertyMap);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }

        // -----------------------------------------------------------------
        //  The remaining methods are not used by the tests – provide simple stubs.
        // -----------------------------------------------------------------
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** -----------------------------------------------------------------
     *  Simple {@link StatusManager} that records added {@link Status}
     *  objects so that tests can inspect warning / error messages.
     *  ----------------------------------------------------------------- */
    private static class SimpleStatusManager implements StatusManager {

        private final List<Status> statuses = new ArrayList<>();

        public List<Status> getStatuses() {
            return statuses;
        }

        @Override public void add(Status status) { statuses.add(status); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int level) {}
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public List<Status> getCopyOfStatusList(int level) { return new ArrayList<>(statuses); }
        @Override public void addListener(StatusListener listener) {}
        @Override public void removeListener(StatusListener listener) {}
        @Override public void clear() { statuses.clear(); }
        @Override public boolean isEmpty() { return statuses.isEmpty(); }
    }

    /** -----------------------------------------------------------------
     *  Helper to retrieve the latest warning message (if any) from the
     *  context's {@link SimpleStatusManager}.
     *  ----------------------------------------------------------------- */
    private static String getLastWarnMessage(SimpleContext ctx) {
        List<Status> list = ((SimpleStatusManager) ctx.getStatusManager()).getStatuses();
        for (int i = list.size() - 1; i >= 0; i--) {
            Status s = list.get(i);
            // The concrete Status classes in Logback expose getMessage().
            // We fall back to toString() if the method is not available.
            try {
                java.lang.reflect.Method m = s.getClass().getMethod("getMessage");
                Object msg = m.invoke(s);
                if (msg != null && s.getClass().getSimpleName().contains("Warn")) {
                    return msg.toString();
                }
            } catch (Exception ignored) {
                // ignore – use toString as fallback
                if (s.toString().toLowerCase().contains("warn")) {
                    return s.toString();
                }
            }
        }
        return null;
    }

    /** -----------------------------------------------------------------
     *  Helper to retrieve the latest error message (if any) from the
     *  context's {@link SimpleStatusManager}.
     *  ----------------------------------------------------------------- */
    private static String getLastErrorMessage(SimpleContext ctx) {
        List<Status> list = ((SimpleStatusManager) ctx.getStatusManager()).getStatuses();
        for (int i = list.size() - 1; i >= 0; i--) {
            Status s = list.get(i);
            try {
                java.lang.reflect.Method m = s.getClass().getMethod("getMessage");
                Object msg = m.invoke(s);
                if (msg != null && s.getClass().getSimpleName().contains("Error")) {
                    return msg.toString();
                }
            } catch (Exception ignored) {
                if (s.toString().toLowerCase().contains("error")) {
                    return s.toString();
                }
            }
        }
        return null;
    }

    /** --------------------------------------------------------------
     *  Test that a null/empty className results in the default hook being
     *  instantiated and pushed onto the MIC stack.
     *  -------------------------------------------------------------- */
    @Test
    public void testHandleWithNullClassNameUsesDefault() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);

        ShutdownHookModel model = new ShutdownHookModel();
        // simulate missing className
        model.setClassName(null);

        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertNotNull("Hook should have been pushed on the stack", top);
        assertTrue("Pushed object must be a ShutdownHookBase", top instanceof ShutdownHookBase);
        assertTrue("Should be an instance of DefaultShutdownHook", top instanceof DefaultShutdownHook);

        // No thread registration yet – that is done in postHandle()
        assertNull("Shutdown hook thread should not yet be stored in context",
                ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));
    }

    /** --------------------------------------------------------------
     *  Test that an imported class name is resolved correctly.
     *  -------------------------------------------------------------- */
    @Test
    public void testHandleWithImportedClassName() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // register an import: short name -> fully qualified name
        mic.addImport("myHook", DefaultShutdownHook.class.getName());

        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        ShutdownHookModel model = new ShutdownHookModel();
        model.setClassName("myHook");

        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertNotNull(top);
        assertTrue(top instanceof DefaultShutdownHook);
    }

    /** --------------------------------------------------------------
     *  Test that the old class name triggers a rename warning and still
     *  results in the default hook being used.
     *  -------------------------------------------------------------- */
    @Test
    public void testHandleWithOldClassNameRenamed() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);

        ShutdownHookModel model = new ShutdownHookModel();
        model.setClassName(ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME);

        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertNotNull(top);
        assertTrue(top instanceof DefaultShutdownHook);

        String warn = getLastWarnMessage(ctx);
        assertNotNull("A rename warning should have been logged", warn);
        assertThat(warn, containsString(ShutdownHookModelHandler.RENAME_WARNING));
    }

    /** --------------------------------------------------------------
     *  Test that an invalid class name leads to an error status and that
     *  the handler records the error flag (so postHandle becomes a no‑op).
     *  -------------------------------------------------------------- */
    @Test
    public void testHandleWithInvalidClassNameSetsError() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);

        ShutdownHookModel model = new ShutdownHookModel();
        model.setClassName("non.existent.ClassName");

        handler.handle(mic, model);

        // No object should have been pushed
        assertTrue("Object stack must be empty after failure", mic.isObjectStackEmpty());

        String errorMsg = getLastErrorMessage(ctx);
        assertNotNull("An error status should have been recorded", errorMsg);
        assertThat(errorMsg, containsString("Could not create a shutdown hook"));

        // postHandle should simply return without side effects
        handler.postHandle(mic, model);
        assertNull(ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));
    }

    /** --------------------------------------------------------------
     *  After a successful handle, postHandle must register a shutdown‑hook
     *  thread in the context.
     *  -------------------------------------------------------------- */
    @Test
    public void testPostHandleRegistersThread() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);

        ShutdownHookModel model = new ShutdownHookModel();
        model.setClassName(null); // force default

        handler.handle(mic, model);
        // capture the hook instance before postHandle removes it
        Object hookObj = mic.peekObject();
        assertTrue(hookObj instanceof ShutdownHook);

        handler.postHandle(mic, model);

        // after postHandle the stack must be empty
        assertTrue("Object stack should be empty after postHandle", mic.isObjectStackEmpty());

        Object threadObj = ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull("Shutdown hook thread must be stored in the context", threadObj);
        assertTrue(threadObj instanceof Thread);
        Thread hookThread = (Thread) threadObj;
        assertEquals("Thread name must contain the context name",
                "Logback shutdown hook [" + ctx.getName() + "]", hookThread.getName());

        // Verify that the thread's target Runnable is the same hook instance
        java.lang.reflect.Field targetField = Thread.class.getDeclaredField("target");
        targetField.setAccessible(true);
        Object target = targetField.get(hookThread);
        assertSame("Thread target must be the same hook instance", hookObj, target);
    }

    /** --------------------------------------------------------------
     *  If the object on top of the stack is not the hook, postHandle must
     *  emit a warning and leave the stack untouched.
     *  -------------------------------------------------------------- */
    @Test
    public void testPostHandleWarnsWhenTopObjectIsNotHook() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);

        // Normal handle – pushes the real hook
        ShutdownHookModel model = new ShutdownHookModel();
        model.setClassName(null);
        handler.handle(mic, model);

        // Push a different object on top of the stack
        mic.pushObject("I am not a hook");

        // Now invoke postHandle – it should notice the mismatch
        handler.postHandle(mic, model);

        String warn = getLastWarnMessage(ctx);
        assertNotNull("A warning about mismatched top object must be logged", warn);
        assertThat(warn, containsString("The object on the top the of the stack is not the hook object"));

        // The real hook must still be on the stack (second element)
        Object second = mic.getObjectStack().get(mic.getObjectStack().size() - 2);
        assertTrue(second instanceof ShutdownHook);
        // No thread should have been registered because the mismatch prevented registration
        assertNull(ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));
    }

    /** --------------------------------------------------------------
     *  Verify that makeInstance returns a properly constructed handler.
     *  -------------------------------------------------------------- */
    @Test
    public void testMakeInstanceCreatesHandler() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase instance = ShutdownHookModelHandler.makeInstance(ctx, mic);
        assertNotNull(instance);
        assertTrue(instance instanceof ShutdownHookModelHandler);
    }

    /** --------------------------------------------------------------
     *  Verify that getSupportedModelClass returns the correct class.
     *  -------------------------------------------------------------- */
    @Test
    public void testGetSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        Class<ShutdownHookModel> clazz = handler.getSupportedModelClass();
        assertEquals(ShutdownHookModel.class, clazz);
    }
}
