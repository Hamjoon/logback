package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusListener;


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
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DefineModelHandlerTest {

    /** -----------------------------------------------------------------------
     *  Minimal concrete Context implementation required for the tests.
     *  --------------------------------------------------------------------- */
    static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();
        private final ReentrantLock configurationLock = new ReentrantLock();
        private final ScheduledExecutorService scheduledExecutor = Executors.newSingleThreadScheduledExecutor();
        private final ExecutorService executor = Executors.newSingleThreadExecutor();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return configurationLock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return scheduledExecutor; }
        @Override public ExecutorService getExecutorService() { return executor; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }

        // --------------------------------------------------------------------
        //  The remaining methods belong to the PropertyContainer super‑interface.
        //  They are not used by DefineModelHandler, therefore we provide simple
        //  stubs.
        // --------------------------------------------------------------------
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putProperty(String key, String value, boolean overwrite) { properties.put(key, value); }
        @Override public void removeProperty(String key) { properties.remove(key); }
        @Override public void clearAllProperties() { properties.clear(); }
        @Override public void addProperty(String key, String value) { properties.put(key, value); }
        @Override public void setObject(String key, Object value) { objects.put(key, value); }
        @Override public void removeObject(String key) { objects.remove(key); }
        @Override public void clearAllObjects() { objects.clear(); }
        // The rest of the PropertyContainer API is omitted because it is not
        // required for the unit‑tests.
    }

    /** -----------------------------------------------------------------------
     *  Simple StatusManager that records the messages for later inspection.
     *  --------------------------------------------------------------------- */
    static class SimpleStatusManager implements StatusManager {

        private final List<String> messages = new ArrayList<>();

        void addMessage(String msg) { messages.add(msg); }

        List<String> getMessages() { return messages; }

        // --------------------------------------------------------------------
        //  The real StatusManager interface contains many methods.  For the
        //  purpose of the tests we implement only the ones that are invoked
        //  by ContextAwareBase (addInfo, addWarn, addError).  Those default
        //  implementations delegate to addMessage().
        // --------------------------------------------------------------------
        @Override public void add(Status status) { /* ignore */ }
        @Override public void addAll(Collection<Status> statusCollection) { /* ignore */ }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void addInfo(String msg) { addMessage("INFO: " + msg); }
        @Override public void addInfo(String msg, Throwable ex) { addMessage("INFO: " + msg + " EX:" + ex); }
        @Override public void addWarn(String msg) { addMessage("WARN: " + msg); }
        @Override public void addWarn(String msg, Throwable ex) { addMessage("WARN: " + msg + " EX:" + ex); }
        @Override public void addError(String msg) { addMessage("ERROR: " + msg); }
        @Override public void addError(String msg, Throwable ex) { addMessage("ERROR: " + msg + " EX:" + ex); }
        @Override public void addStatusListener(ch.qos.logback.core.spi.StatusListener sl) {}
        @Override public void removeStatusListener(ch.qos.logback.core.spi.StatusListener sl) {}
        @Override public void clear() {}
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int level) {}
        @Override public void reset() {}
    }

    /** -----------------------------------------------------------------------
     *  Minimal PropertyDefiner that returns a configurable value.
     *  --------------------------------------------------------------------- */
    static class SimpleDefiner extends ContextAwareBase implements PropertyDefiner {
        private String value;

        SimpleDefiner() { this.value = null; }

        void setValue(String v) { this.value = v; }

        @Override public String getPropertyValue() { return value; }
    }

    /** -----------------------------------------------------------------------
     *  PropertyDefiner that also implements LifeCycle – used to verify that
     *  start() is invoked during postHandle().
     *  --------------------------------------------------------------------- */
    static class LifecycleDefiner extends SimpleDefiner implements LifeCycle {
        private boolean started = false;

        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** -----------------------------------------------------------------------
     *  Helper to set private fields (name, className) on DefineModel via
     *  reflection – the public API of DefineModel does not expose setters.
     *  --------------------------------------------------------------------- */
    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** -----------------------------------------------------------------------
     *  Test that a missing property name causes an error and prevents any
     *  property from being written to the context.
     *  --------------------------------------------------------------------- */
    @Test
    public void testHandle_MissingPropertyName() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefineModel model = new DefineModel();
        setPrivateField(model, "name", null);               // missing name
        setPrivateField(model, "className", SimpleDefiner.class.getName());
        model.setScopeStr("local");
        model.setTag("define");
        model.setLineNumber(10);

        DefineModelHandler handler = new DefineModelHandler(context);
        handler.handle(mic, model);
        // postHandle should be a no‑op because inError is true
        handler.postHandle(mic, model);

        // No property should have been added
        assertNull(context.getProperty(null));
        assertFalse(context.getCopyOfPropertyMap().containsKey(null));
    }

    /** -----------------------------------------------------------------------
     *  Test that a missing class name causes an error and prevents any
     *  property from being written to the context.
     *  --------------------------------------------------------------------- */
    @Test
    public void testHandle_MissingClassName() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefineModel model = new DefineModel();
        setPrivateField(model, "name", "myProp");
        setPrivateField(model, "className", null);          // missing class name
        model.setScopeStr("local");
        model.setTag("define");
        model.setLineNumber(20);

        DefineModelHandler handler = new DefineModelHandler(context);
        handler.handle(mic, model);
        // postHandle should be a no‑op because inError is true
        handler.postHandle(mic, model);

        // No property should have been added
        assertNull(context.getProperty("myProp"));
    }

    /** -----------------------------------------------------------------------
     *  Successful handling – the definer is instantiated, started (if it is a
     *  LifeCycle) and the property is stored in the requested scope.
     *  --------------------------------------------------------------------- */
    @Test
    public void testHandleAndPostHandle_SuccessfulLifecycleDefiner() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefineModel model = new DefineModel();
        setPrivateField(model, "name", "myProp");
        setPrivateField(model, "className", LifecycleDefiner.class.getName());
        model.setScopeStr("local");
        model.setTag("define");
        model.setLineNumber(30);

        DefineModelHandler handler = new DefineModelHandler(context);
        handler.handle(mic, model);

        // At this point the definer must be on the object stack
        Object top = mic.peekObject();
        assertTrue(top instanceof LifecycleDefiner);
        LifecycleDefiner definer = (LifecycleDefiner) top;
        definer.setValue("computedValue");

        // postHandle should start the definer and store the property
        handler.postHandle(mic, model);

        assertTrue("LifeCycle start() should have been called", definer.isStarted());
        assertEquals("computedValue", context.getProperty("myProp"));
    }

    /** -----------------------------------------------------------------------
     *  Successful handling with a simple (non‑LifeCycle) definer.
     *  --------------------------------------------------------------------- */
    @Test
    public void testHandleAndPostHandle_SimpleDefiner() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefineModel model = new DefineModel();
        setPrivateField(model, "name", "simpleProp");
        setPrivateField(model, "className", SimpleDefiner.class.getName());
        model.setScopeStr("local");
        model.setTag("define");
        model.setLineNumber(40);

        DefineModelHandler handler = new DefineModelHandler(context);
        handler.handle(mic, model);

        SimpleDefiner definer = (SimpleDefiner) mic.peekObject();
        definer.setValue("simpleValue");

        handler.postHandle(mic, model);

        // Property should be set, LifeCycle methods are not involved
        assertEquals("simpleValue", context.getProperty("simpleProp"));
    }

    /** -----------------------------------------------------------------------
     *  If the object on the stack is not the definer that was pushed, the
     *  handler must emit a warning and must not set any property.
     *  --------------------------------------------------------------------- */
    @Test
    public void testPostHandle_ObjectMismatch() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefineModel model = new DefineModel();
        setPrivateField(model, "name", "badProp");
        setPrivateField(model, "className", SimpleDefiner.class.getName());
        model.setScopeStr("local");
        model.setTag("define");
        model.setLineNumber(50);

        DefineModelHandler handler = new DefineModelHandler(context);
        handler.handle(mic, model);

        // Replace the expected definer with an unrelated object
        mic.popObject();                     // remove the real definer
        mic.pushObject(new Object());        // push a wrong object

        handler.postHandle(mic, model);

        // The property must NOT be set because the stack object did not match
        assertNull(context.getProperty("badProp"));
    }

    /** -----------------------------------------------------------------------
     *  Verify that makeInstance returns a fresh handler bound to the supplied
     *  context.
     *  --------------------------------------------------------------------- */
    @Test
    public void testMakeInstance() {
        SimpleContext ctx = new SimpleContext();
        DefineModelHandler handler = DefineModelHandler.makeInstance(ctx, null);
        assertNotNull(handler);
        assertSame(ctx, handler.getContext());
    }

    /** -----------------------------------------------------------------------
     *  Verify that getSupportedModelClass returns DefineModel.class.
     *  --------------------------------------------------------------------- */
    @Test
    public void testGetSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        DefineModelHandler handler = new DefineModelHandler(ctx);
        assertEquals(DefineModel.class, handler.getSupportedModelClass());
    }
}
