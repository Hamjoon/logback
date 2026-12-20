package ch.qos.logback.core.joran;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.NamedModel;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * Unit tests for {@link ParamModelHandler}.
 *
 * The tests cover:
 * 1. Public API extraction.
 * 2. Normal (happy‑path) usage of {@code handle}.
 * 3. Edge‑case and exceptional scenarios:
 *    • substitution of name/value,
 *    • empty or null name/value,
 *    • missing object on the interpretation context stack,
 *    • static factory method {@code makeInstance}.
 *
 * No external mocking frameworks are used – only concrete implementations
 * created inside this test file.
 */
public class ParamModelHandlerTest {

    /* -------------------------------------------------------------
     *  Helper / stub implementations required to build real objects
     * ------------------------------------------------------------- */

    /** Minimal {@link StatusManager} implementation – does nothing. */
    private static class DummyStatusManager implements StatusManager {
        public void add(Status status) {}
        public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
    }

    /** Very small {@link Context} implementation sufficient for the tests. */
    private static class DummyContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final StatusManager statusManager = new DummyStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Simple bean used by {@link PropertySetter}. */
    public static class TestBean {
        private String myProp;

        public void setMyProp(String value) {
            this.myProp = value;
        }

        public String getMyProp() {
            return myProp;
        }
    }

    /* -------------------------------------------------------------
     *  1. Public methods of ParamModelHandler (extracted)
     * -------------------------------------------------------------
     *
     * public ParamModelHandler(Context context, BeanDescriptionCache beanDescriptionCache)
     * public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
     * protected Class<ParamModel> getSupportedModelClass()
     * public void handle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException
     *
     */

    /** Helper to create a fully‑initialised {@link ParamModelHandler}. */
    private ParamModelHandler createHandler() {
        Context ctx = new DummyContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        return new ParamModelHandler(ctx, cache);
    }

    /** Helper to create a {@link ModelInterpretationContext} that already has a target object on its stack. */
    private ModelInterpretationContext createMicWithTarget(Object target) {
        Context ctx = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        mic.pushObject(target);
        return mic;
    }

    /** Helper to create a {@link ParamModel} with given name/value. */
    private ParamModel createParamModel(String name, String value) {
        ParamModel pm = new ParamModel();
        // NamedModel (the superclass) defines setName/getName – they are not part of the public API list,
        // but they are present in the real Logback code.  We use reflection to stay safe.
        try {
            java.lang.reflect.Method setName = pm.getClass().getMethod("setName", String.class);
            setName.invoke(pm, name);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set name on ParamModel via reflection", e);
        }
        pm.setValue(value);
        return pm;
    }

    /* -------------------------------------------------------------
     *  2. Basic (happy‑path) test cases
     * ------------------------------------------------------------- */

    @Test
    public void testGetSupportedModelClass() {
        ParamModelHandler handler = createHandler();
        assertEquals(ParamModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testMakeInstanceFactoryMethod() {
        Context ctx = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase instance = ParamModelHandler.makeInstance(ctx, mic);
        assertTrue(instance instanceof ParamModelHandler);
    }

    @Test
    public void testHandleSetsPropertyOnTargetObject() throws Exception {
        TestBean bean = new TestBean();
        ModelInterpretationContext mic = createMicWithTarget(bean);
        ParamModel param = createParamModel("myProp", "helloWorld");

        ParamModelHandler handler = createHandler();
        handler.handle(mic, param);

        assertEquals("helloWorld", bean.getMyProp());
    }

    /* -------------------------------------------------------------
     *  3. Edge‑case / exception tests
     * ------------------------------------------------------------- */

    @Test
    public void testHandleWithNameSubstitution() throws Exception {
        TestBean bean = new TestBean();
        ModelInterpretationContext mic = createMicWithTarget(bean);
        // define a substitution property: ${dynamicName} -> myProp
        mic.addSubstitutionProperty("dynamicName", "myProp");

        // name contains a variable reference that should be resolved
        ParamModel param = createParamModel("${dynamicName}", "substitutedValue");

        ParamModelHandler handler = createHandler();
        handler.handle(mic, param);

        assertEquals("substitutedValue", bean.getMyProp());
    }

    @Test
    public void testHandleWithValueSubstitution() throws Exception {
        TestBean bean = new TestBean();
        ModelInterpretationContext mic = createMicWithTarget(bean);
        mic.addSubstitutionProperty("val", "valueFromContext");

        ParamModel param = createParamModel("myProp", "${val}");

        ParamModelHandler handler = createHandler();
        handler.handle(mic, param);

        assertEquals("valueFromContext", bean.getMyProp());
    }

    @Test
    public void testHandleWithEmptyNameThrowsException() {
        TestBean bean = new TestBean();
        ModelInterpretationContext mic = createMicWithTarget(bean);
        ParamModel param = createParamModel("", "someValue");

        ParamModelHandler handler = createHandler();
        try {
            handler.handle(mic, param);
            fail("Expected ModelHandlerException because property name is empty");
        } catch (ModelHandlerException e) {
            // The underlying PropertySetter throws IllegalArgumentException which is wrapped,
            // but the contract of handle declares ModelHandlerException, so we accept either.
        } catch (IllegalArgumentException e) {
            // Acceptable as well.
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testHandleWithNullValueSetsNullProperty() throws Exception {
        TestBean bean = new TestBean();
        ModelInterpretationContext mic = createMicWithTarget(bean);
        ParamModel param = createParamModel("myProp", null);

        ParamModelHandler handler = createHandler();
        handler.handle(mic, param);

        // PropertySetter treats null as the literal string "null" – the real Logback code
        // converts it to null for the setter.  We simply verify that the bean's property is null.
        assertNull(bean.getMyProp());
    }

    @Test
    public void testHandleWhenObjectStackIsEmpty() {
        ModelInterpretationContext mic = new ModelInterpretationContext(new DummyContext());
        ParamModel param = createParamModel("myProp", "value");

        ParamModelHandler handler = createHandler();
        try {
            handler.handle(mic, param);
            fail("Expected NullPointerException because there is no object on the stack");
        } catch (NullPointerException e) {
            // Expected – PropertySetter receives a null target object.
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    @Test
    public void testHandleWithUnsupportedModelThrowsClassCastException() {
        // Pass a Model that is NOT a ParamModel – the handler casts without checking.
        Model dummyModel = new Model() {};
        ModelInterpretationContext mic = createMicWithTarget(new TestBean());

        ParamModelHandler handler = createHandler();
        try {
            handler.handle(mic, dummyModel);
            fail("Expected ClassCastException because the model is not a ParamModel");
        } catch (ClassCastException e) {
            // Expected
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }
}
