package ch.qos.logback.core.joran;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ParamModelHandlerTest {

    /* -----------------------------------------------------------
     * Minimal stub implementation of the Context interface.
     * Only the methods exercised by the production code are
     * given a working implementation; the rest throw
     * UnsupportedOperationException.
     * ----------------------------------------------------------- */
    private static class StubContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private String name = "stub";

        @Override public StatusManager getStatusManager() { throw new UnsupportedOperationException(); }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /* -----------------------------------------------------------
     * Simple bean used by PropertySetter.  It follows the JavaBean
     * convention (setter/getter) so that PropertySetter can locate
     * the write method via reflection.
     * ----------------------------------------------------------- */
    public static class TestBean {
        private String foo;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public String getFoo() {
            return foo;
        }
    }

    /* -----------------------------------------------------------
     * A tiny concrete subclass of ParamModel that allows us to set
     * the name and value directly through a constructor.  The real
     * ParamModel inherits its name handling from NamedModel, but
     * that class is not exposed in the public API.  Sub‑classing
     * here keeps the test independent from the internal details
     * of the library.
     * ----------------------------------------------------------- */
    private static class SimpleParamModel extends ParamModel {
        private final String name;
        private final String value;

        SimpleParamModel(String name, String value) {
            this.name = name;
            this.value = value;
        }

        // NamedModel defines getName(); we override it.
        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getValue() {
            return value;
        }
    }

    /* -----------------------------------------------------------
     * Helper to read a private field via reflection.
     * ----------------------------------------------------------- */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /* -----------------------------------------------------------
     * Test that the static factory method creates a ParamModelHandler
     * that re‑uses the BeanDescriptionCache supplied by the
     * ModelInterpretationContext.
     * ----------------------------------------------------------- */
    @Test
    public void testMakeInstance() throws Exception {
        Context ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase handlerBase = ParamModelHandler.makeInstance(ctx, mic);
        assertTrue(handlerBase instanceof ParamModelHandler);
        ParamModelHandler handler = (ParamModelHandler) handlerBase;

        Object cacheFromHandler = getPrivateField(handler, "beanDescriptionCache");
        assertSame(mic.getBeanDescriptionCache(), cacheFromHandler);
    }

    /* -----------------------------------------------------------
     * Verify that getSupportedModelClass() returns ParamModel.class.
     * ----------------------------------------------------------- */
    @Test
    public void testGetSupportedModelClass() {
        Context ctx = new StubContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);
        assertEquals(ParamModel.class, handler.getSupportedModelClass());
    }

    /* -----------------------------------------------------------
     * Core behaviour test:
     *   – variable substitution is performed for both the property
     *     name and the property value,
     *   – the PropertySetter correctly writes the value on the target
     *     object.
     * ----------------------------------------------------------- */
    @Test
    public void testHandleSetsPropertyWithVariableSubstitution() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        Context ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // define substitution variables
        mic.addSubstitutionProperty("propName", "foo");
        mic.addSubstitutionProperty("propValue", "substitutedValue");

        // object that will receive the property
        TestBean bean = new TestBean();
        mic.pushObject(bean);

        // ParamModel with ${...} placeholders
        SimpleParamModel param = new SimpleParamModel("${propName}", "${propValue}");

        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        handler.handle(mic, param);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        assertEquals("substitutedValue", bean.getFoo());
    }

    /* -----------------------------------------------------------
     * Edge case: the value part of the ParamModel is null.
     * PropertySetter should still attempt to set the property,
     * resulting in a null value on the target bean.
     * ----------------------------------------------------------- */
    @Test
    public void testHandleWithNullValue() throws Exception {
        Context ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addSubstitutionProperty("name", "foo"); // name substitution only

        TestBean bean = new TestBean();
        mic.pushObject(bean);

        SimpleParamModel param = new SimpleParamModel("${name}", null);

        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        handler.handle(mic, param);

        // The bean's property should be set to null (i.e. unchanged)
        assertNull(bean.getFoo());
    }

    /* -----------------------------------------------------------
     * Verify that the handler works when the substituted name does
     * *not* contain a variable placeholder – only the value is
     * substituted.  This exercises the two independent calls to
     * ModelInterpretationContext.subst().
     * ----------------------------------------------------------- */
    @Test
    public void testHandleNameWithoutSubstitutionValueWithSubstitution() throws Exception {
        Context ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addSubstitutionProperty("val", "realValue");

        TestBean bean = new TestBean();
        mic.pushObject(bean);

        SimpleParamModel param = new SimpleParamModel("foo", "${val}");

        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        handler.handle(mic, param);

        assertEquals("realValue", bean.getFoo());
    }
}
