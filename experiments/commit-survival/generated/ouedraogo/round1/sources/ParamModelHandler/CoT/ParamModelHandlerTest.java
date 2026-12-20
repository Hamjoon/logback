package ch.qos.logback.core.joran;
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
import java.util.Map;
import java.util.Properties;
import java.util.Stack;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ParamModelHandler}.
 *
 * The tests are written without any external mocking frameworks – only real
 * objects that can be constructed from the public API are used.
 */
public class ParamModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Helper classes / objects
     *  ----------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – only the methods required by
     *  the code under test are provided. All other methods throw
     *  {@link UnsupportedOperationException}. */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new java.util.HashMap<>();
        private final Map<String, String> propertyMap = new java.util.HashMap<>();

        @Override public StatusManager getStatusManager() { throw new UnsupportedOperationException(); }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(propertyMap); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** Simple bean used by {@link PropertySetter}. It follows the Java‑bean
     *  convention for a single property named {@code myProp}. */
    public static class DummyBean {
        private String myProp;

        public void setMyProp(String myProp) {
            this.myProp = myProp;
        }

        public String getMyProp() {
            return myProp;
        }
    }

    /** --------------------------------------------------------------------
     *  1. Public API extraction
     *  ----------------------------------------------------------------- */
    // The public methods of ParamModelHandler are:
    //   • ParamModelHandler(Context context, BeanDescriptionCache beanDescriptionCache)
    //   • static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
    //   • void handle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException
    //   (getSupportedModelClass() is protected and therefore not part of the public API)

    /** --------------------------------------------------------------------
     *  2. Basic functionality tests
     *  ----------------------------------------------------------------- */

    @Test
    public void testConstructor_and_getSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        // The handler must be an instance of ModelHandlerBase
        assertTrue(handler instanceof ModelHandlerBase);

        // The protected method getSupportedModelClass() should return ParamModel.class.
        // We use reflection because the method is protected.
        try {
            java.lang.reflect.Method m = ParamModelHandler.class.getDeclaredMethod("getSupportedModelClass");
            m.setAccessible(true);
            @SuppressWarnings("unchecked")
            Class<ParamModel> clazz = (Class<ParamModel>) m.invoke(handler);
            assertEquals(ParamModel.class, clazz);
        } catch (Exception e) {
            fail("Reflection on getSupportedModelClass failed: " + e);
        }
    }

    @Test
    public void testMakeInstance_returnsParamModelHandler() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // expose the cache through the MIC
        // (the real MIC would return the cache we passed in its constructor;
        //  for the purpose of the test we set it via reflection)
        try {
            java.lang.reflect.Field f = ModelInterpretationContext.class.getDeclaredField("beanDescriptionCache");
            f.setAccessible(true);
            f.set(mic, cache);
        } catch (Exception e) {
            fail("Unable to inject BeanDescriptionCache into MIC: " + e);
        }

        ModelHandlerBase base = ParamModelHandler.makeInstance(ctx, mic);
        assertNotNull(base);
        assertTrue(base instanceof ParamModelHandler);
    }

    @Test
    public void testHandle_setsPropertyOnTargetObject() throws Exception {
        // Arrange
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // expose cache
        java.lang.reflect.Field cacheField = ModelInterpretationContext.class.getDeclaredField("beanDescriptionCache");
        cacheField.setAccessible(true);
        cacheField.set(mic, cache);

        DummyBean bean = new DummyBean();
        mic.pushObject(bean); // object that PropertySetter will manipulate

        ParamModel param = new ParamModel();
        // the name of the property we want to set on DummyBean
        java.lang.reflect.Method setName = param.getClass().getSuperclass().getMethod("setName", String.class);
        setName.invoke(param, "myProp");
        java.lang.reflect.Method setValue = param.getClass().getMethod("setValue", String.class);
        setValue.invoke(param, "hello");

        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        // Act
        handler.handle(mic, param);

        // Assert
        assertEquals("hello", bean.getMyProp());
    }

    @Test
    public void testHandle_performsVariableSubstitution() throws Exception {
        // Arrange
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // expose cache
        java.lang.reflect.Field cacheField = ModelInterpretationContext.class.getDeclaredField("beanDescriptionCache");
        cacheField.setAccessible(true);
        cacheField.set(mic, cache);

        // define a substitution property: ${pname} -> "myProp"
        mic.addSubstitutionProperty("pname", "myProp");
        mic.addSubstitutionProperty("pvalue", "substitutedValue");

        DummyBean bean = new DummyBean();
        mic.pushObject(bean);

        ParamModel param = new ParamModel();
        // name and value contain substitution placeholders
        java.lang.reflect.Method setName = param.getClass().getSuperclass().getMethod("setName", String.class);
        setName.invoke(param, "${pname}");
        java.lang.reflect.Method setValue = param.getClass().getMethod("setValue", String.class);
        setValue.invoke(param, "${pvalue}");

        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        // Act
        handler.handle(mic, param);

        // Assert – after substitution the bean's property should be set to the
        // substituted value.
        assertEquals("substitutedValue", bean.getMyProp());
    }

    /** --------------------------------------------------------------------
     *  3. Edge‑case / exception tests
     *  ----------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testHandle_throwsWhenObjectStackIsEmpty() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // expose cache
        java.lang.reflect.Field cacheField = ModelInterpretationContext.class.getDeclaredField("beanDescriptionCache");
        cacheField.setAccessible(true);
        cacheField.set(mic, cache);

        // No object is pushed onto the MIC – peekObject() will return null.
        ParamModel param = new ParamModel();
        java.lang.reflect.Method setName = param.getClass().getSuperclass().getMethod("setName", String.class);
        setName.invoke(param, "anyProp");
        java.lang.reflect.Method setValue = param.getClass().getMethod("setValue", String.class);
        setValue.invoke(param, "anyValue");

        ParamModelHandler handler = new ParamModelHandler(ctx, cache);
        // This should raise a NullPointerException inside PropertySetter when it
        // tries to operate on a null target object.
        handler.handle(mic, param);
    }

    @Test
    public void testHandle_withEmptyPropertyNameDoesNotThrow() throws Exception {
        // This test verifies that an empty string as the property name is handled
        // gracefully – PropertySetter will attempt to set a property with an empty
        // name, which in the real library results in no‑op rather than an exception.
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // expose cache
        java.lang.reflect.Field cacheField = ModelInterpretationContext.class.getDeclaredField("beanDescriptionCache");
        cacheField.setAccessible(true);
        cacheField.set(mic, cache);

        DummyBean bean = new DummyBean();
        mic.pushObject(bean);

        ParamModel param = new ParamModel();
        java.lang.reflect.Method setName = param.getClass().getSuperclass().getMethod("setName", String.class);
        setName.invoke(param, "");               // empty property name
        java.lang.reflect.Method setValue = param.getClass().getMethod("setValue", String.class);
        setValue.invoke(param, "someValue");

        ParamModelHandler handler = new ParamModelHandler(ctx, cache);
        // Should not throw any exception
        handler.handle(mic, param);

        // Since the property name is empty, the bean must remain unchanged.
        assertNull(bean.getMyProp());
    }

    /** --------------------------------------------------------------------
     *  Helper reflection utilities (used only inside the test suite)
     *  ----------------------------------------------------------------- */
    // No additional helpers are required for this test class.
}
