package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ShutdownHookModelHandler}.
 *
 * The suite follows the requested steps:
 * <ol>
 *   <li>List public methods.</li>
 *   <li>Provide a basic test for each method.</li>
 *   <li>Identify edge‑cases and exception scenarios.</li>
 *   <li>Write dedicated tests for those scenarios.</li>
 *   <li>Combine everything into a single test class.</li>
 * </ol>
 *
 * No external mocking frameworks are used – all required collaborators are
 * implemented as tiny concrete test doubles.
 */
public class ShutdownHookModelHandlerTest {

    /* --------------------------------------------------------------------- *
     *  1.  PUBLIC METHODS OF ShutdownHookModelHandler
     * --------------------------------------------------------------------- *
     *
     *   public ShutdownHookModelHandler(Context context)
     *   public static ModelHandlerBase makeInstance(Context context,
     *                                               ModelInterpretationContext mic)
     *   protected Class<ShutdownHookModel> getSupportedModelClass()
     *   public void handle(ModelInterpretationContext mic, Model model)
     *   public void postHandle(ModelInterpretationContext mic,
     *                          Model model) throws ModelHandlerException
     *
     * --------------------------------------------------------------------- */

    /* --------------------------------------------------------------------- *
     *  Helper test doubles
     * --------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation that stores objects in a map. */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private String name = "test-context";
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /** Very small {@link StatusManager} that records the messages it receives. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void add(Status status, int i) { add(status); }
        @Override public void addInfo(String msg, int i) { addInfo(msg); }
        @Override public void addWarn(String msg, int i) { addWarn(msg); }
        @Override public void addError(String msg, int i) { addError(msg); }
        @Override public void addInfo(String msg, Throwable ex, int i) { addInfo(msg, ex); }
        @Override public void addWarn(String msg, Throwable ex, int i) { addWarn(msg, ex); }
        @Override public void addError(String msg, Throwable ex, int i) { addError(msg, ex); }

        List<String> getAllMessages() {
            List<String> msgs = new ArrayList<>();
            for (Status s : statuses) {
                msgs.add(s.getMessage());
            }
            return msgs;
        }
    }

    /** Very small {@link Status} implementation – only the message is needed. */
    private static class SimpleStatus extends Status {
        private final String message;
        SimpleStatus(String msg) { this.message = msg; }
        SimpleStatus(String msg, Throwable t) { super(t); this.message = msg; }
        @Override public String getMessage() { return message; }
        @Override public int getLevel() { return 0; }
    }

    /** Helper to expose private fields via reflection. */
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

    /* --------------------------------------------------------------------- *
     *  2.  BASIC TESTS FOR EACH PUBLIC METHOD
     * --------------------------------------------------------------------- */

    @Test
    public void testConstructorCreatesInstance() {
        SimpleContext ctx = new SimpleContext();
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        assertNotNull(handler);
        assertEquals(ctx, handler.getContext());
    }

    @Test
    public void testMakeInstanceReturnsHandler() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase mhb = ShutdownHookModelHandler.makeInstance(ctx, mic);
        assertTrue(mhb instanceof ShutdownHookModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        Class<?> clazz = handler.getSupportedModelClass();
        assertEquals(ShutdownHookModel.class, clazz);
    }

    @Test
    public void testHandleWithNullClassNameUsesDefault() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        ShutdownHookModel model = new ShutdownHookModel();
        // className is null by default
        handler.handle(mic, model);

        // hook should be an instance of DefaultShutdownHook
        ShutdownHookBase hook = (ShutdownHookBase) getPrivateField(handler, "hook");
        assertNotNull(hook);
        assertTrue(hook instanceof DefaultShutdownHook);

