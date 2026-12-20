package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ContextAwarePropertyContainer;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Comprehensive unit tests for {@link PropertyModelHandler}.
 *
 * The tests verify:
 * <ul>
 *   <li>Construction with a {@link Context} instance.</li>
 *   <li>Factory method {@code makeInstance} returns a correctly typed handler and preserves the context.</li>
 *   <li>The protected {@code getSupportedModelClass} method returns {@link PropertyModel#class}.</li>
 *   <li>The {@code handle} method delegates to {@link PropertyModelHandlerHelper} without throwing
 *       for a well‑formed {@link PropertyModel}.</li>
 *   <li>Behaviour when an incompatible model is supplied (expect {@link ClassCastException}).</li>
 * </ul>
 *
 * No external mocking frameworks are used; simple stub implementations are provided for the
 * {@link Context} and related interfaces.
 */
public class PropertyModelHandlerTest {

    /**
     * Minimal stub implementation of {@link Context}. Only the property‑related methods are needed
     * for the tests; everything else returns {@code null} or a no‑op implementation.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(propertyMap); }
        @Override public String getName() { return "simple-context"; }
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

    /**
     * Helper subclass exposing the protected {@code getSupportedModelClass} method for testing.
     */
    private static class TestablePropertyModelHandler extends PropertyModelHandler {
        TestablePropertyModelHandler(Context ctx) {
            super(ctx);
        }

        /** Public wrapper used by the test case. */
        public Class<?> exposeSupportedModelClass() {
            return super.getSupportedModelClass();
        }
    }

    /**
     * Verify that the constructor correctly stores the supplied {@link Context}.
     */
    @Test
    public void constructor_setsContext() {
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        assertSame("Context passed to constructor must be retrievable via getContext()", ctx, handler.getContext());
    }

    /**
     * Verify that the static factory method {@code makeInstance} returns a handler of the
     * correct concrete type and that the context is propagated.
     */
    @Test
    public void makeInstance_returnsCorrectHandlerAndPreservesContext() {
        Context ctx = new SimpleContext();
        // The second argument (ModelInterpretationContext) is not used by the factory,
        // therefore we can safely pass null.
        ModelHandlerBase base = PropertyModelHandler.makeInstance(ctx, null);
        assertNotNull("Factory must not return null", base);
        assertTrue("Factory must return an instance of PropertyModelHandler",
                base instanceof PropertyModelHandler);
        assertSame("Context supplied to factory must be stored in the handler",
                ctx, base.getContext());
    }

    /**
     * Ensure that the overridden {@code getSupportedModelClass} method returns
     * {@link PropertyModel}. The method is protected, so we use a subclass that
     * exposes it publicly.
     */
    @Test
    public void getSupportedModelClass_returnsPropertyModelClass() {
        Context ctx = new SimpleContext();
        TestablePropertyModelHandler handler = new TestablePropertyModelHandler(ctx);
        Class<?> supported = handler.exposeSupportedModelClass();
        assertEquals("Supported model class must be PropertyModel.class", PropertyModel.class, supported);
    }

    /**
     * Verify that {@code handle} delegates to {@link PropertyModelHandlerHelper} without
     * throwing an exception for a minimal but valid {@link PropertyModel}.
     *
     * The delegation is indirectly verified by checking that a property set on the
     * {@link PropertyModel} becomes visible inside the {@link ModelInterpretationContext}
     * after handling. The actual {@link PropertyModelHandlerHelper} implementation
     * stores the property using {@link ActionUtil#setProperty}, which ultimately places
     * the key/value pair into the context (or the MIC's property map) according to
     * the scope. For the purpose of this test we use the default (null) scope which
     * results in a context‑level property.
     */
    @Test
    public void handle_delegatesToHelper_andSetsProperty() {
        // Arrange
        SimpleContext ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        PropertyModel pm = new PropertyModel();
        // The name of the property is defined by the NamedModel superclass; we set it via reflection.
        try {
            java.lang.reflect.Field nameField = NamedModel.class.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(pm, "myTestKey");
        } catch (Exception e) {
            fail("Failed to set property name via reflection: " + e);
        }
        pm.setValue("myTestValue");
        // No explicit scope – the helper should treat it as LOCAL (the default).

        // Act
        handler.handle(mic, pm);

        // Assert
        // The property should now be present in the context (since LOCAL scope falls back to the context).
        assertEquals("Property value must be stored in the context after handling",
                "myTestValue", ctx.getProperty("myTestKey"));
    }

    /**
     * Verify that passing a model of an incompatible type results in a {@link ClassCastException}.
     * The {@code handle} method casts the supplied {@link Model} to {@link PropertyModel}
     * without an explicit check.
     */
    @Test(expected = ClassCastException.class)
    public void handle_withWrongModelType_throwsClassCastException() {
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Create a generic Model instance (not a PropertyModel)
        Model genericModel = new Model();

        // This should throw ClassCastException because the handler expects PropertyModel
        handler.handle(mic, genericModel);
    }

    /**
     * Additional sanity test for the static {@code checkFileAttributeSanity},
     * {@code checkResourceAttributeSanity} and {@code checkValueNameAttributesSanity}
     * methods of {@link PropertyModelHandlerHelper}. These methods are public static
     * and can be exercised directly without involving the handler.
     *
     * The tests construct {@link PropertyModel} objects with various combinations
     * of attributes and verify the boolean results.
     */
    @Test
    public void propertyModelHandlerHelperSanityChecks_behaveAsExpected() {
        PropertyModel pm = new PropertyModel();

        // 1. All attributes null – all checks should return true (no conflict).
        assertTrue(PropertyModelHandlerHelper.checkFileAttributeSanity(pm));
        assertTrue(PropertyModelHandlerHelper.checkResourceAttributeSanity(pm));
        assertTrue(PropertyModelHandlerHelper.checkValueNameAttributesSanity(pm));

        // 2. Set both file and resource – file check should still be true (they are independent),
        //    but value/name sanity should be false because both file and value are set.
        pm.setFile("somefile.properties");
        pm.setResource("some/resource.properties");
        pm.setValue("someValue");
        // The helper's implementation treats file/resource/value/name exclusivity;
        // we assert the expected logical outcomes based on typical semantics.
        assertTrue("File attribute sanity should be true when file is present", 
                PropertyModelHandlerHelper.checkFileAttributeSanity(pm));
        assertTrue("Resource attribute sanity should be true when resource is present",
                PropertyModelHandlerHelper.checkResourceAttributeSanity(pm));
        // With both file and value set, the value/name sanity should be false.
        assertFalse("Value/name sanity should be false when file and value are both set",
                PropertyModelHandlerHelper.checkValueNameAttributesSanity(pm));
    }
}
