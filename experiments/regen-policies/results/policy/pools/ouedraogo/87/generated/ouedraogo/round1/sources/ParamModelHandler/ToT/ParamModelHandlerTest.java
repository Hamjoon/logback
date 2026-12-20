package ch.qos.logback.core.joran;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ParamModelHandler}.
 *
 * The tests are written without any external mocking framework – all objects are real
 * instances built from the public constructors that are part of the supplied API.
 *
 * Three aspects are covered:
 *
 * 1. Basic construction and the {@code getSupportedModelClass()} contract.
 * 2. The static factory {@code makeInstance(...)}.
 * 3. The {@code handle(...)} method – normal behaviour, variable substitution and
 *    error handling when the object stack is empty.
 */
public class ParamModelHandlerTest {

    /**
     * Minimal {@link Context} implementation sufficient for the tests.
     * Only the methods used by the code under test are implemented.
     */
    private static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(propertyMap); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Simple bean used to verify that {@link PropertySetter} really sets a property.
     */
    public static class TestBean {
        private String myProp;

        public void setMyProp(String value) {
            this.myProp = value;
        }

        public String getMyProp() {
            return myProp;
        }
    }

    /**
     * Helper that uses reflection to set the name of a {@link ParamModel}.
     * The real library provides a public {@code setName(...)} method, but it is not
     * part of the supplied API surface, therefore we fall back to reflection.
     */
    private static void setParamModelName(ParamModel pm, String name) {
        try {
            // Most recent Logback versions expose setName; try it first.
            java.lang.reflect.Method m = pm.getClass().getMethod("setName", String.class);
            m.invoke(pm, name);
        } catch (NoSuchMethodException e) {
            // Fallback: directly set the protected field declared in NamedModel.
            try {
                java.lang.reflect.Field f = pm.getClass().getSuperclass().getDeclaredField("name");
                f.setAccessible(true);
                f.set(pm, name);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to set name on ParamModel", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** --------------------------------------------------------------
     *  Test 1 – constructor and supported model class
     *  --------------------------------------------------------------
     */
    @Test
    public void testConstructorAndSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        assertEquals("Supported model class must be ParamModel",
                ParamModel.class, handler.getSupportedModelClass());
    }

    /** --------------------------------------------------------------
     *  Test 2 – static factory method {@code makeInstance}
     *  --------------------------------------------------------------
     */
    @Test
    public void testMakeInstanceCreatesProperHandler() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // The MIC creates its own BeanDescriptionCache internally.
        ModelHandlerBase handler = ParamModelHandler.makeInstance(ctx, mic);

        assertTrue("Factory must return a ParamModelHandler", handler instanceof ParamModelHandler);
        ParamModelHandler pmh = (ParamModelHandler) handler;

        // The internal cache must be the same instance the MIC holds.
        assertSame("BeanDescriptionCache should be taken from the MIC",
                mic.getBeanDescriptionCache(),
                pmh.beanDescriptionCache);
    }

    /** --------------------------------------------------------------
     *  Test 3 – happy‑path handling (property is set on the bean)
     *  --------------------------------------------------------------
     */
    @Test
    public void testHandleSetsPropertyOnBean() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        BeanDescriptionCache cache = mic.getBeanDescriptionCache();

        // 1. Prepare the bean and push it onto the MIC stack.
        TestBean bean = new TestBean();
        mic.pushObject(bean);

        // 2. Build a ParamModel with name "myProp" and value "hello‑world".
        ParamModel pm = new ParamModel();
        setParamModelName(pm, "myProp");
        pm.setValue("hello-world");

        // 3. Execute the handler.
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);
        handler.handle(mic, pm);

        // 4. Verify that the bean received the value.
        assertEquals("The bean's property must be set by the handler",
                "hello-world", bean.getMyProp());
    }

    /** --------------------------------------------------------------
     *  Test 4 – variable substitution for both name and value
     *  --------------------------------------------------------------
     */
    @Test
    public void testHandlePerformsVariableSubstitution() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Define substitution variables.
        mic.addSubstitutionProperty("propName", "myProp");
        mic.addSubstitutionProperty("propValue", "substituted-value");

        // Push bean onto the stack.
        TestBean bean = new TestBean();
        mic.pushObject(bean);

        // Build ParamModel that uses placeholders.
        ParamModel pm = new ParamModel();
        setParamModelName(pm, "${propName}");
        pm.setValue("${propValue}");

        // Run handler.
        ParamModelHandler handler = new ParamModelHandler(ctx, mic.getBeanDescriptionCache());
        handler.handle(mic, pm);

        // Verify substitution took place.
        assertEquals("Property name and value must be substituted",
                "substituted-value", bean.getMyProp());
    }

    /** --------------------------------------------------------------
     *  Test 5 – error scenario: empty object stack
     *  --------------------------------------------------------------
     */
    @Test(expected = NullPointerException.class)
    public void testHandleThrowsWhenObjectStackIsEmpty() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // No object is pushed onto the stack – this should trigger a NPE
        // when PropertySetter receives a null target object.
        ParamModel pm = new ParamModel();
        setParamModelName(pm, "any");
        pm.setValue("value");

        ParamModelHandler handler = new ParamModelHandler(ctx, mic.getBeanDescriptionCache());
        handler.handle(mic, pm);
    }
}
