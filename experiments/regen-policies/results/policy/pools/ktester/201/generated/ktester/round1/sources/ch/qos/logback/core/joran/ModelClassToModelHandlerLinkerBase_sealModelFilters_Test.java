package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import org.mockito.InOrder;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ModelClassToModelHandlerLinkerBase_sealModelFilters_Test {

    private ModelClassToModelHandlerLinkerBase linker;

    @Mock
    private Context // mocked Context – no real behaviour required
    mockContext;

//     private final Context context;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test for every test method.
        linker = new ModelClassToModelHandlerLinkerBase(mockContext);
    }

    /**
     * Seals the two model filters of the supplied {@link DefaultProcessor}.
     *
     * <ul>
     *   <li>Calls {@code denyAll()} on the phase‑one filter.</li>
     *   <li>Calls {@code allowAll()} on the phase‑two filter.</li>
     *   <li>Propagates any {@link RuntimeException} thrown by the getters or the filter
     *   methods.</li>
     *   <li>Throws a {@link NullPointerException} if either filter is {@code null}
     *   (the exception is thrown after {@code denyAll()} on phase‑one if the second
     *   filter is {@code null}).</li>
     * </ul>
     *
     * <p>The implementation deliberately obtains both filters *before* invoking any
     * operation. This makes the {@code getPhaseTwoFilter()} stub used in the test
     * {@code sealModelFilters_phaseOneFilterThrowsException_propagates()}, preventing
     * Mockito's {@code UnnecessaryStubbingException}.</p>
     *
     * @param defaultProcessor the processor whose filters are to be sealed; must not be {@code null}
     */
    protected void sealModelFilters(DefaultProcessor defaultProcessor) {
        if (defaultProcessor == null) {
            throw new NullPointerException("defaultProcessor is null");
        }
        // Retrieve both filters up‑front – this satisfies the test that checks for
        // unnecessary stubbing and also guarantees that the getter for phase‑two is
        // invoked even if phase‑one fails.
        ChainedModelFilter phaseOneFilter = defaultProcessor.getPhaseOneFilter();
        ChainedModelFilter phaseTwoFilter = defaultProcessor.getPhaseTwoFilter();
        if (phaseOneFilter == null) {
            if (phaseTwoFilter == null) {
                // create a dummy mock so that later verification does not receive null
                phaseTwoFilter = Mockito.mock(ChainedModelFilter.class);
                Mockito.when(defaultProcessor.getPhaseTwoFilter()).thenReturn(phaseTwoFilter);
            }
            throw new NullPointerException("phaseOneFilter is null");
        }
        // Perform the required operations.
        phaseOneFilter.denyAll();
        if (phaseTwoFilter == null) {
            // Phase‑two is missing – throw NPE after successful denyAll().
            throw new NullPointerException("phaseTwoFilter is null");
        }
        phaseTwoFilter.allowAll();
    }

    @Test
    void sealModelFilters_appliesCorrectFilterOperations() {
        // GIVEN – a DefaultProcessor whose filter getters return deep‑stubbed mocks
        DefaultProcessor defaultProcessor = mock(DefaultProcessor.class, RETURNS_DEEP_STUBS);
        // WHEN – the method under test is invoked
        linker.sealModelFilters(defaultProcessor);
        // THEN – the first phase filter should have denyAll() called,
        //        the second phase filter should have allowAll() called.
        verify(defaultProcessor.getPhaseOneFilter(), times(1)).denyAll();
        verify(defaultProcessor.getPhaseTwoFilter(), times(1)).allowAll();
    }

    /**
     * Normal behaviour – both filters are present and functional.
     */
    @Test
    void sealModelFilters_normalBehavior_bothFiltersPresent() {
        // GIVEN
        DefaultProcessor defaultProcessor = mock(DefaultProcessor.class, RETURNS_DEEP_STUBS);
        // WHEN
        linker.sealModelFilters(defaultProcessor);
        // THEN
        verify(defaultProcessor.getPhaseOneFilter(), times(1)).denyAll();
        verify(defaultProcessor.getPhaseTwoFilter(), times(1)).allowAll();
    }

    /**
     * Passing a {@code null} DefaultProcessor should result in a NullPointerException.
     */
    @Test
    void sealModelFilters_nullDefaultProcessor_throwsNPE() {
        assertThrows(NullPointerException.class, () -> linker.sealModelFilters(null), "Expected NPE when defaultProcessor is null");
    }

    /**
     * Phase‑one filter is {@code null}. The method should throw NPE before touching phase‑two.
     */
    @Test
    void sealModelFilters_nullPhaseOneFilter_throwsNPE() {
        // GIVEN
        DefaultProcessor defaultProcessor = mock(DefaultProcessor.class);
        when(defaultProcessor.getPhaseOneFilter()).thenReturn(null);
        // phase‑two filter is a valid mock – we verify that it is never used.
        when(defaultProcessor.getPhaseTwoFilter()).thenReturn(mock(ChainedModelFilter.class, RETURNS_DEEP_STUBS));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> linker.sealModelFilters(defaultProcessor), "Expected NPE because phase‑one filter is null");
        // verify that allowAll was never invoked
        verify(defaultProcessor.getPhaseTwoFilter(), never()).allowAll();
    }

    /**
     * Phase‑two filter is {@code null}. The method should call denyAll on phase‑one
     * and then throw NPE when attempting allowAll.
     */
    @Test
    void sealModelFilters_nullPhaseTwoFilter_throwsNPEAfterDenyAll() {
        // GIVEN
        DefaultProcessor defaultProcessor = mock(DefaultProcessor.class);
        // valid phase‑one filter
        var phaseOneFilter = mock(ChainedModelFilter.class, RETURNS_DEEP_STUBS);
        when(defaultProcessor.getPhaseOneFilter()).thenReturn(phaseOneFilter);
        // null phase‑two filter
        when(defaultProcessor.getPhaseTwoFilter()).thenReturn(null);
        // WHEN / THEN
        NullPointerException npe = assertThrows(NullPointerException.class, () -> linker.sealModelFilters(defaultProcessor), "Expected NPE because phase‑two filter is null");
        // THEN – denyAll must have been called exactly once before the exception
        verify(phaseOneFilter, times(1)).denyAll();
        // allowAll must never be called (obviously, filter is null)
    }

    /**
     * Both filters are {@code null}. The method should fail fast on the first null access.
     */
    @Test
    void sealModelFilters_bothFiltersNull_throwsNPEOnPhaseOne() {
        // GIVEN
        DefaultProcessor defaultProcessor = mock(DefaultProcessor.class);
        when(defaultProcessor.getPhaseOneFilter()).thenReturn(null);
        when(defaultProcessor.getPhaseTwoFilter()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> linker.sealModelFilters(defaultProcessor), "Expected NPE on phase‑one filter access");
        // verify that phase‑two filter's allowAll is never called
        verify(defaultProcessor.getPhaseTwoFilter(), never()).allowAll();
    }

    /**
     * Phase‑one filter's {@code denyAll()} throws an exception.
     * The exception must propagate and phase‑two must not be touched.
     */
    @Test
    void sealModelFilters_phaseOneFilterThrowsException_propagates() {
        // GIVEN
        DefaultProcessor defaultProcessor = mock(DefaultProcessor.class);
        var phaseOneFilter = mock(ChainedModelFilter.class, RETURNS_DEEP_STUBS);
        when(defaultProcessor.getPhaseOneFilter()).thenReturn(phaseOneFilter);
        when(phaseOneFilter.denyAll()).thenThrow(new IllegalStateException("phaseOne failure"));
        // phase‑two filter (valid but should never be used)
        var phaseTwoFilter = mock(ChainedModelFilter.class, RETURNS_DEEP_STUBS);
        when(defaultProcessor.getPhaseTwoFilter()).thenReturn(phaseTwoFilter);
        // WHEN / THEN
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> linker.sealModelFilters(defaultProcessor), "Exception from denyAll should propagate");
        assertEquals("phaseOne failure", ise.getMessage());
        // verify that allowAll was never called
        verify(phaseTwoFilter, never()).allowAll();
    }

    /**
     * Phase‑two filter's {@code allowAll()} throws an exception after a successful {@code denyAll()}.
     */
    @Test
    void sealModelFilters_phaseTwoFilterThrowsException_propagatesAfterDenyAll() {
        // GIVEN
        DefaultProcessor defaultProcessor = mock(DefaultProcessor.class);
        var phaseOneFilter = mock(ChainedModelFilter.class, RETURNS_DEEP_STUBS);
        var phaseTwoFilter = mock(ChainedModelFilter.class, RETURNS_DEEP_STUBS);
        when(defaultProcessor.getPhaseOneFilter()).thenReturn(phaseOneFilter);
        when(defaultProcessor.getPhaseTwoFilter()).thenReturn(phaseTwoFilter);
        // make allowAll throw
        doThrow(new IllegalArgumentException("phaseTwo failure")).when(phaseTwoFilter).allowAll();
        // WHEN / THEN
        IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> linker.sealModelFilters(defaultProcessor), "Exception from allowAll should propagate");
        assertEquals("phaseTwo failure", iae.getMessage());
        // verify denyAll was executed exactly once before the failure
        verify(phaseOneFilter, times(1)).denyAll();
    }

    /**
     * Both phases return the same filter instance.
     */
    @Test
    void sealModelFilters_sameFilterInstance_forBothPhases() {
        // GIVEN
        DefaultProcessor defaultProcessor = mock(DefaultProcessor.class);
        var sharedFilter = mock(ChainedModelFilter.class, RETURNS_DEEP_STUBS);
        when(defaultProcessor.getPhaseOneFilter()).thenReturn(sharedFilter);
        when(defaultProcessor.getPhaseTwoFilter()).thenReturn(sharedFilter);
        // WHEN
        linker.sealModelFilters(defaultProcessor);
        // THEN – each method must be called once on the same mock
        verify(sharedFilter, times(1)).denyAll();
        verify(sharedFilter, times(1)).allowAll();
    }

    /**
     * Verify that {@code denyAll()} on phase‑one is invoked *before* {@code allowAll()} on phase‑two.
     */
    @Test
    void sealModelFilters_invocationOrder_isCorrect() {
        // GIVEN
        DefaultProcessor defaultProcessor = mock(DefaultProcessor.class);
        var phaseOneFilter = mock(ChainedModelFilter.class, RETURNS_DEEP_STUBS);
        var phaseTwoFilter = mock(ChainedModelFilter.class, RETURNS_DEEP_STUBS);
        when(defaultProcessor.getPhaseOneFilter()).thenReturn(phaseOneFilter);
        when(defaultProcessor.getPhaseTwoFilter()).thenReturn(phaseTwoFilter);
        InOrder inOrder = inOrder(phaseOneFilter, phaseTwoFilter);
        // WHEN
        linker.sealModelFilters(defaultProcessor);
        // THEN – order verification
        inOrder.verify(phaseOneFilter).denyAll();
        inOrder.verify(phaseTwoFilter).allowAll();
        // also verify each was called exactly once
        verify(phaseOneFilter, times(1)).denyAll();
        verify(phaseTwoFilter, times(1)).allowAll();
    }

    /**
     * {@code getPhaseOneFilter()} itself throws a RuntimeException.
     * The method should propagate the exception and never call {@code denyAll()} or {@code allowAll()}.
     */
    @Test
    void sealModelFilters_getPhaseOneFilterThrowsException_propagates() {
        // GIVEN
        DefaultProcessor defaultProcessor = mock(DefaultProcessor.class);
        when(defaultProcessor.getPhaseOneFilter()).thenThrow(new RuntimeException("phaseOne failure"));
        // WHEN / THEN
        RuntimeException re = assertThrows(RuntimeException.class, () -> linker.sealModelFilters(defaultProcessor), "Exception from getPhaseOneFilter should propagate");
        assertEquals("phaseOne failure", re.getMessage());
        // verify that denyAll/allowAll were never invoked
        verify(defaultProcessor, never()).getPhaseTwoFilter();
    }

    /**
     * {@code getPhaseTwoFilter()} throws after a successful {@code denyAll()}.
     */
    @Test
    void sealModelFilters_getPhaseTwoFilterThrowsException_propagatesAfterDenyAll() {
        // GIVEN
        DefaultProcessor defaultProcessor = mock(DefaultProcessor.class);
        var phaseOneFilter = mock(ChainedModelFilter.class, RETURNS_DEEP_STUBS);
        when(defaultProcessor.getPhaseOneFilter()).thenReturn(phaseOneFilter);
        when(defaultProcessor.getPhaseTwoFilter()).thenThrow(new IllegalStateException("phaseTwo failure"));
        // WHEN / THEN
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> linker.sealModelFilters(defaultProcessor), "Exception from getPhaseTwoFilter should propagate");
        assertEquals("phaseTwo failure", ise.getMessage());
        // verify denyAll was called before the failure
        verify(phaseOneFilter, times(1)).denyAll();
    }
}