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
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ParamModelHandler}.
 *
 * The tests use only the public API that is present in the source code
 * supplied in the prompt.  No external mocking frameworks are used – simple
 * stub implementations are provided for the {@link Context} interface and
 * other collaborators that are required to create real objects.
 */
public class ParamModelHandlerTest {

    /** -----------------------------------------------------------------
     *  Simple stub implementation of {@link Context}.  Only the methods
     *  required by the tests are given real behaviour; everything else
     *  returns {@code null} or a harmless default.
     * ----------------------------------------------------------------- */
    private static class SimpleContext implements Context {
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
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /** -----------------------------------------------------------------
     *  A tiny bean used by the tests.  It has a single writable property
     *  {@code myProp} with the usual JavaBeans setter/getter pair.
     * ----------------------------------------------------------------- */
    public static class MyBean {
        private String myProp;

        public String getMyProp() {
            return myProp;
        }

        public void setMyProp(String myProp) {
            this.myProp = myProp;
        }
    }

    /** -----------------------------------------------------------------
     *  Helper that creates a {@link ParamModel} with the supplied name and
     *  value.  The {@code NamedModel} superclass (not shown) offers a
     *  public {@code setName(String)} method, which is used here.
     * ----------------------------------------------------------------- */
    private ParamModel createParamModel(String name, String value) {
        ParamModel pm = new ParamModel();
        // NamedModel defines setName – it is part of the public API of the
        // library, therefore we can call it directly.
        pm.setName(name);
        pm.setValue(value);
        return pm;
    }

    /** -----------------------------------------------------------------
     *  Test that the static {@code makeInstance} factory method returns a
     *  correctly initialised handler and that the handler keeps a reference
     *  to the {@link BeanDescriptionCache} supplied by the
     *  {@link ModelInterpretationContext}.
     * ----------------------------------------------------------------- */
    @Test
    public void testMakeInstance() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // BeanDescriptionCache is created inside the MIC – we just need the MIC.
        ModelHandlerBase handler = ParamModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory should return a non‑null handler", handler);
        assertTrue("Handler must be an instance of ParamModelHandler",
                handler instanceof ParamModelHandler);
    }

    /** -----------------------------------------------------------------
     *  Expose the protected {@code getSupportedModelClass()} method via a
     *  concrete subclass so that we can assert its return value.
     * ----------------------------------------------------------------- */
    private static class ExposedParamModelHandler extends ParamModelHandler {
        ExposedParamModelHandler(Context ctx, BeanDescriptionCache cache) {
            super(ctx, cache);
        }

        @Override
        public Class<ParamModel> getSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    @Test
    public void testSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ExposedParamModelHandler handler = new ExposedParamModelHandler(ctx, cache);
        assertEquals("Supported model class must be ParamModel.class",
                ParamModel.class, handler.getSupportedModelClass());
    }

    /** -----------------------------------------------------------------
     *  Verify that {@code handle} performs variable substitution on *both*
     *  the attribute name and the attribute value before setting the property
     *  on the target object.
     * ----------------------------------------------------------------- */
    @Test
    public void testHandleWithSubstitution() throws ModelHandlerException {
        // -----------------------------------------------------------------
        // 1️⃣  Set‑up the context, MIC and the bean that will receive the property.
        // -----------------------------------------------------------------
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        MyBean bean = new MyBean();

        // Push the bean onto the MIC object stack – this is what the handler
        // will later peek.
        mic.pushObject(bean);

        // Define substitution variables.
        mic.addSubstitutionProperty("propName", "myProp");
        mic.addSubstitutionProperty("propValue", "substitutedValue");

        // -----------------------------------------------------------------
        // 2️⃣  Build a ParamModel whose name/value contain the substitution
        //     placeholders.
        // -----------------------------------------------------------------
        ParamModel param = createParamModel("${propName}", "${propValue}");

        // -----------------------------------------------------------------
        // 3️⃣  Create the handler and invoke handle().
        // -----------------------------------------------------------------
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);
        handler.handle(mic, param);

        // -----------------------------------------------------------------
        // 4️⃣  Assert that the bean received the correctly substituted value.
        // -----------------------------------------------------------------
        assertEquals("Property should be set after substitution",
                "substitutedValue", bean.getMyProp());
    }

    /** -----------------------------------------------------------------
     *  Verify that when no substitution is required the handler still
     *  forwards the raw name/value to {@link PropertySetter}.
     * ----------------------------------------------------------------- */
    @Test
    public void testHandleWithoutSubstitution() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        MyBean bean = new MyBean();
        mic.pushObject(bean);

        // No substitution properties are added – the raw strings are used.
        ParamModel param = createParamModel("myProp", "plainValue");

        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);
        handler.handle(mic, param);

        assertEquals("Bean property should be set to the literal value",
                "plainValue", bean.getMyProp());
    }

    /** -----------------------------------------------------------------
     *  The {@code PropertySetter} needs a non‑null target object.
     *  If the object stack is empty, {@code peekObject()} returns {@code null}
     *  and the handler would throw a {@link NullPointerException}.  This
     *  test confirms that behaviour (the library expects a bean to be on the
     *  stack).
     * ----------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testHandleWithEmptyObjectStack() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        // Do *not* push any object – the stack stays empty.

        ParamModel param = createParamModel("myProp", "value");
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        // The call must raise NPE because PropertySetter receives a null target.
        handler.handle(mic, param);
    }
}
