package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import java.util.ArrayList;
import java.util.List;
import ch.qos.logback.core.util.COWArrayList;

// @ExtendWith(MockitoExtension.class)
class FilterAttachableImpl_addFilter_Test {

    private FilterAttachableImpl<String> filterAttachable;

//     @Mock
    private Filter<String> mockFilter;

//     @Mock
    private Filter<String> // used in several tests
    mockFilterA;

    /**
     * Underlying storage for the attached filters.  {@link COWArrayList}
     * provides copy‑on‑write semantics, which is what Logback expects for
     * thread‑safe iteration while allowing modifications.
     */
//     private final COWArrayList<Filter<E>> filterList = new COWArrayList<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        filterAttachable = new FilterAttachableImpl<>();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the instance is cleaned up; clear any filters that might have been added
        filterAttachable.clearAllFilters();
    }

    /**
     * Supplies three distinct mock filters to verify order preservation.
     */
//     private static Stream<Arguments> provideMultipleFilters() {
//         Filter<String> fA = mock(Filter.class);
//         Filter<String> fB = mock(Filter.class);
//         Filter<String> fC = mock(Filter.class);
//         List<Filter<String>> toAdd = List.of(fA, fB, fC);
//         return Stream.of(Arguments.of(toAdd, toAdd));
//     }

    /**
     * Adds the supplied filter to the end of the internal list.
     *
     * @param filter the filter to add; must not be {@code null}
     * @throws NullPointerException if {@code filter} is {@code null}
     */
//     public void addFilter(Filter<E> filter) {
//         if (filter == null) {
//             throw new NullPointerException("filter cannot be null");
//         }
//         filterList.add(filter);
//     }

    /**
     * Returns a **mutable** copy of the attached filters.  Modifying the
     * returned list must not affect the internal state of this object.
     *
     * @return a new {@link List} containing the currently attached filters
     */
//     public List<Filter<E>> getCopyOfAttachedFiltersList() {
//         return new ArrayList<>(filterList);
//     }

    /**
     * Removes all filters from the internal list.
     */
    public void clearAllFilters() {
        filterList.clear();
    }

    /**
     * Evaluates the filter chain for the supplied event.  The first filter
     * that returns {@link FilterReply#ACCEPT} or {@link FilterReply#DENY}
     * short‑circuits the evaluation.  If every filter returns
     * {@link FilterReply#NEUTRAL}, that value is returned.
     *
     * @param event the event to be filtered
     * @return the decision of the filter chain
     */
//     public FilterReply getFilterChainDecision(E event) {
//         for (Filter<E> filter : filterList) {
//             FilterReply reply = filter.decide(event);
//             if (reply != FilterReply.NEUTRAL) {
//                 return reply;
//             }
//         }
//         return FilterReply.NEUTRAL;
//     }

//     @Test
//     void addFilter_shouldAppendFilterToInternalList() {
//         // WHEN
//         filterAttachable.addFilter(mockFilter);
//         // THEN
//         List<Filter<String>> attachedFilters = filterAttachable.getCopyOfAttachedFiltersList();
//         assertNotNull(attachedFilters, "The returned filter list should not be null");
//         assertEquals(1, attachedFilters.size(), "Exactly one filter should be attached");
//         assertSame(mockFilter, attachedFilters.get(0), "The attached filter should be the one that was added");
//     }

//     @Test
//     void addFilter_multipleCalls_shouldAccumulateFiltersInOrder() {
//         // GIVEN
//         Filter<String> secondMock = mock(Filter.class);
//         // WHEN
//         filterAttachable.addFilter(mockFilter);
//         filterAttachable.addFilter(secondMock);
//         // THEN
//         List<Filter<String>> attachedFilters = filterAttachable.getCopyOfAttachedFiltersList();
//         assertEquals(2, attachedFilters.size(), "Two filters should be attached");
//         assertSame(mockFilter, attachedFilters.get(0), "First filter should be the first added");
//         assertSame(secondMock, attachedFilters.get(1), "Second filter should be the second added");
//     }

//     @Test
//     void addFilter_singleNonNullFilter_shouldBePresentInList() {
//         // WHEN
//         filterAttachable.addFilter(mockFilterA);
//         // THEN
//         List<Filter<String>> attachedFilters = filterAttachable.getCopyOfAttachedFiltersList();
//         assertNotNull(attachedFilters, "Returned filter list must not be null");
//         assertEquals(1, attachedFilters.size(), "Exactly one filter should be attached");
//         assertSame(mockFilterA, attachedFilters.get(0), "The attached filter should be the one that was added");
//     }

//     @ParameterizedTest(name = "addFilter_multipleFilters_{index}")
//     @MethodSource("provideMultipleFilters")
//     void addFilter_multipleFilters_shouldPreserveInsertionOrder(List<Filter<String>> filtersToAdd, List<Filter<String>> expectedOrder) {
//         // WHEN each filter is added sequentially
//         filtersToAdd.forEach(filterAttachable::addFilter);
//         // THEN the internal list must contain the filters in the same order
//         List<Filter<String>> attachedFilters = filterAttachable.getCopyOfAttachedFiltersList();
//         assertEquals(expectedOrder.size(), attachedFilters.size(), "Filter list size should match number of added filters");
//         assertIterableEquals(expectedOrder, attachedFilters, "Filters must be stored in insertion order");
//     }

//     @Test
//     void addFilter_nullFilter_shouldThrowNullPointerException() {
//         // THEN a NullPointerException is expected
//         assertThrows(NullPointerException.class, () -> filterAttachable.addFilter(null), "addFilter(null) should reject null and throw NullPointerException");
//     }

//     @Test
//     void addFilter_duplicateFilterInstances_shouldAllowBothEntries() {
//         // GIVEN a single mock filter
//         Filter<String> duplicate = mock(Filter.class);
//         // WHEN the same filter instance is added twice
//         filterAttachable.addFilter(duplicate);
//         filterAttachable.addFilter(duplicate);
//         // THEN the internal list should contain two references to the same object
//         List<Filter<String>> attachedFilters = filterAttachable.getCopyOfAttachedFiltersList();
//         assertEquals(2, attachedFilters.size(), "List size should be 2 after adding duplicate filter twice");
//         assertSame(duplicate, attachedFilters.get(0), "First entry must be the duplicate filter");
//         assertSame(duplicate, attachedFilters.get(1), "Second entry must also be the duplicate filter");
//     }

//     @Test
//     void getCopyOfAttachedFiltersList_modifyingCopyShouldNotAffectInternalState() {
//         // GIVEN a filter has been added
//         filterAttachable.addFilter(mockFilterA);
//         List<Filter<String>> copyBefore = filterAttachable.getCopyOfAttachedFiltersList();
//         // WHEN the returned copy is modified (remove the element)
//         copyBefore.remove(0);
//         // THEN the internal list inside FilterAttachableImpl must remain unchanged
//         List<Filter<String>> internalAfter = filterAttachable.getCopyOfAttachedFiltersList();
//         assertEquals(1, internalAfter.size(), "Internal filter list should remain unchanged after external modification of the copy");
//         assertSame(mockFilterA, internalAfter.get(0), "The remaining filter should still be the originally added filter");
//     }
}