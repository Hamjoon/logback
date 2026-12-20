package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
// <-- allow unused stubbings in this test class
@MockitoSettings(strictness = Strictness.LENIENT)
class ChainedModelFilter_decide_Test {

    private ChainedModelFilter chainedModelFilter;

    @Mock
    private ModelFilter filterOne;

    @Mock
    private ModelFilter filterTwo;

    @Mock
    private Model model;

    /**
     * Helper dummy model used when a concrete instance is required.
     */
    private static class DummyModel extends Model {
        // No behaviour needed for these tests
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        chainedModelFilter = new ChainedModelFilter();
        // Ensure the internal list is empty before we start adding mocks
        chainedModelFilter.modelFilters.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid cross‑test contamination
        chainedModelFilter = null;
    }

    /**
     * Creates a mock that returns {@link FilterReply#NEUTRAL}.
     */
    private ModelFilter neutralMock() {
        ModelFilter m = mock(ModelFilter.class);
        when(m.decide(any())).thenReturn(FilterReply.NEUTRAL);
        return m;
    }

    /**
     * Creates a mock that returns {@link FilterReply#ACCEPT}.
     */
    private ModelFilter acceptMock() {
        ModelFilter m = mock(ModelFilter.class);
        when(m.decide(any())).thenReturn(FilterReply.ACCEPT);
        return m;
    }

    /**
     * Creates a mock that returns {@link FilterReply#DENY}.
     */
    private ModelFilter denyMock() {
        ModelFilter m = mock(ModelFilter.class);
        when(m.decide(any())).thenReturn(FilterReply.DENY);
        return m;
    }

    @Test
    void decide_returnsAcceptWhenFirstFilterAccepts() {
        // given
        when(filterOne.decide(model)).thenReturn(FilterReply.ACCEPT);
        chainedModelFilter.modelFilters.add(filterOne);
        // when
        FilterReply result = chainedModelFilter.decide(model);
        // then
        assertEquals(FilterReply.ACCEPT, result);
        // verify that subsequent filters are not consulted
        verify(filterOne, times(1)).decide(model);
    }

    @Test
    void decide_returnsDenyWhenFirstFilterDenies() {
        // given
        when(filterOne.decide(model)).thenReturn(FilterReply.DENY);
        chainedModelFilter.modelFilters.add(filterOne);
        // when
        FilterReply result = chainedModelFilter.decide(model);
        // then
        assertEquals(FilterReply.DENY, result);
        verify(filterOne, times(1)).decide(model);
    }

    @Test
    void decide_returnsAcceptWhenFirstNeutralSecondAccepts() {
        // given
        when(filterOne.decide(model)).thenReturn(FilterReply.NEUTRAL);
        when(filterTwo.decide(model)).thenReturn(FilterReply.ACCEPT);
        chainedModelFilter.modelFilters.add(filterOne);
        chainedModelFilter.modelFilters.add(filterTwo);
        // when
        FilterReply result = chainedModelFilter.decide(model);
        // then
        assertEquals(FilterReply.ACCEPT, result);
        verify(filterOne, times(1)).decide(model);
        verify(filterTwo, times(1)).decide(model);
    }

    @Test
    void decide_returnsDenyWhenFirstNeutralSecondDenies() {
        // given
        when(filterOne.decide(model)).thenReturn(FilterReply.NEUTRAL);
        when(filterTwo.decide(model)).thenReturn(FilterReply.DENY);
        chainedModelFilter.modelFilters.add(filterOne);
        chainedModelFilter.modelFilters.add(filterTwo);
        // when
        FilterReply result = chainedModelFilter.decide(model);
        // then
        assertEquals(FilterReply.DENY, result);
        verify(filterOne, times(1)).decide(model);
        verify(filterTwo, times(1)).decide(model);
    }

    @Test
    void decide_returnsNeutralWhenAllFiltersNeutral() {
        // given
        when(filterOne.decide(model)).thenReturn(FilterReply.NEUTRAL);
        when(filterTwo.decide(model)).thenReturn(FilterReply.NEUTRAL);
        chainedModelFilter.modelFilters.add(filterOne);
        chainedModelFilter.modelFilters.add(filterTwo);
        // when
        FilterReply result = chainedModelFilter.decide(model);
        // then
        assertEquals(FilterReply.NEUTRAL, result);
        verify(filterOne, times(1)).decide(model);
        verify(filterTwo, times(1)).decide(model);
    }

    @Test
    void decide_returnsNeutralWhenNoFiltersRegistered() {
        // given: no filters added to the chain
        // when
        FilterReply result = chainedModelFilter.decide(model);
        // then
        assertEquals(FilterReply.NEUTRAL, result);
    }

    @Test
    void decide_nullModelWithEmptyFilterList_returnsNeutral() {
        // No filters added, model is null
        FilterReply result = chainedModelFilter.decide(null);
        assertEquals(FilterReply.NEUTRAL, result);
    }

    @Test
    void decide_nullModelWithAcceptingFilter_returnsAccept() {
        ModelFilter accepting = acceptMock();
        chainedModelFilter.modelFilters.add(accepting);
        FilterReply result = chainedModelFilter.decide(null);
        assertEquals(FilterReply.ACCEPT, result);
        verify(accepting, times(1)).decide(null);
    }

    @Test
    void decide_nullModelWithDenyingFilter_returnsDeny() {
        ModelFilter denying = denyMock();
        chainedModelFilter.modelFilters.add(denying);
        FilterReply result = chainedModelFilter.decide(null);
        assertEquals(FilterReply.DENY, result);
        verify(denying, times(1)).decide(null);
    }

    @Test
    void decide_filterListContainsNull_throwsNullPointerException() {
        chainedModelFilter.modelFilters.add(null);
        // The loop will attempt to call decide() on the null entry -> NPE
        assertThrows(NullPointerException.class, () -> chainedModelFilter.decide(new DummyModel()));
    }

