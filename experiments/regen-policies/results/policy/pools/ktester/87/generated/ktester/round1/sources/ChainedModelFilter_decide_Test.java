package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChainedModelFilter_decide_Test {

    private ChainedModelFilter filter;

    @Mock
    private Model // the model passed to decide(...)
    mockModel;

    @Mock
    private ModelFilter // first filter in the chain
    mockFilter1;

    @Mock
    private ModelFilter // second filter in the chain
    mockFilter2;

    @BeforeEach
    void setupBeforeEach() {
        filter = new ChainedModelFilter();
    }

    /**
     * ------------------------------------------------------------
     *  Helper to inject mock filters into the package‑private
     *  `modelFilters` list of ChainedModelFilter.
     *  ------------------------------------------------------------
     */
    private void addFilters(ModelFilter... filters) throws Exception {
        Field field = ChainedModelFilter.class.getDeclaredField("modelFilters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ModelFilter> list = (List<ModelFilter>) field.get(filter);
        list.clear();
        for (ModelFilter f : filters) {
            list.add(f);
        }
    }

    /**
     * Helper to set the internal `modelFilters` field to a given value
     * (including null) via reflection.
     */
    private void setModelFiltersField(Object value) throws Exception {
        Field field = ChainedModelFilter.class.getDeclaredField("modelFilters");
        field.setAccessible(true);
        field.set(filter, value);
    }

    @Test
    void decide_returnsAccept_whenFirstFilterAccepts() throws Exception {
        // GIVEN
        when(mockFilter1.decide(mockModel)).thenReturn(FilterReply.ACCEPT);
        // second filter should never be consulted
        addFilters(mockFilter1, mockFilter2);
        // WHEN
        FilterReply result = filter.decide(mockModel);
        // THEN
        assertEquals(FilterReply.ACCEPT, result);
        verify(mockFilter1, times(1)).decide(mockModel);
        verifyNoInteractions(mockFilter2);
    }

    @Test
    void decide_returnsDeny_whenFirstFilterDenies() throws Exception {
        // GIVEN
        when(mockFilter1.decide(mockModel)).thenReturn(FilterReply.DENY);
        addFilters(mockFilter1, mockFilter2);
        // WHEN
        FilterReply result = filter.decide(mockModel);
        // THEN
        assertEquals(FilterReply.DENY, result);
        verify(mockFilter1, times(1)).decide(mockModel);
        verifyNoInteractions(mockFilter2);
    }

    @Test
    void decide_continuesWhenNeutralAndAcceptsLater() throws Exception {
        // GIVEN
        when(mockFilter1.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockFilter2.decide(mockModel)).thenReturn(FilterReply.ACCEPT);
        addFilters(mockFilter1, mockFilter2);
        // WHEN
        FilterReply result = filter.decide(mockModel);
        // THEN
        assertEquals(FilterReply.ACCEPT, result);
        verify(mockFilter1, times(1)).decide(mockModel);
        verify(mockFilter2, times(1)).decide(mockModel);
    }

    @Test
    void decide_returnsNeutral_whenAllFiltersNeutralOrNoFilters() throws Exception {
        // ---- case 1: empty filter list ----
        // GIVEN
        // (no filters added)
        // WHEN
        FilterReply resultEmpty = filter.decide(mockModel);
        // THEN
        assertEquals(FilterReply.NEUTRAL, resultEmpty);
        // ---- case 2: filters all return NEUTRAL ----
        // GIVEN
        when(mockFilter1.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockFilter2.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        addFilters(mockFilter1, mockFilter2);
        // WHEN
        FilterReply resultNeutral = filter.decide(mockModel);
        // THEN
        assertEquals(FilterReply.NEUTRAL, resultNeutral);
        verify(mockFilter1, times(1)).decide(mockModel);
        verify(mockFilter2, times(1)).decide(mockModel);
    }

    @Test
    void decide_singleFilterAccept_returnsAccept() throws Exception {
        // GIVEN
        when(mockFilter1.decide(mockModel)).thenReturn(FilterReply.ACCEPT);
        addFilters(mockFilter1);
        // WHEN
        FilterReply result = filter.decide(mockModel);
        // THEN
        assertEquals(FilterReply.ACCEPT, result);
        verify(mockFilter1, times(1)).decide(mockModel);
    }

    @Test
    void decide_singleFilterDeny_returnsDeny() throws Exception {
        // GIVEN
        when(mockFilter1.decide(mockModel)).thenReturn(FilterReply.DENY);
        addFilters(mockFilter1);
        // WHEN
        FilterReply result = filter.decide(mockModel);
        // THEN
        assertEquals(FilterReply.DENY, result);
        verify(mockFilter1, times(1)).decide(mockModel);
    }

    @Test
    void decide_singleFilterNeutral_returnsNeutral() throws Exception {
        // GIVEN
        when(mockFilter1.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        addFilters(mockFilter1);
        // WHEN
        FilterReply result = filter.decide(mockModel);
        // THEN
        assertEquals(FilterReply.NEUTRAL, result);
        verify(mockFilter1, times(1)).decide(mockModel);
    }

    @Test
    void decide_multipleFiltersAllNeutral_returnsNeutral() throws Exception {
        // GIVEN
        when(mockFilter1.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockFilter2.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        // third mock created on‑the‑fly
        ModelFilter mockFilter3 = mock(ModelFilter.class);
        when(mockFilter3.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        addFilters(mockFilter1, mockFilter2, mockFilter3);
        // WHEN
        FilterReply result = filter.decide(mockModel);
        // THEN
        assertEquals(FilterReply.NEUTRAL, result);
        verify(mockFilter1).decide(mockModel);
        verify(mockFilter2).decide(mockModel);
        verify(mockFilter3).decide(mockModel);
    }

    @Test
    void decide_multipleFiltersNeutralThenAccept_stopsAfterAccept() throws Exception {
        // GIVEN
        when(mockFilter1.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockFilter2.decide(mockModel)).thenReturn(FilterReply.ACCEPT);
        // third filter should never be called
        ModelFilter mockFilter3 = mock(ModelFilter.class);
        addFilters(mockFilter1, mockFilter2, mockFilter3);
        // WHEN
        FilterReply result = filter.decide(mockModel);
        // THEN
        assertEquals(FilterReply.ACCEPT, result);
        verify(mockFilter1).decide(mockModel);
        verify(mockFilter2).decide(mockModel);
        verifyNoInteractions(mockFilter3);
    }

    @Test
    void decide_multipleFiltersNeutralThenDeny_returnsDeny() throws Exception {
        // GIVEN
        when(mockFilter1.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockFilter2.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        ModelFilter mockFilter3 = mock(ModelFilter.class);
        when(mockFilter3.decide(mockModel)).thenReturn(FilterReply.DENY);
        addFilters(mockFilter1, mockFilter2, mockFilter3);
        // WHEN
        FilterReply result = filter.decide(mockModel);
        // THEN
        assertEquals(FilterReply.DENY, result);
        verify(mockFilter1).decide(mockModel);
        verify(mockFilter2).decide(mockModel);
        verify(mockFilter3).decide(mockModel);
    }

    @Test
    void decide_firstFilterAcceptStopsFurtherProcessing() throws Exception {
        // GIVEN
        when(mockFilter1.decide(mockModel)).thenReturn(FilterReply.ACCEPT);
        // second and third filters must not be invoked
        ModelFilter mockFilter3 = mock(ModelFilter.class);
        addFilters(mockFilter1, mockFilter2, mockFilter3);
        // WHEN
        FilterReply result = filter.decide(mockModel);
        // THEN
        assertEquals(FilterReply.ACCEPT, result);
        verify(mockFilter1).decide(mockModel);
        verifyNoInteractions(mockFilter2, mockFilter3);
    }

    @Test
    void decide_firstFilterDenyStopsFurtherProcessing() throws Exception {
        // GIVEN
        when(mockFilter1.decide(mockModel)).thenReturn(FilterReply.DENY);
        ModelFilter mockFilter3 = mock(ModelFilter.class);
        addFilters(mockFilter1, mockFilter2, mockFilter3);
        // WHEN
        FilterReply result = filter.decide(mockModel);
        // THEN
        assertEquals(FilterReply.DENY, result);
        verify(mockFilter1).decide(mockModel);
        verifyNoInteractions(mockFilter2, mockFilter3);
    }

    @Test
    void decide_nullModelWithNeutralFilters_returnsNeutral() throws Exception {
        // GIVEN
        when(mockFilter1.decide(null)).thenReturn(FilterReply.NEUTRAL);
        when(mockFilter2.decide(null)).thenReturn(FilterReply.NEUTRAL);
        addFilters(mockFilter1, mockFilter2);
        // WHEN
        // pass null model
        FilterReply result = filter.decide(null);
        // THEN
        assertEquals(FilterReply.NEUTRAL, result);
        verify(mockFilter1).decide(null);
        verify(mockFilter2).decide(null);
    }

    @Test
    void decide_nullModelFirstFilterAccept_returnsAccept() throws Exception {
        // GIVEN
        when(mockFilter1.decide(null)).thenReturn(FilterReply.ACCEPT);
        // second filter must not be called
        addFilters(mockFilter1, mockFilter2);
        // WHEN
        FilterReply result = filter.decide(null);
        // THEN
        assertEquals(FilterReply.ACCEPT, result);
        verify(mockFilter1).decide(null);
        verifyNoInteractions(mockFilter2);
    }

    @Test
    void decide_nullFilterInList_throwsNullPointerException() throws Exception {
        // GIVEN: list contains a null entry followed by a valid filter
        addFilters(null, mockFilter1);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> filter.decide(mockModel));
        // No interaction with the second filter because NPE occurs first
        verifyNoInteractions(mockFilter1);
    }

    @Test
    void decide_filterThrowsRuntimeException_propagatesException() throws Exception {
        // GIVEN
        RuntimeException ex = new RuntimeException("Filter failure");
        when(mockFilter1.decide(mockModel)).thenThrow(ex);
        addFilters(mockFilter1, mockFilter2);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> filter.decide(mockModel));
        assertSame(ex, thrown);
        verify(mockFilter1).decide(mockModel);
        verifyNoInteractions(mockFilter2);
    }

    @Test
    void decide_nullModelFiltersList_throwsNullPointerException() throws Exception {
        // GIVEN: set internal list to null via reflection
        setModelFiltersField(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> filter.decide(mockModel));
    }

    @Test
    void decide_filterReturnsNullReply_throwsNullPointerException() throws Exception {
        // GIVEN
        when(mockFilter1.decide(mockModel)).thenReturn(null);
        addFilters(mockFilter1);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> filter.decide(mockModel));
        verify(mockFilter1).decide(mockModel);
    }
}
