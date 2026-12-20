package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.junit.Before;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ShutdownHookModelHandlerTest {

    /** ----------------------------------------------------------------------
     *  Helper classes used only by the tests
     *  ---------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – only the methods required by the
     *  code under test are implemented. All other methods are no‑ops. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simpleContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Subclass of {@link ShutdownHookModel} that lets us control the
     *  {@code className} value returned by {@code getClassName()}. */
    private static class TestShutdownHookModel extends ShutdownHookModel {
        private final String className;

        TestShutdownHookModel(String className) {
            this.className = className;
        }

        @Override
        public String getClassName() {
            return className;
        }
    }

    /** A version of {@link ShutdownHookModelHandler} that records the messages
     *  passed to {@code addInfo}/{@code addWarn}/{@code addError}. This makes it
     *  possible to assert that the correct warnings are generated without needing
     *  a full {@link StatusManager} implementation. */
    private static class TestableShutdownHookModelHandler extends ShutdownHookModelHandler {
        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        TestableShutdownHookModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addInfo(String msg) { infos.add(msg); }
        @Override
        public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex); }
        @Override
        public void addWarn(String msg) { warns.add(msg); }
        @Override
        public void addWarn(String msg, Throwable ex) { warns.add(msg + " : " + ex); }
        @Override
        public void addError(String msg) { errors.add(msg); }
        @Override
        public void addError(String msg, Throwable ex) { errors.add(msg + " : " + ex); }
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private TestableShutdownHookModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        handler = new TestableShutdownHookModelHandler(context);
    }

    /** ----------------------------------------------------------------------
     *  1.  Public static factory method
     *  ---------------------------------------------------------------------- */
    @Test
    public void testMakeInstanceReturnsCorrectHandler() {
        ModelHandlerBase mhb = ShutdownHookModelHandler.makeInstance(context, mic);
        assertThat(mhb, instanceOf(ShutdownHookModelHandler.class));
    }

    /** ----------------------------------------------------------------------
     *  2.  getSupportedModelClass()
     *  ---------------------------------------------------------------------- */
    @Test
    public void testGetSupportedModelClass() {
        assertEquals(ShutdownHookModel.class, handler.getSupportedModelClass());
    }

    /** ----------------------------------------------------------------------
     *  3.  handle() – default class name (null / empty)
     *  ---------------------------------------------------------------------- */
    @Test
    public void testHandleUsesDefaultWhenClassNameIsEmpty() throws Exception {
        TestShutdownHookModel model = new TestShutdownHookModel(null); // null triggers default
        handler.handle(mic, model);

        // The hook should have been instantiated and pushed onto the MIC stack
        Object top = mic.peekObject();
        assertNotNull("hook should be pushed on the stack", top);
        assertTrue(top instanceof DefaultShutdownHook);
        // No error flag should be set
        assertFalse((Boolean) getPrivateField(handler, "inError"));
    }

    /** ----------------------------------------------------------------------
     *  4.  handle() – old class name causes rename warning
     *  ---------------------------------------------------------------------- */
    @Test
    public void testHandleRenamesOldClassAndEmitsWarning() throws Exception {
        // Simulate an import that maps the short name "old" to the legacy class name
        mic.addImport("old", ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME);
        TestShutdownHookModel model = new TestShutdownHookModel("old");

        handler.handle(mic, model);

        // Verify that the warning messages have been recorded
        assertThat(handler.warns, hasItem(ShutdownHookModelHandler.RENAME_WARNING));
        assertThat(handler.warns, hasItem("Please use the new class name"));
        // The instantiated hook must still be the default one
        Object top = mic.peekObject();
        assertTrue(top instanceof DefaultShutdownHook);
    }

    /** ----------------------------------------------------------------------
     *  5.  handle() – incompatible class leads to error handling
     *  ---------------------------------------------------------------------- */
    @Test
    public void testHandleIncompatibleClassSetsErrorFlag() throws Exception {
        // Use a class that is NOT a ShutdownHookBase – java.lang.String fits
        mic.addImport("bad", "java.lang.String");
        TestShutdownHookModel model = new TestShutdownHookModel("bad");

        handler.handle(mic, model);

        // The internal error flag must be true and nothing should be pushed
        assertTrue((Boolean) getPrivateField(handler, "inError"));
        assertTrue(handler.errors.size() > 0);
        assertTrue(mic.isObjectStackEmpty());
    }

    /** ----------------------------------------------------------------------
     *  6.  postHandle() – normal flow (hook on top of stack)
     *  ---------------------------------------------------------------------- */
    @Test
    public void testPostHandlePopsHookWhenOnTop() throws Exception {
        // First call handle() to push a valid hook
        TestShutdownHookModel model = new TestShutdownHookModel(null);
        handler.handle(mic, model);
        Object pushedHook = mic.peekObject();
        assertNotNull(pushedHook);
        // Now invoke postHandle()
        handler.postHandle(mic, model);
        // The stack must be empty afterwards
        assertTrue(mic.isObjectStackEmpty());
        // No warnings should have been emitted
        assertTrue(handler.warns.isEmpty());
    }

    /** ----------------------------------------------------------------------
     *  7.  postHandle() – object on stack is NOT the hook
     *  ---------------------------------------------------------------------- */
    @Test
    public void testPostHandleWarnsWhenTopObjectIsNotHook() throws Exception {
        // Push a dummy object that is NOT the hook
        mic.pushObject("dummy");
        // Ensure the handler is not in error state
        setPrivateField(handler, "inError", false);
        // Call postHandle – it should emit a warning
        handler.postHandle(mic, new TestShutdownHookModel(null));
        assertThat(handler.warns, hasItem("The object on the top the of the stack is not the hook object pushed earlier."));
        // The dummy object should still be on the stack
        assertEquals("dummy", mic.peekObject());
    }

    /** ----------------------------------------------------------------------
     *  8.  postHandle() – early return when inError flag is true
     *  ---------------------------------------------------------------------- */
    @Test
    public void testPostHandleDoesNothingWhenInError() throws Exception {
        // Simulate an error condition
        setPrivateField(handler, "inError", true);
        // Put something on the stack to see that it is untouched
        mic.pushObject("shouldStay");
        handler.postHandle(mic, new TestShutdownHookModel(null));
        // Stack must remain unchanged
        assertEquals(1, mic.getObjectStack().size());
        assertEquals("shouldStay", mic.peekObject());
        // No additional warnings should be added
        assertTrue(handler.warns.isEmpty());
    }

    /** ----------------------------------------------------------------------
     *  Utility methods for accessing private fields
     *  ---------------------------------------------------------------------- */
    private static Object getPrivateField(Object target, String name) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static void setPrivateField(Object target, String name, Object value) throws Exception {
        java.lang.reflect.Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }
}
