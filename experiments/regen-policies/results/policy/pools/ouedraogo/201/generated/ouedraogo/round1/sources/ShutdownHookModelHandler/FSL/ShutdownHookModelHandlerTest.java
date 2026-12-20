package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ExecutorService;

import static org.junit.Assert.*;

/**
 * Comprehensive tests for {@link ShutdownHookModelHandler}.
 *
 * <p>
 * The tests cover:
 * <ul>
 *   <li>default class name handling (null/empty)</li>
 *   <li>renamed‑hook warning handling</li>
 *   <li>instantiation of a user‑provided {@link ShutdownHookBase} implementation</li>
 *   <li>error handling when the class cannot be loaded</li>
 *   <li>post‑handle logic – stack manipulation and registration via {@link ContextUtil}
 * </ul>
 * </p>
 *
 * <p>
 * A minimal {@link Context} implementation is provided so that the tests do not rely on any
 * external Logback classes.  Only APIs listed in the specification are used.
 * </p>
 */
public class ShutdownHookModelHandlerTest {

    /** Simple {@link Context} implementation used only for the tests. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "test-context";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** A concrete {@link ShutdownHookBase} used to test custom‑hook instantiation. */
    public static class TestHook extends ShutdownHookBase {
        private boolean runCalled = false;
        @Override public void run() { runCalled = true; }
        public boolean isRunCalled() { return runCalled; }
    }

    /** Helper model that allows us to control the value returned by {@code getClassName()}. */
    private static class TestShutdownHookModel extends ShutdownHookModel {
        private final String className;
        TestShutdownHookModel(String className) { this.className = className; }
        @Override public String getClassName() { return className; }
    }

    /** Verify that a null/empty class name results in the default shutdown hook being created. */
    @Test
    public void testHandle_DefaultClassName() throws Exception {
        Context context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // model returns null → handler must use the default class name
        ShutdownHookModel model = new TestShutdownHookModel(null);

        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(context);
        handler.handle(mic, model);

        // after handling the hook must be on the MIC stack
        Object top = mic.peekObject();
        assertNotNull("hook should have been pushed on the stack", top);
        assertTrue("hook must be an instance of DefaultShutdownHook", top instanceof DefaultShutdownHook);

        // postHandle must register the hook and clean the stack
        handler.postHandle(mic, model);
        assertTrue("object stack must be empty after postHandle", mic.isObjectStackEmpty());

        Object registered = context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertSame("registered hook must be the same instance that was pushed", top, registered);
    }

    /** Verify that the legacy class name triggers a rename warning and still creates the default hook. */
    @Test
    public void testHandle_RenamedLegacyClassName() throws Exception {
        Context context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // the model reports the old class name directly
        ShutdownHookModel model = new TestShutdownHookModel(ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME);

        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(context);
        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertNotNull("hook should be on the stack", top);
        assertTrue("legacy name should resolve to DefaultShutdownHook", top instanceof DefaultShutdownHook);

        // postHandle should behave exactly as with the default case
        handler.postHandle(mic, model);
        assertTrue("stack must be empty after postHandle", mic.isObjectStackEmpty());
        assertSame("registered hook must be the same instance", top,
                context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));
    }

    /** Verify that a user‑provided shutdown‑hook class is instantiated correctly. */
    @Test
    public void testHandle_CustomHookClass() throws Exception {
        Context context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // use the fully‑qualified name of the test hook defined above
        String customHookClass = TestHook.class.getName();
        ShutdownHookModel model = new TestShutdownHookModel(customHookClass);

        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(context);
        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertNotNull("custom hook should be on the stack", top);
        assertTrue("hook must be an instance of TestHook", top instanceof TestHook);

        // Ensure the hook received the context (setContext is called inside handle)
        assertSame("context must be set on the hook", context, ((TestHook) top).getContext());

        // postHandle registers the hook
        handler.postHandle(mic, model);
        assertTrue("object stack should be empty after postHandle", mic.isObjectStackEmpty());

        Object registered = context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertSame("registered hook must be the custom hook instance", top, registered);
    }

    /** Verify that a non‑existent class causes an error flag and that postHandle becomes a no‑op. */
    @Test
    public void testHandle_NonExistentClassTriggersError() throws Exception {
        Context context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // a class that does not exist
        ShutdownHookModel model = new TestShutdownHookModel("non.existent.FooBar");

        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(context);
        handler.handle(mic, model);

        // because instantiation failed, the handler must have recorded an error and not push anything
        assertTrue("handler must be in error state", handler.inError);
        assertTrue("object stack must stay empty", mic.isObjectStackEmpty());

        // postHandle should simply return without touching the context
        handler.postHandle(mic, model);
        assertNull("no shutdown hook should be registered in context",
                context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));
    }

    /** Verify that postHandle warns when the object on the stack is not the hook that was pushed. */
    @Test
    public void testPostHandle_WrongObjectOnStack() throws Exception {
        Context context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // Normal handling to push a valid hook
        ShutdownHookModel model = new TestShutdownHookModel(null);
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(context);
        handler.handle(mic, model);
        Object originalHook = mic.peekObject();

        // Replace the top of the stack with a different object
        mic.popObject();
        mic.pushObject(new Object()); // some unrelated object

        // postHandle should detect the mismatch and issue a warning but still leave the stack unchanged
        handler.postHandle(mic, model);
        // The unrelated object should still be on top of the stack
        assertTrue("top of stack must be the unrelated object", !(mic.peekObject() instanceof ShutdownHookBase));

        // No registration must have happened
        assertNull(context.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));
        // Clean up the stack for completeness
        mic.popObject();
        assertTrue("stack should be empty now", mic.isObjectStackEmpty());
    }
}
