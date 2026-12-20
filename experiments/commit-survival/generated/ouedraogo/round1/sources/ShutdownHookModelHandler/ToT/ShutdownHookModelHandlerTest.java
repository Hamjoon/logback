package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ShutdownHookModelHandlerTest {

    /* --------------------------------------------------------------
     * Minimal concrete implementations of library interfaces that are
     * required for the tests.  They are deliberately simple – only the
     * methods used by the code under test are implemented.
     * -------------------------------------------------------------- */
    private static class TestStatusManager implements StatusManager {
        final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        // The real StatusManager has many more methods – we provide no‑op
        // implementations for the ones we do not need.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public boolean isErrorFree() { return true; }
        @Override public List<Status> getCopyOfStatusList() { return Collections.unmodifiableList(statusList); }
    }

    private static class TestContext extends ContextAwareBase implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final TestStatusManager statusManager = new TestStatusManager();
        private String name = "testContext";

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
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

    /**
     * A tiny {@link ShutdownHookModel} that allows us to control the value
     * returned by {@code getClassName()}.
     */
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

    /**
     * Subclass of {@link ShutdownHookModelHandler} that exposes the
     * internal state and captures the messages passed to the
     * {@code addInfo / addWarn / addError} methods.
     */
    private static class TestableShutdownHookModelHandler extends ShutdownHookModelHandler {
        String lastInfo;
        String lastWarn;
        String lastError;

        TestableShutdownHookModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addInfo(String msg) {
            lastInfo = msg;
            super.addInfo(msg);
        }

        @Override
        public void addWarn(String msg) {
            lastWarn = msg;
            super.addWarn(msg);
        }

        @Override
        public void addError(String msg) {
            lastError = msg;
            super.addError(msg);
        }

        @Override
        public void addError(String msg, Throwable t) {
            lastError = msg + " : " + t.getMessage();
            super.addError(msg, t);
        }

        public boolean isInError() {
            return super.inError;
        }

        public ShutdownHookBase getHook() {
            return super.hook;
        }
    }

    /* --------------------------------------------------------------
     * 1. Default class name (no className supplied)
     * -------------------------------------------------------------- */
    @Test
    public void testHandleWithDefaultClassName() throws Exception {
        TestContext context = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        TestableShutdownHookModelHandler handler = new TestableShutdownHookModelHandler(context);

        // className is null → the handler should fall back to DefaultShutdownHook
        TestShutdownHookModel model = new TestShutdownHookModel(null);

        handler.handle(mic, model);

        assertFalse("handler should not be in error state", handler.isInError());
        assertThat("hook should be an instance of DefaultShutdownHook",
                handler.getHook(), instanceOf(DefaultShutdownHook.class));
        assertSame("hook must be the object on top of the MIC stack",
                handler.getHook(), mic.peekObject());
        assertEquals("info message about assuming default class name must be recorded",
                "Assuming className [" + ShutdownHookModelHandler.DEFAULT_SHUTDOWN_HOOK_CLASSNAME + "]",
                handler.lastInfo);
    }

    /* --------------------------------------------------------------
     * 2. Old class name that has been renamed – a warning must be emitted
     * -------------------------------------------------------------- */
    @Test
    public void testHandleWithRenamedClassName() throws Exception {
        TestContext context = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // make the import map return the same name (no real import transformation)
        mic.addImport(ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME,
                ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME);

        TestableShutdownHookModelHandler handler = new TestableShutdownHookModelHandler(context);
        TestShutdownHookModel model = new TestShutdownHookModel(ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME);

        handler.handle(mic, model);

        assertFalse("handler should not be in error state", handler.isInError());
        assertThat("hook should be an instance of DefaultShutdownHook after renaming",
                handler.getHook(), instanceOf(DefaultShutdownHook.class));
        assertEquals("a rename warning must be recorded",
                ShutdownHookModelHandler.RENAME_WARNING,
                handler.lastWarn);
    }

    /* --------------------------------------------------------------
     * 3. Invalid class name – the handler must go into error state
     * -------------------------------------------------------------- */
    @Test
    public void testHandleWithInvalidClassName() throws Exception {
        TestContext context = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        TestableShutdownHookModelHandler handler = new TestableShutdownHookModelHandler(context);

        // a class name that cannot be loaded
        TestShutdownHookModel model = new TestShutdownHookModel("non.existent.ClassName");

        handler.handle(mic, model);

        assertTrue("handler must be in error state", handler.isInError());
        assertNull("hook must be null when instantiation fails", handler.getHook());
        assertTrue("object stack must be empty after failure", mic.isObjectStackEmpty());
        assertNotNull("an error message must have been recorded", handler.lastError);
        assertThat(handler.lastError, containsString("Could not create a shutdown hook"));
    }

    /* --------------------------------------------------------------
     * 4. postHandle registers the hook when everything is fine
     * -------------------------------------------------------------- */
    @Test
    public void testPostHandleRegistersHook() throws Exception {
        TestContext context = new TestContext();
        context.setName("myTestContext");
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        TestableShutdownHookModelHandler handler = new TestableShutdownHookModelHandler(context);

        // use the default class name path
        TestShutdownHookModel model = new TestShutdownHookModel(null);
        handler.handle(mic, model);
        assertFalse(handler.isInError());

        // now invoke postHandle
        handler.postHandle(mic, model);

        // Verify that the hook thread has been stored in the context
        Object stored = context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull("Shutdown hook thread must be stored in the context", stored);
        assertTrue(stored instanceof Thread);
        Thread hookThread = (Thread) stored;
        assertEquals("Thread name must contain the context name",
                "Logback shutdown hook [" + context.getName() + "]",
                hookThread.getName());

        // The object stack must be empty again
        assertTrue("Object stack must be empty after postHandle", mic.isObjectStackEmpty());
    }

    /* --------------------------------------------------------------
     * 5. postHandle does nothing when the handler is already in error
     * -------------------------------------------------------------- */
    @Test
    public void testPostHandleWhenInErrorDoesNothing() throws Exception {
        TestContext context = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        TestableShutdownHookModelHandler handler = new TestableShutdownHookModelHandler(context);

        // Force an error condition
        TestShutdownHookModel model = new TestShutdownHookModel("non.existent.Class");
        handler.handle(mic, model);
        assertTrue(handler.isInError());

        // Attempt postHandle – it should simply return
        handler.postHandle(mic, model);

        assertNull("No shutdown hook thread must be stored when in error",
                context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));
    }

    /* --------------------------------------------------------------
     * 6. postHandle warns when the object on the stack is not the hook
     * -------------------------------------------------------------- */
    @Test
    public void testPostHandleWhenStackTopIsNotHook() throws Exception {
        TestContext context = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        TestableShutdownHookModelHandler handler = new TestableShutdownHookModelHandler(context);

        // Normal handling – a proper hook is pushed
        TestShutdownHookModel model = new TestShutdownHookModel(null);
        handler.handle(mic, model);
        assertFalse(handler.isInError());

        // Corrupt the stack: push a different object on top
        mic.pushObject("some other object");

        // Now call postHandle – it should emit a warning and *not* register the thread
        handler.postHandle(mic, model);

        assertEquals("A warning about stack mismatch must be recorded",
                "The object on the top the of the stack is not the hook object pushed earlier.",
                handler.lastWarn);
        assertNull("No shutdown hook thread must be registered when stack is corrupted",
                context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));

        // Clean up the stack for completeness
        mic.popObject(); // remove the bogus object
        mic.popObject(); // remove the real hook
        assertTrue(mic.isObjectStackEmpty());
    }
}