        // the same hook must be on top of the MIC stack
        assertSame(hook, mic.peekObject());
    }

    @Test
    public void testHandleWithEmptyClassNameUsesDefault() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Create a model whose className is an empty string.
        ShutdownHookModel model = new ShutdownHookModel() {
            @Override public String getClassName() { return ""; }
        };
        // Since the real ShutdownHookModel does not expose getClassName(),
        // we create an anonymous subclass that overrides it.
        handler.handle(mic, model);

        ShutdownHookBase hook = (ShutdownHookBase) getPrivateField(handler, "hook");
        assertNotNull(hook);
        assertTrue(hook instanceof DefaultShutdownHook);
        assertSame(hook, mic.peekObject());
    }

    @Test
    public void testHandleWithOldClassNameRenamed() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Register an import that maps the old name to itself (no change)
        mic.addImport(ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME,
                      ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME);

        // Model returning the old class name
        ShutdownHookModel model = new ShutdownHookModel() {
            @Override public String getClassName() { return ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME; }
        };

        handler.handle(mic, model);

        // The handler should have logged a rename warning (we can check status manager)
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        List<String> msgs = sm.getAllMessages();
        boolean foundRenameWarning = msgs.stream()
                .anyMatch(m -> m.contains(ShutdownHookModelHandler.RENAME_WARNING));
        assertTrue("Rename warning should be logged", foundRenameWarning);

        // The instantiated hook must be the default one
        ShutdownHookBase hook = (ShutdownHookBase) getPrivateField(handler, "hook");
        assertNotNull(hook);
        assertTrue(hook instanceof DefaultShutdownHook);
        assertSame(hook, mic.peekObject());
    }

    @Test
    public void testHandleWithInvalidClassNameSetsError() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Model that returns a non‑existent class name
        ShutdownHookModel model = new ShutdownHookModel() {
            @Override public String getClassName() { return "non.existent.ClassName"; }
        };

        handler.handle(mic, model);

        // inError flag should be true
        boolean inError = (boolean) getPrivateField(handler, "inError");
        assertTrue(inError);

        // No hook should have been pushed onto the MIC stack
        assertTrue(mic.isObjectStackEmpty());

        // An error status must have been recorded
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        List<String> msgs = sm.getAllMessages();
        boolean foundError = msgs.stream()
                .anyMatch(m -> m.contains("Could not create a shutdown hook"));
        assertTrue("An error status should be recorded", foundError);
    }

    @Test
    public void testPostHandleRegistersHookWhenNoError() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // First call handle() with default class name to create a proper hook
        ShutdownHookModel model = new ShutdownHookModel();
        handler.handle(mic, model);

        // Ensure no error flag
        assertFalse((boolean) getPrivateField(handler, "inError"));

        // Now invoke postHandle()
        handler.postHandle(mic, model);

        // The hook thread should be stored in the context under the constant key
        Object threadObj = ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD);
        assertNotNull("Shutdown hook thread should be stored in context", threadObj);
        assertTrue(threadObj instanceof Thread);
        Thread hookThread = (Thread) threadObj;
        assertEquals("Logback shutdown hook [" + ctx.getName() + "]", hookThread.getName());

        // The MIC stack must be empty after pop
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleWhenTopObjectNotHookLogsWarn() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Normal handle to push a correct hook
        ShutdownHookModel model = new ShutdownHookModel();
        handler.handle(mic, model);

        // Replace the top of the stack with a different object
        mic.popObject();
        mic.pushObject(new Object()); // wrong object

        // Call postHandle – it should notice the mismatch and log a warning
        handler.postHandle(mic, model);

        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        List<String> msgs = sm.getAllMessages();
        boolean foundWarn = msgs.stream()
                .anyMatch(m -> m.contains("The object on the top the of the stack is not the hook object"));
        assertTrue("A warning about mismatched object should be logged", foundWarn);

        // Because of the mismatch, the shutdown hook thread must NOT be registered
        assertNull(ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));
        // The wrong object should still be on the stack
        assertFalse(mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleWhenInErrorDoesNothing() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Force inError = true via reflection
        setPrivateField(handler, "inError", true);

        // Call postHandle – it should return immediately
        handler.postHandle(mic, null);

        // No thread should be added to context
        assertNull(ctx.getObject(CoreConstants.SHUTDOWN_HOOK_THREAD));
        // Stack should stay untouched (still empty)
        assertTrue(mic.isObjectStackEmpty());
    }

    /* --------------------------------------------------------------------- *
     *  3.  EDGE‑CASE & EXCEPTION SCENARIOS (identified above)
     * --------------------------------------------------------------------- *
     *
     * The tests `testHandleWithInvalidClassNameSetsError`,
     * `testHandleWithOldClassNameRenamed`,
     * `testPostHandleWhenTopObjectNotHookLogsWarn`,
     * and `testPostHandleWhenInErrorDoesNothing`
     * cover the identified edge cases and exceptional paths.
     * --------------------------------------------------------------------- */
}
