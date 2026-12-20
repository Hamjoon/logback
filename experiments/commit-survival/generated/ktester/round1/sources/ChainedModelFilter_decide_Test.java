package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import java.util.ConcurrentModificationException;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ChainedModelFilter_decide_Test {

    private ChainedModelFilter chainedModelFilter;

    @Mock
    private Model // the Model passed to decide(...)
    mockModel;

    @Mock
    private ModelFilter // first filter in the chain
    mockFilter1;

    @Mock
    private ModelFilter // second filter in the chain
    mockFilter2;

    @Mock
    private ModelFilter // third filter in the chain
    mockFilter3;

    @Mock
    private ModelFilter // fourth filter in the chain
    mockFilter4;

    /**
     * Helper holder for the parameterised test.
     */
    private static class ArgumentsHolder {

        final List<FilterReply> replies;

        final FilterReply expected;

        final String description;

        ArgumentsHolder(List<FilterReply> replies, FilterReply expected, String description) {
            this.replies = replies;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the object under test before each test method.
        chainedModelFilter = new ChainedModelFilter();
        // Ensure the internal list is empty before we start adding mocks.
        chainedModelFilter.modelFilters.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the list to avoid cross‑test contamination.
        chainedModelFilter.modelFilters.clear();
    }

    /**
     * Supplies a stream of test data where each element contains:
     * - a list of FilterReply values that the mock filters should return,
     * - the expected final decision,
     * - a description for readability.
     */
    private static Stream<ArgumentsHolder> decideDecisionProvider() {
        return Stream.of(// branch coverage cases
        new ArgumentsHolder(List.of(FilterReply.ACCEPT), FilterReply.ACCEPT, "Single filter returns ACCEPT"), new ArgumentsHolder(List.of(FilterReply.DENY), FilterReply.DENY, "Single filter returns DENY"), new ArgumentsHolder(List.of(FilterReply.NEUTRAL), FilterReply.NEUTRAL, "Single filter returns NEUTRAL"), new ArgumentsHolder(List.of(FilterReply.NEUTRAL, FilterReply.ACCEPT), FilterReply.ACCEPT, "First NEUTRAL then ACCEPT"), new ArgumentsHolder(List.of(FilterReply.NEUTRAL, FilterReply.DENY), FilterReply.DENY, "First NEUTRAL then DENY"), new ArgumentsHolder(List.of(FilterReply.ACCEPT, FilterReply.DENY), FilterReply.ACCEPT, "First ACCEPT, later DENY ignored"), new ArgumentsHolder(List.of(FilterReply.NEUTRAL, FilterReply.NEUTRAL, FilterReply.NEUTRAL), FilterReply.NEUTRAL, "All three NEUTRAL"), // extended coverage cases
        new ArgumentsHolder(List.of(FilterReply.NEUTRAL, FilterReply.NEUTRAL, FilterReply.ACCEPT), FilterReply.ACCEPT, "Two NEUTRAL then ACCEPT"), new ArgumentsHolder(List.of(FilterReply.NEUTRAL, FilterReply.NEUTRAL, FilterReply.DENY), FilterReply.DENY, "Two NEUTRAL then DENY"), new ArgumentsHolder(List.of(FilterReply.ACCEPT, FilterReply.DENY, FilterReply.NEUTRAL), FilterReply.ACCEPT, "First ACCEPT, later filters ignored"), new ArgumentsHolder(List.of(FilterReply.DENY, FilterReply.ACCEPT, FilterReply.NEUTRAL), FilterReply.DENY, "First DENY, later filters ignored"), new ArgumentsHolder(List.of(FilterReply.NEUTRAL, FilterReply.NEUTRAL, FilterReply.NEUTRAL, FilterReply.ACCEPT), FilterReply.ACCEPT, "Three NEUTRAL then ACCEPT"), new ArgumentsHolder(List.of(FilterReply.NEUTRAL, FilterReply.NEUTRAL, FilterReply.NEUTRAL, FilterReply.DENY), FilterReply.DENY, "Three NEUTRAL then DENY"));
    }

    @Test
    void decide_returnsAcceptWhenFirstFilterAccepts() {
        // GIVEN
        when(mockFilter1.decide(mockModel)).thenReturn(FilterReply.ACCEPT);
        // Add the mock filter to the chain.
        chainedModelFilter.modelFilters.add(mockFilter1);
        // (Add a second filter to verify it is NOT invoked.)
        chainedModelFilter.modelFilters.add(mockFilter2);
        // WHEN
        FilterReply result = chainedModelFilter.decide(mockModel);
        // THEN
        assertEquals(FilterReply.ACCEPT, result);
        // Verify that the first filter was called exactly once.
        verify(mockFilter1, times(1)).decide(mockModel);
        // Verify that the second filter was never called.
        verifyNoInteractions(mockFilter2);
    }

    @Test
    void decide_returnsDenyWhenFirstFilterDenies() {
        // GIVEN
        when(mockFilter1.decide(mockModel)).thenReturn(FilterReply.DENY);
        chainedModelFilter.modelFilters.add(mockFilter1);
        chainedModelFilter.modelFilters.add(mockFilter2);
        // WHEN
        FilterReply result = chainedModelFilter.decide(mockModel);
        // THEN
        assertEquals(FilterReply.DENY, result);
        verify(mockFilter1, times(1)).decide(mockModel);
        verifyNoInteractions(mockFilter2);
    }

    @Test
    void decide_ignoresNeutralAndReturnsFirstNonNeutral() {
        // GIVEN
        when(mockFilter1.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockFilter2.decide(mockModel)).thenReturn(FilterReply.ACCEPT);
        // should not be reached
        when(mockFilter3.decide(mockModel)).thenReturn(FilterReply.DENY);
        chainedModelFilter.modelFilters.add(mockFilter1);
        chainedModelFilter.modelFilters.add(mockFilter2);
        chainedModelFilter.modelFilters.add(mockFilter3);
        // WHEN
        FilterReply result = chainedModelFilter.decide(mockModel);
        // THEN
        assertEquals(FilterReply.ACCEPT, result);
        verify(mockFilter1, times(1)).decide(mockModel);
        verify(mockFilter2, times(1)).decide(mockModel);
        verifyNoInteractions(mockFilter3);
    }

    @Test
    void decide_returnsNeutralWhenAllFiltersNeutral() {
        // GIVEN
        when(mockFilter1.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        when(mockFilter2.decide(mockModel)).thenReturn(FilterReply.NEUTRAL);
        chainedModelFilter.modelFilters.add(mockFilter1);
        chainedModelFilter.modelFilters.add(mockFilter2);
        // WHEN
        FilterReply result = chainedModelFilter.decide(mockModel);
        // THEN
        assertEquals(FilterReply.NEUTRAL, result);
        verify(mockFilter1, times(1)).decide(mockModel);
        verify(mockFilter2, times(1)).decide(mockModel);
    }

    @Test
    void decide_returnsNeutralWhenNoFiltersConfigured() {
        // GIVEN
        // No filters added to the chain.
        // WHEN
        FilterReply result = chainedModelFilter.decide(mockModel);
        // THEN
        assertEquals(FilterReply.NEUTRAL, result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("decideDecisionProvider")
    void decide_parameterisedTests(ArgumentsHolder holder) {
        // GIVEN – create as many mock filters as we have replies
        List<ModelFilter> mocks = new ArrayList<>();
        for (int i = 0; i < holder.replies.size(); i++) {
            ModelFilter mock = mock(ModelFilter.class);
            when(mock.decide(mockModel)).thenReturn(holder.replies.get(i));
            mocks.add(mock);
            chainedModelFilter.modelFilters.add(mock);
        }
        // WHEN
        FilterReply result = chainedModelFilter.decide(mockModel);
        // THEN
        assertEquals(holder.expected, result, holder.description);
        // Verify that filters after a non‑neutral reply were never invoked.
        boolean stop = false;
        for (int i = 0; i < mocks.size(); i++) {
            ModelFilter mock = mocks.get(i);
            if (!stop) {
                verify(mock, times(1)).decide(mockModel);
                if (holder.replies.get(i) != FilterReply.NEUTRAL) {
                    // subsequent mocks must be untouched
                    stop = true;
                }
            } else {
                verifyNoInteractions(mock);
            }
        }
    }

    @Test
    void decide_propagatesNullPointerExceptionFromFilter_whenModelIsNull() {
        // GIVEN
        when(mockFilter1.decide(null)).thenThrow(new NullPointerException("model is null"));
        chainedModelFilter.modelFilters.add(mockFilter1);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> chainedModelFilter.decide(null), "NullPointerException should propagate when a filter dereferences a null model");
        verify(mockFilter1, times(1)).decide(null);
    }

    @Test
    void decide_propagatesNullPointerException_whenFilterInChainIsNull() {
        // GIVEN
        // deliberately insert a null entry
        chainedModelFilter.modelFilters.add(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> chainedModelFilter.decide(mockModel), "Iterating over a null filter entry should throw NullPointerException");
    }

    @Test
    void decide_propagatesIllegalArgumentException_fromFilter() {
        // GIVEN
        when(mockFilter1.decide(mockModel)).thenThrow(new IllegalArgumentException("bad argument"));
        chainedModelFilter.modelFilters.add(mockFilter1);
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> chainedModelFilter.decide(mockModel));
        assertEquals("bad argument", ex.getMessage());
        verify(mockFilter1, times(1)).decide(mockModel);
    }

    @Test
    void decide_throwsConcurrentModificationException_whenFilterModifiesChain() {
        // GIVEN
        // The filter will add another filter to the list while decide() is executing.
        doAnswer(invocation -> {
            // Mutate the list during iteration.
            chainedModelFilter.modelFilters.add(mockFilter2);
            return FilterReply.NEUTRAL;
        }).when(mockFilter1).decide(mockModel);
        chainedModelFilter.modelFilters.add(mockFilter1);
        // The second filter is added later by the first filter, but we also keep a reference
        // to it so that Mockito can verify it was never called.
        // (mockFilter2 is already a @Mock field.)
        // WHEN / THEN
        assertThrows(ConcurrentModificationException.class, () -> chainedModelFilter.decide(mockModel), "Modifying the filter list during iteration should trigger ConcurrentModificationException");
        // Verify that the first filter was indeed invoked.
        verify(mockFilter1, times(1)).decide(mockModel);
        // The second filter should never be invoked because the iteration aborts.
        verifyNoInteractions(mockFilter2);
    }
}
