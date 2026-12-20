package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.hook.ShutdownHook;
import ch.qos.logback.core.hook.ShutdownHookBase;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ScanException;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Test suite for {@link ShutdownHookModelHandler}.
 *
 * The tests use lightweight concrete implementations of {@link Context},
 * {@link StatusManager} and {@link Status} that are defined inside this file.
 * No external mocking frameworks are used – the objects are real instances.
 */
public class ShutdownHookModelHandlerTest {

    /* -----------------------------------------------------------
     *  Simple concrete implementations of Logback core interfaces
     * ----------------------------------------------------------- */

    /** Minimal {@link Status} implementation that only stores a message. */
    static class SimpleStatus implements Status {
        private final String message;
        SimpleStatus(String message) { this.message = message; }

        @Override public String getMessage() { return message; }
        @Override public Level getLevel() { return null; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Object getOrigin() { return null; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public String toString() { return message; }
    }

    /** Minimal {@link StatusManager} that records every status that is added. */
    static class SimpleStatusManager implements StatusManager {
        final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        // The real interface contains many more methods; they are not needed for the tests.
        @Override public List<Status> getCopyOfStatusList() { return Collections.unmodifiableList(statuses); }
        @Override public void addInfo(String msg) { add(new SimpleStatus("[INFO] " + msg)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus("[INFO] " + msg + " : " + ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus("[WARN] " + msg)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus("[WARN] " + msg + " : " + ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus("[ERROR] " + msg)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus("[ERROR] " + msg + " : " + ex)); }

        // Unused methods – provide empty implementations
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, boolean b) {}
        @Override public void add(Status status, int i, boolean b, boolean b2) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14) {}
    }

    /** Very small {@link Context} implementation that only stores a {@link StatusManager}. */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Properties props = new Properties();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private String name = "simpleContext";

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return props.getProperty(key); }
        @Override public void putProperty(String key, String value) { props.setProperty(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() {
            Map<String, String> copy = new HashMap<>();
            for (String name : props.stringPropertyNames()) {
                copy.put(name, props.getProperty(name));
            }
            return copy;
        }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /* -----------------------------------------------------------
     *  Helper subclass to control the class name supplied to the handler
     * ----------------------------------------------------------- */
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

    /* -----------------------------------------------------------
     *  Utility methods for the tests
     * ----------------------------------------------------------- */

    /** Retrieves the private {@code inError} flag via reflection. */
    private boolean getInErrorFlag(ShutdownHookModelHandler handler) throws Exception {
        java.lang.reflect.Field f = ShutdownHookModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        return f.getBoolean(handler);
    }

    /** Retrieves the private {@code hook} field via reflection. */
    private ShutdownHook getHookField(ShutdownHookModelHandler handler) throws Exception {
        java.lang.reflect.Field f = ShutdownHookModelHandler.class.getDeclaredField("hook");
        f.setAccessible(true);
        return (ShutdownHook) f.get(handler);
    }

    /** Returns the list of warning messages recorded in the handler's status manager. */
    private List<String> getWarnMessages(ShutdownHookModelHandler handler) {
        SimpleStatusManager sm = (SimpleStatusManager) ((SimpleContext) handler.getContext()).getStatusManager();
        List<String> warns = new ArrayList<>();
        for (Status s : sm.getCopyOfStatusList()) {
            if (s.getMessage().startsWith("[WARN]")) {
                warns.add(s.getMessage().replace("[WARN] ", ""));
            }
        }
        return warns;
    }

    /** Returns the list of info messages recorded in the handler's status manager. */
    private List<String> getInfoMessages(ShutdownHookModelHandler handler) {
        SimpleStatusManager sm = (SimpleStatusManager) ((SimpleContext) handler.getContext()).getStatusManager();
        List<String> infos = new ArrayList<>();
        for (Status s : sm.getCopyOfStatusList()) {
            if (s.getMessage().startsWith("[INFO]")) {
                infos.add(s.getMessage().replace("[INFO] ", ""));
            }
        }
        return infos;
    }

    /* -----------------------------------------------------------
     *  Test cases
     * ----------------------------------------------------------- */

    @Test
    public void testMakeInstanceCreatesHandler() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase handler = ShutdownHookModelHandler.makeInstance(ctx, mic);
        assertTrue(handler instanceof ShutdownHookModelHandler);
        assertSame(ctx, handler.getContext());
    }

    @Test
    public void testHandleUsesDefaultClassWhenClassNameIsNullOrEmpty() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);

