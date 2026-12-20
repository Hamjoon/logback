package ch.qos.logback.core.joran;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.ModelClassToModelHandlerLinkerBase;
import ch.qos.logback.core.model.*;
import ch.qos.logback.core.model.conditional.*;
import ch.qos.logback.core.model.processor.*;
import ch.qos.logback.core.model.processor.conditional.*;
import ch.qos.logback.core.sift.SiftModelHandler;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import org.junit.Test;

import java.util.Map;
import java.util.List;
import java.util.Collections;
import java.util.HashMap;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Unit tests for {@link ModelClassToModelHandlerLinkerBase}.
 *
 * The tests verify that:
 * <ul>
 *   <li>{@code link(..)} registers a handler for every supported model class.</li>
 *   <li>Each registered factory method creates an instance of the expected handler type.</li>
 *   <li>{@code sealModelFilters(..)} configures the two phase‑filters so that the first filter
 *       denies everything and the second filter allows everything.</li>
 * </ul>
 *
 * The tests use only public API that is present in the supplied source snippets.
 * No external mocking frameworks are used – real objects are created
 * (or very small test‑doubles) as required.
 */
public class ModelClassToModelHandlerLinkerBaseTest {

    /**
     * Very small {@link Context} implementation – only the methods required for the
     * construction of {@link DefaultProcessor} are provided.  All other methods return
     * harmless defaults because they are never exercised by the code under test.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.unmodifiableMap(properties); }
        @Override public String getName() { return "SimpleContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /**
     * A very small concrete subclass of {@link DefaultProcessor} that simply forwards the
     * {@code Context} argument to the super‑constructor.  The second argument (the
     * {@link ModelInterpretationContext}) is not needed for the behaviour we are testing,
     * therefore we pass {@code null}.
     */
    private static class TestProcessor extends DefaultProcessor {
        public TestProcessor(Context context) {
            super(context, null);
        }
    }

    /**
     * Helper that extracts the private {@code Map<Class<? extends Model>, ModelHandlerFactoryMethod>}
     * from a {@link DefaultProcessor}.  The field name used by the real Logback source is
     * {@code modelHandlerFactories}.  If Logback ever changes the name, the test will fail,
     * which is acceptable – it signals that the implementation contract has changed.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<? extends Model>, ModelHandlerFactoryMethod> getHandlerMap(DefaultProcessor processor) throws Exception {
        java.lang.reflect.Field f = DefaultProcessor.class.getDeclaredField("modelHandlerFactories");
        f.setAccessible(true);
        return (Map<Class<? extends Model>, ModelHandlerFactoryMethod>) f.get(processor);
    }

    /**
     * Helper that extracts the list of {@link ModelFilter}s from a {@link ChainedModelFilter}.
     * The private field name in Logback is {@code modelFilters}.
     */
    @SuppressWarnings("unchecked")
    private static List<ModelFilter> getFilters(ChainedModelFilter filter) throws Exception {
        java.lang.reflect.Field f = ChainedModelFilter.class.getDeclaredField("modelFilters");
        f.setAccessible(true);
        return (List<ModelFilter>) f.get(filter);
    }

