package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.model.processor.ModelHandlerException;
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
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DefineModelHandler}.
 *
 * The test class contains:
 * <ul>
 *   <li>listing of all public methods of {@code DefineModelHandler}</li>
 *   <li>basic functional tests for each public method</li>
 *   <li>edge‑case / exception tests identified from the source code</li>
 *   <li>all helper classes required to build real objects without using mocks</li>
 * </ul>
 *
 * The tests instantiate real {@link Context}, {@link ModelInterpretationContext},
 * {@link DefineModel} (via a small test subclass exposing setters) and a
 * simple {@link PropertyDefiner} implementation.
 */
public class DefineModelHandlerTest {

    /* -------------------------------------------------------------
     *  1.  Public API of DefineModelHandler (for reference)
     * -------------------------------------------------------------
     *
     *  public DefineModelHandler(Context context)
     *  public static DefineModelHandler makeInstance(Context context,
     *                                                 ModelInterpretationContext ic)
     *  public void handle(ModelInterpretationContext interpretationContext,
     *                     Model model) throws ModelHandlerException
     *  public void postHandle(ModelInterpretationContext interpretationContext,
     *                         Model model) throws ModelHandlerException
     *
     * ------------------------------------------------------------- */

    /* -------------------------------------------------------------
     *  Helper implementations – they are *real* objects, not mocks.
     * ------------------------------------------------------------- */

