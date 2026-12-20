package ch.qos.logback.core.joran;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.ModelClassToModelHandlerLinkerBase;
import ch.qos.logback.core.model.conditional.ElseModel;
import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.conditional.ThenModel;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ModelHandlerBase;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.ShutdownHookModel;
import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import ch.qos.logback.core.model.SerializeModelModel;
import ch.qos.logback.core.model.EventEvaluatorModel;
import ch.qos.logback.core.model.ConversionRuleModel;
import ch.qos.logback.core.model.DefineModel;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.ParamModel;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.model.ImplicitModel;
import ch.qos.logback.core.model.SiftModel;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ShutdownHookModelHandler;
import ch.qos.logback.core.model.processor.SequenceNumberGeneratorModelHandler;
import ch.qos.logback.core.model.processor.SerializeModelModelHandler;
import ch.qos.logback.core.model.processor.EventEvaluatorModelHandler;
import ch.qos.logback.core.model.processor.ConversionRuleModelHandler;
import ch.qos.logback.core.model.processor.DefineModelHandler;
import ch.qos.logback.core.model.processor.IncludeModelHandler;
import ch.qos.logback.core.model.processor.PropertyModelHandler;
import ch.qos.logback.core.model.processor.TimestampModelHandler;
import ch.qos.logback.core.model.processor.StatusListenerModelHandler;
import ch.qos.logback.core.model.processor.ImplicitModelHandler;
import ch.qos.logback.core.model.processor.conditional.ElseModelHandler;
import ch.qos.logback.core.model.processor.conditional.IfModelHandler;
import ch.qos.logback.core.model.processor.conditional.ThenModelHandler;
import ch.qos.logback.core.sift.SiftModelHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Unit tests for {@link ModelClassToModelHandlerLinkerBase}.
 *
 * The tests verify that:
 * <ul>
 *   <li>{@code link(..)} registers a non‑null factory for each expected model class.</li>
 *   <li>The factories, when invoked, return instances of the correct {@code ModelHandlerBase} subclass.</li>
 *   <li>{@code sealModelFilters(..)} correctly calls {@code denyAll()} on the phase‑one filter and {@code allowAll()} on the phase‑two filter.</li>
 * </ul>
 *
 * No external mocking frameworks are used for library classes – a lightweight concrete
 * {@link TestProcessor} subclass captures the interaction with {@code DefaultProcessor}.
 */
public class ModelClassToModelHandlerLinkerBaseTest {

