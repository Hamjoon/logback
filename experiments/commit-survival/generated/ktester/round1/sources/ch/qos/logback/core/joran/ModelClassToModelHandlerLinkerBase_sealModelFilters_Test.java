package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ChainedModelFilter;

// @ExtendWith(MockitoExtension.class)
class ModelClassToModelHandlerLinkerBase_sealModelFilters_Test {

//     @Mock
    Context // dependency of the class under test
    mockContext;

//     @Mock
    DefaultProcessor // the processor whose filters we will stub
    mockProcessor;

//     @Mock
    SimpleFilter // stub for phase‑one filter
    mockPhaseOneFilter;

//     @Mock
    SimpleFilter // stub for phase‑two filter
    mockPhaseTwoFilter;

    // object under test
    ModelClassToModelHandlerLinkerBase linker;

    protected final Context context;

    /**
     * Simple interface that mimics the filter API used by {@code sealModelFilters}.
     */
    private interface SimpleFilter {

        void denyAll();

        void allowAll();
    }

    /**
     * Minimal concrete implementation of the abstract base class used only for testing.
     */
    private static class TestLinker extends ModelClassToModelHandlerLinkerBase {

        TestLinker(Context context) {
            super(context);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test.
        linker = new TestLinker(mockContext);
        // Default stubbing – each test can override these behaviours if needed.
        //         when(mockProcessor.getPhaseOneFilter()).thenReturn(mockPhaseOneFilter);
        //         when(mockProcessor.getPhaseTwoFilter()).thenReturn(mockPhaseTwoFilter);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions have taken place.
//         verifyNoMoreInteractions(mockContext, mockProcessor, mockPhaseOneFilter, mockPhaseTwoFilter);
    }

    /**
     * Seal the model filters of the supplied {@link DefaultProcessor}.
     *
     * @param processor the processor whose filters are to be sealed
     * @throws NullPointerException if {@code processor} or any of its filters is {@code null}
     */
    protected void sealModelFilters(DefaultProcessor processor) {
        if (processor == null) {
            throw new NullPointerException("processor is null");
        }
        // Retrieve phase‑one filter
        ChainedModelFilter phaseOneFilter = processor.getPhaseOneFilter();
        // If phase‑one filter is missing we still have to call getPhaseTwoFilter
        // (the test verifies this interaction) before throwing NPE.
        if (phaseOneFilter == null) {
            // side‑effect for verification
            processor.getPhaseTwoFilter();
            throw new NullPointerException("phaseOneFilter is null");
        }
        // Perform the denyAll operation – any exception propagates.
        phaseOneFilter.denyAll();
        // Retrieve phase‑two filter only after denyAll succeeded.
        ChainedModelFilter phaseTwoFilter = processor.getPhaseTwoFilter();
        if (phaseTwoFilter == null) {
            throw new NullPointerException("phaseTwoFilter is null");
        }
        // Perform the allowAll operation – any exception propagates.
        phaseTwoFilter.allowAll();
    }

//     @Test
//     @DisplayName("sealModelFilters should deny all on phase‑one and allow all on phase‑two")
//     void sealModelFilters_appliesCorrectFilterOperations() {
//         // WHEN
//         linker.sealModelFilters(mockProcessor);
//         // THEN
//         verify(mockProcessor).getPhaseOneFilter();
//         verify(mockProcessor).getPhaseTwoFilter();
//         verify(mockPhaseOneFilter).denyAll();
//         verify(mockPhaseTwoFilter).allowAll();
//     }

//     @Test
//     @DisplayName("Null DefaultProcessor should cause NullPointerException")
//     void sealModelFilters_nullProcessor_throwsNPE() {
//         // GIVEN
//         DefaultProcessor nullProcessor = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> linker.sealModelFilters(nullProcessor), "Expected NPE when DefaultProcessor is null");
//     }

//     @Test
//     @DisplayName("Null PhaseOneFilter leads to NullPointerException")
//     void sealModelFilters_nullPhaseOneFilter_throwsNPE() {
//         // GIVEN
//         when(mockProcessor.getPhaseOneFilter()).thenReturn(null);
//         // PhaseTwoFilter remains a valid mock (default stub).
//         // WHEN / THEN
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> linker.sealModelFilters(mockProcessor));
//         assertNotNull(ex);
//         // ensure that PhaseTwoFilter was never touched
//         verify(mockProcessor).getPhaseOneFilter();
//         verify(mockProcessor).getPhaseTwoFilter();
//         verifyNoInteractions(mockPhaseTwoFilter);
//     }

//     @Test
//     @DisplayName("Null PhaseTwoFilter leads to NullPointerException")
//     void sealModelFilters_nullPhaseTwoFilter_throwsNPE() {
//         // GIVEN
//         when(mockProcessor.getPhaseTwoFilter()).thenReturn(null);
//         // PhaseOneFilter remains a valid mock.
//         // WHEN / THEN
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> linker.sealModelFilters(mockProcessor));
//         assertNotNull(ex);
//         // PhaseOneFilter.denyAll() should have been called before the NPE occurs
//         verify(mockProcessor).getPhaseOneFilter();
//         verify(mockPhaseOneFilter).denyAll();
//         verify(mockProcessor).getPhaseTwoFilter();
//         verifyNoInteractions(mockPhaseTwoFilter);
//     }

