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
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ParamModelHandler}.
 *
 * The tests use only the public API that is listed in the prompt.
 * Simple stub implementations of {@link Context} and {@link StatusManager}
 * are provided so that no external library code is required.
 */
public class ParamModelHandlerTest {

    // -----------------------------------------------------------------------
    // Simple stub implementations required for the tests
    // -----------------------------------------------------------------------

    /**
     * Very small {@link StatusManager} implementation – all methods are no‑ops.
     */
    static class SimpleStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(StatusManager sm) {}
        @Override public void addAll(StatusManager sm) {}
        @Override public void addAll(java.util.Collection<Status> statusCollection) {}
        @Override public java.util.List<Status> getCopyOfStatusList() { return java.util.Collections.emptyList(); }
        @Override public void addAll(StatusManager sm, int level) {}
        @Override public void add(Status status, int level) {}
        @Override public void addInfo(String msg, int level) {}
        @Override public void addInfo(String msg, Throwable ex, int level) {}
        @Override public void addWarn(String msg, int level) {}
        @Override public void addWarn(String msg, Throwable ex, int level) {}
        @Override public void addError(String msg, int level) {}
        @Override public void addError(String msg, Throwable ex, int level) {}
    }

    /**
     * Minimal {@link Context} implementation that stores objects and properties
     * in simple maps. All other methods return harmless defaults.
     */
    static class SimpleContext implements Context {

        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        // ----- PropertyContainer ------------------------------------------------
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }

        // ----- Context ---------------------------------------------------------
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) { /* ignore */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /**
     * Simple JavaBean used as the target object for {@link PropertySetter}.
     * The bean has a single writable property {@code foo}.
     */
    public static class TestBean {
        private String foo;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public String getFoo() {
            return foo;
        }
    }

    /**
     * Small subclass of {@link ParamModel} that exposes the {@code setName}
     * method (the real {@code ParamModel} inherits it from {@code NamedModel}).
     * This class is only used in the test suite.
     */
    public static class TestParamModel extends ParamModel {
        public void setName(String name) {
            // NamedModel (the real superclass) defines a protected field called "name".
            // We use reflection to set it because the method is not part of the public API.
            try {
                java.lang.reflect.Field f = this.getClass().getSuperclass().getDeclaredField("name");
                f.setAccessible(true);
                f.set(this, name);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    // -----------------------------------------------------------------------
    // Helper method to create a ready‑to‑use {@link ModelInterpretationContext}
    // -----------------------------------------------------------------------
    private ModelInterpretationContext createMic(Context ctx) {
        return new ModelInterpretationContext(ctx);
    }

    // -----------------------------------------------------------------------
    // Tests
    // -----------------------------------------------------------------------

    @Test
    public void testMakeInstanceReturnsParamModelHandler() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = createMic(ctx);
        ModelHandlerBase handler = ParamModelHandler.makeInstance(ctx, mic);

        assertNotNull("Factory method must not return null", handler);
        assertTrue("Factory must return a ParamModelHandler", handler instanceof ParamModelHandler);
        // Verify that the handler holds the same BeanDescriptionCache as the MIC
        ParamModelHandler pmh = (ParamModelHandler) handler;
        assertSame("BeanDescriptionCache should be the one from the MIC",
                mic.getBeanDescriptionCache(),
                getPrivateField(pmh, "beanDescriptionCache"));
    }

    @Test
    public void testGetSupportedModelClass() {
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);
        assertEquals("Supported model class must be ParamModel",
                ParamModel.class,
                handler.getSupportedModelClass());
    }

    @Test
    public void testHandleSetsPropertyWithoutSubstitution() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);
        ModelInterpretationContext mic = createMic(ctx);

        TestBean bean = new TestBean();
        mic.pushObject(bean); // the object that PropertySetter will operate on

        TestParamModel param = new TestParamModel();
        param.setName("foo");          // property name
        param.setValue("bar");         // property value

        // Act
        handler.handle(mic, param);

        // Assert
        assertEquals("Property 'foo' must be set to 'bar' on the bean", "bar", bean.getFoo());
    }

    @Test
    public void testHandlePerformsVariableSubstitution() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);
        ModelInterpretationContext mic = createMic(ctx);

        // Add substitution entries
        mic.addSubstitutionProperty("theName", "foo");
        mic.addSubstitutionProperty("theValue", "baz");

        TestBean bean = new TestBean();
        mic.pushObject(bean);

        TestParamModel param = new TestParamModel();
        param.setName("${theName}");   // will become "foo"
        param.setValue("${theValue}"); // will become "baz"

        // Act
        handler.handle(mic, param);

        // Assert
        assertEquals("After substitution, property 'foo' must be set to 'baz'",
                "baz", bean.getFoo());
    }

    @Test(expected = ClassCastException.class)
    public void testHandleWithWrongModelTypeThrowsClassCastException() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        BeanDescriptionCache cache = new BeanDescriptionCache(ctx);
        ParamModelHandler handler = new ParamModelHandler(ctx, cache);
        ModelInterpretationContext mic = createMic(ctx);

        // Use a plain Model (cannot be cast to ParamModel)
        Model wrongModel = new Model();

        // Act – should throw ClassCastException because of the cast inside handle()
        handler.handle(mic, wrongModel);
    }

    // -----------------------------------------------------------------------
    // Utility – reflection helper to read a private field (used only for testing)
    // -----------------------------------------------------------------------
    private static Object getPrivateField(Object target, String fieldName) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
