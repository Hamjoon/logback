package ch.qos.logback.core.joran;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ParamModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>public API (constructor, {@code makeInstance})</li>
 *   <li>the protected {@code getSupportedModelClass} method (exposed via a subclass)</li>
 *   <li>normal behaviour of {@code handle}</li>
 *   <li>variable substitution, null/empty values and wrong model type edge cases</li>
 * </ul>
 */
public class ParamModelHandlerTest {

    /** -----------------------------------------------------------------------
     *  Helper classes used only inside the test suite
     *  --------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – only the methods required for the
     *  constructors of {@link BeanDescriptionCache} and {@link ModelInterpretationContext}
     *  are provided. All other methods return harmless defaults. */
    private static class MinimalContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(propertyMap); }
        @Override public String getName() { return "minimal"; }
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

    /** Simple bean used as the target of property injection. */
    public static class SimpleBean {
        private String myProp;
        private String anotherProp;

        public void setMyProp(String myProp) { this.myProp = myProp; }
        public String getMyProp() { return myProp; }

        public void setAnotherProp(String anotherProp) { this.anotherProp = anotherProp; }
        public String getAnotherProp() { return anotherProp; }
    }

    /** Subclass exposing the protected {@code getSupportedModelClass} for testing. */
    private static class TestableParamModelHandler extends ParamModelHandler {
        public TestableParamModelHandler(Context context, BeanDescriptionCache cache) {
            super(context, cache);
        }

        @Override
        public Class<ParamModel> getSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    /** -----------------------------------------------------------------------
     *  1.  Public API – constructor & static factory
     *  --------------------------------------------------------------------- */

    @Test
    public void constructorCreatesInstance() {
        Context ctx = new MinimalContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);
        assertNotNull("Handler should be instantiated", handler);
    }

    @Test
    public void makeInstanceReturnsParamModelHandler() {
        Context ctx = new MinimalContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase mhb = ParamModelHandler.makeInstance(ctx, mic);
        assertTrue("Factory should return a ParamModelHandler",
                mhb instanceof ParamModelHandler);
    }

    /** -----------------------------------------------------------------------
     *  2.  Protected method – getSupportedModelClass()
     *  --------------------------------------------------------------------- */

    @Test
    public void getSupportedModelClassReturnsParamModelClass() {
        Context ctx = new MinimalContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        TestableParamModelHandler handler = new TestableParamModelHandler(ctx, cache);
        Class<ParamModel> clazz = handler.getSupportedModelClass();
        assertEquals("Supported model class must be ParamModel", ParamModel.class, clazz);
    }

    /** -----------------------------------------------------------------------
     *  3.  Normal handling – property is set on the target object
     *  --------------------------------------------------------------------- */

    @Test
    public void handleSetsPropertyOnTargetObject() throws Exception {
        // Arrange
        Context ctx = new MinimalContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SimpleBean bean = new SimpleBean();
        mic.pushObject(bean);                      // the object that will receive the property

        ParamModel param = new ParamModel();
        param.setName("myProp");
        param.setValue("testValue");

        // Act
        handler.handle(mic, param);

        // Assert
        assertEquals("Property 'myProp' should be set to 'testValue'",
                "testValue", bean.getMyProp());
    }

    /** -----------------------------------------------------------------------
     *  4.  Edge case – variable substitution in the value
     *  --------------------------------------------------------------------- */

    @Test
    public void handlePerformsVariableSubstitution() throws Exception {
        // Arrange
        Context ctx = new MinimalContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.addSubstitutionProperty("var", "substituted");
        SimpleBean bean = new SimpleBean();
        mic.pushObject(bean);

        ParamModel param = new ParamModel();
        param.setName("anotherProp");
        param.setValue("${var}");   // value contains a substitution token

        // Act
        handler.handle(mic, param);

        // Assert
        assertEquals("Variable substitution should replace ${var}",
                "substituted", bean.getAnotherProp());
    }

    /** -----------------------------------------------------------------------
     *  5.  Edge case – null property name (should raise an exception)
     *  --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void handleWithNullPropertyNameThrows() throws Exception {
        Context ctx = new MinimalContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SimpleBean bean = new SimpleBean();
        mic.pushObject(bean);

        ParamModel param = new ParamModel();
        param.setName(null);          // illegal – name must not be null
        param.setValue("value");

        // This call is expected to throw IllegalArgumentException from PropertySetter
        handler.handle(mic, param);
    }

    /** -----------------------------------------------------------------------
     *  6.  Edge case – passing a Model that is NOT a ParamModel
     *  --------------------------------------------------------------------- */

    @Test(expected = ClassCastException.class)
    public void handleWithWrongModelTypeThrowsClassCastException() throws Exception {
        Context ctx = new MinimalContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SimpleBean bean = new SimpleBean();
        mic.pushObject(bean);

        Model notAParam = new Model();   // generic Model, not a ParamModel

        // The handler should attempt to cast and therefore throw ClassCastException
        handler.handle(mic, notAParam);
    }

    /** -----------------------------------------------------------------------
     *  7.  Edge case – empty string value (should still set the property)
     *  --------------------------------------------------------------------- */

    @Test
    public void handleWithEmptyValueSetsEmptyString() throws Exception {
        Context ctx = new MinimalContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SimpleBean bean = new SimpleBean();
        mic.pushObject(bean);

        ParamModel param = new ParamModel();
        param.setName("myProp");
        param.setValue("");   // empty string

        handler.handle(mic, param);

        assertEquals("Property should be set to empty string", "", bean.getMyProp());
    }
}
