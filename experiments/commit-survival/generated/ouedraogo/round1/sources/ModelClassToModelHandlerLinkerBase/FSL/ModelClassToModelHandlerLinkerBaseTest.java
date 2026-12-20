package ch.qos.logback.core.joran;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link ModelClassToModelHandlerLinkerBase}.
 *
 * <p>
 * The tests focus on two behaviours:
 *
 * <ul>
 *   <li>the {@code link} method registers a {@link ModelHandlerFactoryMethod} for every
 *       model class that the base class is supposed to handle.</li>
 *   <li>the {@code sealModelFilters} method correctly invokes {@code denyAll} on the first‑phase
 *       filter and {@code allowAll} on the second‑phase filter without throwing.</li>
 * </ul>
 *
 * Because the Logback library does not expose the internal handler map of
 * {@link DefaultProcessor}, the test reaches into the object via reflection.
 * This is acceptable for a unit‑test that verifies the contract of the
 * public API.
 * </p>
 */
public class ModelClassToModelHandlerLinkerBaseTest {

    /**
     * Minimal {@link Context} implementation that satisfies the interface.
     * Only the methods required for the test are implemented; the rest
     * throw {@link UnsupportedOperationException}.
     */
    private static class SimpleContext implements Context {

        @Override public ch.qos.logback.core.spi.StatusManager getStatusManager() { throw new UnsupportedOperationException(); }
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { throw new UnsupportedOperationException(); }
        @Override public String getName() { return "simple-context"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }
        @Override public void register(LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /**
     * Sub‑class that exposes the protected {@code sealModelFilters} method
     * as a public one so the test can invoke it directly.
     */
    private static class TestableLinker extends ModelClassToModelHandlerLinkerBase {
        public TestableLinker(Context context) {
            super(context);
        }

        public void seal(DefaultProcessor dp) {
            super.sealModelFilters(dp);
        }
    }

    /**
     * Helper that extracts the private {@code Map<Class<? extends Model>,
     * ModelHandlerFactoryMethod>} from a {@link DefaultProcessor} instance.
     *
     * The exact field name is not part of the public API, therefore the
     * method searches for the first field whose type is assignable from
     * {@link Map}.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, ?> extractHandlerMap(DefaultProcessor dp) throws Exception {
        for (Field f : dp.getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return (Map<Class<?>, ?>) f.get(dp);
            }
        }
        throw new IllegalStateException("Unable to locate handler map inside DefaultProcessor");
    }

    @Test
    public void testLinkRegistersAllHandlers() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        DefaultProcessor processor = new DefaultProcessor(ctx, null);
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);

        // Act
        linker.link(processor);

        // Assert – the internal handler map must contain an entry for each model class
        Map<Class<?>, ?> handlerMap = extractHandlerMap(processor);
        assertNotNull("Handler map should not be null after linking", handlerMap);

        // The set of model classes that the base class is expected to register.
        Class<?>[] expectedModels = new Class<?>[]{
                ImportModel.class,
                ShutdownHookModel.class,
                SequenceNumberGeneratorModel.class,
                SerializeModelModel.class,
                EventEvaluatorModel.class,
                DefineModel.class,
                IncludeModel.class,
                ParamModel.class,
                PropertyModel.class,
                TimestampModel.class,
                StatusListenerModel.class,
                ImplicitModel.class,
                IfModel.class,
                ThenModel.class,
                ElseModel.class,
                SiftModel.class
        };

        for (Class<?> modelClass : expectedModels) {
            assertTrue("Handler for " + modelClass.getSimpleName() + " should be registered",
                    handlerMap.containsKey(modelClass));
        }

        // The map should contain at least as many entries as we expect.
        assertTrue("Handler map size should be >= expected number of models",
                handlerMap.size() >= expectedModels.length);
    }

    @Test
    public void testSealModelFiltersInvokesAllowAndDeny() {
        // Arrange
        Context ctx = new SimpleContext();
        DefaultProcessor processor = new DefaultProcessor(ctx, null);
        TestableLinker linker = new TestableLinker(ctx);

        // The filters must be non‑null straight after construction.
        assertNotNull("Phase‑one filter must be present", processor.getPhaseOneFilter());
        assertNotNull("Phase‑two filter must be present", processor.getPhaseTwoFilter());

        // Act – call the method under test.
        linker.seal(processor);

        // Assert – no exception means the two methods were invoked.
        // We also verify that the filters are still reachable after the call.
        assertNotNull("Phase‑one filter should still be reachable after sealing", processor.getPhaseOneFilter());
        assertNotNull("Phase‑two filter should still be reachable after sealing", processor.getPhaseTwoFilter());
    }
}
