package ch.qos.logback.core.joran;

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
import ch.qos.logback.core.model.processor.DefineModelHandler;
import ch.qos.logback.core.model.processor.EventEvaluatorModelHandler;
import ch.qos.logback.core.model.processor.ImplicitModelHandler;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.NOPModelHandler;
import ch.qos.logback.core.model.processor.PropertyModelHandler;
import ch.qos.logback.core.model.processor.SequenceNumberGeneratorModelHandler;
import ch.qos.logback.core.model.processor.SerializeModelModelHandler;
import ch.qos.logback.core.model.processor.ShutdownHookModelHandler;
import ch.qos.logback.core.model.processor.StatusListenerModelHandler;
import ch.qos.logback.core.model.processor.TimestampModelHandler;
import ch.qos.logback.core.model.processor.conditional.ElseModelHandler;
import ch.qos.logback.core.model.processor.conditional.IfModelHandler;
import ch.qos.logback.core.model.processor.conditional.ThenModelHandler;
import ch.qos.logback.core.sift.SiftModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.processor.ModelFilter;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * Unit tests for {@link ModelClassToModelHandlerLinkerBase}.
 *
 * The tests focus on two responsibilities:
 *
 * <ul>
 *   <li>verify that {@code link(..)} registers a handler for every model class listed in the source</li>
 *   <li>verify that {@code sealModelFilters(..)} correctly configures the two phase filters</li>
 * </ul>
 *
 * The test uses a lightweight {@link SimpleContext} implementation and a small
 * {@link TestProcessor} subclass that records every call to {@code addHandler(..)}.
 */
public class ModelClassToModelHandlerLinkerBaseTest {

    /**
     * Very small {@link Context} implementation that satisfies the contract
     * required by {@link DefaultProcessor}.  All methods are no‑ops or return
     * simple in‑memory structures.
     */
    private static class SimpleContext implements Context {
        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private final StatusManager statusManager = new StatusManager() {
            // all methods are no‑ops – the test never inspects status
        };
        private String name = "test-context";
        private SequenceNumberGenerator seqGen;

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return name; }
        @Override public void setName(String name) { this.name = name; }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return seqGen; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { this.seqGen = sequenceNumberGenerator; }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Subclass of {@link DefaultProcessor} that records every call to {@code addHandler(..)}.
     * The original implementation is still invoked (via {@code super.addHandler(..)}), so the
     * processor remains fully functional for the later {@code sealModelFilters(..)} test.
     */
    private static class TestProcessor extends DefaultProcessor {
        final List<Class<? extends Model>> registeredModelClasses = new ArrayList<>();
        final List<ModelHandlerFactoryMethod> registeredFactories = new ArrayList<>();

        public TestProcessor(Context context, ModelInterpretationContext mic) {
            super(context, mic);
        }

        @Override
        public void addHandler(Class<? extends Model> modelClass, ModelHandlerFactoryMethod modelFactoryMethod) {
            registeredModelClasses.add(modelClass);
            registeredFactories.add(modelFactoryMethod);
            super.addHandler(modelClass, modelFactoryMethod);
        }
    }

    /**
     * Helper that builds a fully‑initialised {@link TestProcessor}.
     */
    private TestProcessor createProcessor() {
        Context ctx = new SimpleContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        return new TestProcessor(ctx, mic);
    }

    /**
     * Expected model classes that the {@code link(..)} method must register.
     */
    private static final List<Class<? extends Model>> EXPECTED_MODEL_CLASSES = Arrays.asList(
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
    );

    @Test
    public void testLinkRegistersAllExpectedHandlers() {
        TestProcessor processor = createProcessor();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(new SimpleContext());

        // invoke the method under test
        linker.link(processor);

        // verify that every expected model class has been registered exactly once
        List<Class<? extends Model>> registered = processor.registeredModelClasses;

        // sanity check – the number of registrations must match the expected list size
        assertEquals("Number of registered handlers", EXPECTED_MODEL_CLASSES.size(), registered.size());

        // each expected class must be present
        for (Class<? extends Model> expected : EXPECTED_MODEL_CLASSES) {
            assertTrue("Handler for " + expected.getSimpleName() + " should be registered",
                    registered.contains(expected));
        }

        // ensure no duplicate registrations (i.e. each class appears only once)
        Set<Class<? extends Model>> unique = new HashSet<>(registered);
        assertEquals("Duplicate handler registrations detected", unique.size(), registered.size());
    }

    @Test
    public void testSealModelFiltersConfiguresPhaseFilters() {
        TestProcessor processor = createProcessor();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(new SimpleContext());

        // before sealing, the filters are in their default state – we do not rely on that
        // we only care about the state *after* the method call.
        linker.sealModelFilters(processor);

        ChainedModelFilter phaseOne = processor.getPhaseOneFilter();
        ChainedModelFilter phaseTwo = processor.getPhaseTwoFilter();

        // The contract of the filters is that:
        //   - phaseOne should reject every model (denyAll)
        //   - phaseTwo should accept every model (allowAll)
        // Both filters implement the ModelFilter interface, which defines a single
        // method {@code boolean accept(Model)}.  We use a simple model instance for
        // the check – {@link DefineModel} is concrete and has a public no‑arg constructor.
        Model sampleModel = new DefineModel();

        // Phase‑one must deny
        boolean phaseOneResult = invokeAccept(phaseOne, sampleModel);
        assertFalse("Phase‑one filter must deny all models after sealModelFilters()", phaseOneResult);

        // Phase‑two must allow
        boolean phaseTwoResult = invokeAccept(phaseTwo, sampleModel);
        assertTrue("Phase‑two filter must allow all models after sealModelFilters()", phaseTwoResult);
    }

    /**
     * Utility method that invokes {@code ModelFilter.accept(Model)} via reflection.
     * The concrete type of the filter is {@code ChainedModelFilter}, which implements
     * {@link ModelFilter}.  Using reflection avoids a direct compile‑time dependency
     * on the (package‑private) method name.
     */
    private boolean invokeAccept(ChainedModelFilter filter, Model model) {
        try {
            // The ModelFilter interface defines: boolean accept(Model model);
            // Since ChainedModelFilter implements that interface, we can cast safely.
            ModelFilter mf = (ModelFilter) filter;
            return mf.accept(model);
        } catch (ClassCastException e) {
            fail("Filter does not implement ModelFilter: " + e.getMessage());
            return false; // unreachable
        }
    }
}