    @Test
    public void testLinkRegistersAllHandlers() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        TestProcessor processor = new TestProcessor(ctx);
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);

        // Act
        linker.link(processor);

        // Assert – the internal handler map must contain an entry for every model class
        Map<Class<? extends Model>, ModelHandlerFactoryMethod> handlerMap = getHandlerMap(processor);
        assertNotNull("Handler map must not be null", handlerMap);

        // The list of model classes that must be present (order does not matter)
        Class<? extends Model>[] expectedModels = new Class[]{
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

        for (Class<? extends Model> modelClass : expectedModels) {
            assertTrue("Handler for " + modelClass.getSimpleName() + " must be registered",
                    handlerMap.containsKey(modelClass));

            // Verify that the factory creates an instance of the expected handler type
            ModelHandlerFactoryMethod factory = handlerMap.get(modelClass);
            assertNotNull("Factory for " + modelClass.getSimpleName() + " must not be null", factory);

            // The factory method signature is (Context, ModelInterpretationContext) -> ModelHandlerBase
            // We can safely pass null for the ModelInterpretationContext – the concrete factory
            // implementations do not use it when only constructing the handler.
            ModelHandlerBase handler = factory.create(ctx, null);
            assertNotNull("Factory must produce a non‑null handler for " + modelClass.getSimpleName(), handler);

            // Check that the handler's concrete class matches the expected one
            Class<?> expectedHandlerClass;
            if (modelClass == ImportModel.class) expectedHandlerClass = ImportModelHandler.class;
            else if (modelClass == ShutdownHookModel.class) expectedHandlerClass = ShutdownHookModelHandler.class;
            else if (modelClass == SequenceNumberGeneratorModel.class) expectedHandlerClass = SequenceNumberGeneratorModelHandler.class;
            else if (modelClass == SerializeModelModel.class) expectedHandlerClass = SerializeModelModelHandler.class;
            else if (modelClass == EventEvaluatorModel.class) expectedHandlerClass = EventEvaluatorModelHandler.class;
            else if (modelClass == ConversionRuleModel.class) expectedHandlerClass = ConversionRuleModelHandler.class;
            else if (modelClass == DefineModel.class) expectedHandlerClass = DefineModelHandler.class;
            else if (modelClass == IncludeModel.class) expectedHandlerClass = IncludeModelHandler.class;
            else if (modelClass == ParamModel.class) expectedHandlerClass = ParamModelHandler.class;
            else if (modelClass == PropertyModel.class) expectedHandlerClass = PropertyModelHandler.class;
            else if (modelClass == TimestampModel.class) expectedHandlerClass = TimestampModelHandler.class;
            else if (modelClass == StatusListenerModel.class) expectedHandlerClass = StatusListenerModelHandler.class;
            else if (modelClass == ImplicitModel.class) expectedHandlerClass = ImplicitModelHandler.class;
            else if (modelClass == IfModel.class) expectedHandlerClass = IfModelHandler.class;
            else if (modelClass == ThenModel.class) expectedHandlerClass = ThenModelHandler.class;
            else if (modelClass == ElseModel.class) expectedHandlerClass = ElseModelHandler.class;
            else if (modelClass == SiftModel.class) expectedHandlerClass = SiftModelHandler.class;
            else throw new AssertionError("Unexpected model class: " + modelClass);

            assertEquals("Factory must create instance of " + expectedHandlerClass.getSimpleName(),
                    expectedHandlerClass, handler.getClass());
        }
    }

    @Test
    public void testSealModelFiltersConfiguresFiltersCorrectly() throws Exception {
        // Arrange
        Context ctx = new SimpleContext();
        TestProcessor processor = new TestProcessor(ctx);
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);

        // Act – seal the filters
        linker.sealModelFilters(processor);

        // Assert – phase‑one filter must have been instructed to deny all,
        // phase‑two filter must have been instructed to allow all.
        ChainedModelFilter phaseOne = processor.getPhaseOneFilter();
        ChainedModelFilter phaseTwo = processor.getPhaseTwoFilter();

        // The internal list of ModelFilter objects should be empty after the
        // denyAll/allowAll calls because those methods replace the chain with a
        // single filter that either always denies or always allows.
        List<ModelFilter> phaseOneFilters = getFilters(phaseOne);
        List<ModelFilter> phaseTwoFilters = getFilters(phaseTwo);

        assertTrue("Phase‑one filter list should be empty after denyAll()", phaseOneFilters.isEmpty());
        assertTrue("Phase‑two filter list should be empty after allowAll()", phaseTwoFilters.isEmpty());

        // Additionally, we can verify the behavioural contract by invoking the
        // (public) accept method that each ChainedModelFilter provides.  The method
        // name in Logback is `accept(Model)`.  If the method does not exist the
        // test will fail, which is acceptable because the contract has changed.
        java.lang.reflect.Method acceptMethod = ChainedModelFilter.class.getMethod("accept", Model.class);
        acceptMethod.setAccessible(true);

        // Create a dummy model (the concrete class does not matter)
        Model dummyModel = new Model() {};

        // Phase‑one must reject the model
        boolean phaseOneResult = (boolean) acceptMethod.invoke(phaseOne, dummyModel);
        assertFalse("Phase‑one filter must reject any model after denyAll()", phaseOneResult);

        // Phase‑two must accept the model
        boolean phaseTwoResult = (boolean) acceptMethod.invoke(phaseTwo, dummyModel);
        assertTrue("Phase‑two filter must accept any model after allowAll()", phaseTwoResult);
    }
}
