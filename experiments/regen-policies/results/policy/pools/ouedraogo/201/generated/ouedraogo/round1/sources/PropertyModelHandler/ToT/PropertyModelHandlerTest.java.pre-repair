package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.util.PropertyModelHandlerHelper;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Unit tests for {@link PropertyModelHandler}. The tests focus on the public
 * contract of the class without relying on the internal implementation of
 * {@link PropertyModelHandlerHelper}. A tiny in‑memory {@link Context}
 * implementation is provided so that we can verify side effects (property
 * insertion) that the helper performs via {@link ActionUtil#setProperty}.
 */
public class PropertyModelHandlerTest {

    /**
     * Minimal {@link Context} implementation used only for the purpose of the
     * tests. It stores properties in a {@link HashMap} and returns a no‑op
     * {@link StatusManager}. All other methods return {@code null} or sensible
     * defaults because they are not required by the code under test.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> propertyMap = new HashMap<>();
        private final StatusManager statusManager = new StatusManager() {
            @Override public void add(Status status) {}
            @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        };

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) {}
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
     * A dummy {@link Model} subclass used to verify that
     * {@link PropertyModelHandler#isSupportedModelType(Model)} correctly rejects
     * non‑{@link PropertyModel} instances.
     */
    private static class DummyModel extends Model {}

    /*** -------------------------------------------------------------------- ***/
    /*** 1. Factory method – makeInstance ****************************************/
    @Test
    public void testMakeInstance_returnsProperHandler() {
        Context ctx = new SimpleContext();
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(ctx, null);
        assertNotNull("Factory must not return null", handler);
        assertTrue("Factory must return a PropertyModelHandler instance",
                handler instanceof PropertyModelHandler);
        assertSame("Handler must keep the supplied context",
                ctx, ((PropertyModelHandler) handler).getContext());
    }

    /*** -------------------------------------------------------------------- ***/
    /*** 2. Supported model class ***********************************************/
    @Test
    public void testGetSupportedModelClass_returnsPropertyModelClass() {
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        assertEquals("Supported model class must be PropertyModel.class",
                PropertyModel.class, handler.getSupportedModelClass());
    }

    /*** -------------------------------------------------------------------- ***/
    /*** 3. isSupportedModelType – positive ****************************************/
    @Test
    public void testIsSupportedModelType_trueForPropertyModel() {
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        PropertyModel pm = new PropertyModel();
        assertTrue("PropertyModel should be recognised as supported",
                handler.isSupportedModelType(pm));
    }

    /*** -------------------------------------------------------------------- ***/
    /*** 4. isSupportedModelType – negative ****************************************/
    @Test
    public void testIsSupportedModelType_falseForOtherModel() {
        Context ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        DummyModel dummy = new DummyModel();
        assertFalse("Non‑PropertyModel must be rejected",
                handler.isSupportedModelType(dummy));
    }

    /*** -------------------------------------------------------------------- ***/
    /*** 5. handle – basic delegation (no exception, property set) **************/
    @Test
    public void testHandle_delegatesAndSetsProperty() throws Exception {
        // Prepare context and MIC
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // Build a PropertyModel with a simple key/value pair.
        PropertyModel pm = new PropertyModel();
        // The name of the property is stored in the inherited NamedModel's "name"
        // field – the API for that field is not listed, but in the real library it
        // is set via setName(String).  We use reflection to set it safely.
        java.lang.reflect.Method setName = pm.getClass().getSuperclass()
                .getDeclaredMethod("setName", String.class);
        setName.setAccessible(true);
        setName.invoke(pm, "myTestKey");

        pm.setValue("myTestValue");
        pm.setScopeStr("local"); // corresponds to ActionUtil.Scope.LOCAL

        // Instantiate the handler under test.
        PropertyModelHandler handler = new PropertyModelHandler(ctx);

        // Invoke the method – it should not throw.
        handler.handle(mic, pm);

        // Verify that the property is now present in the context with the
        // expected value.  The scope is LOCAL, which means the property is set
        // on the Context itself (the only place our SimpleContext stores it).
        assertEquals("Property value must be stored in the context",
                "myTestValue", ctx.getProperty("myTestKey"));
    }

    /*** -------------------------------------------------------------------- ***/
    /*** 6. handle – property with SYSTEM scope (edge case) ************************/
    @Test
    public void testHandle_systemScope_setsSystemProperty() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        PropertyModel pm = new PropertyModel();

        // Set name via reflection (same trick as above)
        java.lang.reflect.Method setName = pm.getClass().getSuperclass()
                .getDeclaredMethod("setName", String.class);
        setName.setAccessible(true);
        setName.invoke(pm, "system.key");

        pm.setValue("systemValue");
        pm.setScopeStr("system"); // ActionUtil.Scope.SYSTEM

        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        handler.handle(mic, pm);

        // System scope puts the property into System properties.
        assertEquals("System scoped property must be set as a system property",
                "systemValue", System.getProperty("system.key"));

        // Clean up to avoid side effects for other tests.
        System.clearProperty("system.key");
    }

    /*** -------------------------------------------------------------------- ***/
    /*** 7. toString – should contain class name (sanity check) ******************/
    @Test
    public void testToString_containsClassName() {
        SimpleContext ctx = new SimpleContext();
        PropertyModelHandler handler = new PropertyModelHandler(ctx);
        String s = handler.toString();
        assertNotNull(s);
        assertTrue("toString should contain class name",
                s.contains(PropertyModelHandler.class.getSimpleName()));
    }
}
