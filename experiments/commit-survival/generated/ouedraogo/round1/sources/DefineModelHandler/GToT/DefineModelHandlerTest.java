package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefineModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>public API (constructor, makeInstance, getSupportedModelClass)</li>
 *   <li>normal handling of a well‑formed {@link DefineModel}</li>
 *   <li>edge cases: missing property name, missing class name, class‑loading failure</li>
 *   <li>post‑handle behaviour – property insertion, LifeCycle start, stack consistency</li>
 * </ul>
 *
 * No external mocking framework is used – every collaborator is a tiny concrete
 * implementation that satisfies the required interfaces.
 */
public class DefineModelHandlerTest {

    /* --------------------------------------------------------------
     * Minimal concrete implementations required for the tests
     * -------------------------------------------------------------- */

    /** Simple {@link Context} implementation that stores properties in a map. */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple {@link StatusManager} implementation – just records statuses. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public int getCount() { return statuses.size(); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg, null, Status.INFO)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.INFO)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg, null, Status.WARN)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.WARN)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg, null, Status.ERROR)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.ERROR)); }
    }

    /** Very small {@link Status} implementation used by {@link SimpleStatusManager}. */
    private static class SimpleStatus implements Status {
        private final String message;
        private final Throwable throwable;
        private final int level;

        SimpleStatus(String message, Throwable throwable, int level) {
            this.message = message;
            this.throwable = throwable;
            this.level = level;
        }

        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public int getLevel() { return level; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public String getOrigin() { return null; }
        @Override public void setOrigin(Object origin) {}
    }

    /** Simple {@link PropertyDefiner} that returns a configurable value. */
    public static class TestPropertyDefiner implements PropertyDefiner, LifeCycle {
        private Context context;
        private String propertyValue = "default";
        private boolean started = false;

        public void setPropertyValue(String value) { this.propertyValue = value; }

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public String getPropertyValue() { return propertyValue; }

        // LifeCycle implementation
        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }

        // ContextAware methods (delegated to context)
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public StatusManager getStatusManager() { return null; }
    }

    /** Helper subclass exposing the otherwise protected {@code setClassName}. */
    private static class TestDefineModel extends DefineModel {
        private String className;

        public void setClassName(String className) { this.className = className; }
        @Override public String getClassName() { return className; }
    }

    /* --------------------------------------------------------------
     * Test cases
     * -------------------------------------------------------------- */

    @Test
    public void testMakeInstanceCreatesHandler() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefineModelHandler handler = DefineModelHandler.makeInstance(ctx, mic);
        assertNotNull(handler);
        assertTrue(handler instanceof DefineModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        DefineModelHandler handler = new DefineModelHandler(ctx);
        assertEquals(DefineModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleValidDefineModel() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // make an import so that the short name resolves to the full class name
        mic.addImport("testDefiner", TestPropertyDefiner.class.getName());

        TestDefineModel model = new TestDefineModel();
        model.setName("myProp");
        model.setScopeStr("local");
        model.setClassName("testDefiner"); // short name that will be resolved

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, model);

        // after handle the definer should be on the object stack
        Object top = mic.peekObject();
        assertNotNull(top);
        assertTrue(top instanceof TestPropertyDefiner);
        assertEquals("myProp", handler.propertyName); // internal field is package‑private, access via reflection if needed
    }

    @Test
    public void testHandleMissingPropertyName() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addImport("testDefiner", TestPropertyDefiner.class.getName());

        TestDefineModel model = new TestDefineModel();
        model.setName(""); // missing name
        model.setScopeStr("local");
        model.setClassName("testDefiner");

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, model);

        // inError flag causes early return – stack must stay empty
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testHandleMissingClassName() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        TestDefineModel model = new TestDefineModel();
        model.setName("prop");
        model.setScopeStr("local");
        model.setClassName(""); // missing class name

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, model);

        assertTrue(mic.isObjectStackEmpty());
    }

    @Test(expected = ModelHandlerException.class)
    public void testHandleInstantiationFailureThrowsException() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // deliberately register a non‑existent class name
        mic.addImport("nonexistent", "does.not.Exist");

        TestDefineModel model = new TestDefineModel();
        model.setName("prop");
        model.setScopeStr("local");
        model.setClassName("nonexistent");

        DefineModelHandler handler = new DefineModelHandler(ctx);
        // expect ModelHandlerException because OptionHelper cannot load the class
        handler.handle(mic, model);
    }

    @Test
    public void testPostHandleSetsPropertyAndStartsLifeCycle() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addImport("testDefiner", TestPropertyDefiner.class.getName());

        TestDefineModel model = new TestDefineModel();
        model.setName("myKey");
        model.setScopeStr("local");
        model.setClassName("testDefiner");

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, model);

        // configure the definer to return a concrete value
        TestPropertyDefiner definer = (TestPropertyDefiner) mic.peekObject();
        definer.setPropertyValue("myValue");

        // invoke postHandle – should pop the definer, start it and set property in context
        handler.postHandle(mic, model);

        // definer should have been started (LifeCycle)
        assertTrue(definer.isStarted());

        // property must be present in the context
        assertEquals("myValue", ctx.getProperty("myKey"));
        // stack must be empty after successful pop
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testPostHandleWhenInErrorDoesNothing() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // model with missing name triggers error flag
        TestDefineModel model = new TestDefineModel();
        model.setName("");
        model.setScopeStr("local");
        model.setClassName(TestPropertyDefiner.class.getName());

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, model);

        // ensure error flag is set (object stack must be empty)
        assertTrue(mic.isObjectStackEmpty());

        // call postHandle – nothing should happen, no property added
        handler.postHandle(mic, model);
        assertTrue(ctx.getCopyOfPropertyMap().isEmpty());
    }

    @Test
    public void testPostHandleWarnsWhenTopOfStackIsNotDefiner() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addImport("testDefiner", TestPropertyDefiner.class.getName());

        TestDefineModel model = new TestDefineModel();
        model.setName("warnProp");
        model.setScopeStr("local");
        model.setClassName("testDefiner");

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, model);

        // push a different object on top of the stack
        mic.pushObject(new Object());

        // capture status manager to verify a warning was issued
        SimpleStatusManager sm = (SimpleStatusManager) ctx.getStatusManager();
        int before = sm.getCount();

        handler.postHandle(mic, model);

        // a warning should have been added
        assertEquals(before + 1, sm.getCount());

        // the original definer must still be in the stack (second element)
        assertFalse(mic.isObjectStackEmpty());
        Object top = mic.peekObject();
        assertNotSame(handler.definer, top);
    }
}
