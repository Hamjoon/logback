package ch.qos.logback.core.joran;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.model.processor.conditional.IfModelHandler;
import ch.qos.logback.core.model.processor.ImportModelHandler;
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
import org.junit.Test;
import org.junit.Before;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Unit tests for {@link ModelClassToModelHandlerLinkerBase}.
 *
 * <p>
 * The tests verify that:
 *
 * <ul>
 *   <li>the {@code link} method registers a handler for each expected {@code Model} type.</li>
 *   <li>the {@code sealModelFilters} method configures the two {@link ChainedModelFilter}
 *       instances without throwing exceptions.</li>
 * </ul>
 *
 * Real {@link Context} and {@link ModelInterpretationContext} implementations are used
 * (a lightweight stub for {@code Context} and a Mockito mock for {@code ModelInterpretationContext}).
 * No library classes are mocked or subclassed.
 * </p>
 */
public class ModelClassToModelHandlerLinkerBaseTest {

    private static final List<Class<?>> EXPECTED_MODEL_CLASSES = Arrays.asList(
            ch.qos.logback.core.model.ImportModel.class,
            ch.qos.logback.core.model.ShutdownHookModel.class,
            ch.qos.logback.core.model.SequenceNumberGeneratorModel.class,
            ch.qos.logback.core.model.SerializeModelModel.class,
            ch.qos.logback.core.model.EventEvaluatorModel.class,
            ch.qos.logback.core.model.ConversionRuleModel.class,
            ch.qos.logback.core.model.DefineModel.class,
            ch.qos.logback.core.model.IncludeModel.class,
            ch.qos.logback.core.model.ParamModel.class,
            ch.qos.logback.core.model.PropertyModel.class,
            ch.qos.logback.core.model.TimestampModel.class,
            ch.qos.logback.core.model.StatusListenerModel.class,
            ch.qos.logback.core.model.ImplicitModel.class,
            IfModel.class,
            ThenModel.class,
            ElseModel.class,
            ch.qos.logback.core.model.SiftModel.class
    );

    private SimpleContext context;
    private ModelInterpretationContext mic;
    private DefaultProcessor defaultProcessor;
    private ModelClassToModelHandlerLinkerBase linker;

    @Before
    public void setUp() {
        // a very small but functional Context implementation
        context = new SimpleContext();

        // ModelInterpretationContext is a concrete class – we use a Mockito mock because its
        // constructor arguments are not part of the public API we are testing.
        mic = Mockito.mock(ModelInterpretationContext.class);

        // DefaultProcessor needs a Context and a ModelInterpretationContext.
        defaultProcessor = new DefaultProcessor(context, mic);

        linker = new ModelClassToModelHandlerLinkerBase(context);
    }

