package ch.qos.logback.core.joran;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class ParamModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Minimal stub implementation of the {@link Context} interface.
     *  Only the methods exercised by {@link ParamModelHandler} are
     *  actually needed – the rest are no‑ops or return simple defaults.
     *  ----------------------------------------------------------------- */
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
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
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
     *  Simple JavaBean used by {@link PropertySetter}.  The bean contains a
     *  single property “foo” with a conventional setter/getter pair.
     *  ----------------------------------------------------------------- */
    public static class TestBean {
        private String foo;

        public void setFoo(String foo) { this.foo = foo; }
        public String getFoo() { return foo; }
    }

    /** --------------------------------------------------------------------
     *  Helper that builds a ready‑to‑use {@link ModelInterpretationContext}
     *  together with a {@link BeanDescriptionCache}.
     *  ----------------------------------------------------------------- */
    private ModelInterpretationContext newMic() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // the cache needs a context – we reuse the same one
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        // expose the cache via the MIC (the real MIC does this internally)
        // reflection is used because the public API does not provide a setter.
        try {
            java.lang.reflect.Field f = ModelInterpretationContext.class.getDeclaredField("beanDescriptionCache");
            f.setAccessible(true);
            f.set(mic, cache);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return mic;
    }

    /** --------------------------------------------------------------------
     *  1.  Verify that the static factory method creates an instance of the
     *      handler and that the returned type is exactly {@link ParamModelHandler}.
     *  ----------------------------------------------------------------- */
    @Test
    public void testMakeInstance() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = newMic();
        ModelHandlerBase handler = ParamModelHandler.makeInstance(ctx, mic);
        assertNotNull(handler);
        assertTrue(handler instanceof ParamModelHandler);
    }

    /** --------------------------------------------------------------------
     *  2.  The handler must report the correct supported model class.
     *  ----------------------------------------------------------------- */
    @Test
    public void testGetSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);
        assertEquals(ParamModel.class, handler.getSupportedModelClass());
    }

    /** --------------------------------------------------------------------
     *  3.  Basic happy‑path: a {@link ParamModel} with name “foo” and value
     *      “bar” should result in the bean’s property being set.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleSetsProperty() throws ModelHandlerException {
        ModelInterpretationContext mic = newMic();
        TestBean bean = new TestBean();
        mic.pushObject(bean);

        ParamModel param = new ParamModel();
        param.setName("foo");
        param.setValue("bar");

        ParamModelHandler handler = new ParamModelHandler(mic.getContext(), new BeanDescriptionCache(mic.getContext()));
        handler.handle(mic, param);

        assertEquals("bar", bean.getFoo());
    }

    /** --------------------------------------------------------------------
     *  4.  Name substitution – the name may contain a ${var} that is resolved
     *      via the MIC’s substitution mechanism.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleNameSubstitution() throws ModelHandlerException {
        ModelInterpretationContext mic = newMic();
        mic.addSubstitutionProperty("myName", "foo");   // ${myName} -> foo
        TestBean bean = new TestBean();
        mic.pushObject(bean);

        ParamModel param = new ParamModel();
        param.setName("${myName}");
        param.setValue("baz");

        ParamModelHandler handler = new ParamModelHandler(mic.getContext(),
                new BeanDescriptionCache(mic.getContext()));
        handler.handle(mic, param);

        assertEquals("baz", bean.getFoo());
    }

    /** --------------------------------------------------------------------
     *  5.  Value substitution – the value itself may contain a variable.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleValueSubstitution() throws ModelHandlerException {
        ModelInterpretationContext mic = newMic();
        mic.addSubstitutionProperty("myVal", "qux");
        TestBean bean = new TestBean();
        mic.pushObject(bean);

        ParamModel param = new ParamModel();
        param.setName("foo");
        param.setValue("${myVal}");

        ParamModelHandler handler = new ParamModelHandler(mic.getContext(),
                new BeanDescriptionCache(mic.getContext()));
        handler.handle(mic, param);

        assertEquals("qux", bean.getFoo());
    }

    /** --------------------------------------------------------------------
     *  6.  Null value – the handler should forward a null value to the
     *      {@link PropertySetter} without throwing.  The bean’s property
     *      remains null.
     *  ----------------------------------------------------------------- */
    @Test
    public void testHandleNullValue() throws ModelHandlerException {
        ModelInterpretationContext mic = newMic();
        TestBean bean = new TestBean();
        mic.pushObject(bean);

        ParamModel param = new ParamModel();
        param.setName("foo");
        param.setValue(null);   // explicit null

        ParamModelHandler handler = new ParamModelHandler(mic.getContext(),
                new BeanDescriptionCache(mic.getContext()));
        handler.handle(mic, param);

        assertNull(bean.getFoo());
    }

    /** --------------------------------------------------------------------
     *  7.  Edge case – the object stack is empty.  In this situation
     *      {@code intercon.peekObject()} returns {@code null} and the
     *      {@link PropertySetter} constructor receives a {@code null} target.
     *      The expected outcome is a {@link NullPointerException}.
     *  ----------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testHandleWithoutObjectOnStack() throws ModelHandlerException {
        ModelInterpretationContext mic = newMic(); // no object pushed
        ParamModel param = new ParamModel();
        param.setName("foo");
        param.setValue("val");

        ParamModelHandler handler = new ParamModelHandler(mic.getContext(),
                new BeanDescriptionCache(mic.getContext()));
        handler.handle(mic, param);   // should NPE
    }
}
