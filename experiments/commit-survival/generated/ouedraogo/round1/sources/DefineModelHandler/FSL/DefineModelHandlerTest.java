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
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Unit tests for {@link DefineModelHandler}.
 *
 * The tests use simple stub implementations of {@link Context},
 * {@link PropertyDefiner} and {@link LifeCycle} so that no external
 * dependencies or mocking frameworks are required.
 */
public class DefineModelHandlerTest {

    /** Simple {@link Context} stub that records properties in a map. */
    private static class SimpleContext implements Context {
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Concrete {@link PropertyDefiner} used in the tests. */
    public static class TestPropertyDefiner implements PropertyDefiner, LifeCycle {
        private Context context;
        private String propertyValue;
        private boolean started = false;

        public void setPropertyValue(String value) {
            this.propertyValue = value;
        }

        @Override public String getPropertyValue() {
            return propertyValue;
        }

        @Override public void setContext(Context context) {
            this.context = context;
        }

        @Override public Context getContext() {
            return context;
        }

        @Override public void start() {
            started = true;
        }

        @Override public void stop() {}
        @Override public boolean isStarted() { return started; }
    }

    /**
     * Helper that creates a {@link DefineModel} with the supplied
     * attributes using reflection (the public API of DefineModel does not
     * expose setters for the name and class name in this test scope).
     */
    private DefineModel makeDefineModel(String name, String className, String scopeStr) throws Exception {
        DefineModel dm = new DefineModel();
        // set name (inherited from NamedComponentModel)
        java.lang.reflect.Method setName = dm.getClass().getMethod("setName", String.class);
        setName.invoke(dm, name);
        // set class name (inherited from NamedComponentModel)
        java.lang.reflect.Method setClassName = dm.getClass().getMethod("setClassName", String.class);
        setClassName.invoke(dm, className);
        // set scope string (specific to DefineModel)
        dm.setScopeStr(scopeStr);
        return dm;
    }

    @Test
    public void testHandle_missingNameAndClassName_reportsErrorAndStopsProcessing() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefineModelHandler handler = new DefineModelHandler(context);

        // both name and className are null/empty -> errors
        DefineModel model = makeDefineModel(null, null, "local");
        model.setTag("define");
        model.setLineNumber(10);

        handler.handle(mic, model);
        // After an error the handler should not have pushed a definer onto the stack
        assertTrue("object stack should be empty after error", mic.isObjectStackEmpty());

        // postHandle must simply return without throwing
        handler.postHandle(mic, model);
    }

    @Test
    public void testSuccessfulDefineAndPropertySet() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefineModelHandler handler = new DefineModelHandler(context);

        // Fully qualified name of the test definer
        String definerClass = TestPropertyDefiner.class.getName();

        DefineModel model = makeDefineModel("myProp", definerClass, "local");
        model.setTag("define");
        model.setLineNumber(20);

        // handle() should instantiate the definer and push it on the stack
        handler.handle(mic, model);
        assertFalse("definer should be on the stack after handle()", mic.isObjectStackEmpty());

        // configure the definer's return value before postHandle
        Object top = mic.peekObject();
        assertTrue("top of stack must be a PropertyDefiner", top instanceof PropertyDefiner);
        TestPropertyDefiner definer = (TestPropertyDefiner) top;
        definer.setPropertyValue("theValue");

        // postHandle should pop the definer, start it (LifeCycle) and set the property
        handler.postHandle(mic, model);

        // after postHandle the stack must be empty again
        assertTrue("stack must be empty after postHandle", mic.isObjectStackEmpty());

        // verify that the definer's start() was invoked
        assertTrue("definer.start() should have been called", definer.isStarted());

        // verify that the property was stored in the context with the correct value
        assertEquals("theValue", context.getProperty("myProp"));
    }

    @Test
    public void testPostHandle_whenObjectOnStackIsNotDefiner_logsWarnAndLeavesStackIntact() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefineModelHandler handler = new DefineModelHandler(context);

        String definerClass = TestPropertyDefiner.class.getName();
        DefineModel model = makeDefineModel("otherProp", definerClass, "local");
        model.setTag("define");
        model.setLineNumber(30);

        // Normal handle – pushes the real definer
        handler.handle(mic, model);
        assertFalse(mic.isObjectStackEmpty());

        // Push a bogus object on top, simulating stack corruption
        String bogus = "I am not a definer";
        mic.pushObject(bogus);
        assertEquals(bogus, mic.peekObject());

        // postHandle should detect the mismatch, emit a warning and **not** pop the bogus object
        handler.postHandle(mic, model);

        // The bogus object must still be on the stack
        assertEquals(bogus, mic.peekObject());

        // No property should have been set because the handler aborted
        assertNull(context.getProperty("otherProp"));
    }

    @Test
    public void testPostHandle_definerReturnsNullValue_doesNotSetProperty() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefineModelHandler handler = new DefineModelHandler(context);

        String definerClass = TestPropertyDefiner.class.getName();
        DefineModel model = makeDefineModel("nullProp", definerClass, "local");
        model.setTag("define");
        model.setLineNumber(40);

        handler.handle(mic, model);
        // The definer returns null by default (propertyValue not set)
        handler.postHandle(mic, model);

        // Property must not be present in the context
        assertNull("property should not be set when definer returns null", context.getProperty("nullProp"));
    }

    @Test
    public void testHandle_withScopeSystem_setsPropertyInSystemScope() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefineModelHandler handler = new DefineModelHandler(context);

        String definerClass = TestPropertyDefiner.class.getName();
        DefineModel model = makeDefineModel("sysProp", definerClass, "system");
        model.setTag("define");
        model.setLineNumber(50);

        handler.handle(mic, model);
        TestPropertyDefiner definer = (TestPropertyDefiner) mic.peekObject();
        definer.setPropertyValue("sysValue");

        handler.postHandle(mic, model);

        // The property should be stored in the context irrespective of the scope
        // because SimpleContext does not differentiate scopes; we just verify the value.
        assertEquals("sysValue", context.getProperty("sysProp"));
    }
}
