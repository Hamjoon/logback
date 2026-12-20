package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.NamedModel;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class PropertyModelHandlerTest {

    /**
     * A very small {@link Context} implementation that satisfies the contract
     * required by {@link PropertyModelHandler} and {@link PropertyModelHandlerHelper}.
     * Only the property‑related methods are fully functional; everything else
     * returns a harmless default value.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final StatusManager statusManager = null; // not needed for the tests

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public Object getObject(String key) {
            return objectMap.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objectMap.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return propertyMap.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            propertyMap.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.unmodifiableMap(new HashMap<>(propertyMap));
        }

        @Override
        public String getName() {
            return "SimpleContext";
        }

        @Override
        public void setName(String name) {
            // no‑op
        }

        @Override
        public long getBirthTime() {
            return System.currentTimeMillis();
        }

        @Override
        public ReentrantLock getConfigurationLock() {
            return new ReentrantLock();
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getExecutorService() {
            return null;
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(ch.qos.logback.core.spi.LifeCycle component) {
            // no‑op
        }

        @Override
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
            // no‑op
        }

        @Override
        public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op
        }

        @Override
        public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op
        }

        @Override
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {
            // no‑op
        }
    }

    /**
     * Helper method that creates a {@link PropertyModel} with the minimal
     * information required for the {@code handle} method to set a property
     * in the supplied {@link ModelInterpretationContext}.
     */
    private PropertyModel createSimplePropertyModel(String name, String value, String scopeStr) {
        PropertyModel pm = new PropertyModel();
        // {@link PropertyModel} inherits the name handling from {@link NamedModel}.
        // The public API of {@link NamedModel} is not listed, therefore we use reflection
        // to set the private {@code name} field safely.
        try {
            java.lang.reflect.Method setNameMethod = NamedModel.class.getMethod("setName", String.class);
            setNameMethod.invoke(pm, name);
        } catch (Exception e) {
            // Fallback – try to set the field directly
            try {
                java.lang.reflect.Field nameField = NamedModel.class.getDeclaredField("name");
                nameField.setAccessible(true);
                nameField.set(pm, name);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to set name on PropertyModel", ex);
            }
        }
        pm.setValue(value);
        pm.setScopeStr(scopeStr);
        return pm;
    }

    @Test
    public void testMakeInstanceReturnsCorrectHandler() {
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = (PropertyModelHandler) PropertyModelHandler.makeInstance(ctx, null);
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned instance must be a PropertyModelHandler",
                handler instanceof PropertyModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        assertEquals("Supported model class must be PropertyModel.class",
                PropertyModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testIsSupportedModelType() {
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);

        PropertyModel propertyModel = new PropertyModel();
        Model genericModel = new Model();

        assertTrue("Handler should support PropertyModel instances",
                handler.isSupportedModelType(propertyModel));
        assertFalse("Handler should NOT support generic Model instances",
                handler.isSupportedModelType(genericModel));
    }

    @Test
    public void testHandleSetsLocalProperty() {
        // Arrange
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        PropertyModelHandler handler = new PropertyModelHandler(ctx);

        String key = "my.test.key";
        String value = "myTestValue";
        PropertyModel pm = createSimplePropertyModel(key, value, "local");

        // Act
        handler.handle(mic, pm);

        // Assert – the property should be available via the MIC's substitution map
        assertEquals("The property should have been added to the MIC",
                value, mic.getProperty(key));
    }

    @Test
    public void testHandleWithNonPropertyModelThrowsClassCastException() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        PropertyModelHandler handler = new PropertyModelHandler(ctx);

        Model notAPropertyModel = new Model();

        try {
            handler.handle(mic, notAPropertyModel);
            fail("Expected ClassCastException when handling a non‑PropertyModel");
        } catch (ClassCastException ex) {
            // Expected path
        }
    }

    @Test
    public void testHandleWithSystemScopeSetsSystemProperty() {
        // This test verifies that a property with scope "system" ends up as a system property.
        // The underlying helper uses {@link ActionUtil#setProperty} which ultimately calls
        // {@code System.setProperty}. We therefore clean up after the test.
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        PropertyModelHandler handler = new PropertyModelHandler(ctx);

        String key = "system.test.key";
        String value = "systemTestValue";

        PropertyModel pm = createSimplePropertyModel(key, value, "system");

        // Act
        handler.handle(mic, pm);

        // Assert
        try {
            assertEquals("System property should be set",
                    value, System.getProperty(key));
        } finally {
            // Clean up the system property to avoid side effects on other tests
            System.clearProperty(key);
        }
    }

    @Test
    public void testToStringContainsClassName() {
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        String s = handler.toString();
        assertNotNull(s);
        assertTrue("toString should contain the simple class name",
                s.contains(PropertyModelHandler.class.getSimpleName()));
    }
}
