package ch.qos.logback.core.model.processor;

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
 * JUnit‑4 test suite for {@link DefineModelHandler}.
 *
 * The tests deliberately avoid any third‑party mocking frameworks – they
 * construct minimal concrete implementations of the Logback SPI interfaces
 * required by {@code DefineModelHandler}.
 *
 * The test class is delimited by the markers required by the prompt.
 */
public class DefineModelHandlerTest {

    /* -------------------------------------------------------------
     *  Helper / stub implementations
     * ------------------------------------------------------------- */

    /** Very small {@link Context} implementation that stores properties,
     *  objects and a list of {@link Status} messages. */
    static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator seq) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent event) {}
    }

    /** Simple {@link StatusManager} that just records the messages. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }

        // The remaining methods are not required for the tests – they are
        // implemented as no‑ops or trivial returns.
        @Override public void addInfo(String msg) { add(new SimpleStatus(msg, null, Status.INFO)); }
        @Override public void addInfo(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.INFO)); }
        @Override public void addWarn(String msg) { add(new SimpleStatus(msg, null, Status.WARN)); }
        @Override public void addWarn(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.WARN)); }
        @Override public void addError(String msg) { add(new SimpleStatus(msg, null, Status.ERROR)); }
        @Override public void addError(String msg, Throwable ex) { add(new SimpleStatus(msg, ex, Status.ERROR)); }
        @Override public void add(Status status, int i) { add(status); }
        @Override public List<Status> getCopyOfStatusList(int i) { return getCopyOfStatusList(); }
    }

    /** Minimal {@link Status} implementation used by {@link SimpleStatusManager}. */
    static class SimpleStatus implements Status {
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
        @Override public void setOrigin(String origin) {}
    }

    /** A concrete {@link PropertyDefiner} that also implements {@link LifeCycle}.
     *  It returns a non‑null property value and records whether {@code start()}
     *  has been invoked. */
    public static class TestPropertyDefiner implements PropertyDefiner, LifeCycle {
        private Context context;
        private boolean started = false;

        @Override public void setContext(Context ctx) { this.context = ctx; }
        @Override public Context getContext() { return context; }
        @Override public String getPropertyValue() { return "testValue"; }

        @Override public void start() { started = true; }
        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }
    }

    /** A {@link PropertyDefiner} that returns {@code null} – used to test the
     *  “no property to set” branch. */
    public static class NullValuePropertyDefiner implements PropertyDefiner {
        private Context context;
        @Override public void setContext(Context ctx) { this.context = ctx; }
        @Override public Context getContext() { return context; }
        @Override public String getPropertyValue() { return null; }
    }

    /** Simple bean that is *not* a {@link PropertyDefiner}. Used to provoke a
     *  class‑instantiation failure. */
    public static class NotAPropertyDefiner { }

    /* -------------------------------------------------------------
     *  Utility to build a DefineModel with the required attributes
     * ------------------------------------------------------------- */
    private DefineModel buildDefineModel(String name, String className, String scopeStr,
                                         String tag, int lineNumber) {
        DefineModel dm = new DefineModel();
        // The real Logback model classes expose setters; we rely on them here.
        dm.setName(name);
        dm.setClassName(className);
        dm.setScopeStr(scopeStr);
        dm.setTag(tag);
        dm.setLineNumber(lineNumber);
        return dm;
    }

    /* -------------------------------------------------------------
     *  PUBLIC METHOD LIST (as required by the prompt)
     * ------------------------------------------------------------- */
    // 1. public DefineModelHandler(Context context)
    // 2. public static DefineModelHandler makeInstance(Context context,
    //    ModelInterpretationContext ic)
    // 3. protected Class<DefineModel> getSupportedModelClass()
    // 4. public void handle(ModelInterpretationContext interpretationContext,
    //    Model model) throws ModelHandlerException
    // 5. public void postHandle(ModelInterpretationContext interpretationContext,
    //    Model model) throws ModelHandlerException

    /* -------------------------------------------------------------
     *  BASIC FUNCTIONAL TESTS
     * ------------------------------------------------------------- */

    @Test
    public void testMakeInstanceReturnsNonNull() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        DefineModelHandler handler = DefineModelHandler.makeInstance(ctx, mic);
        assertNotNull(handler);
    }

    @Test
    public void testHandleAndPostHandleSuccessfulPath() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        DefineModel model = buildDefineModel(
                "myProp",                     // property name
                TestPropertyDefiner.class.getName(), // definer class
                "LOCAL",                     // scope string
                "define",                    // tag (arbitrary)
                10);                         // line number

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, model);

        // after handle() the definer must be on top of the object stack
        Object top = mic.peekObject();
        assertTrue(top instanceof TestPropertyDefiner);
        TestPropertyDefiner definer = (TestPropertyDefiner) top;
        assertFalse(definer.isStarted()); // not started yet

        // now invoke postHandle()
        handler.postHandle(mic, model);

        // LifeCycle.start() should have been called
        assertTrue(definer.isStarted());

        // property must be stored in the context (LOCAL scope ends up as a normal property)
        assertEquals("testValue", ctx.getProperty("myProp"));
    }

    /* -------------------------------------------------------------
     *  EDGE‑CASE / EXCEPTION TESTS
     * ------------------------------------------------------------- */

    @Test
    public void testHandleMissingPropertyName() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        DefineModel model = buildDefineModel(
                null,                         // missing name
                TestPropertyDefiner.class.getName(),
                "LOCAL",
                "define",
                20);

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, model);

        // because of the missing name, the handler should have set inError and returned
        // The object stack must be empty – nothing was pushed.
        assertTrue(mic.isObjectStackEmpty());

        // postHandle must be a no‑op
        handler.postHandle(mic, model);
        // no property should be added
        assertNull(ctx.getProperty(null));
    }

    @Test
    public void testHandleMissingClassName() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        DefineModel model = buildDefineModel(
                "propWithoutClass",
                null,                         // missing class name
                "LOCAL",
                "define",
                30);

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, model);

        // No object should be pushed onto the stack
        assertTrue(mic.isObjectStackEmpty());

        // postHandle must not add any property
        handler.postHandle(mic, model);
        assertNull(ctx.getProperty("propWithoutClass"));
    }

    @Test(expected = ModelHandlerException.class)
    public void testHandleInvalidClassNameThrowsException() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        DefineModel model = buildDefineModel(
                "badProp",
                "non.existent.ClassName",    // invalid class name
                "LOCAL",
                "define",
                40);

        DefineModelHandler handler = new DefineModelHandler(ctx);
        // This must throw ModelHandlerException (wrapped from OptionHelper)
        handler.handle(mic, model);
    }

    @Test
    public void testPostHandleWhenDefinerReturnsNullValue() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        DefineModel model = buildDefineModel(
                "nullValueProp",
                NullValuePropertyDefiner.class.getName(),
                "LOCAL",
                "define",
                50);

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, model);
        // sanity check – the definer is on the stack
        assertTrue(mic.peekObject() instanceof NullValuePropertyDefiner);

        handler.postHandle(mic, model);

        // Because getPropertyValue() returned null, no property should be stored
        assertNull(ctx.getProperty("nullValueProp"));
    }

    @Test
    public void testPostHandleWithMismatchedObjectOnStackLogsWarning() throws Exception {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        DefineModel model = buildDefineModel(
                "propWithMismatch",
                TestPropertyDefiner.class.getName(),
                "LOCAL",
                "define",
                60);

        DefineModelHandler handler = new DefineModelHandler(ctx);
        handler.handle(mic, model);

        // Replace the top of the stack with a dummy object to simulate mismatch
        mic.popObject(); // pop the real definer
        mic.pushObject(new Object()); // push dummy

        // invoke postHandle – it should detect the mismatch and emit a warning
        handler.postHandle(mic, model);

        // Verify that a warning was recorded in the status manager
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        boolean foundWarn = statuses.stream()
                .anyMatch(s -> s.getLevel() == Status.WARN &&
                        s.getMessage().contains("The object at the of the stack is not the property definer"));
        assertTrue("Expected a warning about mismatched object on stack", foundWarn);

        // No property must have been set because the handler aborted the normal flow
        assertNull(ctx.getProperty("propWithMismatch"));
    }
}
