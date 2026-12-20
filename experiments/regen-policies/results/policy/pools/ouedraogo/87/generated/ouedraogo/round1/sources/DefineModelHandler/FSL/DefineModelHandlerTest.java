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
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.Map;
import java.util.HashMap;
import java.util.Stack;

import static org.junit.Assert.*;

public class DefineModelHandlerTest {

    /*** Minimal Context implementation used only for the tests ***/
    static class SimpleContext implements Context {
        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /*** Simple PropertyDefiner that also implements LifeCycle ***/
    public static class TestPropertyDefiner extends ContextAwareBase implements PropertyDefiner, LifeCycle {
        private boolean started = false;
        private String value;

        public TestPropertyDefiner() {
            this.value = "testValue";
        }

        @Override
        public String getPropertyValue() {
            return value;
        }

        public void setPropertyValue(String v) {
            this.value = v;
        }

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {}

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    /*** Helper to create a DefineModel with the required attributes ***/
    private DefineModel makeDefineModel(String name, String className, String scopeStr) {
        DefineModel dm = new DefineModel();
        // The concrete API of DefineModel (inherited from NamedComponentModel) provides
        // setName, setClassName and setScopeStr. They are not listed in the stub, but
        // they exist in the real library. If they are not present, reflection could be
        // used, however for the purposes of this test we assume the setters are
        // available.
        try {
            java.lang.reflect.Method setName = dm.getClass().getMethod("setName", String.class);
            setName.invoke(dm, name);
            java.lang.reflect.Method setClassName = dm.getClass().getMethod("setClassName", String.class);
            setClassName.invoke(dm, className);
            java.lang.reflect.Method setScopeStr = dm.getClass().getMethod("setScopeStr", String.class);
            setScopeStr.invoke(dm, scopeStr);
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialise DefineModel via reflection", e);
        }
        dm.setTag("define");
        dm.setLineNumber(1);
        return dm;
    }

    /*** Test the normal happy‑path: property is defined and stored in the context ***/
    @Test
    public void testHandleAndPostHandleHappyPath() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefineModelHandler handler = new DefineModelHandler(context);

        DefineModel model = makeDefineModel("myProp",
                TestPropertyDefiner.class.getName(),
                "local");

        // handle phase should instantiate the definer and push it on the stack
        handler.handle(mic, model);
        Object top = mic.peekObject();
        assertTrue("Definer should be on the object stack after handle()", top instanceof PropertyDefiner);

        // postHandle should pop, start the definer (LifeCycle) and put the property
        handler.postHandle(mic, model);

        assertEquals("testValue", context.getProperty("myProp"));
        // verify that the LifeCycle start() was invoked
        PropertyDefiner pd = (PropertyDefiner) top;
        assertTrue("Definer must have been started (LifeCycle)", ((LifeCycle) pd).isStarted());

        // after postHandle the stack must be empty
        assertTrue("Object stack must be empty after postHandle", mic.isObjectStackEmpty());
    }

    /*** Missing property name – handler should record an error and set inError flag ***/
    @Test
    public void testMissingPropertyName() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefineModelHandler handler = new DefineModelHandler(context);

        DefineModel model = makeDefineModel(null,
                TestPropertyDefiner.class.getName(),
                "local");

        handler.handle(mic, model);
        // inError prevents any further processing; the stack stays empty
        assertTrue("Object stack must be empty when name is missing", mic.isObjectStackEmpty());

        // postHandle must simply return without throwing
        handler.postHandle(mic, model);
        assertNull("No property should be set in context", context.getProperty(null));
    }

    /*** Missing class name – handler should record an error and abort ***/
    @Test
    public void testMissingClassName() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefineModelHandler handler = new DefineModelHandler(context);

        DefineModel model = makeDefineModel("propName",
                null,
                "local");

        handler.handle(mic, model);
        // no definer pushed
        assertTrue("Object stack must be empty when class name is missing", mic.isObjectStackEmpty());

        // postHandle does nothing
        handler.postHandle(mic, model);
        assertNull("Property must not be defined", context.getProperty("propName"));
    }

    /*** Instantiation failure – e.g. class does not implement PropertyDefiner ***/
    @Test
    public void testInstantiationFailure() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefineModelHandler handler = new DefineModelHandler(context);

        // java.lang.String has a public no‑arg constructor but does NOT implement PropertyDefiner
        DefineModel model = makeDefineModel("badProp",
                "java.lang.String",
                "local");

        try {
            handler.handle(mic, model);
            fail("ModelHandlerException expected due to class cast failure");
        } catch (ModelHandlerException e) {
            // expected
        }

        // after exception the stack must still be empty
        assertTrue("Object stack must be empty after failed handle", mic.isObjectStackEmpty());
        assertNull("No property should be set after failure", context.getProperty("badProp"));
    }

    /*** postHandle with wrong object on top of the stack – should warn and not set property ***/
    @Test
    public void testPostHandleWithMismatchedStackObject() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefineModelHandler handler = new DefineModelHandler(context);

        DefineModel model = makeDefineModel("myProp",
                TestPropertyDefiner.class.getName(),
                "local");

        handler.handle(mic, model);
        // replace the definer with a different object
        mic.popObject();               // remove the real definer
        mic.pushObject("someOtherObject"); // push a bogus object

        // postHandle should detect the mismatch and simply pop the bogus object
        handler.postHandle(mic, model);

        // property must NOT be set because the definer was not on the stack
        assertNull("Property must not be set when stack object mismatches", context.getProperty("myProp"));
        // the stack should be empty again
        assertTrue("Object stack must be empty after mismatched postHandle", mic.isObjectStackEmpty());
    }

    /*** Definer returns null property value – property must not be stored ***/
    @Test
    public void testDefinerReturnsNullValue() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        DefineModelHandler handler = new DefineModelHandler(context);

        // Use a test definer that returns null
        class NullValueDefiner extends ContextAwareBase implements PropertyDefiner, LifeCycle {
            @Override public String getPropertyValue() { return null; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
        }

        // Register the class name via reflection (the class is inner, so we need the binary name)
        String className = NullValueDefiner.class.getName();

        DefineModel model = makeDefineModel("nullProp", className, "local");
        handler.handle(mic, model);
        handler.postHandle(mic, model);

        assertNull("Property should not be stored when definer returns null", context.getProperty("nullProp"));
    }
}
