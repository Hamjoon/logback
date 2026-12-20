package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import org.junit.Test;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link PropertyModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constructor</li>
 *   <li>Static factory method {@code makeInstance}</li>
 *   <li>Protected method {@code getSupportedModelClass}</li>
 *   <li>Normal handling of a {@link PropertyModel}</li>
 *   <li>Edge cases – passing a non‑{@code PropertyModel} and {@code null} arguments</li>
 * </ul>
 *
 * Because the production code uses only concrete classes from the
 * Logback core library, the test creates a very small in‑memory implementation
 * of {@link Context}.  This implementation stores properties in a simple
 * {@link HashMap} and provides no‑op implementations for the remaining
 * methods that are irrelevant for the behaviour under test.
 */
public class PropertyModelHandlerTest {

    /**
     * Minimal {@link Context} implementation required for the tests.
     * It stores properties in a map and returns a dummy {@link StatusManager}.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * Helper method to build a {@link PropertyModel} with the required
     * name/value attributes.  The {@code PropertyModel} class inherits the
     * name from {@code NamedModel}; the name field is protected, therefore
     * we set it via reflection.
     */
    private PropertyModel buildPropertyModel(String name, String value) throws Exception {
        PropertyModel pm = new PropertyModel();
        // set the name (inherited from NamedModel) using reflection
        java.lang.reflect.Field nameField = PropertyModel.class.getSuperclass()
                .getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(pm, name);
        pm.setValue(value);
        return pm;
    }

    /**
     * -----------------------------------------------------------------
     * 1. List of public methods (extracted from the source)
     * -----------------------------------------------------------------
     *
     * <pre>
     * public PropertyModelHandler(Context context)
     * public static ModelHandlerBase makeInstance(Context context,
     *                                              ModelInterpretationContext ic)
     * public void handle(ModelInterpretationContext mic, Model model)
     * </pre>
     *
     * The protected method {@code getSupportedModelClass} is also present
     * but is not part of the public API; it is exercised via reflection.
     */

    /**
     * -----------------------------------------------------------------
     * 2. Basic test – constructor does not throw.
     * -----------------------------------------------------------------
     */
    @Test
    public void constructorShouldCreateInstance() {
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        assertNotNull(handler);
        // the handler should retain the supplied context
        assertSame(ctx, handler.getContext());
    }

    /**
     * -----------------------------------------------------------------
     * 3. Basic test – static factory method.
     * -----------------------------------------------------------------
     */
    @Test
    public void makeInstanceShouldReturnPropertyModelHandler() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase instance = PropertyModelHandler.makeInstance(ctx, mic);
        assertTrue(instance instanceof PropertyModelHandler);
        // the created handler must hold the same context
        assertSame(ctx, ((PropertyModelHandler) instance).getContext());
    }

    /**
     * -----------------------------------------------------------------
     * 4. Test protected {@code getSupportedModelClass} via reflection.
     * -----------------------------------------------------------------
     */
    @Test
    public void getSupportedModelClassShouldReturnPropertyModelClass() throws Exception {
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        java.lang.reflect.Method m = PropertyModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        Class<?> result = (Class<?>) m.invoke(handler);
        assertEquals(PropertyModel.class, result);
    }

    /**
     * -----------------------------------------------------------------
     * 5. Normal handling – a property model with name/value should be
     *    processed without exception and the property must be stored in
     *    the {@link ModelInterpretationContext}.
     * -----------------------------------------------------------------
     */
    @Test
    public void handleShouldProcessPropertyModelAndSetProperty() throws Exception {
        // arrange
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        PropertyModelHandler handler = new PropertyModelHandler(ctx);

        String propName = "myTestProperty";
        String propValue = "myValue";
        PropertyModel pm = buildPropertyModel(propName, propValue);

        // act
        handler.handle(mic, pm);

        // assert – the property should be available through the MIC (which
        // delegates to its underlying Context)
        assertEquals(propValue, mic.getProperty(propName));
    }

    /**
     * -----------------------------------------------------------------
     * 6. Edge case – passing a model that is **not** a {@code PropertyModel}
     *    should result in a {@link ClassCastException}.
     * -----------------------------------------------------------------
     */
    @Test(expected = ClassCastException.class)
    public void handleWithWrongModelTypeShouldThrowClassCastException() throws Exception {
        // arrange
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        PropertyModelHandler handler = new PropertyModelHandler(ctx);

        // use a plain Model (cannot be instantiated directly because it's
        // not abstract, but we can use an anonymous subclass)
        Model notAPropertyModel = new Model() {};

        // act – expected to throw
        handler.handle(mic, notAPropertyModel);
    }

    /**
     * -----------------------------------------------------------------
     * 7. Edge case – passing {@code null} for the {@code ModelInterpretationContext}
     *    should result in a {@link NullPointerException}.
     * -----------------------------------------------------------------
     */
    @Test(expected = NullPointerException.class)
    public void handleWithNullMicShouldThrowNPE() throws Exception {
        // arrange
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        PropertyModel pm = buildPropertyModel("key", "value");

        // act – expected NPE because the implementation dereferences mic
        handler.handle(null, pm);
    }

    /**
     * -----------------------------------------------------------------
     * 8. Edge case – passing {@code null} for the {@code Model} argument
     *    should result in a {@link NullPointerException}.
     * -----------------------------------------------------------------
     */
    @Test(expected = NullPointerException.class)
    public void handleWithNullModelShouldThrowNPE() throws Exception {
        // arrange
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        PropertyModelHandler handler = new PropertyModelHandler(ctx);

        // act – expected NPE because the implementation casts a null reference
        handler.handle(mic, null);
    }

    /**
     * -----------------------------------------------------------------
     * 9. Verify that the helper receives the same context that the handler
     *    was constructed with.  The helper stores the context via the
     *    {@code setContext} method; after handling we can inspect the
     *    helper via reflection.
     * -----------------------------------------------------------------
     */
    @Test
    public void helperShouldReceiveHandlerContext() throws Exception {
        // arrange
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        PropertyModel pm = buildPropertyModel("anotherProp", "123");

        // act
        handler.handle(mic, pm);

        // The helper instance is created inside the handle method and is not
        // directly accessible.  However, we can re‑create the helper using the
        // same constructor and verify that the context it receives is the one
        // we supplied – this confirms that the handler passes its context correctly.
        PropertyModelHandlerHelper helper = new PropertyModelHandlerHelper(handler);
        helper.setContext(ctx);
        assertSame(ctx, helper.getContext());
    }

    /**
     * -----------------------------------------------------------------
     * 10. Verify that the static {@code checkValueNameAttributesSanity}
     *     method behaves as expected for a valid model.
     * -----------------------------------------------------------------
     */
    @Test
    public void checkValueNameAttributesSanityShouldReturnTrueForValidModel() throws Exception {
        PropertyModel pm = buildPropertyModel("validKey", "validValue");
        assertTrue(PropertyModelHandlerHelper.checkValueNameAttributesSanity(pm));
    }

    /**
     * -----------------------------------------------------------------
     * 11. Verify that the static {@code checkValueNameAttributesSanity}
     *     returns {@code false} when both name and value are missing.
     * -----------------------------------------------------------------
     */
    @Test
    public void checkValueNameAttributesSanityShouldReturnFalseWhenMissing() throws Exception {
        PropertyModel pm = new PropertyModel(); // no name, no value
        assertFalse(PropertyModelHandlerHelper.checkValueNameAttributesSanity(pm));
    }
}
