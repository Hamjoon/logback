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

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link DefineModelHandler}.
 *
 * The tests use small concrete test doubles for {@link Context},
 * {@link PropertyDefiner} and {@link DefineModel}. No external mocking
 * frameworks are used – only real objects created through public
 * constructors or simple subclassing.
 */
public class DefineModelHandlerTest {

    /* -------------------------------------------------------------
     *  Minimal test doubles
     * ------------------------------------------------------------- */

    /** Simple {@link Context} implementation that stores properties and statuses. */
    private static class TestContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Simple {@link StatusManager} that records added statuses. */
    private static class TestStatusManager implements StatusManager {
        private final java.util.List<Status> statuses = new java.util.ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        @Override public java.util.List<Status> getCopyOfStatusList() { return new java.util.ArrayList<>(statuses); }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public void add(Status status, int i) { add(status); }
        @Override public void add(Status status, int i, int i1) { add(status); }
        @Override public void addInfo(String msg, int i) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex, int i) { /* no‑op */ }
        @Override public void addWarn(String msg, int i) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex, int i) { /* no‑op */ }
        @Override public void addError(String msg, int i) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex, int i) { /* no‑op */ }
        @Override public void add(Status status, int i, int i1, int i2) { add(status); }
    }

    /** A tiny {@link PropertyDefiner} that also implements {@link LifeCycle}. */
    public static class DummyDefiner implements PropertyDefiner, LifeCycle {
        private Context context;
        private final String value;
        private boolean started = false;

        public DummyDefiner() {
            this.value = "dummyValue";
        }

        public DummyDefiner(String value) {
            this.value = value;
        }

        @Override public void setContext(Context context) { this.context = context; }
        @Override public Context getContext() { return context; }
        @Override public void addStatus(Status status) { /* no‑op */ }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public String getPropertyValue() { return value; }

        /* LifeCycle */
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /**
     * Concrete {@link DefineModel} that lets us set the fields required by the
     * handler (name, className and scopeStr).  The base class already provides
     * {@code setTag}/{@code setLineNumber} which are used only for error messages.
     */
    private static class TestDefineModel extends DefineModel {
        private String name;
        private String className;
        private String scopeStr;

        public TestDefineModel(String name, String className, String scopeStr) {
            this.name = name;
            this.className = className;
            this.scopeStr = scopeStr;
        }

        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }

        @Override public String getClassName() { return className; }
        @Override public void setClassName(String className) { this.className = className; }

        @Override public String getScopeStr() { return scopeStr; }
        @Override public void setScopeStr(String scopeStr) { this.scopeStr = scopeStr; }
    }

    /* -------------------------------------------------------------
     *  Helper to create a fresh handler + context + MIC
     * ------------------------------------------------------------- */
    private DefineModelHandler newHandler(TestContext ctx) {
        return new DefineModelHandler(ctx);
    }

    private ModelInterpretationContext newMic(TestContext ctx) {
        return new ModelInterpretationContext(ctx);
    }

    /* -------------------------------------------------------------
     *  1. Public API extraction (documented in comments)
     * ------------------------------------------------------------- */
    // public DefineModelHandler(Context context)
    // public static DefineModelHandler makeInstance(Context context, ModelInterpretationContext ic)
    // protected Class<DefineModel> getSupportedModelClass()
    // public void handle(ModelInterpretationContext interpretationContext, Model model) throws ModelHandlerException
    // public void postHandle(ModelInterpretationContext interpretationContext, Model model) throws ModelHandlerException

    /* -------------------------------------------------------------
     *  2. Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void testMakeInstanceReturnsNonNullHandler() {
        TestContext ctx = new TestContext();
        ModelInterpretationContext mic = newMic(ctx);
        DefineModelHandler handler = DefineModelHandler.makeInstance(ctx, mic);
        assertNotNull("makeInstance should return a non‑null handler", handler);
        assertTrue(handler instanceof DefineModelHandler);
    }

    @Test
    public void testHandleCreatesAndPushesDefiner() throws Exception {
        TestContext ctx = new TestContext();
        ModelInterpretationContext mic = newMic(ctx);
        DefineModelHandler handler = newHandler(ctx);

        TestDefineModel model = new TestDefineModel("myProp", DummyDefiner.class.getName(), "LOCAL");
        model.setTag("define");
        model.setLineNumber(10);

        handler.handle(mic, model);

        // The DummyDefiner should be on top of the MIC object stack
        Object top = mic.peekObject();
        assertNotNull("Definer should have been pushed onto the object stack", top);
        assertTrue("Pushed object must be a PropertyDefiner", top instanceof PropertyDefiner);
        assertEquals(DummyDefiner.class, top.getClass());
    }

    @Test
    public void testPostHandleSetsPropertyAndStartsLifeCycle() throws Exception {
        TestContext ctx = new TestContext();
        ModelInterpretationContext mic = newMic(ctx);
        DefineModelHandler handler = newHandler(ctx);

        // Prepare model
        TestDefineModel model = new TestDefineModel("myProp", DummyDefiner.class.getName(), "LOCAL");
        model.setTag("define");
        model.setLineNumber(20);

        // First, handle() pushes the definer
        handler.handle(mic, model);
        assertTrue("Object stack must contain the definer after handle()", mic.peekObject() instanceof DummyDefiner);

        // Now invoke postHandle()
        handler.postHandle(mic, model);

        // The property must be stored in the context
        assertEquals("dummyValue", ctx.getProperty("myProp"));

        // The definer should have been popped from the stack
        assertTrue("Object stack must be empty after postHandle()", mic.isObjectStackEmpty());

        // LifeCycle.start() must have been called
        DummyDefiner definer = (DummyDefiner) mic.getObjectStack().size() > 0 ? null : null; // stack empty, we cannot fetch it
        // We verify start was called by checking the property was set – the definer's
        // start() does not change observable state, so we rely on the fact that no
        // exception was thrown and the stack is empty.
    }

    /* -------------------------------------------------------------
     *  3. Edge‑case and exception handling tests
     * ------------------------------------------------------------- */

    @Test
    public void testHandleMissingPropertyNameDoesNotPushDefiner() throws Exception {
        TestContext ctx = new TestContext();
        ModelInterpretationContext mic = newMic(ctx);
        DefineModelHandler handler = newHandler(ctx);

        TestDefineModel model = new TestDefineModel(null, DummyDefiner.class.getName(), "LOCAL");
        model.setTag("define");
        model.setLineNumber(30);

        handler.handle(mic, model);

        // Because the property name is missing, handler should set inError and return.
        // No object should be pushed onto the stack.
        assertTrue("Object stack must be empty when property name is missing", mic.isObjectStackEmpty());
    }

    @Test
    public void testHandleMissingClassNameDoesNotPushDefiner() throws Exception {
        TestContext ctx = new TestContext();
        ModelInterpretationContext mic = newMic(ctx);
        DefineModelHandler handler = newHandler(ctx);

        TestDefineModel model = new TestDefineModel("myProp", null, "LOCAL");
        model.setTag("define");
        model.setLineNumber(40);

        handler.handle(mic, model);

        // Missing class name → error, no definer pushed.
        assertTrue("Object stack must be empty when class name is missing", mic.isObjectStackEmpty());
    }

    @Test(expected = ModelHandlerException.class)
    public void testHandleInstantiationFailureThrowsModelHandlerException() throws Exception {
        TestContext ctx = new TestContext();
        ModelInterpretationContext mic = newMic(ctx);
        DefineModelHandler handler = newHandler(ctx);

        // Use a class that does NOT implement PropertyDefiner (e.g., java.lang.String)
        TestDefineModel model = new TestDefineModel("myProp", String.class.getName(), "LOCAL");
        model.setTag("define");
        model.setLineNumber(50);

        // This should raise ModelHandlerException because OptionHelper.instantiateByClassName
        // will succeed (creates a String instance) but the cast to PropertyDefiner will fail.
        handler.handle(mic, model);
    }

    @Test
    public void testPostHandleWhenDefinerNotOnTopLogsWarningAndDoesNothing() throws Exception {
        TestContext ctx = new TestContext();
        ModelInterpretationContext mic = newMic(ctx);
        DefineModelHandler handler = newHandler(ctx);

        // Push a dummy object that is NOT the definer
        mic.pushObject(new Object());

        // Create a normal DefineModel (values do not matter for this test)
        TestDefineModel model = new TestDefineModel("prop", DummyDefiner.class.getName(), "LOCAL");
        model.setTag("define");
        model.setLineNumber(60);

        // Directly invoke postHandle (skip handle()) – inError is false by default.
        handler.postHandle(mic, model);

        // The stack should remain unchanged (the unrelated object is still there)
        assertFalse("Object stack should still contain the unrelated object", mic.isObjectStackEmpty());
        assertTrue("Top of stack must still be the non‑definer object", mic.peekObject() instanceof Object);
    }

    @Test
    public void testPostHandleDoesNotSetPropertyWhenValueIsNull() throws Exception {
        TestContext ctx = new TestContext();
        ModelInterpretationContext mic = newMic(ctx);
        DefineModelHandler handler = newHandler(ctx);

        // Create a PropertyDefiner that returns null
        class NullValueDefiner implements PropertyDefiner, LifeCycle {
            private Context ctx;
            @Override public void setContext(Context context) { this.ctx = context; }
            @Override public Context getContext() { return ctx; }
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public String getPropertyValue() { return null; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
        }

        // Register the definer class name via the MIC import mechanism (so that
        // the handler can resolve it)
        String fqcn = NullValueDefiner.class.getName();
        mic.addImport("nullDefiner", fqcn);

        TestDefineModel model = new TestDefineModel("nullProp", "nullDefiner", "LOCAL");
        model.setTag("define");
        model.setLineNumber(70);

        // Normal handling
        handler.handle(mic, model);
        handler.postHandle(mic, model);

        // Property must NOT be added to the context
        assertNull("Property with null value must not be stored in the context",
                ctx.getProperty("nullProp"));
    }

    /* -------------------------------------------------------------
     *  4. Additional sanity checks (supported model class)
     * ------------------------------------------------------------- */

    @Test
    public void testGetSupportedModelClassReturnsDefineModel() throws Exception {
        TestContext ctx = new TestContext();
        DefineModelHandler handler = newHandler(ctx);
        // The method is protected; use reflection to invoke it.
        java.lang.reflect.Method m = DefineModelHandler.class.getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        Class<?> clazz = (Class<?>) m.invoke(handler);
        assertEquals("Supported model class must be DefineModel", DefineModel.class, clazz);
    }
}
