package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelConstants;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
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

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class PropertyModelHandlerTest {

    /**
     * Minimal {@link Context} implementation that stores properties in a simple map.
     * Only the methods required for the tests are fully implemented; the rest
     * return harmless defaults.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, Object> objectMap = new HashMap<>();
        private String name = "simple-context";

        @Override
        public StatusManager getStatusManager() {
            return null;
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
            return new HashMap<>(propertyMap);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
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
            return Executors.newSingleThreadScheduledExecutor();
        }

        @Override
        public ExecutorService getExecutorService() {
            return Executors.newSingleThreadExecutor();
        }

        @Override
        public ExecutorService getAlternateExecutorService() {
            return null;
        }

        @Override
        public void register(LifeCycle component) {
            // no‑op for test
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op for test
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op for test
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op for test
        }

        @Override
        public void removeConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op for test
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op for test
        }

        // The remaining methods of PropertyContainer are not used in these tests.
        @Override public void putProperty(String key, String value) {}
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public Set<String> getPropertyKeySet() { return propertyMap.keySet(); }
        @Override public void clear() {}
    }

    /**
     * Helper method that uses reflection to set the protected {@code name}
     * field of {@link NamedModel} (the superclass of {@link PropertyModel}).
     */
    private void setModelName(PropertyModel model, String name) {
        try {
            java.lang.reflect.Field nameField = NamedModel.class.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(model, name);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set name via reflection", e);
        }
    }

    @Test
    public void testMakeInstanceReturnsCorrectHandler() {
        SimpleContext ctx = new SimpleContext();
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(ctx, null);
        assertNotNull(handler);
        assertTrue(handler instanceof PropertyModelHandler);
        // verify that the handler’s toString() does not throw
        assertNotNull(handler.toString());
    }

    @Test
    public void testGetSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        Class<PropertyModel> expected = PropertyModel.class;
        assertEquals(expected, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleSetsPropertyInContext_LocalScope() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        PropertyModelHandler handler = new PropertyModelHandler(ctx);

        PropertyModel propertyModel = new PropertyModel();
        // set the name (the property key) via reflection because the API does not expose a setter
        setModelName(propertyModel, "myTestKey");
        propertyModel.setValue("myTestValue");
        propertyModel.setScopeStr("local"); // LOCAL scope

        // The helper should set the property into the Context (through the MIC)
        handler.handle(mic, propertyModel);

        // Verify that the property was indeed stored in the Context
        assertEquals("myTestValue", ctx.getProperty("myTestKey"));
    }

    @Test
    public void testHandleSetsPropertyInContext_ContextScope() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        PropertyModelHandler handler = new PropertyModelHandler(ctx);

        PropertyModel propertyModel = new PropertyModel();
        setModelName(propertyModel, "globalKey");
        propertyModel.setValue("globalValue");
        propertyModel.setScopeStr("context"); // CONTEXT scope

        handler.handle(mic, propertyModel);

        // For CONTEXT scope the property is also stored in the Context
        assertEquals("globalValue", ctx.getProperty("globalKey"));
    }

    @Test
    public void testHandleWithFileAttributeDoesNotThrow() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        PropertyModelHandler handler = new PropertyModelHandler(ctx);

        PropertyModel propertyModel = new PropertyModel();
        setModelName(propertyModel, "fileKey");
        propertyModel.setFile("src/test/resources/dummy.properties"); // file does not need to exist for this test
        propertyModel.setScopeStr("local");

        // The helper performs sanity checks on the file attribute; we only verify that no exception bubbles up.
        handler.handle(mic, propertyModel);
    }

    @Test
    public void testHandleWithResourceAttributeDoesNotThrow() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        PropertyModelHandler handler = new PropertyModelHandler(ctx);

        PropertyModel propertyModel = new PropertyModel();
        setModelName(propertyModel, "resourceKey");
        propertyModel.setResource("nonexistent-resource.properties");
        propertyModel.setScopeStr("local");

        // Resource may not be found – the helper should handle it gracefully.
        handler.handle(mic, propertyModel);
    }

    @Test
    public void testHandlerDoesNotFailWhenModelHasNoAttributes() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        PropertyModelHandler handler = new PropertyModelHandler(ctx);

        PropertyModel emptyModel = new PropertyModel();
        setModelName(emptyModel, "emptyKey"); // name is set but no value / scope / file / resource

        // Should simply be a no‑op without throwing an exception.
        handler.handle(mic, emptyModel);
        // No property should have been added.
        assertNull(ctx.getProperty("emptyKey"));
    }
}
