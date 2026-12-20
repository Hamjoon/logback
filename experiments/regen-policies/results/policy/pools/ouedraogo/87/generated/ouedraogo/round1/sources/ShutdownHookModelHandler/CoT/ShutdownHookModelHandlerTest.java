package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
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
import org.junit.Before;
import org.junit.Test;

import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ShutdownHookModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constructor and static factory method.</li>
 *   <li>Protected {@code getSupportedModelClass()}.</li>
 *   <li>Normal handling of a valid shutdown‑hook class name (default and old name).</li>
 *   <li>Behaviour when an invalid class name is supplied (error path).</li>
 *   <li>postHandle processing – correct pop of the hook and safe handling when the top of the stack is not the hook.</li>
 * </ul>
 *
 * No external mocking frameworks are used – all required objects are real
 * implementations or tiny test‑doubles defined in this file.
 */
public class ShutdownHookModelHandlerTest {

    /** Minimal {@link Context} implementation required for the tests. */
    private static class SimpleContext implements Context {

        private final StatusManagerStub statusManager = new StatusManagerStub();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Very small {@link StatusManager} stub – it only satisfies the interface. */
    private static class StatusManagerStub implements ch.qos.logback.core.status.StatusManager {
        @Override public void add(Status status) {}
        @Override public void add(com.google.common.base.Optional<Status> status) {}
        @Override public boolean add(Status status, int i) { return false; }
        @Override public boolean add(Status status, int i, boolean b) { return false; }
        @Override public void add(Status status, boolean b) {}
        @Override public int getCount() { return 0; }
        @Override public java.util.List<Status> getCopyOfStatusList() { return java.util.Collections.emptyList(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(com.google.common.base.Optional<Status> status, boolean b) {}
    }

    /** Test‑specific subclass of {@link ShutdownHookModel} that lets us set the class name. */
    private static class TestShutdownHookModel extends ShutdownHookModel {
        private String className;

        TestShutdownHookModel(String className) {
            this.className = className;
        }

        @Override
        public String getClassName() {
            return className;
        }
    }

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private ShutdownHookModelHandler handler;

    @Before
    public void setUp() {
        context = new SimpleContext();
        mic = new ModelInterpretationContext(context);
        handler = new ShutdownHookModelHandler(context);
    }

    /** Helper to read the private field {@code hook} via reflection. */
    private ShutdownHookBase getHookViaReflection() throws Exception {
        java.lang.reflect.Field f = ShutdownHookModelHandler.class.getDeclaredField("hook");
        f.setAccessible(true);
        return (ShutdownHookBase) f.get(handler);
    }

    /** Helper to read the private field {@code inError} via reflection. */
    private boolean isInErrorViaReflection() throws Exception {
        java.lang.reflect.Field f = ShutdownHookModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        return f.getBoolean(handler);
    }

    /* --------------------------------------------------------------
     *  Tests for public API (constructor, static factory, protected method)
     * -------------------------------------------------------------- */

    @Test
    public void constructor_shouldCreateInstance() {
        assertNotNull(handler);
    }

    @Test
    public void makeInstance_shouldReturnShutdownHookModelHandler() {
        ModelHandlerBase instance = ShutdownHookModelHandler.makeInstance(context, mic);
        assertTrue(instance instanceof ShutdownHookModelHandler);
    }

    @Test
    public void getSupportedModelClass_shouldReturnShutdownHookModelClass() throws Exception {
        java.lang.reflect.Method m = ShutdownHookModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<ShutdownHookModel> clazz = (Class<ShutdownHookModel>) m.invoke(handler);
        assertEquals(ShutdownHookModel.class, clazz);
    }

    /* --------------------------------------------------------------
     *  Normal handling – default class name (null / empty)
     * -------------------------------------------------------------- */

    @Test
    public void handle_withNullClassName_shouldInstantiateDefaultShutdownHook() throws Exception {
        TestShutdownHookModel model = new TestShutdownHookModel(null);
        handler.handle(mic, model);

        // after handling the hook must be on the mic stack
        Object top = mic.peekObject();
        assertTrue(top instanceof DefaultShutdownHook);

        // internal fields should reflect successful creation
        assertFalse(isInErrorViaReflection());
        assertNotNull(getHookViaReflection());
        assertTrue(getHookViaReflection() instanceof DefaultShutdownHook);
    }

    @Test
    public void handle_withEmptyClassName_shouldInstantiateDefaultShutdownHook() throws Exception {
        TestShutdownHookModel model = new TestShutdownHookModel("   "); // spaces only
        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertTrue(top instanceof DefaultShutdownHook);
        assertFalse(isInErrorViaReflection());
    }

    /* --------------------------------------------------------------
     *  Old class name – should be renamed to the default and a warning logged
     * -------------------------------------------------------------- */

    @Test
    public void handle_withOldClassName_shouldRenameAndCreateDefaultHook() throws Exception {
        TestShutdownHookModel model = new TestShutdownHookModel(ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME);
        handler.handle(mic, model);

        Object top = mic.peekObject();
        assertTrue(top instanceof DefaultShutdownHook);
        assertFalse(isInErrorViaReflection());
    }

    /* --------------------------------------------------------------
     *  Invalid class name – should set inError flag and not push anything
     * -------------------------------------------------------------- */

    @Test
    public void handle_withInvalidClassName_shouldSetInErrorAndLeaveStackEmpty() throws Exception {
        TestShutdownHookModel model = new TestShutdownHookModel("non.existent.ClassName");
        handler.handle(mic, model);

        assertTrue(isInErrorViaReflection());
        assertTrue(mic.isObjectStackEmpty());
    }

    /* --------------------------------------------------------------
     *  postHandle normal flow – hook removed from stack, added to ContextUtil
     * -------------------------------------------------------------- */

    @Test
    public void postHandle_normalFlow_shouldPopHookFromStack() throws Exception {
        // first invoke handle with a valid model so that a hook is on the stack
        TestShutdownHookModel model = new TestShutdownHookModel(null);
        handler.handle(mic, model);
        assertFalse(mic.isObjectStackEmpty());

        // now call postHandle – it should pop the hook
        handler.postHandle(mic, model);
        assertTrue(mic.isObjectStackEmpty());
        assertFalse(isInErrorViaReflection());
    }

    /* --------------------------------------------------------------
     *  postHandle when top of stack is NOT the hook – should keep stack unchanged
     * -------------------------------------------------------------- */

    @Test
    public void postHandle_whenTopIsNotHook_shouldLeaveStackIntact() throws Exception {
        // push a dummy object first
        String dummy = "dummy";
        mic.pushObject(dummy);

        // now handle a valid model – this will push the hook on top of the dummy
        TestShutdownHookModel model = new TestShutdownHookModel(null);
        handler.handle(mic, model);

        // deliberately replace the top with another object to simulate mismatch
        mic.popObject(); // remove the hook
        mic.pushObject("anotherObject");

        // postHandle should detect the mismatch and NOT pop the mismatched object
        handler.postHandle(mic, model);
        assertFalse(mic.isObjectStackEmpty());

        // the object that remains should be the one we pushed last ("anotherObject")
        assertEquals("anotherObject", mic.peekObject());
    }

    /* --------------------------------------------------------------
     *  postHandle when handler is in error state – should be a no‑op
     * -------------------------------------------------------------- */

    @Test
    public void postHandle_whenInError_shouldDoNothing() throws Exception {
        // force an error state by handling an invalid class name
        TestShutdownHookModel badModel = new TestShutdownHookModel("non.existent.ClassName");
        handler.handle(mic, badModel);
        assertTrue(isInErrorViaReflection());

        // push something on the stack – it must stay there after postHandle
        mic.pushObject("stillHere");
        handler.postHandle(mic, badModel);
        assertFalse(mic.isObjectStackEmpty());
        assertEquals("stillHere", mic.peekObject());
    }
}