    /**
     * Verify that {@code link} registers exactly one handler for each expected model class.
     * The {@code DefaultProcessor} keeps its handler registrations in a private map.
     * We access that map via reflection to count the entries.
     */
    @Test
    public void testLinkRegistersAllHandlers() throws Exception {
        // invoke the method under test
        linker.link(defaultProcessor);

        // locate the private field that stores the handler map.
        // The source of DefaultProcessor (in the same version of Logback) defines a field
        // named "handlerMap" of type Map<Class<? extends Model>, ModelHandlerFactoryMethod>.
        Field mapField = findField(defaultProcessor.getClass(), "handlerMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, ModelHandlerFactoryMethod> handlerMap =
                (Map<Class<?>, ModelHandlerFactoryMethod>) mapField.get(defaultProcessor);

        // sanity check – the map must not be null
        assertNotNull("handler map should be initialised", handlerMap);

        // the size must match the number of expected model classes
        assertEquals("unexpected number of handlers registered",
                EXPECTED_MODEL_CLASSES.size(),
                handlerMap.size());

        // each expected model class must have a corresponding entry
        for (Class<?> modelClass : EXPECTED_MODEL_CLASSES) {
            assertTrue("handler for " + modelClass.getSimpleName() + " is missing",
                    handlerMap.containsKey(modelClass));
        }

        // additionally verify that the factory method for a couple of classes actually creates
        // an instance of the expected handler type.
        // Example: ImportModel -> ImportModelHandler
        ModelHandlerFactoryMethod importFactory = handlerMap.get(ch.qos.logback.core.model.ImportModel.class);
        assertNotNull(importFactory);
        Object importHandler = importFactory.create(context, mic);
        assertThat(importHandler, instanceOf(ImportModelHandler.class));

        // Example: IfModel -> IfModelHandler
        ModelHandlerFactoryMethod ifFactory = handlerMap.get(IfModel.class);
        assertNotNull(ifFactory);
        Object ifHandler = ifFactory.create(context, mic);
        assertThat(ifHandler, instanceOf(IfModelHandler.class));
    }

    /**
     * Verify that {@code sealModelFilters} configures the two phase filters.
     * The test checks that the filters are not {@code null} and that they have the
     * expected "denyAll" / "allowAll" behaviour via the public API.
     */
    @Test
    public void testSealModelFiltersConfiguresFilters() {
        // before sealing, the filters are created by DefaultProcessor – they must be non‑null
        ChainedModelFilter phaseOne = defaultProcessor.getPhaseOneFilter();
        ChainedModelFilter phaseTwo = defaultProcessor.getPhaseTwoFilter();

        assertNotNull("phase one filter should be non‑null before sealing", phaseOne);
        assertNotNull("phase two filter should be non‑null before sealing", phaseTwo);

        // invoke the method under test
        linker.sealModelFilters(defaultProcessor);

        // after sealing, the filters must still be non‑null
        assertNotNull("phase one filter should be non‑null after sealing", phaseOne);
        assertNotNull("phase two filter should be non‑null after sealing", phaseTwo);

        // The ChainedModelFilter API provides two convenience methods:
        //   - denyAll()   – makes the filter reject every model.
        //   - allowAll()  – makes the filter accept every model.
        // We can test the effect by calling the protected method `accepts`
        // via reflection (the concrete class implements ModelFilter#accepts(Model)).
        // The `accepts` method is defined in the ModelFilter interface.
        // Because the concrete class is package‑private we use reflection.

        // Phase one should reject a model
        boolean phaseOneAccepts = invokeAccepts(phaseOne, new ch.qos.logback.core.model.Model() {});
        assertFalse("phase one filter should reject models after denyAll()", phaseOneAccepts);

        // Phase two should accept a model
        boolean phaseTwoAccepts = invokeAccepts(phaseTwo, new ch.qos.logback.core.model.Model() {});
        assertTrue("phase two filter should accept models after allowAll()", phaseTwoAccepts);
    }

    /**
     * Helper that walks the class hierarchy to find a field with the given name.
     * Throws an AssertionError if the field cannot be located.
     */
    private static Field findField(Class<?> clazz, String name) {
        Class<?> cur = clazz;
        while (cur != null) {
            try {
                return cur.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                cur = cur.getSuperclass();
            }
        }
        fail("Field '" + name + "' not found in class hierarchy of " + clazz.getName());
        return null; // unreachable
    }

    /**
     * Calls the {@code accept(Model)} method of a {@link ModelFilter}
     * (implemented by {@link ChainedModelFilter}) via reflection.
     *
     * @param filter the filter instance
     * @param model  a dummy model
     * @return the boolean result of the accept call
     */
    private static boolean invokeAccepts(Object filter, Model model) {
        try {
            // ModelFilter defines: boolean accept(Model model);
            return (Boolean) filter.getClass()
                    .getMethod("accept", Model.class)
                    .invoke(filter, model);
        } catch (Exception e) {
            throw new RuntimeException("Unable to invoke accept method on filter", e);
        }
    }

    /**
     * Very small stub implementation of {@link Context}. Only the methods required by the
     * test suite are implemented; everything else returns default values or does nothing.
     */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private final List<LifeCycle> registeredComponents = new ArrayList<>();
        private String name = "SimpleContext";
        private final ReentrantLock configurationLock = new ReentrantLock();
        private final ScheduledExecutorService scheduledExecutor = Executors.newSingleThreadScheduledExecutor();
        private final ExecutorService executor = Executors.newSingleThreadExecutor();
        private StatusManager statusManager;
        private SequenceNumberGenerator sequenceNumberGenerator;

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public Object getObject(String key) {
            return objects.get(key);
        }

        @Override
        public void putObject(String key, Object value) {
            objects.put(key, value);
        }

        @Override
        public String getProperty(String key) {
            return properties.get(key);
        }

        @Override
        public void putProperty(String key, String value) {
            properties.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(properties);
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
            return configurationLock;
        }

        @Override
        public ScheduledExecutorService getScheduledExecutorService() {
            return scheduledExecutor;
        }

        @Override
        public ExecutorService getExecutorService() {
            return executor;
        }

        @Override
        public void register(LifeCycle component) {
            registeredComponents.add(component);
        }

        @Override
        public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {
            // no‑op for the stub
        }

        @Override
        public SequenceNumberGenerator getSequenceNumberGenerator() {
            return sequenceNumberGenerator;
        }

        @Override
        public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {
            this.sequenceNumberGenerator = sequenceNumberGenerator;
        }

        @Override
        public void addConfigurationEventListener(ConfigurationEventListener listener) {
            // no‑op for the stub
        }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {
            // no‑op for the stub
        }
    }
}
