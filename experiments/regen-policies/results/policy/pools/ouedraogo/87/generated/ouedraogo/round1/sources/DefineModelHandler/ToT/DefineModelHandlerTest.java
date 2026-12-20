package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 tests for {@link DefineModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>supported model class</li>
 *   <li>handling of missing attributes (name / class name)</li>
 *   <li>successful instantiation of a {@link PropertyDefiner}</li>
 *   <li>post‑handle logic – normal flow, mismatched stack object and null property value</li>
 *   <li>verification that a {@link LifeCycle} is started</li>
 * </ul>
 *
 * No external mocking framework is used; only concrete test doubles that
 * implement the required library interfaces are created.
 */
public class DefineModelHandlerTest {

    /* --------------------------------------------------------------------- */
    /*  Test doubles                                                       */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation used by the tests. */
    static class SimpleContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> importMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { }
        @Override public void addImport(String stem, String fqcn) { importMap.put(stem, fqcn); }
        @Override public Map<String, String> getImportMapCopy() { return new HashMap<>(importMap); }
        @Override public String getImport(String stem) { return importMap.get(stem); }
        @Override public java.util.function.Supplier<? extends ch.qos.logback.core.joran.GenericXMLConfigurator> getConfiguratorSupplier() { return null; }
        @Override public void setConfiguratorSupplier(java.util.function.Supplier<? extends ch.qos.logback.core.joran.GenericXMLConfigurator> configuratorSupplier) { }
    }

    /** Simple {@link PropertyDefiner} that can be configured to return a value or null. */
    static class SimplePropertyDefiner extends ch.qos.logback.core.ContextAwareBase implements PropertyDefiner, LifeCycle {

        private String propertyValue;
        private boolean started = false;

        public SimplePropertyDefiner(String propertyValue) {
            this.propertyValue = propertyValue;
        }

        @Override public String getPropertyValue() { return propertyValue; }

        /* LifeCycle part */
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** A concrete {@link DefineModel} that exposes setters for the fields we need. */
    static class TestDefineModel extends DefineModel {
        private String name;
        private String className;
        private String scopeStr;

        public void setName(String name) { this.name = name; }
        @Override public String getName() { return name; }

        public void setClassName(String className) { this.className = className; }
        public String getClassName() { return className; }

        @Override public String getScopeStr() { return scopeStr; }
        @Override public void setScopeStr(String scopeStr) { this.scopeStr = scopeStr; }
    }

    /** A {@link DefineModelHandler} that records the messages passed to the
     *  {@link ContextAwareBase} logging methods – this avoids the need for a
     *  real {@link StatusManager}. */
    static class TestDefineModelHandler extends DefineModelHandler {
        final List<String> infos = new ArrayList<>();
        final List<String> warns = new ArrayList<>();
        final List<String> errors = new ArrayList<>();

        public TestDefineModelHandler(Context context) {
            super(context);
        }

        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg + " : " + ex); }
        @Override public void addWarn(String msg) { warns.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { warns.add(msg + " : " + ex); }
        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " : " + ex); }
    }

    /* --------------------------------------------------------------------- */
    /*  Helper methods                                                      */
    /* --------------------------------------------------------------------- */

    private ModelInterpretationContext mic(SimpleContext ctx) {
        return new ModelInterpretationContext(ctx);
    }

    private TestDefineModel createModel(String name, String className, String scopeStr,
                                        String tag, int line) {
        TestDefineModel m = new TestDefineModel();
        m.setName(name);
        m.setClassName(className);
        m.setScopeStr(scopeStr);
        m.setTag(tag);
        m.setLineNumber(line);
        return m;
    }

    /* --------------------------------------------------------------------- */
    /*  Actual test cases                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        DefineModelHandler handler = new DefineModelHandler(ctx);
        assertEquals(DefineModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandle_missingPropertyName_setsErrorAndDoesNotPushDefiner() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestDefineModelHandler handler = new TestDefineModelHandler(ctx);
        ModelInterpretationContext mic = mic(ctx);

        TestDefineModel model = createModel("", SimplePropertyDefiner.class.getName(),
                "local", "define", 10);

        handler.handle(mic, model);

        // error recorded
        assertFalse(handler.errors.isEmpty());
        // stack must remain empty because we never pushed a definer
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testHandle_missingClassName_setsErrorAndDoesNotPushDefiner() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestDefineModelHandler handler = new TestDefineModelHandler(ctx);
        ModelInterpretationContext mic = mic(ctx);

        TestDefineModel model = createModel("myProp", "", "local", "define", 20);

        handler.handle(mic, model);

        assertFalse(handler.errors.isEmpty());
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testHandle_successfulInstantiation_pushesDefiner() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestDefineModelHandler handler = new TestDefineModelHandler(ctx);
        ModelInterpretationContext mic = mic(ctx);

        TestDefineModel model = createModel("myProp",
                SimplePropertyDefiner.class.getName(),
                "local", "define", 30);

        handler.handle(mic, model);

        // no errors
        assertTrue(handler.errors.isEmpty());
        // a definer must be on the object stack
        assertFalse(mic.isObjectStackEmpty());
        Object top = mic.peekObject();
        assertTrue(top instanceof SimplePropertyDefiner);
    }

    @Test
    public void testPostHandle_normalFlow_propertyIsSet_andLifeCycleStarted() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestDefineModelHandler handler = new TestDefineModelHandler(ctx);
        ModelInterpretationContext mic = mic(ctx);

        // create a model that will lead to a definer returning a non‑null value
        TestDefineModel model = createModel("test.prop",
                SimplePropertyDefiner.class.getName(),
                "local", "define", 40);
        // the definer will return "hello"
        // we use a subclass that records start()
        SimplePropertyDefiner definer = new SimplePropertyDefiner("hello");

        // Simulate the same steps that DefineModelHandler.handle would do,
        // but we use our own definer instance to avoid reflection.
        mic.pushObject(definer);
        // now invoke postHandle
        handler.propertyName = "test.prop";      // mimic state set by handle()
        handler.definer = definer;
        handler.scope = ActionUtil.stringToScope("local");
        handler.inError = false;

        handler.postHandle(mic, model);

        // after postHandle the definer should be popped
        assertTrue(mic.isObjectStackEmpty());

        // LifeCycle.start() must have been called
        assertTrue(definer.isStarted());

        // property must be present in the context
        assertEquals("hello", ctx.getProperty("test.prop"));
    }

    @Test
    public void testPostHandle_nullPropertyValue_nothingStored() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestDefineModelHandler handler = new TestDefineModelHandler(ctx);
        ModelInterpretationContext mic = mic(ctx);

        TestDefineModel model = createModel("null.prop",
                SimplePropertyDefiner.class.getName(),
                "local", "define", 50);
        SimplePropertyDefiner definer = new SimplePropertyDefiner(null); // returns null

        mic.pushObject(definer);
        handler.propertyName = "null.prop";
        handler.definer = definer;
        handler.scope = ActionUtil.stringToScope("local");
        handler.inError = false;

        handler.postHandle(mic, model);

        // stack cleared
        assertTrue(mic.isObjectStackEmpty());
        // property must NOT be stored
        assertNull(ctx.getProperty("null.prop"));
    }

    @Test
    public void testPostHandle_stackTopIsNotDefiner_warnsAndLeavesStackIntact() throws Exception {
        SimpleContext ctx = new SimpleContext();
        TestDefineModelHandler handler = new TestDefineModelHandler(ctx);
        ModelInterpretationContext mic = mic(ctx);

        TestDefineModel model = createModel("warn.prop",
                SimplePropertyDefiner.class.getName(),
                "local", "define", 60);
        // push a dummy object instead of the real definer
        mic.pushObject(new Object());

        handler.propertyName = "warn.prop";
        handler.definer = new SimplePropertyDefiner("value");
        handler.scope = ActionUtil.stringToScope("local");
        handler.inError = false;

        handler.postHandle(mic, model);

        // a warning must have been recorded
        assertFalse(handler.warns.isEmpty());

        // stack must still contain the dummy object (no pop)
        assertFalse(mic.isObjectStackEmpty());
        assertTrue(mic.peekObject() instanceof Object);
    }
}
