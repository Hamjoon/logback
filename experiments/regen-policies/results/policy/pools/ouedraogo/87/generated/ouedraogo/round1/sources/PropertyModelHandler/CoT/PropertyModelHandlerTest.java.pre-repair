package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerException;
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

/**
 * Unit tests for {@link PropertyModelHandler}.
 *
 * The tests deliberately avoid any external mocking framework and use only the
 * public API that is supplied in the problem statement.  A very small in‑memory
 * implementation of {@link Context} is provided as a static nested class so
 * that the handler can be exercised with a real {@link Context} instance.
 */
public class PropertyModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Helper – a minimal {@link Context} implementation required for the
     *  tests.  Only the property‑related methods are fully implemented; the
     *  remaining methods return harmless defaults.
     *  ----------------------------------------------------------------- */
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
            return Collections.unmodifiableMap(new HashMap<>(propertyMap));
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
            // no‑op for test
        }

        @Override
        public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {
            // no‑op for test
        }

        @Override
        public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() {
            return null;
        }

        @Override
        public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {
            // no‑op for test
        }

        @Override
        public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op for test
        }

        @Override
        public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {
            // no‑op for test
        }

        @Override
        public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {
            // no‑op for test
        }
    }

    /** --------------------------------------------------------------------
     *  1. Public API extraction (for documentation purposes)
     *  ----------------------------------------------------------------- */
    // Constructor
    //   public PropertyModelHandler(Context context)

    // Static factory
    //   public static ModelHandlerBase makeInstance(Context context, ModelInterpretationContext ic)

    // Overridden methods
    //   protected Class<PropertyModel> getSupportedModelClass()
    //   public void handle(ModelInterpretationContext mic, Model model)

    /** --------------------------------------------------------------------
     *  2. Basic functionality tests
     *  ----------------------------------------------------------------- */

    @Test
    public void testMakeInstanceReturnsPropertyModelHandler() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        ModelHandlerBase handler = PropertyModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory must not return null", handler);
        assertTrue("Factory must return an instance of PropertyModelHandler",
                handler instanceof PropertyModelHandler);
        // the handler should keep the same context reference
        assertSame("Context stored in handler must be the one supplied", ctx, ((PropertyModelHandler) handler).getContext());
    }

    @Test
    public void testGetSupportedModelClass() {
        SimpleContext ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        assertEquals("Supported model class must be PropertyModel",
                PropertyModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testHandleSetsLocalProperty() throws ModelHandlerException {
        // Arrange ---------------------------------------------------------
        SimpleContext ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        PropertyModel pm = new PropertyModel();
        // PropertyModel inherits from NamedModel – we set the name via reflection
        try {
            java.lang.reflect.Method setName = pm.getClass().getMethod("setName", String.class);
            setName.invoke(pm, "myKey");
        } catch (Exception e) {
            fail("Unable to set name on PropertyModel via reflection: " + e);
        }
        pm.setValue("myValue");
        pm.setScopeStr("LOCAL"); // valid scope string

        // Act -------------------------------------------------------------
        handler.handle(mic, pm);

        // Assert ----------------------------------------------------------
        assertEquals("Property should be stored in the context with LOCAL scope",
                "myValue", ctx.getProperty("myKey"));
    }

    /** --------------------------------------------------------------------
     *  3. Edge‑case and exception handling tests
     *  ----------------------------------------------------------------- */

    @Test(expected = ClassCastException.class)
    public void testHandleWithWrongModelTypeThrowsClassCastException() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Pass a generic Model (not a PropertyModel)
        Model genericModel = new Model();
        handler.handle(mic, genericModel);
    }

    @Test(expected = NullPointerException.class)
    public void testHandleWithNullMicThrowsNullPointerException() throws ModelHandlerException {
        SimpleContext ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);

        PropertyModel pm = new PropertyModel();
        try {
            java.lang.reflect.Method setName = pm.getClass().getMethod("setName", String.class);
            setName.invoke(pm, "key");
        } catch (Exception e) {
            fail("Unable to set name on PropertyModel via reflection: " + e);
        }
        pm.setValue("value");

        // mic is null – we expect a NPE somewhere inside handle()
        handler.handle(null, pm);
    }

    @Test
    public void testHandleWhenScopeIsSystem() throws ModelHandlerException {
        // The handler ultimately delegates to PropertyModelHandlerHelper which
        // uses ActionUtil.setProperty.  We verify that a SYSTEM scoped property
        // ends up in the context (the same map is used for all scopes in our
        // SimpleContext implementation).
        SimpleContext ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        PropertyModel pm = new PropertyModel();
        try {
            java.lang.reflect.Method setName = pm.getClass().getMethod("setName", String.class);
            setName.invoke(pm, "systemKey");
        } catch (Exception e) {
            fail("Unable to set name on PropertyModel via reflection: " + e);
        }
        pm.setValue("systemValue");
        pm.setScopeStr("SYSTEM");

        handler.handle(mic, pm);

        assertEquals("SYSTEM scoped property must be stored in the context",
                "systemValue", ctx.getProperty("systemKey"));
    }

    @Test
    public void testMakeInstanceIgnoresModelInterpretationContextParameter() {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext dummyMic = new ModelInterpretationContext(ctx);
        // The static factory does not use the second argument – we just ensure
        // that no exception is thrown and the returned instance is correct.
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(ctx, dummyMic);
        assertTrue(handler instanceof PropertyModelHandler);
    }

    /** --------------------------------------------------------------------
     *  4. Additional sanity checks for internal static helpers (indirectly)
     *  ----------------------------------------------------------------- */

    @Test
    public void testCheckValueNameAttributesSanityReturnsTrueForValidModel() {
        PropertyModel pm = new PropertyModel();
        try {
            java.lang.reflect.Method setName = pm.getClass().getMethod("setName", String.class);
            setName.invoke(pm, "validKey");
        } catch (Exception e) {
            fail("Unable to set name via reflection: " + e);
        }
        pm.setValue("someValue");
        // Both name and value are present – sanity check should succeed
        assertTrue(PropertyModelHandlerHelper.checkValueNameAttributesSanity(pm));
    }

    @Test
    public void testCheckValueNameAttributesSanityReturnsFalseWhenBothMissing() {
        PropertyModel pm = new PropertyModel();
        // Neither name nor value set
        assertFalse(PropertyModelHandlerHelper.checkValueNameAttributesSanity(pm));
    }
}
