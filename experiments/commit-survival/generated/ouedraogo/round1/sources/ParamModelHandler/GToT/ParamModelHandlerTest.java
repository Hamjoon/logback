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
import java.util.Properties;
import java.util.Stack;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ParamModelHandler}.
 *
 * The test suite covers:
 * <ul>
 *   <li>Public API extraction and basic behaviour verification.</li>
 *   <li>Typical usage – property setting on a bean.</li>
 *   <li>Variable substitution for both name and value.</li>
 *   <li>Edge‑cases such as null/empty values, missing target object and
 *       substitution that yields {@code null}.</li>
 *   <li>Static factory method {@code makeInstance}.</li>
 * </ul>
 *
 * Only the classes, constructors and methods that appear in the supplied
 * source code or the listed public APIs are used.  No external mocking
 * frameworks are required – simple stub implementations are provided for
 * {@link Context} and a bean class used by {@link PropertySetter}.
 */
public class ParamModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Helper stub for {@link Context}.  Only the methods required by the
     *  classes under test are implemented; the rest throw
     *  {@link UnsupportedOperationException}.
     *  ------------------------------------------------------------------- */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { throw new UnsupportedOperationException(); }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(propertyMap); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return this; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /** --------------------------------------------------------------------
     *  Simple bean used by {@link PropertySetter}.  It follows the JavaBean
     *  naming convention for a single property called {@code myProp}.
     *  ------------------------------------------------------------------- */
    public static class SimpleBean {
        private String myProp;

        public void setMyProp(String myProp) {
            this.myProp = myProp;
        }

        public String getMyProp() {
            return myProp;
        }
    }

    /** --------------------------------------------------------------------
     *  Utility to set the name on a {@link ParamModel}.  The concrete
     *  {@code NamedModel} superclass is not part of the supplied API, so we
     *  use reflection to avoid compile‑time dependence on a missing setter.
     *  ------------------------------------------------------------------- */
    private static void setParamModelName(ParamModel param, String name) {
        try {
            java.lang.reflect.Method setName = param.getClass().getMethod("setName", String.class);
            setName.invoke(param, name);
        } catch (Exception e) {
            // If the public setter does not exist, fall back to direct field access.
            try {
                java.lang.reflect.Field f = param.getClass().getSuperclass().getDeclaredField("name");
                f.setAccessible(true);
                f.set(param, name);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to set name on ParamModel", ex);
            }
        }
    }

    /** --------------------------------------------------------------------
     *  1.  Verify that the static factory creates the correct handler type.
     *  ------------------------------------------------------------------- */
    @Test
    public void testMakeInstanceCreatesParamModelHandler() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // BeanDescriptionCache is required by the handler – it is obtained from MIC.
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        // Populate MIC so that getBeanDescriptionCache() returns the cache we created.
        // The real implementation stores the cache internally; we mimic that via reflection.
        try {
            java.lang.reflect.Field f = ModelInterpretationContext.class.getDeclaredField("beanDescriptionCache");
            f.setAccessible(true);
            f.set(mic, cache);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        ModelHandlerBase handler = ParamModelHandler.makeInstance(ctx, mic);
        assertTrue("Factory should return a ParamModelHandler", handler instanceof ParamModelHandler);
    }

    /** --------------------------------------------------------------------
     *  2.  Verify that the supported model class is {@link ParamModel}.
     *  ------------------------------------------------------------------- */
    @Test
    public void testGetSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);
        assertEquals("Supported model class must be ParamModel", ParamModel.class, handler.getSupportedModelClass());
    }

    /** --------------------------------------------------------------------
     *  3.  Basic happy‑path test: a bean is on the MIC stack, the param
     *      contains a name/value pair, and after {@code handle} the bean
     *      property is set.
     *  ------------------------------------------------------------------- */
    @Test
    public void testHandleSetsPropertyOnBean() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        ModelInterpretationContext mic = new ModelInterpretContextWithCache(ctx, cache);
        SimpleBean bean = new SimpleBean();
        mic.pushObject(bean);

        ParamModel param = new ParamModel();
        setParamModelName(param, "myProp");
        param.setValue("hello");

        handler.handle(mic, param);
        assertEquals("Bean property should be set to the supplied value", "hello", bean.getMyProp());
    }

    /** --------------------------------------------------------------------
     *  4.  Variable substitution for the *name* of the property.
     *      The MIC is populated with a substitution property {@code ${p}=myProp}.
     *  ------------------------------------------------------------------- */
    @Test
    public void testHandleNameSubstitution() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        ModelInterpretationContext mic = new ModelInterpretContextWithCache(ctx, cache);
        mic.addSubstitutionProperty("propName", "myProp");   // ${propName} → myProp
        SimpleBean bean = new SimpleBean();
        mic.pushObject(bean);

        ParamModel param = new ParamModel();
        setParamModelName(param, "${propName}");
        param.setValue("substituted");

        handler.handle(mic, param);
        assertEquals("Property name substitution should work", "substituted", bean.getMyProp());
    }

    /** --------------------------------------------------------------------
     *  5.  Variable substitution for the *value* of the property.
     *      The MIC contains {@code ${val}=world}.
     *  ------------------------------------------------------------------- */
    @Test
    public void testHandleValueSubstitution() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        ModelInterpretationContext mic = new ModelInterpretContextWithCache(ctx, cache);
        mic.addSubstitutionProperty("val", "world");
        SimpleBean bean = new SimpleBean();
        mic.pushObject(bean);

        ParamModel param = new ParamModel();
        setParamModelName(param, "myProp");
        param.setValue("${val}");

        handler.handle(mic, param);
        assertEquals("Value substitution should be applied", "world", bean.getMyProp());
    }

    /** --------------------------------------------------------------------
     *  6.  Edge case – empty string as value.  The bean property should be set
     *      to an empty string (not {@code null}).
     *  ------------------------------------------------------------------- */
    @Test
    public void testHandleEmptyValue() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        ModelInterpretationContext mic = new ModelInterpretContextWithCache(ctx, cache);
        SimpleBean bean = new SimpleBean();
        mic.pushObject(bean);

        ParamModel param = new ParamModel();
        setParamModelName(param, "myProp");
        param.setValue("");   // empty value

        handler.handle(mic, param);
        assertEquals("Empty value should be set as empty string", "", bean.getMyProp());
    }

    /** --------------------------------------------------------------------
     *  7.  Edge case – {@code null} value.  The substitution method may
     *      return {@code null}; {@link PropertySetter#setProperty} treats it
     *      as a legitimate value and should set the bean property to {@code null}.
     *  ------------------------------------------------------------------- */
    @Test
    public void testHandleNullValue() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        // Create a MIC that returns null for any substitution.
        ModelInterpretationContext mic = new ModelInterpretContextWithCache(ctx, cache) {
            @Override
            public String subst(String ref) {
                return null; // force null substitution
            }
        };
        SimpleBean bean = new SimpleBean();
        mic.pushObject(bean);

        ParamModel param = new ParamModel();
        setParamModelName(param, "myProp");
        param.setValue("ignored"); // value will be replaced by null

        handler.handle(mic, param);
        assertNull("Property should be set to null when substitution returns null", bean.getMyProp());
    }

    /** --------------------------------------------------------------------
     *  8.  Edge case – no target object on the MIC stack.
     *      The handler will attempt to create a {@link PropertySetter} with a
     *      {@code null} target, which should result in a {@link NullPointerException}
     *      (the library does not wrap it in {@link ModelHandlerException}).
     *  ------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testHandleWithEmptyObjectStack() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        ModelInterpretationContext mic = new ModelInterpretContextWithCache(ctx, cache);
        // No object is pushed onto the stack – peekObject() will return null.

        ParamModel param = new ParamModel();
        setParamModelName(param, "myProp");
        param.setValue("value");

        handler.handle(mic, param);
    }

    /** --------------------------------------------------------------------
     *  Helper subclass that guarantees the {@code beanDescriptionCache}
     *  field of {@link ModelInterpretationContext} is correctly initialised.
     *  ------------------------------------------------------------------- */
    private static class ModelInterpretContextWithCache extends ModelInterpretationContext {
        ModelInterpretContextWithCache(Context ctx, BeanDescriptionCache cache) {
            super(ctx);
            // The real implementation stores the cache internally; we set it via reflection.
            try {
                java.lang.reflect.Field f = ModelInterpretationContext.class.getDeclaredField("beanDescriptionCache");
                f.setAccessible(true);
                f.set(this, cache);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }
}