    /**
     * Minimal {@link Context} implementation sufficient for the tests.
     */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private String name = "test-context";

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        // Default methods from the interface are left untouched.
    }

    /**
     * Test double for {@link DefaultProcessor} that records handler registrations
     * and provides controllable filter objects.
     */
    private static class TestProcessor extends DefaultProcessor {

        private final Map<Class<? extends Model>, ModelHandlerFactoryMethod> registeredHandlers = new HashMap<>();
        final RecordingFilter phaseOneFilter = new RecordingFilter();
        final RecordingFilter phaseTwoFilter = new RecordingFilter();

        /** Constructor supplies a {@link SimpleContext} and a dummy {@link ModelInterpretationContext}. */
        TestProcessor(Context context) {
            // The real DefaultProcessor requires a non‑null ModelInterpretationContext.
            // For the purpose of these tests the mic is never used, therefore we pass null.
            super(context, null);
        }

        @Override
        public void addHandler(Class<? extends Model> modelClass, ModelHandlerFactoryMethod modelFactoryMethod) {
            registeredHandlers.put(modelClass, modelFactoryMethod);
        }

        public ModelHandlerFactoryMethod getFactory(Class<? extends Model> modelClass) {
            return registeredHandlers.get(modelClass);
        }

        @Override
        public ChainedModelFilter getPhaseOneFilter() {
            return phaseOneFilter;
        }

        @Override
        public ChainedModelFilter getPhaseTwoFilter() {
            return phaseTwoFilter;
        }

        /**
         * Simple {@link ChainedModelFilter} implementation that records whether
         * {@code denyAll()} and {@code allowAll()} have been invoked.
         */
        static class RecordingFilter extends ChainedModelFilter {
            boolean denyAllCalled = false;
            boolean allowAllCalled = false;

            @Override
            public void denyAll() {
                denyAllCalled = true;
            }

            @Override
            public void allowAll() {
                allowAllCalled = true;
            }

            // The abstract methods required by ChainedModelFilter are stubbed.
            @Override
            public boolean accept(Model model) { return false; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
        }
    }

    /**
     * Helper that invokes a {@link ModelHandlerFactoryMethod} and returns the created handler.
     */
    private ModelHandlerBase invokeFactory(ModelHandlerFactoryMethod factory, Context ctx) {
        // The factory method also requires a ModelInterpretationContext; a simple dummy
        // instance is sufficient because the concrete handlers do not touch it during construction.
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        return factory.create(ctx, mic);
    }

    @Test
    public void testLinkRegistersAllHandlers() {
        Context ctx = new SimpleContext();
        TestProcessor processor = new TestProcessor(ctx);
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);

        // Act
        linker.link(processor);

        // Verify that a factory exists for every model class listed in the source.
        Class<? extends Model>[] modelClasses = new Class[]{
                ImportModel.class,
                ShutdownHookModel.class,
                SequenceNumberGeneratorModel.class,
                SerializeModelModel.class,
                EventEvaluatorModel.class,
                ConversionRuleModel.class,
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

        for (Class<? extends Model> modelClass : modelClasses) {
            ModelHandlerFactoryMethod factory = processor.getFactory(modelClass);
            assertNotNull("Factory for " + modelClass.getSimpleName() + " should have been registered", factory);
        }

        // Additionally verify that the factories create the correct handler types.
        assertThat(invokeFactory(processor.getFactory(ImportModel.class), ctx), instanceOf(ImportModelHandler.class));
        assertThat(invokeFactory(processor.getFactory(ShutdownHookModel.class), ctx), instanceOf(ShutdownHookModelHandler.class));
        assertThat(invokeFactory(processor.getFactory(SequenceNumberGeneratorModel.class), ctx), instanceOf(SequenceNumberGeneratorModelHandler.class));
        assertThat(invokeFactory(processor.getFactory(SerializeModelModel.class), ctx), instanceOf(SerializeModelModelHandler.class));
        assertThat(invokeFactory(processor.getFactory(EventEvaluatorModel.class), ctx), instanceOf(EventEvaluatorModelHandler.class));
        assertThat(invokeFactory(processor.getFactory(ConversionRuleModel.class), ctx), instanceOf(ConversionRuleModelHandler.class));
        assertThat(invokeFactory(processor.getFactory(DefineModel.class), ctx), instanceOf(DefineModelHandler.class));
        assertThat(invokeFactory(processor.getFactory(IncludeModel.class), ctx), instanceOf(IncludeModelHandler.class));
        assertThat(invokeFactory(processor.getFactory(ParamModel.class), ctx), instanceOf(PropertyModelHandler.class)); // ParamModel uses PropertyModelHandler in Logback
        assertThat(invokeFactory(processor.getFactory(PropertyModel.class), ctx), instanceOf(PropertyModelHandler.class));
        assertThat(invokeFactory(processor.getFactory(TimestampModel.class), ctx), instanceOf(TimestampModelHandler.class));
        assertThat(invokeFactory(processor.getFactory(StatusListenerModel.class), ctx), instanceOf(StatusListenerModelHandler.class));
        assertThat(invokeFactory(processor.getFactory(ImplicitModel.class), ctx), instanceOf(ImplicitModelHandler.class));
        assertThat(invokeFactory(processor.getFactory(IfModel.class), ctx), instanceOf(IfModelHandler.class));
        assertThat(invokeFactory(processor.getFactory(ThenModel.class), ctx), instanceOf(ThenModelHandler.class));
        assertThat(invokeFactory(processor.getFactory(ElseModel.class), ctx), instanceOf(ElseModelHandler.class));
        assertThat(invokeFactory(processor.getFactory(SiftModel.class), ctx), instanceOf(SiftModelHandler.class));
    }

    @Test
    public void testSealModelFiltersInvokesDenyAllAndAllowAll() {
        Context ctx = new SimpleContext();
        TestProcessor processor = new TestProcessor(ctx);
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);

        // Pre‑condition: filters have not been called yet.
        assertFalse(processor.phaseOneFilter.denyAllCalled);
        assertFalse(processor.phaseTwoFilter.allowAllCalled);

        // Act
        linker.sealModelFilters(processor);

        // Verify that the correct methods were invoked.
        assertTrue("Phase‑one filter should have received denyAll()", processor.phaseOneFilter.denyAllCalled);
        assertTrue("Phase‑two filter should have received allowAll()", processor.phaseTwoFilter.allowAllCalled);
    }
}