    @Test
    void decide_filterThrowsUncheckedException_propagatesRuntimeException() {
        ModelFilter throwing = mock(ModelFilter.class);
        when(throwing.decide(any())).thenThrow(new RuntimeException("boom"));
        chainedModelFilter.modelFilters.add(throwing);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> chainedModelFilter.decide(new DummyModel()));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void decide_filterThrowsError_propagatesError() {
        ModelFilter errorThrowing = mock(ModelFilter.class);
        when(errorThrowing.decide(any())).thenThrow(new AssertionError("assert error"));
        chainedModelFilter.modelFilters.add(errorThrowing);
        AssertionError err = assertThrows(AssertionError.class, () -> chainedModelFilter.decide(new DummyModel()));
        assertEquals("assert error", err.getMessage());
    }

    @Test
    void decide_threeFilters_neutralNeutralAccept_returnsAccept() {
        ModelFilter f1 = neutralMock();
        ModelFilter f2 = neutralMock();
        ModelFilter f3 = acceptMock();
        chainedModelFilter.modelFilters.add(f1);
        chainedModelFilter.modelFilters.add(f2);
        chainedModelFilter.modelFilters.add(f3);
        FilterReply result = chainedModelFilter.decide(new DummyModel());
        assertEquals(FilterReply.ACCEPT, result);
        verify(f1, times(1)).decide(any());
        verify(f2, times(1)).decide(any());
        verify(f3, times(1)).decide(any());
    }

    @Test
    void decide_threeFilters_neutralAcceptDeny_stopsAfterAccept() {
        ModelFilter f1 = neutralMock();
        ModelFilter f2 = acceptMock();
        // should never be invoked
        ModelFilter f3 = denyMock();
        chainedModelFilter.modelFilters.add(f1);
        chainedModelFilter.modelFilters.add(f2);
        chainedModelFilter.modelFilters.add(f3);
        FilterReply result = chainedModelFilter.decide(new DummyModel());
        assertEquals(FilterReply.ACCEPT, result);
        verify(f1, times(1)).decide(any());
        verify(f2, times(1)).decide(any());
        verifyNoInteractions(f3);
    }

    @Test
    void decide_threeFilters_denyAcceptNeutral_stopsAfterDeny() {
        ModelFilter f1 = denyMock();
        // should never be invoked
        ModelFilter f2 = acceptMock();
        // should never be invoked
        ModelFilter f3 = neutralMock();
        chainedModelFilter.modelFilters.add(f1);
        chainedModelFilter.modelFilters.add(f2);
        chainedModelFilter.modelFilters.add(f3);
        FilterReply result = chainedModelFilter.decide(new DummyModel());
        assertEquals(FilterReply.DENY, result);
        verify(f1, times(1)).decide(any());
        verifyNoInteractions(f2, f3);
    }

    @Test
    void decide_largeNumberOfNeutralFilters_returnsNeutral() {
        List<ModelFilter> neutrals = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            ModelFilter n = neutralMock();
            neutrals.add(n);
            chainedModelFilter.modelFilters.add(n);
        }
        FilterReply result = chainedModelFilter.decide(new DummyModel());
        assertEquals(FilterReply.NEUTRAL, result);
        neutrals.forEach(n -> verify(n, times(1)).decide(any()));
    }

    @Test
    void decide_earlyTermination_acceptBeforeLaterDeny_noLaterInvocation() {
        ModelFilter accepting = acceptMock();
        // this filter must not be called – we create it without any stubbing
        ModelFilter denying = mock(ModelFilter.class);
        chainedModelFilter.modelFilters.add(accepting);
        chainedModelFilter.modelFilters.add(denying);
        FilterReply result = chainedModelFilter.decide(new DummyModel());
        assertEquals(FilterReply.ACCEPT, result);
        verify(accepting, times(1)).decide(any());
        verifyNoInteractions(denying);
    }

    @Test
    void decide_earlyTermination_denyBeforeLaterAccept_noLaterInvocation() {
        ModelFilter denying = denyMock();
        // this filter must not be called – we create it without any stubbing
        ModelFilter accepting = mock(ModelFilter.class);
        chainedModelFilter.modelFilters.add(denying);
        chainedModelFilter.modelFilters.add(accepting);
        FilterReply result = chainedModelFilter.decide(new DummyModel());
        assertEquals(FilterReply.DENY, result);
        verify(denying, times(1)).decide(any());
        verifyNoInteractions(accepting);
    }

    @Test
    void decide_verificationLaterFiltersNotInvokedAfterAccept() {
        ModelFilter accepting = acceptMock();
        ModelFilter spyFilter = mock(ModelFilter.class);
        chainedModelFilter.modelFilters.add(accepting);
        chainedModelFilter.modelFilters.add(spyFilter);
        FilterReply result = chainedModelFilter.decide(new DummyModel());
        assertEquals(FilterReply.ACCEPT, result);
        verify(accepting, times(1)).decide(any());
        verifyNoInteractions(spyFilter);
    }

    @Test
    void decide_nullFilterListReference_throwsNullPointerException() {
        // Directly set the internal list to null
        chainedModelFilter.modelFilters = null;
        assertThrows(NullPointerException.class, () -> chainedModelFilter.decide(new DummyModel()));
    }

    @Test
    void decide_filterReturnsNullReply_throwsNullPointerException() {
        ModelFilter nullReturning = mock(ModelFilter.class);
        when(nullReturning.decide(any())).thenReturn(null);
        chainedModelFilter.modelFilters.add(nullReturning);
        assertThrows(NullPointerException.class, () -> chainedModelFilter.decide(new DummyModel()));
    }
}
