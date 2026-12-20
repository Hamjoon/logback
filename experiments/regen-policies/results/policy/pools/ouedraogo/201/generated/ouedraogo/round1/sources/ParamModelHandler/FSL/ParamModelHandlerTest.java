package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ReentrantLock;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class ParamModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Minimal {@link Context} implementation used only for the purpose of
     *  the tests.  All methods that are not required for the test logic return
     *  harmless default values.
     *  -------------------------------------------------------------------- */
    static class SimpleContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** --------------------------------------------------------------------
     *  Simple bean used by {@link PropertySetter}.  It contains a single
     *  writable property called {@code myProp}.
     *  -------------------------------------------------------------------- */
    public static class TestBean {
        private String myProp;

        public void setMyProp(String myProp) {
            this.myProp = myProp;
        }

        public String getMyProp() {
            return myProp;
        }
    }

    /** --------------------------------------------------------------------
     *  Helper to set the name on a {@link ParamModel}.  The public API of
     *  {@code ParamModel} does not expose a {@code setName} method, but the
     *  superclass {@code NamedModel} does.  We use reflection to keep the test
     *  independent of the exact source of the method.
     *  -------------------------------------------------------------------- */
    private void setParamModelName(ParamModel pm, String name) throws Exception {
        java.lang.reflect.Method setName = pm.getClass().getMethod("setName", String.class);
        setName.invoke(pm, name);
    }

    /** --------------------------------------------------------------------
     *  Test that {@code makeInstance} creates a {@link ParamModelHandler}
     *  and that the internal {@code BeanDescriptionCache} is the same instance
     *  obtained from the supplied {@link ModelInterpretationContext}.
     *  -------------------------------------------------------------------- */
    @Test
    public void testMakeInstanceCreatesHandlerWithCorrectCache() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        ModelHandlerBase handler = ParamModelHandler.makeInstance(context, mic);
        assertTrue("Factory should return a ParamModelHandler", handler instanceof ParamModelHandler);

        // Verify that the private field beanDescriptionCache points to mic.getBeanDescriptionCache()
        java.lang.reflect.Field cacheField = ParamModelHandler.class.getDeclaredField("beanDescriptionCache");
        cacheField.setAccessible(true);
        Object cacheFromHandler = cacheField.get(handler);
        assertSame("BeanDescriptionCache should be the one from the ModelInterpretationContext",
                mic.getBeanDescriptionCache(), cacheFromHandler);
    }

    /** --------------------------------------------------------------------
     *  Verify that the supported model class is {@link ParamModel}.
     *  -------------------------------------------------------------------- */
    @Test
    public void testGetSupportedModelClass() {
        SimpleContext context = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        ParamModelHandler handler = new ParamModelHandler(context, cache);
        assertEquals("Supported model class must be ParamModel", ParamModel.class, handler.getSupportedModelClass());
    }

    /** --------------------------------------------------------------------
     *  Core functional test: a {@link ParamModel} with variable placeholders
     *  for both name and value should result in the corresponding property
     *  being set on the target bean after {@code handle} is invoked.
     *  -------------------------------------------------------------------- */
    @Test
    public void testHandleWithVariableSubstitution() throws Exception {
        // ---- 1. set up context & MIC with substitution properties ------------
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        mic.addSubstitutionProperty("propName", "myProp");
        mic.addSubstitutionProperty("propValue", "expectedValue");

        // ---- 2. push a bean that will receive the property --------------------
        TestBean bean = new TestBean();
        mic.pushObject(bean);

        // ---- 3. build a ParamModel containing placeholders -----------------
        ParamModel param = new ParamModel();
        setParamModelName(param, "${propName}");
        param.setValue("${propValue}");

        // ---- 4. invoke the handler -----------------------------------------
        ParamModelHandler handler = new ParamModelHandler(context, mic.getBeanDescriptionCache());
        handler.handle(mic, param);

        // ---- 5. verify that the bean's property was set correctly ------------
        assertEquals("Bean property should be set after substitution",
                "expectedValue", bean.getMyProp());
    }

    /** --------------------------------------------------------------------
     *  Same as the previous test but without any substitution – the raw
     *  strings are used directly.
     *  -------------------------------------------------------------------- */
    @Test
    public void testHandleWithoutSubstitution() throws Exception {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        TestBean bean = new TestBean();
        mic.pushObject(bean);

        ParamModel param = new ParamModel();
        setParamModelName(param, "myProp");
        param.setValue("directValue");

        ParamModelHandler handler = new ParamModelHandler(context, mic.getBeanDescriptionCache());
        handler.handle(mic, param);

        assertEquals("Property should be set to the literal value when no substitution is present",
                "directValue", bean.getMyProp());
    }

    /** --------------------------------------------------------------------
     *  Ensure that {@code handle} correctly propagates a {@link ModelHandlerException}
     *  when the underlying {@link PropertySetter} throws one.  Because the
     *  concrete {@code PropertySetter} does not throw checked exceptions, we
     *  simulate the failure by passing a {@code null} target object – this
     *  causes a {@code NullPointerException} inside {@code setProperty},
     *  which the handler wraps as a {@code ModelHandlerException}.
     *  -------------------------------------------------------------------- */
    @Test
    public void testHandlePropagatesExceptionWhenTargetIsNull() {
        SimpleContext context = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // No object is pushed onto the stack -> peekObject() returns null
        ParamModel param = new ParamModel();
        try {
            setParamModelName(param, "anyName");
        } catch (Exception e) {
            fail("Reflection error while setting name: " + e);
        }
        param.setValue("anyValue");

        ParamModelHandler handler = new ParamModelHandler(context, mic.getBeanDescriptionCache());

        try {
            handler.handle(mic, param);
            fail("Expected ModelHandlerException because target object is null");
        } catch (ModelHandlerException e) {
            // Expected path – the cause should be a NullPointerException
            assertTrue(e.getCause() instanceof NullPointerException);
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }
}
