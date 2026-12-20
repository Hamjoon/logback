package ch.qos.logback.core.sift;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ModelHandlerException;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Unit tests for {@link NOPSiftModelHandler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction and context handling.</li>
 *   <li>Factory method {@code makeInstance}.</li>
 *   <li>Supported model class reporting.</li>
 *   <li>Behaviour of {@code isSupportedModelType} (inherited from {@link ModelHandlerBase}).</li>
 *   <li>The {@code handle} method – it must be a no‑op and must not throw.</li>
 *   <li>Basic {@code toString} contract.</li>
 * </ul>
 */
public class NOPSiftModelHandlerTest {

    /**
     * Minimal {@link Context} implementation used only for testing.
     * All methods return harmless defaults; the handler stores the reference
     * and we can later verify that the same instance is returned.
     */
    private static class DummyContext implements Context {
        private final Map<String, Object> objectMap = new HashMap<>();
        private final Map<String, String> propertyMap = new HashMap<>();
        private final ReentrantLock configurationLock = new ReentrantLock();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objectMap.get(key); }
        @Override public void putObject(String key, Object value) { objectMap.put(key, value); }
        @Override public String getProperty(String key) { return propertyMap.get(key); }
        @Override public void putProperty(String key, String value) { propertyMap.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(propertyMap); }
        @Override public String getName() { return "dummy"; }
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

    /** Helper to create a fresh handler bound to a DummyContext. */
    private NOPSiftModelHandler createHandler() {
        Context ctx = new DummyContext();
        return new NOPSiftModelHandler(ctx);
    }

    @Test
    public void testConstructorStoresContext() {
        DummyContext ctx = new DummyContext();
        NOPSiftModelHandler handler = new NOPSiftModelHandler(ctx);
        assertSame("Handler should retain the Context passed to the constructor",
                ctx, handler.getContext());
    }

    @Test
    public void testMakeInstanceReturnsHandlerWithSameContext() {
        DummyContext ctx = new DummyContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        NOPSiftModelHandler handler = NOPSiftModelHandler.makeInstance(ctx, mic);
        assertNotNull("Factory method must not return null", handler);
        assertSame("Factory method should use the supplied Context",
                ctx, handler.getContext());
    }

    @Test
    public void testGetSupportedModelClass() {
        NOPSiftModelHandler handler = createHandler();
        assertEquals("Supported model class must be SiftModel.class",
                SiftModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testIsSupportedModelType() {
        NOPSiftModelHandler handler = createHandler();

        // Positive case – a SiftModel instance is supported
        SiftModel siftModel = new SiftModel();
        assertTrue("SiftModel should be recognized as a supported model type",
                handler.isSupportedModelType(siftModel));

        // Negative case – a generic Model instance is *not* supported
        Model genericModel = new Model() { };
        assertFalse("Plain Model should NOT be recognized as a supported model type",
                handler.isSupportedModelType(genericModel));
    }

    @Test
    public void testHandleDoesNotThrowForValidArguments() throws Exception {
        NOPSiftModelHandler handler = createHandler();
        ModelInterpretationContext mic = new ModelInterpretationContext(new DummyContext());
        SiftModel model = new SiftModel();

        // The method body is empty; we just verify that no exception propagates.
        handler.handle(mic, model);
    }

    @Test
    public void testHandleIsNoOpEvenWithNullArguments() throws Exception {
        NOPSiftModelHandler handler = createHandler();

        // Passing nulls must not cause a NullPointerException because the implementation is empty.
        handler.handle(null, null);
    }

    @Test
    public void testToStringIsNonNullAndContainsClassName() {
        NOPSiftModelHandler handler = createHandler();
        String s = handler.toString();
        assertNotNull("toString() must not return null", s);
        assertThat("toString() should contain the simple class name",
                s, Matchers.containsString(NOPSiftModelHandler.class.getSimpleName()));
    }
}
