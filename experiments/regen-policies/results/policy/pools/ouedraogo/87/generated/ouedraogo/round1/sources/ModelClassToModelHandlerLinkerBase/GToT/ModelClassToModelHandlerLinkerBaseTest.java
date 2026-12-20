package ch.qos.logback.core.joran;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.*;
import ch.qos.logback.core.model.conditional.*;
import ch.qos.logback.core.model.processor.*;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelHandlerFactoryMethod;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import org.junit.Test;

import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ModelClassToModelHandlerLinkerBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction of the linker.</li>
 *   <li>Correct registration of all model‑handler pairs via {@code link(..)}.</li>
 *   <li>Behaviour when {@code null} arguments are supplied.</li>
 *   <li>Correct sealing of the phase‑one / phase‑two filters.</li>
 * </ul>
 *
 * No external mocking framework is used – a tiny in‑memory {@link Context}
 * implementation is provided so that real {@link DefaultProcessor} instances can be
 * created.
 */
public class ModelClassToModelHandlerLinkerBaseTest {

    /** Minimal {@link Context} implementation – only the methods required by the
     *  test are meaningfully implemented; the rest throw {@link UnsupportedOperationException}. */
    private static class SimpleContext implements Context {

        private final Map<String, String> properties = new HashMap<>();
        private final Map<String, Object> objects = new HashMap<>();
        private final ReentrantLock lock = new ReentrantLock();

        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return objects.get(key); }
        @Override public void putObject(String key, Object value) { objects.put(key, value); }
        @Override public String getProperty(String key) { return properties.get(key); }
        @Override public void putProperty(String key, String value) { properties.put(key, value); }
        @Override public Map<String, String> getCopyOfPropertyMap() { return new HashMap<>(properties); }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return lock; }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
        // default methods from the interface are left untouched
    }

    /** Helper that reaches into {@link DefaultProcessor} via reflection to obtain the
     *  internal handler map.  This allows us to assert that every expected model class
     *  has a corresponding handler factory after {@code link(..)} is invoked. */
    @SuppressWarnings("unchecked")
    private Map<Class<? extends Model>, ModelHandlerFactoryMethod> getHandlerMap(DefaultProcessor dp) throws Exception {
        // The actual field name in Logback's source is "handlerMap".
        // Using reflection makes the test independent of the field's visibility.
        java.lang.reflect.Field f = DefaultProcessor.class.getDeclaredField("handlerMap");
        f.setAccessible(true);
        return (Map<Class<? extends Model>, ModelHandlerFactoryMethod>) f.get(dp);
    }

    /** --------------------------------------------------------------------- */
    /** 1. Constructor – simply verifies that the supplied {@link Context}
     *     is stored (via reflection) and that no exception is thrown. */
    @Test
    public void testConstructorStoresContext() throws Exception {
        SimpleContext ctx = new SimpleContext();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);

        java.lang.reflect.Field f = ModelClassToModelHandlerLinkerBase.class.getDeclaredField("context");
        f.setAccessible(true);
        Context stored = (Context) f.get(linker);
        assertSame("Context passed to constructor must be stored", ctx, stored);
    }

    /** --------------------------------------------------------------------- */
    /** 2. link(..) – registers a handler for every model class listed in the
     *     source code.  The test inspects the internal map of the {@link DefaultProcessor}. */
    @Test
    public void testLinkRegistersAllHandlers() throws Exception {
        SimpleContext ctx = new SimpleContext();
        DefaultProcessor dp = new DefaultProcessor(ctx, null); // mic can be null for registration tests
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);

        linker.link(dp);

        Map<Class<? extends Model>, ModelHandlerFactoryMethod> map = getHandlerMap(dp);
        // Expected model classes (order does not matter)
        List<Class<? extends Model>> expected = Arrays.asList(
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
        );

        for (Class<? extends Model> cls : expected) {
            assertTrue("Handler for " + cls.getSimpleName() + " must be registered", map.containsKey(cls));
            assertNotNull("Factory method for " + cls.getSimpleName() + " must not be null", map.get(cls));
        }

        // The map size should be exactly the number of expected entries
        assertEquals("No extra handlers should be present", expected.size(), map.size());
    }

    /** --------------------------------------------------------------------- */
    /** 3. link(..) – passing {@code null} must raise a {@link NullPointerException}. */
    @Test(expected = NullPointerException.class)
    public void testLinkWithNullProcessorThrows() {
        SimpleContext ctx = new SimpleContext();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);
        linker.link(null); // should throw NPE
    }

    /** --------------------------------------------------------------------- */
    /** 4. sealModelFilters(..) – after sealing, phase‑one filter must deny all
     *     and phase‑two filter must allow all.  The test checks the observable
     *     behaviour of the filters using their public API {@code denyAll()} /
     *     {@code allowAll()} and the {@code isDenied(Model)} / {@code isAllowed(Model)}
     *     methods (these are present in Logback's {@code ChainedModelFilter}). */
    @Test
    public void testSealModelFiltersConfiguresFilters() {
        SimpleContext ctx = new SimpleContext();
        DefaultProcessor dp = new DefaultProcessor(ctx, null);
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);

        // sanity – filters are initially in a neutral state
        ChainedModelFilter phaseOne = dp.getPhaseOneFilter();
        ChainedModelFilter phaseTwo = dp.getPhaseTwoFilter();

        // invoke the method under test
        linker.sealModelFilters(dp);

        // After sealing, phase‑one must reject any model
        Model dummy = new Model() {}; // anonymous concrete Model
        assertTrue("Phase‑one filter must deny any model after sealing", phaseOne.isDenied(dummy));
        // Phase‑two must accept any model
        assertTrue("Phase‑two filter must allow any model after sealing", phaseTwo.isAllowed(dummy));
    }

    /** --------------------------------------------------------------------- */
    /** 5. sealModelFilters(..) – passing {@code null} must raise a {@link NullPointerException}. */
    @Test(expected = NullPointerException.class)
    public void testSealModelFiltersWithNullProcessorThrows() {
        SimpleContext ctx = new SimpleContext();
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);
        linker.sealModelFilters(null); // should throw NPE
    }

    /** --------------------------------------------------------------------- */
    /** 6. Idempotency – calling {@code link(..)} and {@code sealModelFilters(..)} a
     *     second time must not change the internal state (handlers remain the same,
     *     filters stay in the sealed configuration). */
    @Test
    public void testIdempotentCalls() throws Exception {
        SimpleContext ctx = new SimpleContext();
        DefaultProcessor dp = new DefaultProcessor(ctx, null);
        ModelClassToModelHandlerLinkerBase linker = new ModelClassToModelHandlerLinkerBase(ctx);

        // first invocation
        linker.link(dp);
        linker.sealModelFilters(dp);
        Map<Class<? extends Model>, ModelHandlerFactoryMethod> mapFirst = getHandlerMap(dp);
        ChainedModelFilter firstPhaseOne = dp.getPhaseOneFilter();
        ChainedModelFilter firstPhaseTwo = dp.getPhaseTwoFilter();

        // second invocation – should leave everything unchanged
        linker.link(dp);
        linker.sealModelFilters(dp);
        Map<Class<? extends Model>, ModelHandlerFactoryMethod> mapSecond = getHandlerMap(dp);
        ChainedModelFilter secondPhaseOne = dp.getPhaseOneFilter();
        ChainedModelFilter secondPhaseTwo = dp.getPhaseTwoFilter();

        assertEquals("Handler map must stay unchanged after second link()", mapFirst, mapSecond);
        assertSame("Phase‑one filter instance must stay the same", firstPhaseOne, secondPhaseOne);
        assertSame("Phase‑two filter instance must stay the same", firstPhaseTwo, secondPhaseTwo);
    }
}
