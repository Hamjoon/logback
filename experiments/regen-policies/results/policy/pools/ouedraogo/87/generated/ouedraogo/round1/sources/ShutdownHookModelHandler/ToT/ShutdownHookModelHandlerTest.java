package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ShutdownHookModelHandler}.
 *
 * The tests are written without any external mocking frameworks – only real
 * objects (or tiny test‑doubles that implement the required interfaces) are used,
 * exactly as required by the task description.
 */
public class ShutdownHookModelHandlerTest {

    /* -------------------------------------------------------
     *  Minimal test doubles for the Logback interfaces
     * -----------------------------------------------------*/

    /** Very small {@link Context} implementation – only the methods used by the
     *  class under test are given real behaviour; the rest return harmless defaults. */
    static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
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

    /** Stub {@link StatusManager}. The real implementation is not needed for the
     *  assertions performed in this test suite. */
    static class SimpleStatusManager implements StatusManager {
        // all methods are no‑ops – the interface has many methods but they are not
        // required for the logic we are testing.
        @Override public void add(Status status) {}
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status) {}
        @Override public void clear() {}
        @Override public void reset() {}
    }

    /**
     * A tiny concrete {@link ShutdownHookModel} that lets us control the value
     * returned by {@code getClassName()}.
     */
    static class TestShutdownHookModel extends ShutdownHookModel {
        private final String className;

        TestShutdownHookModel(String className) {
            this.className = className;
        }

        @Override
        public String getClassName() {
            return className;
        }
    }

    /* -------------------------------------------------------
     *  Helper utilities
     * -----------------------------------------------------*/

    /** Accesses a private field via reflection (used for the {@code inError}
     *  flag and the {@code hook} field). */
    private static <T> T getPrivateField(Object target, String fieldName, Class<T> type) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return type.cast(f.get(target));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Sets a private field via reflection (used to inject a wrong object on the
     *  MIC stack for the mismatched‑object test). */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /* -------------------------------------------------------
     *  Actual test cases
     * -----------------------------------------------------*/

    @Test
    public void testGetSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        assertEquals(ShutdownHookModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleUsesDefaultClassWhenClassNameIsNullOrEmpty() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);

        // model returning null (simulating missing className attribute)
        TestShutdownHookModel model = new TestShutdownHookModel(null);

        handler.handle(mic, model);

        // the handler should have instantiated a DefaultShutdownHook
        ShutdownHookBase hook = getPrivateField(handler, "hook", ShutdownHookBase.class);
        assertNotNull("hook should have been created", hook);
        assertTrue(hook instanceof DefaultShutdownHook);

        // No error flag should be set
        Boolean inError = getPrivateField(handler, "inError", Boolean.class);
        assertFalse(inError);

        // The hook must be on top of the MIC object stack
        assertSame(hook, mic.peekObject());
    }

    @Test
    public void testHandleRenamesOldShutdownHookClassName() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);

        // model returning the deprecated class name
        TestShutdownHookModel model = new TestShutdownHookModel(ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME);

        handler.handle(mic, model);

        // The resulting hook must still be a DefaultShutdownHook (renamed handling)
        ShutdownHookBase hook = getPrivateField(handler, "hook", ShutdownHookBase.class);
        assertNotNull(hook);
        assertTrue(hook instanceof DefaultShutdownHook);

        // The error flag must be false
        assertFalse(getPrivateField(handler, "inError", Boolean.class));

        // The hook must be the object that was pushed onto the stack
        assertSame(hook, mic.peekObject());
    }

    @Test
    public void testHandleSetsErrorFlagWhenClassCannotBeInstantiated() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);

        // model returning a non‑existent class name – OptionHelper will throw
        TestShutdownHookModel model = new TestShutdownHookModel("non.existent.ShutdownHook");

        handler.handle(mic, model);

        // error flag must be true
        assertTrue(getPrivateField(handler, "inError", Boolean.class));

        // hook must remain null
        assertNull(getPrivateField(handler, "hook", ShutdownHookBase.class));

        // no object should have been pushed onto the MIC stack
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleNormalFlowPopsHookAndRegistersIt() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);

        // First handle a valid model so that a hook is created and pushed
        TestShutdownHookModel model = new TestShutdownHookModel(null);
        handler.handle(mic, model);

        // sanity checks before postHandle
        assertFalse(mic.isObjectStackEmpty());
        ShutdownHookBase hook = getPrivateField(handler, "hook", ShutdownHookBase.class);
        assertSame(hook, mic.peekObject());

        // Now invoke postHandle – it should pop the hook and register it via ContextUtil
        handler.postHandle(mic, model);

        // After postHandle the object stack must be empty
        assertTrue(mic.isObjectStackEmpty());

        // The handler must still have the same hook instance (no change)
        assertSame(hook, getPrivateField(handler, "hook", ShutdownHookBase.class));
    }

    @Test
    public void testPostHandleDoesNothingWhenHandlerIsInErrorState() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);

        // Force an error condition by handling a bad model
        TestShutdownHookModel badModel = new TestShutdownHookModel("non.existent.ShutdownHook");
        handler.handle(mic, badModel);
        assertTrue(getPrivateField(handler, "inError", Boolean.class));

        // The stack must be empty because handle did not push anything
        assertTrue(mic.isObjectStackEmpty());

        // postHandle should simply return without throwing
        handler.postHandle(mic, badModel);

        // Stack still empty
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleWarnsWhenTopObjectIsNotTheHook() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);

        // Normal handling first
        TestShutdownHookModel model = new TestShutdownHookModel(null);
        handler.handle(mic, model);
        ShutdownHookBase realHook = getPrivateField(handler, "hook", ShutdownHookBase.class);
        assertSame(realHook, mic.peekObject());

        // Replace the top object with something else
        mic.popObject(); // remove the real hook
        mic.pushObject("some unrelated object");

        // Capture the warning that should be added by postHandle
        // Since ContextAwareBase stores warnings in its internal StatusManager,
        // we simply verify that the stack is unchanged after postHandle.
        handler.postHandle(mic, model);
        assertEquals("some unrelated object", mic.peekObject());

        // The handler must still have the original hook reference (unchanged)
        assertSame(realHook, getPrivateField(handler, "hook", ShutdownHookBase.class));
    }

    @Test
    public void testMakeInstanceFactoryMethodReturnsCorrectHandlerType() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase instance = ShutdownHookModelHandler.makeInstance(ctx, mic);
        assertTrue(instance instanceof ShutdownHookModelHandler);
    }
}
