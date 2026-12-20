package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import java.util.function.Supplier;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.params.ParameterizedTest;
import ch.qos.logback.core.model.ModelHandlerFactoryMethod;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_getPhaseOneFilter_Test {

    @Mock
    Context // mocked Context – no real implementation needed
    mockContext;

    private ModelInterpretationContext mic;

    private DefaultProcessor processor;

    /**
     * A minimal stub model used only for the purpose of exercising the filter's
     * {@code allow(Class<? extends Model>)} method.
     */
    private static class DummyModel extends Model {
        // No behaviour required – the filter only cares about the class object.
    }

    /**
     * Minimal stub for {@link ModelHandlerBase}. The real class is abstract; we
     * only need an instance for the supplier / factory method.
     */
    private static class DummyHandler extends ModelHandlerBase {

        DummyHandler(Context ctx) {
            super(ctx);
        }

        @Override
        public void handle(ModelInterpretationContext mic, Model model) {
            // no‑op implementation
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real ModelInterpretationContext using the mocked Context
        mic = new ModelInterpretationContext(mockContext);
        // Instantiate the class under test
        processor = new DefaultProcessor(mockContext, mic);
    }

    @Test
    @DisplayName("getPhaseOneFilter() returns a non‑null ChainedModelFilter instance")
    void testGetPhaseOneFilterIsNotNull() {
        ChainedModelFilter filter = processor.getPhaseOneFilter();
        assertNotNull(filter, "Phase‑one filter should never be null");
        assertTrue(filter instanceof ChainedModelFilter, "Returned object should be of type ChainedModelFilter");
    }

    @Test
    @DisplayName("Repeated calls to getPhaseOneFilter() return the same instance")
    void testGetPhaseOneFilterReturnsSameInstance() {
        ChainedModelFilter firstCall = processor.getPhaseOneFilter();
        ChainedModelFilter secondCall = processor.getPhaseOneFilter();
        assertSame(firstCall, secondCall, "Multiple invocations must return the identical filter instance");
    }

    @Test
    @DisplayName("Phase‑one filter can be configured without throwing exceptions")
    void testPhaseOneFilterConfiguration() {
        ChainedModelFilter filter = processor.getPhaseOneFilter();
        assertDoesNotThrow(() -> filter.allow(DummyModel.class), "allow() should accept a model class without throwing");
        assertDoesNotThrow(filter::denyAll, "denyAll() should clear the filter without throwing");
    }

    @Test
    @DisplayName("Different DefaultProcessor instances hold independent filters")
    void testInstanceIsolation() {
        DefaultProcessor anotherProcessor = new DefaultProcessor(mockContext, new ModelInterpretationContext(mockContext));
        ChainedModelFilter filter1 = processor.getPhaseOneFilter();
        ChainedModelFilter filter2 = anotherProcessor.getPhaseOneFilter();
        assertNotSame(filter1, filter2, "Each processor must own its own ChainedModelFilter instance");
    }

    @Test
    @DisplayName("Mutating the filter is visible on subsequent calls")
    void testStateMutationVisibility() throws Exception {
        ChainedModelFilter filter = processor.getPhaseOneFilter();
        filter.allow(DummyModel.class);
        ChainedModelFilter sameFilter = processor.getPhaseOneFilter();
        List<?> internalList = getInternalFilterList(sameFilter);
        assertEquals(1, internalList.size(), "After calling allow(), the internal filter list should contain exactly one entry");
    }

    @Test
    @DisplayName("Newly created filter has an empty internal filter list")
    void testInitialStateValidation() throws Exception {
        ChainedModelFilter filter = processor.getPhaseOneFilter();
        List<?> internalList = getInternalFilterList(filter);
        assertTrue(internalList.isEmpty(), "A freshly created ChainedModelFilter must start with an empty filter list");
    }

    @Test
    @DisplayName("Reference stability after adding handlers, analysers and processing a model")
    void testReferenceStabilityAfterConfigurationChanges() {
        // Capture the original reference
        ChainedModelFilter original = processor.getPhaseOneFilter();
        // ---- add a dummy handler -------------------------------------------------
        ModelHandlerFactoryMethod dummyFactory = mock(ModelHandlerFactoryMethod.class);
        // No need to stub the factory method – the processor only needs a non‑null instance.
        processor.addHandler(DummyModel.class, dummyFactory);
        // ---- add a dummy analyser ------------------------------------------------
        Supplier<ModelHandlerBase> dummyAnalyserSupplier = () -> mock(ModelHandlerBase.class);
        processor.addAnalyser(DummyModel.class, dummyAnalyserSupplier);
        // ---- process a dummy model ------------------------------------------------
        Model dummyModel = new DummyModel();
        processor.process(dummyModel);
        // After all configuration calls, the phase‑one filter reference must be unchanged.
        ChainedModelFilter after = processor.getPhaseOneFilter();
        assertSame(original, after, "getPhaseOneFilter() must return the same instance even after configuration calls");
    }

    @Test
    @DisplayName("When the internal field is forced to null via reflection, getter returns null")
    void testNullInternalFieldHandling() throws Exception {
        // Force the private field `phaseOneFilter` to null
        Field field = DefaultProcessor.class.getDeclaredField("phaseOneFilter");
        field.setAccessible(true);
        field.set(processor, null);
        // The getter should now return null rather than throwing an NPE
        assertNull(processor.getPhaseOneFilter(), "Getter should return null when the internal field has been set to null");
    }

    @ParameterizedTest(name = "Concurrent access with {0} threads")
    @ValueSource(ints = { 2, 5, 10 })
    @DisplayName("Concurrent access consistency")
    void testConcurrentAccessConsistency(int threadCount) throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        try {
            Callable<ChainedModelFilter> task = processor::getPhaseOneFilter;
            List<Future<ChainedModelFilter>> futures = new ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                futures.add(executor.submit(task));
            }
            ChainedModelFilter first = futures.get(0).get();
            for (Future<ChainedModelFilter> f : futures) {
                assertSame(first, f.get(), "All threads must receive the identical ChainedModelFilter instance");
            }
        } finally {
            executor.shutdownNow();
        }
    }

    /**
     * Uses reflection to obtain the internal list that stores the {@code ModelFilter}
     * objects inside a {@link ChainedModelFilter}. The exact field name is inferred
     * from the source code of Logback (it is called {@code filters}).
     *
     * @param filter the filter whose internal list we want to inspect
     * @return the internal list (never {@code null})
     * @throws RuntimeException if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static List<?> getInternalFilterList(ChainedModelFilter filter) {
        try {
            Field listField = ChainedModelFilter.class.getDeclaredField("filters");
            listField.setAccessible(true);
            Object value = listField.get(filter);
            return value == null ? Collections.emptyList() : (List<?>) value;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access internal filter list via reflection", e);
        }
    }
}
