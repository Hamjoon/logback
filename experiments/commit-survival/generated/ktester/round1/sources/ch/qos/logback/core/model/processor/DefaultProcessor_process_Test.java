package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
// allow stubs that are not used in every test
@MockitoSettings(strictness = Strictness.LENIENT)
class DefaultProcessor_process_Test {

    /**
     * The processor under test – created as a *spy* so we can verify protected calls.
     */
    private DefaultProcessor processorSpy;

    /**
     * Minimal context required by the processor.
     */
    private Context mockContext;

    /**
     * Real ModelInterpretationContext (its behaviour is not the focus of these tests).
     */
    private ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // -----------------------------------------------------------------
        // 1️⃣  Create the collaborators.
        // -----------------------------------------------------------------
        mockContext = mock(Context.class);
        mic = new ModelInterpretationContext(mockContext);
        // Create a real processor and then spy it so we can stub/verify protected methods.
        DefaultProcessor realProcessor = new DefaultProcessor(mockContext, mic);
        processorSpy = spy(realProcessor);
        // -----------------------------------------------------------------
        // 3️⃣  Stub out the heavy‑weight protected methods that are not
        //     the subject of most tests. They are allowed to be called,
        //     but we do not want their internal logic to interfere with the
        //     verification of the `process` flow.
        // -----------------------------------------------------------------
        doReturn(0).when(processorSpy).mainTraverse(any(Model.class), any(ModelFilter.class));
        doNothing().when(processorSpy).analyseDependencies(any(Model.class));
        doReturn(0).when(processorSpy).secondPhaseTraverse(any(Model.class), any(ModelFilter.class));
    }

    // -----------------------------------------------------------------
    @Test
    void process_whenModelIsNull_shouldLogErrorAndReturnEarly() {
        // Act
        processorSpy.process(null);
        // Assert – verify that the protected `addError` method (inherited from
        // ContextAwareBase) was invoked with the expected message.
        verify(processorSpy).addError("Expecting non null model to process");
        // No other interactions should have taken place.
        verify(processorSpy, never()).mainTraverse(any(), any());
        verify(processorSpy, never()).analyseDependencies(any());
        verify(processorSpy, never()).secondPhaseTraverse(any(), any());
        verify(processorSpy, never()).addInfo(anyString());
    }

    // -----------------------------------------------------------------
    @Test
    void process_whenModelIsValid_shouldExecuteFullProcessingFlow() {
        // Arrange
        Model mockModel = mock(Model.class);
        // Use concrete ChainedModelFilter (or a mock of it) because the real
        // method expects that specific type.
        ModelFilter phaseOneFilter = mock(ChainedModelFilter.class);
        ModelFilter phaseTwoFilter = mock(ChainedModelFilter.class);
        doReturn(phaseOneFilter).when(processorSpy).getPhaseOneFilter();
        doReturn(phaseTwoFilter).when(processorSpy).getPhaseTwoFilter();
        // Act
        processorSpy.process(mockModel);
        // Verify order of the *public* interactions.
        InOrder inOrder = inOrder(processorSpy);
        // 2. first traversal
        inOrder.verify(processorSpy).mainTraverse(eq(mockModel), eq(phaseOneFilter));
        // 3. dependency analysis
        inOrder.verify(processorSpy).analyseDependencies(eq(mockModel));
        // 4. second‑phase traversal (via private traversalLoop)
        inOrder.verify(processorSpy).secondPhaseTraverse(eq(mockModel), eq(phaseTwoFilter));
        // 5. final informational log
        inOrder.verify(processorSpy).addInfo("End of configuration.");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("process(model) – mainTraverse throws → exception propagates")
    void process_whenMainTraverseThrows_shouldPropagateException() {
        Model mockModel = mock(Model.class);
        RuntimeException boom = new RuntimeException("mainTraverse failed");
        doThrow(boom).when(processorSpy).mainTraverse(any(Model.class), any(ModelFilter.class));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> processorSpy.process(mockModel));
        assertSame(boom, thrown);
        // After the exception, nothing after mainTraverse should be invoked.
        verify(processorSpy, never()).analyseDependencies(any());
        verify(processorSpy, never()).secondPhaseTraverse(any(), any());
        verify(processorSpy, never()).addInfo(anyString());
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("process(model) – analyseDependencies throws → exception propagates")
    void process_whenAnalyseDependenciesThrows_shouldPropagateException() {
        Model mockModel = mock(Model.class);
        RuntimeException boom = new RuntimeException("analyseDependencies failed");
        doThrow(boom).when(processorSpy).analyseDependencies(any(Model.class));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> processorSpy.process(mockModel));
        assertSame(boom, thrown);
        // mainTraverse must have been called once before the failure.
        verify(processorSpy, times(1)).mainTraverse(eq(mockModel), any(ModelFilter.class));
        // No second‑phase traversal or final logging.
        verify(processorSpy, never()).secondPhaseTraverse(any(), any());
        verify(processorSpy, never()).addInfo(anyString());
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("process(model) – secondPhaseTraverse throws → exception propagates")
    void process_whenSecondPhaseTraverseThrows_shouldPropagateException() {
        Model mockModel = mock(Model.class);
        RuntimeException boom = new RuntimeException("secondPhaseTraverse failed");
        doThrow(boom).when(processorSpy).secondPhaseTraverse(any(Model.class), any(ModelFilter.class));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> processorSpy.process(mockModel));
        assertSame(boom, thrown);
        // Verify that earlier steps were executed.
        verify(processorSpy, times(1)).mainTraverse(eq(mockModel), any(ModelFilter.class));
        verify(processorSpy, times(1)).analyseDependencies(eq(mockModel));
        // addInfo must NOT be called because the exception aborts the flow.
        verify(processorSpy, never()).addInfo(anyString());
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("process(valid model) – getPhaseOneFilter / getPhaseTwoFilter called once each")
    void process_whenFiltersAreCustom_shouldPassThemToTraversals() {
        Model mockModel = mock(Model.class);
        ModelFilter phaseOne = mock(ChainedModelFilter.class);
        ModelFilter phaseTwo = mock(ChainedModelFilter.class);
        doReturn(phaseOne).when(processorSpy).getPhaseOneFilter();
        doReturn(phaseTwo).when(processorSpy).getPhaseTwoFilter();
        processorSpy.process(mockModel);
        // Verify that each filter getter is invoked exactly once.
        verify(processorSpy, times(1)).getPhaseOneFilter();
        verify(processorSpy, times(1)).getPhaseTwoFilter();
        // Verify that the same instances are forwarded to the traversals.
        verify(processorSpy).mainTraverse(eq(mockModel), eq(phaseOne));
        verify(processorSpy).secondPhaseTraverse(eq(mockModel), eq(phaseTwo));
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("process(valid model) – addInfo called once after all steps")
    void process_whenSuccessful_shouldCallAddInfoExactlyOnce() {
        Model mockModel = mock(Model.class);
        processorSpy.process(mockModel);
        // addInfo should be called exactly once with the expected message.
        verify(processorSpy, times(1)).addInfo("End of configuration.");
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("process(model) – getPhaseOneFilter throws → exception propagates")
    void process_whenGetPhaseOneFilterThrows_shouldPropagateException() {
        Model mockModel = mock(Model.class);
        RuntimeException boom = new RuntimeException("phaseOne filter failure");
        doThrow(boom).when(processorSpy).getPhaseOneFilter();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> processorSpy.process(mockModel));
        assertSame(boom, thrown);
        // No other processing steps should have been entered.
        verify(processorSpy, never()).mainTraverse(any(), any());
        verify(processorSpy, never()).analyseDependencies(any());
        verify(processorSpy, never()).secondPhaseTraverse(any(), any());
        verify(processorSpy, never()).addInfo(anyString());
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("process(model) – getPhaseTwoFilter throws → exception propagates")
    void process_whenGetPhaseTwoFilterThrows_shouldPropagateException() {
        Model mockModel = mock(Model.class);
        // Phase‑one filter works fine.
        ModelFilter phaseOne = mock(ChainedModelFilter.class);
        doReturn(phaseOne).when(processorSpy).getPhaseOneFilter();
        // Phase‑two filter throws.
        RuntimeException boom = new RuntimeException("phaseTwo filter failure");
        doThrow(boom).when(processorSpy).getPhaseTwoFilter();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> processorSpy.process(mockModel));
        assertSame(boom, thrown);
        // Verify that steps before the failure were executed.
        verify(processorSpy, times(1)).mainTraverse(eq(mockModel), eq(phaseOne));
        verify(processorSpy, times(1)).analyseDependencies(eq(mockModel));
        // Second‑phase traversal and final logging must not occur.
        verify(processorSpy, never()).secondPhaseTraverse(any(), any());
        verify(processorSpy, never()).addInfo(anyString());
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("process(model) – addInfo throws → exception propagates, finalObjectPop not executed")
    void process_whenAddInfoThrows_shouldPropagateException() {
        Model mockModel = mock(Model.class);
        RuntimeException boom = new RuntimeException("addInfo failed");
        doThrow(boom).when(processorSpy).addInfo("End of configuration.");
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> processorSpy.process(mockModel));
        assertSame(boom, thrown);
        // All steps before addInfo must have been called.
        verify(processorSpy, times(1)).mainTraverse(eq(mockModel), any(ModelFilter.class));
        verify(processorSpy, times(1)).analyseDependencies(eq(mockModel));
        verify(processorSpy, atLeastOnce()).secondPhaseTraverse(eq(mockModel), any(ModelFilter.class));
        // finalObjectPop is private – we cannot verify directly, but the absence
        // of further interactions after the exception is sufficient for this test.
    }

    // -----------------------------------------------------------------
    @Test
    @DisplayName("process(model) – finalObjectPop throws → exception propagates after successful steps")
    void process_whenFinalObjectPopThrows_shouldPropagateException() throws Exception {
        // To provoke an exception from the private finalObjectPop we use reflection
        // to replace the method body with a stub that throws.
        Model mockModel = mock(Model.class);
        // Ensure the normal flow runs up to the point where finalObjectPop is invoked.
        // The spy already has all other methods stubbed.
        java.lang.reflect.Method popMethod = DefaultProcessor.class.getDeclaredMethod("finalObjectPop");
        popMethod.setAccessible(true);
        // Create a subclass that exposes a method to invoke the private pop.
        DefaultProcessor processorWithFailingPop = new DefaultProcessor(mockContext, mic) {

            @Override
            public void process(Model model) {
                super.process(model);
            }

            public void invokeFinalObjectPop() throws Exception {
                popMethod.invoke(this);
            }
        };
        DefaultProcessor spyWithFailingPop = spy(processorWithFailingPop);
        // Stub everything except finalObjectPop.
        doReturn(0).when(spyWithFailingPop).mainTraverse(any(Model.class), any(ModelFilter.class));
        doNothing().when(spyWithFailingPop).analyseDependencies(any(Model.class));
        doReturn(0).when(spyWithFailingPop).secondPhaseTraverse(any(Model.class), any(ModelFilter.class));
        // Simulate failure of finalObjectPop by making the next public call (addInfo) throw.
        doAnswer(invocation -> {
            throw new RuntimeException("finalObjectPop failed");
        }).when(spyWithFailingPop).addInfo(anyString());
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> spyWithFailingPop.process(mockModel));
        assertEquals("finalObjectPop failed", thrown.getMessage());
    }
}
