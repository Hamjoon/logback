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

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ParamModelHandler}.
 *
 * The test class follows the steps requested:
 *
 * 1. **Public methods of {@link ParamModelHandler}** (extracted from the source):
 *
 *    ```java
 *    public ParamModelHandler(Context context, BeanDescriptionCache beanDescriptionCache)
 *    public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
 *    protected Class<ParamModel> getSupportedModelClass()
 *    public void handle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException
 *    ```
 *
 * 2. **Basic test cases** for the normal behaviour of each method.
 *
 * 3. **Edge‑case / exception test cases** – covering null objects on the MIC stack,
 *    null/empty property names, variable substitution, and null values.
 *
 * 4. **All tests merged** into a single JUnit‑4 test file.
 *
 * The test deliberately uses **real objects** (no Mockito) and only the
 * APIs listed in the problem statement.  Minimal stub implementations for
 * {@link Context} and {@link DefaultNestedComponentRegistry} are provided
 * as private static inner classes because the library does not expose a
 * concrete {@code Context} implementation in the given API.
 */
public class ParamModelHandlerTest {

    /* -----------------------------------------------------------------------
     * Helper / stub classes
     * --------------------------------------------------------------------- */

    /**
     * Very small {@link Context} implementation that satisfies the contract
     * required by the classes under test.  Only the property‑related methods
     * and {@code getObject/putObject} are needed for the test scenarios.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, Object> objectMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return getExecutorService(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * Minimal bean used by {@link PropertySetter}.  It contains a single
     * writable property {@code myProp} together with a getter so that the
     * test can verify that the property was correctly set.
     */
    public static class SimpleBean {
        private String myProp;

        public void setMyProp(String myProp) {
            this.myProp = myProp;
        }

        public String getMyProp() {
            return myProp;
        }
    }

    /**
     * Stub for {@link DefaultNestedComponentRegistry}.  The real class is not
     * required for the exercised code paths; it only needs to exist so that
     * {@code PropertySetter} can be instantiated without throwing a
     * {@link NoClassDefFoundError}.
     */
    private static class DummyRegistry extends ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry {
        public DummyRegistry() {
            super(null);
        }
    }

    /* -----------------------------------------------------------------------
     * 1.  Public method signatures (extracted)
     * --------------------------------------------------------------------- */

    // The signatures are reproduced here for documentation purposes.
    //   public ParamModelHandler(Context context, BeanDescriptionCache beanDescriptionCache)
    //   public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)
    //   protected Class<ParamModel> getSupportedModelClass()
    //   public void handle(ModelInterpretationContext intercon, Model model) throws ModelHandlerException

    /* -----------------------------------------------------------------------
     * 2.  Basic test cases
     * --------------------------------------------------------------------- */

    @Test
    public void testConstructorAndMakeInstance() {
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);
        assertNotNull(handler);
        assertTrue(handler instanceof ModelHandlerBase);

        // static factory method
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase factoryCreated = ParamModelHandler.makeInstance(ctx, mic);
        assertNotNull(factoryCreated);
        assertTrue(factoryCreated instanceof ParamModelHandler);
    }

    @Test
    public void testHandleSetsSimpleProperty() throws Exception {
        // Arrange
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SimpleBean bean = new SimpleBean();
        mic.pushObject(bean);                     // object that will receive the property

        ParamModel param = new ParamModel();
        // NamedModel (super‑class) provides setName – it is public in the real library.
        param.setName("myProp");
        param.setValue("myValue");

        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        // Act
        handler.handle(mic, param);

        // Assert
        assertEquals("myValue", bean.getMyProp());
    }

    @Test
    public void testHandleWithVariableSubstitution() throws Exception {
        // Arrange
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SimpleBean bean = new SimpleBean();
        mic.pushObject(bean);

        // Define substitution variables
        mic.addSubstitutionProperty("namePart", "Prop");
        mic.addSubstitutionProperty("valuePart", "Substituted");

        ParamModel param = new ParamModel();
        param.setName("my${namePart}");           // becomes "myProp"
        param.setValue("${valuePart}");           // becomes "Substituted"

        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        // Act
        handler.handle(mic, param);

        // Assert – the property name after substitution is "myProp"
        assertEquals("Substituted", bean.getMyProp());
    }

    /* -----------------------------------------------------------------------
     * 3.  Edge‑case / exception test cases
     * --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testHandleWhenObjectStackIsEmpty() throws Exception {
        // Arrange – MIC with *no* object on the stack
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        ParamModel param = new ParamModel();
        param.setName("any");
        param.setValue("value");

        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        // Act – should throw NPE because PropertySetter receives a null target object
        handler.handle(mic, param);
    }

    @Test
    public void testHandleWithNullValue() throws Exception {
        // Arrange – value is null (after substitution it stays null)
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SimpleBean bean = new SimpleBean();
        mic.pushObject(bean);

        ParamModel param = new ParamModel();
        param.setName("myProp");
        param.setValue(null);                     // explicit null

        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        // Act
        handler.handle(mic, param);

        // Assert – the bean's property should be set to null (no NPE)
        assertNull(bean.getMyProp());
    }

    @Test(expected = NullPointerException.class)
    public void testHandleWithNullPropertyName() throws Exception {
        // Arrange – property name is null; after substitution it stays null
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        SimpleBean bean = new SimpleBean();
        mic.pushObject(bean);

        ParamModel param = new ParamModel();
        param.setName(null);
        param.setValue("someValue");

        ParamModelHandler handler = new ParamModelHandler(ctx, cache);

        // Act – PropertySetter.setProperty(null, …) will throw NPE
        handler.handle(mic, param);
    }

    @Test
    public void testGetSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);
        assertEquals(ParamModel.class, handler.getSupportedModelClass());
    }

    /* -----------------------------------------------------------------------
     * 4.  All tests merged – this file is the final output.
     * --------------------------------------------------------------------- */
}