    /** Minimal {@link Context} implementation used in all tests. */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }

        @Override public Object getObject(String key) { return objectMap.get(key); }

        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }

        @Override public String getProperty(String key) { return propertyMap.get(key); }

        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }

        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        @Override public String getName() { return "SimpleContext"; }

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

    /** Very small {@link StatusManager} – only needed to satisfy the interface. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> list = new ArrayList<>();
        @Override public void add(Status status) { list.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(list); }
        @Override public int getCount() { return list.size(); }
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex)); }
    }

    private static class SimpleStatus implements Status {
        private final String message;
        private final Throwable throwable;
        SimpleStatus(String message) { this(message, null); }
        SimpleStatus(String message, Throwable t) { this.message = message; this.throwable = t; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public int getLevel() { return 0; }
        @Override public long getTimestamp() { return System.currentTimeMillis(); }
        @Override public String getOrigin() { return "SimpleStatus"; }
        @Override public void add(Status status) { }
    }

    /**
     * Simple {@link PropertyDefiner} used by the tests.
     * It can also act as a {@link LifeCycle} to verify that {@code start()}
     * is invoked by {@code postHandle()}.
     */
    private static class TestPropertyDefiner extends ContextAwareBase
            implements PropertyDefiner, LifeCycle {

        private String propertyValue;
        private boolean started = false;

        public void setPropertyValue(String v) { this.propertyValue = v; }

        @Override public String getPropertyValue() { return propertyValue; }

        @Override public void start() { started = true; }

        @Override public void stop() { started = false; }

        @Override public boolean isStarted() { return started; }
    }

    /**
     * A tiny concrete subclass of {@link DefineModel} that exposes the
     * setters required for the test scenarios (name, class name, tag,
     * line number and scope string).
     */
    private static class TestDefineModel extends DefineModel {
        private String name;
        private String className;
        private String tag;
        private int lineNumber;
        private String scopeStr;

        public void setName(String name) { this.name = name; }
        public void setClassName(String className) { this.className = className; }
        public void setTag(String tag) { this.tag = tag; }
        public void setLineNumber(int lineNumber) { this.lineNumber = lineNumber; }
        public void setScopeStr(String scopeStr) { this.scopeStr = scopeStr; }

        @Override public String getName() { return name; }
        public String getClassName() { return className; }
        @Override public String getTag() { return tag; }
        @Override public int getLineNumber() { return lineNumber; }
        @Override public String getScopeStr() { return scopeStr; }
    }

    /* -------------------------------------------------------------
     *  2.  Basic functional tests
     * ------------------------------------------------------------- */

    @Test
    public void testConstructorAndMakeInstance() {
        SimpleContext ctx = new SimpleContext();
        DefineModelHandler handler = new DefineModelHandler(ctx);
        assertNotNull(handler);

        DefineModelHandler made = DefineModelHandler.makeInstance(ctx,
                new ModelInterpretationContext(ctx));
        assertNotNull(made);
        assertEquals(DefineModel.class, made.getSupportedModelClass());
    }

    @Test
    public void testHandleAndPostHandleSuccess() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretContextWrapper(ctx);
        // add import so that the short name can be resolved
        mic.addImport("TestDefiner", TestPropertyDefiner.class.getName());

        TestDefineModel model = new TestDefineModel();
        model.setName("my.prop");
        model.setClassName("TestDefiner"); // short name – will be resolved via import
        model.setScopeStr("local");
        model.setTag("define");
        model.setLineNumber(10);

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, model);

        // after handle, the definer must be on the stack
        Object top = mic.peekObject();
        assertTrue(top instanceof TestPropertyDefiner);
        TestPropertyDefiner def = (TestPropertyDefiner) top;

        // set a concrete value before postHandle
        def.setPropertyValue("someValue");

        handler.postHandle(mic, model);

        // the definer should have been popped
        assertTrue(mic.isObjectStackEmpty());

        // the value should be stored in the context with the given scope (LOCAL)
        assertEquals("someValue", ctx.getProperty("my.prop"));
    }

    @Test
    public void testHandleWithLifeCycleDefiner() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretContextWrapper(ctx);
        mic.addImport("TestDefiner", TestPropertyDefiner.class.getName());

        TestDefineModel model = new TestDefineModel();
        model.setName("lc.prop");
        model.setClassName("TestDefiner");
        model.setScopeStr("local");
        model.setTag("define");
        model.setLineNumber(20);

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, model);

        TestPropertyDefiner def = (TestPropertyDefiner) mic.peekObject();
        def.setPropertyValue("lcValue");

        handler.postHandle(mic, model);

        assertTrue("LifeCycle.start() must have been called", def.isStarted());
        assertEquals("lcValue", ctx.getProperty("lc.prop"));
    }

    /* -------------------------------------------------------------
     *  3.  Edge‑case / exception tests identified from source
     * ------------------------------------------------------------- */

    @Test
    public void testHandleMissingPropertyName() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretContextWrapper(ctx);
        mic.addImport("TestDefiner", TestPropertyDefiner.class.getName());

        TestDefineModel model = new TestDefineModel();
        model.setName("");               // missing name
        model.setClassName("TestDefiner");
        model.setScopeStr("local");
        model.setTag("define");
        model.setLineNumber(30);

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, model);

        // because of missing name, handler should have set inError and returned
        // → nothing pushed onto the object stack
        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testHandleMissingClassName() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretContextWrapper(ctx);

        TestDefineModel model = new TestDefineModel();
        model.setName("prop");
        model.setClassName(null);        // missing class name
        model.setScopeStr("local");
        model.setTag("define");
        model.setLineNumber(40);

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, model);

        assertTrue(mic.isObjectStackEmpty());
    }

    @Test
    public void testHandleClassInstantiationFailure() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretContextWrapper(ctx);
        // import a class that does NOT implement PropertyDefiner
        mic.addImport("BadDefiner", String.class.getName());

        TestDefineModel model = new TestDefineModel();
        model.setName("bad.prop");
        model.setClassName("BadDefiner");
        model.setScopeStr("local");
        model.setTag("define");
        model.setLineNumber(50);

        DefineModelHandler handler = new DefineModelHandler(ctx);
        try {
            handler.handle(mic, model);
            fail("Expected ModelHandlerException because class cannot be instantiated as PropertyDefiner");
        } catch (ModelHandlerException e) {
            // expected – the cause should be a ClassCastException or similar
            assertNotNull(e.getCause());
        }
    }

    @Test
    public void testPostHandleStackMismatchWarnsAndDoesNotSetProperty() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretContextWrapper(ctx);
        mic.addImport("TestDefiner", TestPropertyDefiner.class.getName());

        TestDefineModel model = new TestDefineModel();
        model.setName("warn.prop");
        model.setClassName("TestDefiner");
        model.setScopeStr("local");
        model.setTag("define");
        model.setLineNumber(60);

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, model);

        // deliberately replace the object on the stack with something else
        mic.popObject();                     // remove the real definer
        mic.pushObject(new Object());        // push a wrong object

        // invoke postHandle – it should detect the mismatch, log a warning and do nothing
        handler.postHandle(mic, model);

        // property must NOT be set
        assertNull(ctx.getProperty("warn.prop"));
        // the wrong object should still be on the stack (no pop)
        assertFalse(mic.isObjectStackEmpty());
        assertTrue(mic.peekObject() instanceof Object);
    }

    @Test
    public void testPostHandleWhenDefinerReturnsNullValue() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretContextWrapper(ctx);
        mic.addImport("TestDefiner", TestPropertyDefiner.class.getName());

        TestDefineModel model = new TestDefineModel();
        model.setName("nullvalue.prop");
        model.setClassName("TestDefiner");
        model.setScopeStr("local");
        model.setTag("define");
        model.setLineNumber(70);

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, model);

        // do NOT set a value on the definer – getPropertyValue() will return null
        handler.postHandle(mic, model);

        // No property should be added to the context
        assertNull(ctx.getProperty("nullvalue.prop"));
        // stack must be empty after successful postHandle
        assertTrue(mic.isObjectStackEmpty());
    }

    /* -------------------------------------------------------------
     *  4.  Small wrapper to expose protected methods of MIC if needed
     * ------------------------------------------------------------- */
    private static class ModelInterpretContextWrapper extends ModelInterpretationContext {
        ModelInterpretContextWrapper(Context ctx) { super(ctx); }
        // expose the object‑stack methods for assertions
        public boolean isObjectStackEmpty() { return super.isObjectStackEmpty(); }
        public Object peekObject() { return super.peekObject(); }
        public Object popObject() { return super.popObject(); }
        public void pushObject(Object o) { super.pushObject(o); }
    }
}
