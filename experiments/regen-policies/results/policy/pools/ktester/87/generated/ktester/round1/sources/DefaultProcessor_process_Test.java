package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.NamedComponentModel;
import java.util.function.Supplier;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefaultProcessor_process_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    @Mock
    Model mockModel;

    // The processor we will test – a spy so that we can verify protected method calls
    DefaultProcessor processorSpy;

    /**
     * Minimal concrete {@link Model} implementation used in tests.
     */
    private static class SimpleModel extends Model {
        // No additional behaviour required for the orchestration tests.
    }

    /**
     * Another concrete {@link Model} that could contain children.
     * For the current tests it behaves like {@link SimpleModel}.
     */
    private static class ModelWithChildren extends Model {
        // No additional behaviour required.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real DefaultProcessor instance and then spy on it.
        DefaultProcessor realProcessor = new DefaultProcessor(mockContext, mockMic);
        processorSpy = Mockito.spy(realProcessor);
        // Stub the heavy‑weight protected methods so the test focuses on the orchestration logic.
        // Use lenient stubbing – some tests (e.g. those that exit early) never reach these calls.
        Mockito.lenient().doReturn(0).when(processorSpy).mainTraverse(any(Model.class), any(ModelFilter.class));
        Mockito.lenient().doReturn(0).when(processorSpy).secondPhaseTraverse(any(Model.class), any(ModelFilter.class));
        // Do NOT stub analyseDependencies – the real implementation must run so that
        // analyser suppliers are actually consulted (required by one of the tests).
    }

    /**
     * Uses reflection to set a (normally) package‑private field.
     */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            java.lang.reflect.Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void process_nullModel_shouldAddErrorAndReturn() {
        // Act
        processorSpy.process(null);
        // Assert – verify that an error was logged and the method returned early.
        verify(processorSpy).addError("Expecting non null model to process");
        // No other interactions should happen
        verify(processorSpy, never()).mainTraverse(any(), any());
        verify(processorSpy, never()).analyseDependencies(any());
        verify(processorSpy, never()).addInfo(anyString());
    }

    @Test
    void process_validModel_shouldTraverseAndLogInfo() {
        // Arrange – ensure the filters are available (real instances are fine)
        ChainedModelFilter phaseOne = processorSpy.getPhaseOneFilter();
        ChainedModelFilter phaseTwo = processorSpy.getPhaseTwoFilter();
        assertNotNull(phaseOne, "Phase‑one filter must not be null");
        assertNotNull(phaseTwo, "Phase‑two filter must not be null");
        // Act
        processorSpy.process(mockModel);
        // Assert – verify the orchestration sequence
        InOrder inOrder = inOrder(processorSpy);
        // 1. mainTraverse with phase‑one filter
        inOrder.verify(processorSpy).mainTraverse(eq(mockModel), eq(phaseOne));
        // 2. analyseDependencies
        inOrder.verify(processorSpy).analyseDependencies(eq(mockModel));
        // 3. secondPhaseTraverse is invoked from traversalLoop; we verify it was called with phase‑two filter
        inOrder.verify(processorSpy).secondPhaseTraverse(eq(mockModel), eq(phaseTwo));
        // 4. final logging
        inOrder.verify(processorSpy).addInfo("End of configuration.");
        // Verify that no error was added
        verify(processorSpy, never()).addError(anyString());
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void process_nonNullModel_dependencyAnalysis_invokesAnalyserSupplier() {
        // Create a simple concrete Model implementation.
        Model model = new SimpleModel();
        // Register a dummy analyser that flips a flag when its supplier is called.
        final boolean[] supplierCalled = { false };
        Supplier<ModelHandlerBase> analyserSupplier = () -> {
            supplierCalled[0] = true;
            return mock(ModelHandlerBase.class);
        };
        processorSpy.addAnalyser(model.getClass(), analyserSupplier);
        // Act
        processorSpy.process(model);
        // Assert – analyseDependencies was invoked (real method) and the supplier was consulted.
        verify(processorSpy).analyseDependencies(eq(model));
        assertTrue(supplierCalled[0], "Analyser supplier should have been invoked");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void process_nonNullModel_phaseFilters_arePassedToTraversals() {
        // Replace the filters with mocks that record usage.
        ChainedModelFilter mockPhaseOne = mock(ChainedModelFilter.class);
        ChainedModelFilter mockPhaseTwo = mock(ChainedModelFilter.class);
        // Use reflection to inject the mocks (filters are package‑private fields).
        setField(processorSpy, "phaseOneFilter", mockPhaseOne);
        setField(processorSpy, "phaseTwoFilter", mockPhaseTwo);
        // Act
        processorSpy.process(mockModel);
        // Assert – the same mocks are handed to the traversal methods.
        verify(processorSpy).mainTraverse(eq(mockModel), eq(mockPhaseOne));
        verify(processorSpy).secondPhaseTraverse(eq(mockModel), eq(mockPhaseTwo));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void process_mainTraverseReturnDenied_continuesProcessing() {
        // Stub mainTraverse to return the constant DENIED.
        doReturn(DefaultProcessor.DENIED).when(processorSpy).mainTraverse(any(Model.class), any(ModelFilter.class));
        // Act
        processorSpy.process(mockModel);
        // Assert – despite the negative return value, the rest of the pipeline runs.
        verify(processorSpy).analyseDependencies(eq(mockModel));
        verify(processorSpy).secondPhaseTraverse(eq(mockModel), any(ModelFilter.class));
        verify(processorSpy).addInfo("End of configuration.");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void process_mainTraverseThrows_exceptionPropagates() {
        // Create a subclass that overrides mainTraverse to throw.
        DefaultProcessor throwingProcessor = new DefaultProcessor(mockContext, mockMic) {

            @Override
            protected int mainTraverse(Model model, ModelFilter modelFiler) {
                throw new RuntimeException("boom");
            }
        };
        // Spy only to verify that other methods are *not* called.
        DefaultProcessor spy = Mockito.spy(throwingProcessor);
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spy.process(mockModel));
        assertEquals("boom", ex.getMessage());
        // Verify that the pipeline stopped after the exception.
        verify(spy, never()).analyseDependencies(any());
        verify(spy, never()).secondPhaseTraverse(any(), any());
        verify(spy, never()).addInfo(anyString());
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void process_analyseDependenciesThrows_exceptionPropagates() {
        // Subclass that throws from analyseDependencies.
        DefaultProcessor throwingProcessor = new DefaultProcessor(mockContext, mockMic) {

            @Override
            protected void analyseDependencies(Model model) {
                throw new IllegalStateException("analysis failure");
            }
        };
        DefaultProcessor spy = Mockito.spy(throwingProcessor);
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spy.process(mockModel));
        assertEquals("analysis failure", ex.getMessage());
        // Verify that the second phase and final logging were not reached.
        verify(spy, never()).secondPhaseTraverse(any(), any());
        verify(spy, never()).addInfo(anyString());
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void process_traversalLoopThrows_exceptionPropagates() {
        // Because traversalLoop is private we cannot override it directly.
        // Instead we create a subclass that overrides secondPhaseTraverse to
        // throw *after* traversalLoop would have been invoked. This still
        // demonstrates that an exception bubbling up from the traversal loop
        // aborts the remaining steps.
        DefaultProcessor throwingProcessor = new DefaultProcessor(mockContext, mockMic) {

            @Override
            protected int secondPhaseTraverse(Model model, ModelFilter modelFilter) {
                throw new RuntimeException("traversal loop failure");
            }
        };
        DefaultProcessor spy = Mockito.spy(throwingProcessor);
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> spy.process(mockModel));
        assertEquals("traversal loop failure", ex.getMessage());
        // addInfo must not be called because the exception aborts the method.
        verify(spy, never()).addInfo(anyString());
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void process_phaseOneFilterNull_throwsNullPointerException() {
        // Subclass that returns null for the first‑phase filter.
        DefaultProcessor nullPhaseOneProcessor = new DefaultProcessor(mockContext, mockMic) {

            @Override
            public ChainedModelFilter getPhaseOneFilter() {
                return null;
            }
        };
        DefaultProcessor spy = Mockito.spy(nullPhaseOneProcessor);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> spy.process(mockModel));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void process_phaseTwoFilterNull_throwsNullPointerException() {
        // Subclass that returns null for the second‑phase filter.
        DefaultProcessor nullPhaseTwoProcessor = new DefaultProcessor(mockContext, mockMic) {

            @Override
            public ChainedModelFilter getPhaseTwoFilter() {
                return null;
            }
        };
        DefaultProcessor spy = Mockito.spy(nullPhaseTwoProcessor);
        // Act & Assert – the exception occurs during the second‑phase traversal.
        assertThrows(NullPointerException.class, () -> spy.process(mockModel));
    }
}
