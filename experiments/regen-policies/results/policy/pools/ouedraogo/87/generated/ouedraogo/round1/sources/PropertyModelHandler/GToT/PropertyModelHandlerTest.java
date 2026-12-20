package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.status.StatusManager;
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
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.io.IOException;

/**
 * Comprehensive JUnit‑4 test suite for {@link PropertyModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public constructor and static factory method.</li>
 *   <li>Protected {@code getSupportedModelClass()} via reflection.</li>
 *   <li>Normal handling of a {@link PropertyModel}.</li>
 *   <li>Edge‑case handling (null model, wrong model type, null context).</li>
 *   <li>Verification that properties are set in the supplied {@link Context}
 *       when a scope of {@code LOCAL} is used.</li>
 * </ul>
 *
 * No external mocking frameworks are used – a minimal {@link TestContext}
 * implementation satisfies the {@link Context} contract required by the
 * production code.
 */
public class PropertyModelHandlerTest {

    /**
     * Very small {@link Context} implementation used only for the tests.
     * It stores properties in a {@code Map<String,String>} and returns {@code null}
     * for all other methods that are not needed by the code under test.
     */
    private static class TestContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();
        private final Map<String, Object> objectMap = new HashMap<>();
        private final ReentrantLock configurationLock = new ReentrantLock();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "TestContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return configurationLock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Helper method to create a fresh {@link PropertyModelHandler} with a
     * non‑null {@link Context}.
     */
    private PropertyModelHandler newHandler() {
        return new PropertyModelHandler(new TestContext());
    }

    // -------------------------------------------------------------------------
    // 1. Constructor & context handling
    // -------------------------------------------------------------------------

    @Test
    public void constructor_shouldStoreProvidedContext() {
        TestContext ctx = new TestContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        assertSame("Context passed to the constructor must be stored in the base class",
                ctx, handler.getContext());
    }

    @Test
    public void constructor_allowsNullContext() {
        // The production code does not guard against null, so the handler must be
        // instantiated without throwing an exception.
        PropertyModelHandler handler = new PropertyModelHandler(null);
        assertNull("Context should be null when constructor receives null", handler.getContext());
    }

    // -------------------------------------------------------------------------
    // 2. Static factory method
    // -------------------------------------------------------------------------

    @Test
    public void makeInstance_returnsHandlerWithSameContext() {
        TestContext ctx = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase instance = PropertyModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory must not return null", instance);
        assertTrue("Factory must return a PropertyModelHandler", instance instanceof PropertyModelHandler);
        assertSame("Context stored in the handler must be the one supplied to the factory",
                ctx, ((PropertyModelHandler) instance).getContext());
    }

    @Test
    public void makeInstance_allowsNullContext() {
        ModelInterpretationContext mic = new ModelInterpretationContext(new TestContext());
        ModelHandlerBase instance = PropertyModelHandler.makeInstance(null, mic);
        assertNotNull(instance);
        assertTrue(instance instanceof PropertyModelHandler);
        assertNull(((PropertyModelHandler) instance).getContext());
    }

    // -------------------------------------------------------------------------
    // 3. Protected getSupportedModelClass()
    // -------------------------------------------------------------------------

    @Test
    public void getSupportedModelClass_returnsPropertyModelClass() throws Exception {
        PropertyModelHandler handler = newHandler();
        // Use reflection because the method is protected.
        java.lang.reflect.Method m = PropertyModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        Class<?> result = (Class<?>) m.invoke(handler);
        assertEquals("Supported model class must be PropertyModel", PropertyModel.class, result);
    }

    // -------------------------------------------------------------------------
    // 4. Normal handling of a PropertyModel
    // -------------------------------------------------------------------------

    @Test
    public void handle_withValidPropertyModel_setsPropertyInContext() throws Exception {
        // Arrange
        TestContext ctx = new TestContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        PropertyModel pm = new PropertyModel();
        // NamedModel (the superclass) defines a name attribute; we set it via reflection.
        java.lang.reflect.Method setName = NamedModel.class.getDeclaredMethod("setName", String.class);
        setName.setAccessible(true);
        setName.invoke(pm, "myTestProperty");

        pm.setValue("myValue");
        pm.setScopeStr("local"); // ActionUtil.stringToScope("local") => Scope.LOCAL

        // Act
        handler.handle(mic, pm);

        // Assert – the property should be visible in the context with LOCAL scope.
        assertEquals("Property should be stored in the context under the given name",
                "myValue", ctx.getProperty("myTestProperty"));
    }

    @Test
    public void handle_withPropertyModelHavingNoAttributesDoesNotThrow() throws Exception {
        TestContext ctx = new TestContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        PropertyModel pm = new PropertyModel(); // all attributes left null / default

        // No exception must be thrown.
        handler.handle(mic, pm);
    }

    // -------------------------------------------------------------------------
    // 5. Edge‑case handling
    // -------------------------------------------------------------------------

    @Test(expected = ClassCastException.class)
    public void handle_withNonPropertyModel_throwsClassCastException() throws Exception {
        TestContext ctx = new TestContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        Model notAPropertyModel = new Model(); // generic model, not a PropertyModel
        handler.handle(mic, notAPropertyModel);
    }

    @Test(expected = NullPointerException.class)
    public void handle_withNullModel_throwsNullPointerException() throws Exception {
        TestContext ctx = new TestContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        handler.handle(mic, null);
    }

    @Test(expected = NullPointerException.class)
    public void handle_withNullInterpretationContext_throwsNullPointerException() throws Exception {
        PropertyModelHandler handler = newHandler();
        PropertyModel pm = new PropertyModel();
        java.lang.reflect.Method setName = NamedModel.class.getDeclaredMethod("setName", String.class);
        setName.setAccessible(true);
        setName.invoke(pm, "prop");
        pm.setValue("val");
        pm.setScopeStr("local");
        // Passing a null MIC should cause a NPE when the helper tries to use it.
        handler.handle(null, pm);
    }

    // -------------------------------------------------------------------------
    // 6. Verify that the static helper methods are reachable (sanity check)
    // -------------------------------------------------------------------------

    @Test
    public void propertyModelHandlerHelper_staticSanityMethodsReturnBooleans() {
        PropertyModel pm = new PropertyModel();
        assertTrue("checkFileAttributeSanity should return true for a fresh model",
                PropertyModelHandlerHelper.checkFileAttributeSanity(pm));
        assertTrue("checkResourceAttributeSanity should return true for a fresh model",
                PropertyModelHandlerHelper.checkResourceAttributeSanity(pm));
        assertTrue("checkValueNameAttributesSanity should return true for a fresh model",
                PropertyModelHandlerHelper.checkValueNameAttributesSanity(pm));
    }

    // -------------------------------------------------------------------------
    // 7. Verify that makeInstance returns a handler that correctly delegates to
    //    the protected getSupportedModelClass() (indirect test of inheritance)
    // -------------------------------------------------------------------------

    @Test
    public void handlerReturnedFromFactory_isInstanceOfModelHandlerBase_andWorks() throws Exception {
        TestContext ctx = new TestContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase base = PropertyModelHandler.makeInstance(ctx, mic);
        // The handler must be usable as a ModelHandlerBase.
        assertNotNull(base);
        // The concrete class should still answer the protected method correctly.
        java.lang.reflect.Method m = base.getClass()
                .getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        Class<?> clazz = (Class<?>) m.invoke(base);
        assertEquals(PropertyModel.class, clazz);
    }
}