        // className == null (simulated by passing null)
        TestShutdownHookModel model = new TestShutdownHookModel(null);
        handler.handle(mic, model);

        // the hook should be a DefaultShutdownHook
        Object top = mic.peekObject();
        assertNotNull(top);
        assertTrue(top instanceof DefaultShutdownHook);

        // verify that an informational message about assuming the default class was logged
        List<String> infos = getInfoMessages(handler);
        assertThat(infos, Matchers.hasItem(Matchers.containsString("Assuming className [" + ShutdownHookModelHandler.DEFAULT_SHUTDOWN_HOOK_CLASSNAME + "]")));
    }

    @Test
    public void testHandleRenamesOldClassAndEmitsWarning() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // import map is empty – the handler will use the raw name and then replace it
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);

        TestShutdownHookModel model = new TestShutdownHookModel(ShutdownHookModelHandler.OLD_SHUTDOWN_HOOK_CLASSNAME);
        handler.handle(mic, model);

        // Hook should still be a DefaultShutdownHook (old name renamed)
        Object top = mic.peekObject();
        assertTrue(top instanceof DefaultShutdownHook);

        // Two warnings should be present: the rename warning and the “please use the new class name”
        List<String> warns = getWarnMessages(handler);
        assertThat(warns, Matchers.hasItem(ShutdownHookModelHandler.RENAME_WARNING));
        assertThat(warns, Matchers.hasItem("Please use the new class name"));
    }

    @Test
    public void testHandleWhenClassIsIncompatibleSetsInError() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);

        // java.lang.String does NOT extend ShutdownHookBase → should cause IncompatibleClassException
        TestShutdownHookModel model = new TestShutdownHookModel("java.lang.String");
        handler.handle(mic, model);

        // inError flag must be true
        assertTrue(getInErrorFlag(handler));

        // No object should have been pushed onto the stack
        assertTrue(mic.isObjectStackEmpty());

        // An error status should have been recorded
        SimpleStatusManager sm = (SimpleStatusManager) ((SimpleContext) ctx).getStatusManager();
        boolean hasError = sm.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().startsWith("[ERROR]"));
        assertTrue("Expected an error status", hasError);
    }

    @Test
    public void testPostHandlePopsHookWhenStackIsCorrect() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);

        // Normal handling – default class
        TestShutdownHookModel model = new TestShutdownHookModel(null);
        handler.handle(mic, model);
        assertFalse(mic.isObjectStackEmpty()); // hook is on the stack

        // postHandle should remove the hook and register it via ContextUtil
        handler.postHandle(mic, model);
        assertTrue(mic.isObjectStackEmpty());

        // No warning should have been added during postHandle
        List<String> warns = getWarnMessages(handler);
        assertTrue(warns.isEmpty());
    }

    @Test
    public void testPostHandleWarnsWhenTopObjectIsNotHook() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);

        // Normal handle to create and push the correct hook
        TestShutdownHookModel model = new TestShutdownHookModel(null);
        handler.handle(mic, model);
        assertFalse(mic.isObjectStackEmpty());

        // Replace the top object with a dummy one
        mic.popObject(); // remove the real hook
        mic.pushObject("dummy object");

        // Now invoke postHandle – it should notice the mismatch and log a warning
        handler.postHandle(mic, model);

        List<String> warns = getWarnMessages(handler);
        assertThat(warns, Matchers.hasItem(Matchers.containsString("The object on the top the of the stack is not the hook object pushed earlier.")));
        // The dummy object should still be on the stack
        assertEquals("dummy object", mic.peekObject());
    }

    @Test
    public void testPostHandleDoesNothingWhenInErrorIsTrue() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ShutdownHookModelHandler handler = new ShutdownHookModelHandler(ctx);

        // Force an error condition by providing an incompatible class name
        TestShutdownHookModel model = new TestShutdownHookModel("java.lang.String");
        handler.handle(mic, model);
        assertTrue(getInErrorFlag(handler));

        // The stack should be empty because handle aborted before pushing anything
        assertTrue(mic.isObjectStackEmpty());

        // Call postHandle – it must simply return without touching the stack
        handler.postHandle(mic, model);
        assertTrue(mic.isObjectStackEmpty());

        // No additional warnings should be added
        List<String> warns = getWarnMessages(handler);
        assertTrue(warns.isEmpty());
    }
}
