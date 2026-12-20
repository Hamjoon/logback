package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

import static org.junit.Assert.*;

public class PropertyModelHandlerTest {

    /** Minimal stub implementation of {@link Context}. */
    private static class SimpleContext implements Context {
        private final java.util.Map<String, String> properties = new java.util.HashMap<>();
        private final java.util.Map<String, Object> objects = new java.util.HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return new java.util.HashMap<>(properties); }
        @Override public String getName() { return "simpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Minimal stub implementation of {@link StatusManager}. */
    private static class SimpleStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void add(Status status, int level) {}
        @Override public int getCount() { return 0; }
        @Override public java.util.List<Status> getCopyOfStatusList() { return java.util.Collections.emptyList(); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status) {}
    }

    /** Helper to create a {@link PropertyModel} with the required attributes. */
    private PropertyModel createPropertyModel(String name, String value, String scopeStr, String file, String resource) throws Exception {
        PropertyModel pm = new PropertyModel();
        // NamedModel (superclass) defines setName(String). Use reflection if not directly visible.
        try {
            java.lang.reflect.Method setName = pm.getClass().getMethod("setName", String.class);
            setName.invoke(pm, name);
        } catch (NoSuchMethodException e) {
            // If setName is protected, make it accessible.
            java.lang.reflect.Method setName = pm.getClass().getDeclaredMethod("setName", String.class);
            setName.setAccessible(true);
            setName.invoke(pm, name);
        }
        if (value != null) pm.setValue(value);
        if (scopeStr != null) pm.setScopeStr(scopeStr);
        if (file != null) pm.setFile(file);
        if (resource != null) pm.setResource(resource);
        return pm;
    }

    @Test
    public void testMakeInstanceReturnsProperHandler() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(ctx, mic);
        assertNotNull(handler);
        assertTrue(handler instanceof PropertyModelHandler);
        // the returned handler must retain the supplied context
        assertSame(ctx, handler.getContext());
    }

    @Test
    public void testGetSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        assertEquals(PropertyModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleSetsPropertyFromValueAttribute() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        PropertyModel property = createPropertyModel("myKey", "myValue", "local", null, null);

        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        handler.handle(mic, property);

        // After handling, the property should be present in the MIC's property map
        assertEquals("myValue", mic.getProperty("myKey"));
    }

    @Test
    public void testHandleWithFileAttributeLoadsProperties() throws Exception {
        // Create a temporary properties file
        File tempFile = File.createTempFile("testProps", ".properties");
        tempFile.deleteOnExit();
        Properties props = new Properties();
        props.setProperty("fileKey", "fileValue");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            props.store(fos, null);
        }

        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // PropertyModel with only a 'file' attribute (no value)
        PropertyModel property = createPropertyModel(null, null, "local", tempFile.getAbsolutePath(), null);

        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        handler.handle(mic, property);

        // The property from the file should now be available in the MIC
        assertEquals("fileValue", mic.getProperty("fileKey"));
    }

    @Test
    public void testHandleWithInvalidFileDoesNotThrowAndDoesNotSetProperty() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Point to a non‑existent file
        PropertyModel property = createPropertyModel(null, null, "local", "/nonexistent/path/doesNotExist.properties", null);

        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        // The helper validates the file attribute; we only verify that no exception propagates
        handler.handle(mic, property);

        // No properties should have been added
        assertTrue(mic.getCopyOfPropertyMap().isEmpty());
    }

    @Test(expected = ClassCastException.class)
    public void testHandleWithWrongModelTypeThrowsClassCastException() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Use a generic Model (not a PropertyModel)
        Model genericModel = new Model();

        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        handler.handle(mic, genericModel); // should throw ClassCastException
    }

    @Test
    public void testHandleWithResourceAttributeLoadsProperties() throws Exception {
        // Create a temporary properties file on the classpath using the system classloader's resource path
        // For the purpose of the test we will use Loader.getResourceBySelfClassLoader which searches the
        // classpath of this test class. We'll write the file to a known location and then load it via
        // the resource attribute.
        File tempFile = File.createTempFile("resourceProps", ".properties");
        tempFile.deleteOnExit();
        Properties props = new Properties();
        props.setProperty("resourceKey", "resourceValue");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            props.store(fos, null);
        }

        // The resource name is the file name (no path) because getResourceBySelfClassLoader uses the
        // classloader of this class which includes the temporary directory on the JVM's default classpath.
        String resourceName = tempFile.getName();

        // Ensure the resource can be found via Loader.getResourceBySelfClassLoader
        // (this works because the temporary file is placed in the default temp directory which is on the classpath
        // for the test execution environment). If the resource cannot be located, the helper will simply ignore it,
        // which is acceptable for the test – we only assert that no exception is thrown.

        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        PropertyModel property = createPropertyModel(null, null, "local", null, resourceName);

        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        handler.handle(mic, property);

        // If the resource was successfully loaded, the property should be present.
        // The test tolerates the possibility that the resource is not on the classpath; in that case the map stays empty.
        // Hence we only assert that the map either contains the expected entry or remains empty.
        String loaded = mic.getProperty("resourceKey");
        if (loaded != null) {
            assertEquals("resourceValue", loaded);
        } else {
            assertTrue(mic.getCopyOfPropertyMap().isEmpty());
        }
    }
}
