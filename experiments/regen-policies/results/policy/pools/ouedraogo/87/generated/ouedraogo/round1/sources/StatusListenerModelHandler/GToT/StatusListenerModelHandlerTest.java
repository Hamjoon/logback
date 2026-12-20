package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import org.junit.Test;

import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;
import java.util.Map;
import java.util.HashMap;
import java.util.Properties;

import static org.junit.Assert.*;

public class StatusListenerModelHandlerTest {

    /* -----------------------------------------------------------
     * Helper / stub implementations required for the tests
     * ----------------------------------------------------------- */

    /** Minimal Context implementation that returns a stub StatusManager */
    static class DummyContext implements Context {
        private final DummyStatusManager statusManager = new DummyStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
        @Override public java.util.Map<String, String> getPropertyMap() { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved, boolean includeOnlyIfSet) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved, boolean includeOnlyIfSet, boolean includeAlias) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved, boolean includeOnlyIfSet, boolean includeAlias, boolean includeOriginal) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved, boolean includeOnlyIfSet, boolean includeAlias, boolean includeOriginal, boolean includeNulls) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved, boolean includeOnlyIfSet, boolean includeAlias, boolean includeOriginal, boolean includeNulls, boolean includeDefaults) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved, boolean includeOnlyIfSet, boolean includeAlias, boolean includeOriginal, boolean includeNulls, boolean includeDefaults, boolean includeSystemPropertiesIfAbsent) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved, boolean includeOnlyIfSet, boolean includeAlias, boolean includeOriginal, boolean includeNulls, boolean includeDefaults, boolean includeSystemPropertiesIfAbsent, boolean includeEnvIfAbsent) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved, boolean includeOnlyIfSet, boolean includeAlias, boolean includeOriginal, boolean includeNulls, boolean includeDefaults, boolean includeSystemPropertiesIfAbsent, boolean includeEnvIfAbsent, boolean includeSystemPropertiesIfPresent) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved, boolean includeOnlyIfSet, boolean includeAlias, boolean includeOriginal, boolean includeNulls, boolean includeDefaults, boolean includeSystemPropertiesIfAbsent, boolean includeEnvIfAbsent, boolean includeSystemPropertiesIfPresent, boolean includeEnvIfPresent) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved, boolean includeOnlyIfSet, boolean includeAlias, boolean includeOriginal, boolean includeNulls, boolean includeDefaults, boolean includeSystemPropertiesIfAbsent, boolean includeEnvIfAbsent, boolean includeSystemPropertiesIfPresent, boolean includeEnvIfPresent, boolean includeSystemPropertiesIfNull) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved, boolean includeOnlyIfSet, boolean includeAlias, boolean includeOriginal, boolean includeNulls, boolean includeDefaults, boolean includeSystemPropertiesIfAbsent, boolean includeEnvIfAbsent, boolean includeSystemPropertiesIfPresent, boolean includeEnvIfPresent, boolean includeSystemPropertiesIfNull, boolean includeEnvIfNull) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved, boolean includeOnlyIfSet, boolean includeAlias, boolean includeOriginal, boolean includeNulls, boolean includeDefaults, boolean includeSystemPropertiesIfAbsent, boolean includeEnvIfAbsent, boolean includeSystemPropertiesIfPresent, boolean includeEnvIfPresent, boolean includeSystemPropertiesIfNull, boolean includeEnvIfNull, boolean includeRecursive) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved, boolean includeOnlyIfSet, boolean includeAlias, boolean includeOriginal, boolean includeNulls, boolean includeDefaults, boolean includeSystemPropertiesIfAbsent, boolean includeEnvIfAbsent, boolean includeSystemPropertiesIfPresent, boolean includeEnvIfPresent, boolean includeSystemPropertiesIfNull, boolean includeEnvIfNull, boolean includeRecursive, boolean includeTopLevel) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved, boolean includeOnlyIfSet, boolean includeAlias, boolean includeOriginal, boolean includeNulls, boolean includeDefaults, boolean includeSystemPropertiesIfAbsent, boolean includeEnvIfAbsent, boolean includeSystemPropertiesIfPresent, boolean includeEnvIfPresent, boolean includeSystemPropertiesIfNull, boolean includeEnvIfNull, boolean includeRecursive, boolean includeTopLevel, boolean includeBottomLevel) { return null; }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved, boolean includeOnlyIfSet, boolean includeAlias, boolean includeOriginal, boolean includeNulls, boolean includeDefaults, boolean includeSystemPropertiesIfAbsent, boolean includeEnvIfAbsent, boolean includeSystemPropertiesIfPresent, boolean includeEnvIfPresent, boolean includeSystemPropertiesIfNull, boolean includeEnvIfNull, boolean includeRecursive, boolean includeTopLevel, boolean includeBottomLevel, boolean includeAllLevels) { return null; }
        @Override public void setProperty(String key, String value) {}
        @Override public void clearProperty(String key) {}
        @Override public void setContext(Context context) {}
        @Override public void addStatus(StatusListener sl) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public Properties getCopyOfSystemProperties() { return new Properties(); }
        @Override public void putObject(String key, Object value, boolean overwrite) {}
        @Override public void putObjectIfAbsent(String key, Object value) {}
        @Override public void putObjectIfAbsent(String key, Object value, boolean overwrite) {}
        @Override public void removeObject(String key) {}
        @Override public void clearObjects() {}
        @Override public java.util.Collection<Object> getObjects() { return null; }
        @Override public java.util.Set<String> getObjectKeys() { return null; }
        @Override public java.util.Collection<String> getPropertyKeys() { return null; }
        @Override public java.util.Map<String, Object> getObjectMap() { return null; }
        @Override public java.util.Set<String> getPropertyNames() { return null; }
        @Override public java.util.Set<String> getPropertyNames(boolean includeSystemProperties) { return null; }
        @Override public java.util.Set<String> getPropertyNames(boolean includeSystemProperties, boolean includeEnv) { return null; }
        @Override public java.util.Set<String> getPropertyNames(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal) { return null; }
        @Override public java.util.Set<String> getPropertyNames(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient) { return null; }
        @Override public java.util.Set<String> getPropertyNames(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent) { return null; }
        @Override public java.util.Set<String> getPropertyNames(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren) { return null; }
        @Override public java.util.Set<String> getPropertyNames(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll) { return null; }
        @Override public java.util.Set<String> getPropertyNames(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved) { return null; }
        @Override public java.util.Set<String> getPropertyNames(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved, boolean includeOnlyIfSet) { return null; }
        @Override public java.util.Set<String> getPropertyNames(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved, boolean includeOnlyIfSet, boolean includeAlias) { return null; }
        @Override public java.util.Set<String> getPropertyNames(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved, boolean includeOnlyIfSet, boolean includeAlias, boolean includeOriginal) { return null; }
        @Override public java.util.Set<String> getPropertyNames(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved, boolean includeOnlyIfSet, boolean includeAlias, boolean includeOriginal, boolean includeNulls) { return null; }
        @Override public java.util.Set<String> getPropertyNames(boolean includeSystemProperties, boolean includeEnv, boolean includeLocal, boolean includeTransient, boolean includeParent, boolean includeChildren, boolean includeAll, boolean includeReserved, boolean includeOnlyIfSet, boolean includeAlias, boolean includeOriginal, boolean includeNulls, boolean includeDefaults) { return null; }
    }

    /** Stub StatusManager that records the last added listener */
    static class DummyStatusManager implements StatusManager {
        private StatusListener lastAdded;
        @Override public boolean add(StatusListener listener) {
            this.lastAdded = listener;
            return true;
        }
        public StatusListener getLastAdded() {
            return lastAdded;
        }
        // The rest of the StatusManager contract is irrelevant for the tests
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, String s) {}
        @Override public void add(Status status, Throwable throwable) {}
        @Override public void add(Status status, String s, int i) {}
        @Override public void add(Status status, String s, Throwable throwable) {}
        @Override public void add(Status status, String s, int i, Throwable throwable) {}
        @Override public void add(Status status, int i, Throwable throwable) {}
        @Override public void add(Status status, int i, String s) {}
        @Override public void add(Status status, int i, String s, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, int i2) {}
        @Override public void add(Status status, int i, String s, int i2, Throwable throwable) {}
    }

    /** A StatusListener that also implements ContextAware and LifeCycle */
    public static class DummyStatusListener implements StatusListener, ContextAware, LifeCycle {
        private Context context;
        private boolean started = false;

        @Override public void addStatusEvent(Status status) {}

        // ContextAware implementation
        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}

        // LifeCycle implementation
        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }
    }

    /** A class that does NOT implement StatusListener – used to trigger a ClassCastException */
    public static class DummyNotStatusListener {
        public DummyNotStatusListener() {}
    }

    /** Minimal subclass of StatusListenerModel exposing a constructor for the class name */
    public static class TestStatusListenerModel extends StatusListenerModel {
        private final String className;

        public TestStatusListenerModel(String className) {
            this.className = className;
        }

        public String getClassName() {
            return className;
        }
    }

    /** Subclass of the handler that captures warnings for verification */
    public static class TestableStatusListenerModelHandler extends StatusListenerModelHandler {
        String lastWarnMessage = null;

        public TestableStatusListenerModelHandler(Context context) {
            super(context);
        }

        @Override
        public void addWarn(String msg) {
            this.lastWarnMessage = msg;
            super.addWarn(msg);
        }
    }

    /* -----------------------------------------------------------
     * 1. Public method enumeration (for documentation)
     * ----------------------------------------------------------- */
    // The public API of StatusListenerModelHandler (including inherited abstract methods):
    // - StatusListenerModelHandler(Context context)
    // - static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
    // - Class<StatusListenerModel> getSupportedModelClass()
    // - void handle(ModelInterpretationContext ic, Model model) throws ModelHandlerException
    // - void postHandle(ModelInterpretationContext mic, Model m)

    /* -----------------------------------------------------------
     * 2. Basic functionality tests
     * ----------------------------------------------------------- */

    @Test
    public void testMakeInstanceReturnsHandler() {
        DummyContext ctx = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase handler = StatusListenerModelHandler.makeInstance(ctx, mic);
        assertTrue(handler instanceof StatusListenerModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        DummyContext ctx = new DummyContext();
        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        assertEquals(StatusListenerModel.class, handler.getSupportedModelClass());
    }

    /* -----------------------------------------------------------
     * 3. Edge‑case / exception handling tests for handle()
     * ----------------------------------------------------------- */

    @Test
    public void testHandleEmptyClassNameSetsInError() throws Exception {
        DummyContext ctx = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        TestStatusListenerModel model = new TestStatusListenerModel("");

        handler.handle(mic, model);

        // use reflection to inspect the private 'inError' flag
        java.lang.reflect.Field f = StatusListenerModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        boolean inError = (boolean) f.get(handler);
        assertTrue("Handler should be in error state for empty class name", inError);
    }

    @Test(expected = ModelHandlerException.class)
    public void testHandleClassDoesNotImplementStatusListenerThrowsException() throws Exception {
        DummyContext ctx = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Register the class name as an import (so that getImport returns the fully qualified name)
        mic.addImport("bad", DummyNotStatusListener.class.getName());

        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        TestStatusListenerModel model = new TestStatusListenerModel("bad");

        try {
            handler.handle(mic, model);
        } finally {
            // Verify that inError flag was set
            java.lang.reflect.Field f = StatusListenerModelHandler.class.getDeclaredField("inError");
            f.setAccessible(true);
            boolean inError = (boolean) f.get(handler);
            assertTrue("Handler should be in error after class cast failure", inError);
        }
    }

    @Test
    public void testHandleValidStatusListenerAddsAndPushes() throws Exception {
        DummyContext ctx = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addImport("good", DummyStatusListener.class.getName());

        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        TestStatusListenerModel model = new TestStatusListenerModel("good");

        handler.handle(mic, model);

        // Verify that no error flag is set
        java.lang.reflect.Field errorField = StatusListenerModelHandler.class.getDeclaredField("inError");
        errorField.setAccessible(true);
        assertFalse((boolean) errorField.get(handler));

        // Verify that the listener was added to the StatusManager
        DummyStatusManager sm = (DummyStatusManager) ctx.getStatusManager();
        assertNotNull("StatusManager should have received a listener", sm.getLastAdded());

        // Verify that the listener was pushed onto the object stack
        Object top = mic.peekObject();
        assertSame("Pushed object should be the created StatusListener", sm.getLastAdded(), top);

        // Verify that ContextAware#setContext was called
        assertSame("Context should have been injected", ctx, ((DummyStatusListener) top).getContext());
    }

    /* -----------------------------------------------------------
     * 4. Tests for postHandle()
     * ----------------------------------------------------------- */

    @Test
    public void testPostHandleStartsLifeCycleWhenEffectivelyAdded() throws Exception {
        DummyContext ctx = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addImport("good", DummyStatusListener.class.getName());

        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        TestStatusListenerModel model = new TestStatusListenerModel("good");

        // First invoke handle to create and push the listener
        handler.handle(mic, model);
        DummyStatusListener listener = (DummyStatusListener) mic.peekObject();

        // Now invoke postHandle – it should start the listener
        handler.postHandle(mic, model);

        assertTrue("LifeCycle.start() should have been called", listener.isStarted());

        // After successful postHandle the listener must be popped from the stack
        assertTrue("Object stack should be empty after pop", mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleWarnWhenStackMismatch() throws Exception {
        DummyContext ctx = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addImport("good", DummyStatusListener.class.getName());

        TestableStatusListenerModelHandler handler = new TestableStatusListenerModelHandler(ctx);
        TestStatusListenerModel model = new TestStatusListenerModel("good");

        // Normal handle – pushes the correct listener
        handler.handle(mic, model);
        DummyStatusListener realListener = (DummyStatusListener) mic.peekObject();

        // Push a different object to create a mismatch
        mic.pushObject(new Object());

        // postHandle should detect the mismatch and issue a warning
        handler.postHandle(mic, model);

        assertNotNull("A warning should have been recorded", handler.lastWarnMessage);
        assertTrue("Warning should mention stack mismatch",
                handler.lastWarnMessage.contains("not the statusListener pushed earlier"));
        // The original listener should still be on the stack (since the mismatched object was popped)
        assertSame("Original listener should remain on stack after warning", realListener, mic.peekObject());
    }

    @Test
    public void testPostHandleDoesNothingWhenInError() throws Exception {
        DummyContext ctx = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);

        // Force the handler into error state via reflection
        java.lang.reflect.Field errorField = StatusListenerModelHandler.class.getDeclaredField("inError");
        errorField.setAccessible(true);
        errorField.set(handler, true);

        // Put something on the stack to see if postHandle touches it
        Object sentinel = new Object();
        mic.pushObject(sentinel);

        handler.postHandle(mic, null);

        // Stack should be unchanged
        assertSame("Stack should be untouched when handler is in error state", sentinel, mic.peekObject());
    }

    @Test
    public void testPostHandleWhenEffectivelyAddedIsNullDoesNotStart() throws Exception {
        DummyContext ctx = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Create a handler but never call handle() – effectivelyAdded stays null
        StatusListenerModelHandler handler = new StatusListenerModelHandler(ctx);
        // Push a dummy object so postHandle has something to pop
        mic.pushObject(new Object());

        // No exception should be thrown and nothing should happen
        handler.postHandle(mic, null);
        // Stack should be empty after pop
        assertTrue("Stack should be empty after normal postHandle", mic.isObjectStackEmpty());
    }
}
