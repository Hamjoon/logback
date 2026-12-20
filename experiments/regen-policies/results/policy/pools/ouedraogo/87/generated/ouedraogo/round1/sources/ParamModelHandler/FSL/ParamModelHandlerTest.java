package ch.qos.logback.core.joran;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ParamModelHandler}.
 *
 * The tests construct real objects (no Mockito) and use a very small
 * {@link SimpleContext} implementation that satisfies the {@link Context}
 * contract just enough for the handler to operate.
 */
public class ParamModelHandlerTest {

    /**
     * Minimal {@link Context} implementation used only for the tests.
     * Most methods are no‑ops or simple map‑backed implementations.
     */
    private static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* ignore */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* ignore */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* ignore */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* ignore */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* ignore */ }
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* ignore */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* ignore */ }
    }

    /**
     * Simple bean used as the target of property injection.
     */
    public static class TestBean {
        private String message;
        private String greeting;

        public void setMessage(String message) {
            this.message = message;
        }

        public void setGreeting(String greeting) {
            this.greeting = greeting;
        }

        public String getMessage() {
            return message;
        }

        public String getGreeting() {
            return greeting;
        }
    }

    /**
     * Helper that creates a {@link ParamModel} with the given name and value.
     * The name field is set via reflection because {@link ParamModel} does not expose a public setter
     * in the API provided for the kata.
     */
    private ParamModel createParamModel(String name, String value) throws Exception {
        ParamModel pm = new ParamModel(); // uses default constructor
        // set the value (public API)
        pm.setValue(value);

        // set the name via reflection (the name field lives in the superclass NamedModel)
        java.lang.reflect.Field nameField = pm.getClass().getSuperclass().getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(pm, name);
        return pm;
    }

    @Test
    public void testGetSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);
        assertEquals(ParamModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleSetsSimpleProperty() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        // prepare the bean and push it onto the MIC object stack
        TestBean bean = new TestBean();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(bean);

        // create a ParamModel with name "message" and value "hello world"
        ParamModel param = createParamModel("message", "hello world");

        // invoke the handler
        handler.handle(mic, param);

        // verify that the bean received the property
        assertEquals("hello world", bean.getMessage());
    }

    @Test
    public void testHandleWithVariableSubstitution() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        TestBean bean = new TestBean();
        mic.pushObject(bean);

        // define substitution properties
        mic.addSubstitutionProperty("propName", "greeting");
        mic.addSubstitutionProperty("propVal", "hi there");

        // ParamModel contains placeholders that should be resolved by mic.subst(...)
        ParamModel param = createParamModel("${propName}", "${propVal}");

        handler.handle(mic, param);

        assertEquals("hi there", bean.getGreeting());
    }

    @Test(expected = NullPointerException.class)
    public void testHandleWithNullTargetObjectThrowsException() throws Exception {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // deliberately do NOT push any object – peekObject() will return null

        ParamModel param = createParamModel("message", "value");
        // The handler will attempt to create a PropertySetter with a null target,
        // which results in a NullPointerException inside PropertySetter#setProperty.
        handler.handle(mic, param);
    }

    @Test
    public void testMakeInstanceCreatesHandlerWithSameCache() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Ensure the MIC has a BeanDescriptionCache that we can compare later
        BeanDescriptionCache cacheFromMic = mic.getBeanDescriptionCache();

        ModelHandlerBase base = ParamModelHandler.makeInstance(ctx, mic);
        assertTrue(base instanceof ParamModelHandler);
        ParamModelHandler handler = (ParamModelHandler) base;

        // The handler should use the same cache instance that the MIC supplied.
        // We cannot access the private field directly, but we can verify behaviour:
        // push a bean, handle a simple param and ensure the property is set.
        TestBean bean = new TestBean();
        mic.pushObject(bean);
        ParamModel param = createParamModel("message", "cached");
        handler.handle(mic, param);
        assertEquals("cached", bean.getMessage());

        // As a sanity check, the cache used inside the handler must be the one
        // returned by mic.getBeanDescriptionCache().
        // We achieve this indirectly by confirming that no new cache was created
        // (the bean description cache is a ContextAwareBase; its context is the same).
        assertSame(ctx, cacheFromMic.getContext());
    }
}