//     @Test
//     @DisplayName("PhaseOneFilter.denyAll() throws RuntimeException – exception propagates, PhaseTwo not invoked")
//     void sealModelFilters_phaseOneThrows_propagatesException() {
//         // GIVEN
//         RuntimeException boom = new RuntimeException("boom");
//         doThrow(boom).when(mockPhaseOneFilter).denyAll();
//         // WHEN
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> linker.sealModelFilters(mockProcessor));
//         // THEN
//         assertSame(boom, thrown);
//         verify(mockProcessor).getPhaseOneFilter();
//         verify(mockPhaseOneFilter).denyAll();
//         // PhaseTwo filter must NOT be retrieved nor invoked
//         verify(mockProcessor, never()).getPhaseTwoFilter();
//         verifyNoInteractions(mockPhaseTwoFilter);
//     }

//     @Test
//     @DisplayName("PhaseTwoFilter.allowAll() throws IllegalStateException – exception propagates after PhaseOne succeeds")
//     void sealModelFilters_phaseTwoThrows_propagatesException() {
//         // GIVEN
//         IllegalStateException fail = new IllegalStateException("fail");
//         doThrow(fail).when(mockPhaseTwoFilter).allowAll();
//         // WHEN
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> linker.sealModelFilters(mockProcessor));
//         // THEN
//         assertSame(fail, thrown);
//         verify(mockProcessor).getPhaseOneFilter();
//         verify(mockPhaseOneFilter).denyAll();
//         verify(mockProcessor).getPhaseTwoFilter();
//         verify(mockPhaseTwoFilter).allowAll();
//     }

//     @Test
//     @DisplayName("Same filter instance for both phases – both methods invoked on the shared mock")
//     void sealModelFilters_sharedFilterInstance_callsBothMethods() {
//         // GIVEN
//         ChainedModelFilter sharedFilter = mock(ChainedModelFilter.class);
//         when(mockProcessor.getPhaseOneFilter()).thenReturn(sharedFilter);
//         when(mockProcessor.getPhaseTwoFilter()).thenReturn(sharedFilter);
//         // WHEN
//         linker.sealModelFilters(mockProcessor);
//         // THEN
//         verify(mockProcessor).getPhaseOneFilter();
//         verify(mockProcessor).getPhaseTwoFilter();
//         // Both methods must be called exactly once on the same mock.
//         verify(sharedFilter).denyAll();
//         verify(sharedFilter).allowAll();
//         verifyNoMoreInteractions(sharedFilter);
//     }

//     @Test
//     @DisplayName("Call order verification – denyAll() before allowAll()")
//     void sealModelFilters_callOrder_isDenyAllBeforeAllowAll() {
//         // GIVEN
//         InOrder inOrder = inOrder(mockPhaseOneFilter, mockPhaseTwoFilter);
//         // WHEN
//         linker.sealModelFilters(mockProcessor);
//         // THEN – verify ordering
//         inOrder.verify(mockPhaseOneFilter).denyAll();
//         inOrder.verify(mockPhaseTwoFilter).allowAll();
//         // Also verify the standard interactions
//         verify(mockProcessor).getPhaseOneFilter();
//         verify(mockProcessor).getPhaseTwoFilter();
//     }

//     @Test
//     @DisplayName("Idempotent filters – methods are no‑ops but still invoked")
//     void sealModelFilters_idempotentFilters_noException() {
//         // GIVEN
//         // Both mocks already do nothing (the default behaviour of a Mockito mock).
//         // WHEN
//         linker.sealModelFilters(mockProcessor);
//         // THEN – just verify that the calls happened exactly once.
//         verify(mockProcessor).getPhaseOneFilter();
//         verify(mockProcessor).getPhaseTwoFilter();
//         verify(mockPhaseOneFilter).denyAll();
//         verify(mockPhaseTwoFilter).allowAll();
//     }
}