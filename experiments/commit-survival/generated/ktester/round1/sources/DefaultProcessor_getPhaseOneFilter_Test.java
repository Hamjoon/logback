package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.function.Supplier;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.Model;
// import ch.qos.logback.core.model.handler.ModelHandlerBase;
// import ch.qos.logback.core.model.handler.ModelHandlerFactoryMethod;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_getPhaseOneFilter_Test {

    @Mock
    Context // mocked Context – no real implementation needed
    mockContext;

    // real MIC (depends only on Context)
    ModelInterpretationContext mic;

    // class under test
    DefaultProcessor defaultProcessor;

    /**
     * Minimal stub implementation of {@link Model}. The real class contains
     * many methods, but for the purpose of these tests we only need a concrete
     * type to satisfy generic signatures.
     */
    private static class DummyModel extends Model {
        // No additional behaviour required.
    }

    @BeforeEach
    void setupBeforeEach() {
        // ModelInterpretationContext only needs a Context instance; the mock is sufficient.
        mic = new ModelInterpretationContext(mockContext);
        defaultProcessor = new DefaultProcessor(mockContext, mic);
    }

    @Test
    @DisplayName("getPhaseOneFilter() should return a non‑null ChainedModelFilter")
    void getPhaseOneFilterReturnsNonNull() {
        ChainedModelFilter filter = defaultProcessor.getPhaseOneFilter();
        assertNotNull(filter, "Phase‑one filter must not be null");
    }

    @Test
    @DisplayName("Multiple calls to getPhaseOneFilter() should return the same instance")
    void getPhaseOneFilterIsSingletonPerProcessor() {
        ChainedModelFilter firstCall = defaultProcessor.getPhaseOneFilter();
        ChainedModelFilter secondCall = defaultProcessor.getPhaseOneFilter();
        assertSame(firstCall, secondCall, "Subsequent calls must return the same filter instance");
    }

    @Test
    @DisplayName("Phase‑one filter can be manipulated without affecting processor state")
    void manipulatePhaseOneFilterDoesNotThrow() {
        // The concrete behaviour of ChainedModelFilter is not under test here;
        // we simply verify that we can call its public API without NPEs.
        ChainedModelFilter filter = defaultProcessor.getPhaseOneFilter();
        // Use Model.class (a valid Class<? extends Model>) for the allow/deny calls.
        filter.allow(Model.class);
        filter.deny(Model.class);
        // ensure the method exists and works
        filter.denyAll();
        // No assertion needed – the test passes if no exception is thrown.
    }

    @Test
    @DisplayName("Getter reflects a new ChainedModelFilter injected via reflection")
    void getPhaseOneFilterReflectiveReplacement() throws Exception {
        // Capture the original instance.
        ChainedModelFilter original = defaultProcessor.getPhaseOneFilter();
        // Create a fresh filter instance.
        ChainedModelFilter replacement = new ChainedModelFilter();
        // Use reflection to replace the package‑private field `phaseOneFilter`.
        Field field = DefaultProcessor.class.getDeclaredField("phaseOneFilter");
        field.setAccessible(true);
        field.set(defaultProcessor, replacement);
        // The getter must now return the newly injected instance.
        ChainedModelFilter afterReplacement = defaultProcessor.getPhaseOneFilter();
        assertSame(replacement, afterReplacement, "Getter should return the filter that was injected via reflection");
        assertNotSame(original, afterReplacement, "The new filter must be different from the original instance");
    }

//     @Test
//     @DisplayName("addHandler() does not change the phase‑one filter instance")
//     void phaseOneFilterUnchangedAfterAddHandler() {
//         ChainedModelFilter before = defaultProcessor.getPhaseOneFilter();
//         // Use Model.class as the dummy model class.
//         Class<? extends Model> dummyModelClass = Model.class;
//         ModelHandlerFactoryMethod mockFactory = mock(ModelHandlerFactoryMethod.class);
//         defaultProcessor.addHandler(dummyModelClass, mockFactory);
//         ChainedModelFilter after = defaultProcessor.getPhaseOneFilter();
//         assertSame(before, after, "addHandler() must not replace the phase‑one filter");
//     }

    @Test
    @DisplayName("addAnalyser() does not change the phase‑one filter instance")
    void phaseOneFilterUnchangedAfterAddAnalyser() {
        ChainedModelFilter before = defaultProcessor.getPhaseOneFilter();
        // Use Model.class as the dummy model class.
        Class<? extends Model> dummyModelClass = Model.class;
        @SuppressWarnings("unchecked")
        Supplier<ModelHandlerBase> analyserSupplier = () -> mock(ModelHandlerBase.class);
        defaultProcessor.addAnalyser(dummyModelClass, analyserSupplier);
        ChainedModelFilter after = defaultProcessor.getPhaseOneFilter();
        assertSame(before, after, "addAnalyser() must not replace the phase‑one filter");
    }

    @Test
    @DisplayName("process() does not change the phase‑one filter instance")
    void phaseOneFilterUnchangedAfterProcess() {
        ChainedModelFilter before = defaultProcessor.getPhaseOneFilter();
        // Use a Mockito mock for Model – the processor does not need a concrete implementation
        // for this test because we are only interested in side‑effects on the filter field.
        Model mockModel = mock(Model.class);
        defaultProcessor.process(mockModel);
        ChainedModelFilter after = defaultProcessor.getPhaseOneFilter();
        assertSame(before, after, "process() must not replace the phase‑one filter");
    }
}