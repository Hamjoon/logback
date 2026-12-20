package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class FilterAttachableImpl_getCopyOfAttachedFiltersList_Test {

    /**
     * Instance under test
     */
    private FilterAttachableImpl<String> attachable;

    /**
     * A mock filter used for exercising the API
     */
    private Filter<String> mockFilter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test contamination
        attachable = new FilterAttachableImpl<>();
        // Prepare a mock filter – the concrete behaviour of the filter is irrelevant
        // for the copy‑list test; we only need an object that can be stored.
        mockFilter = mock(Filter.class);
        attachable.addFilter(mockFilter);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed; the instance will be garbage‑collected.
        attachable = null;
        mockFilter = null;
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsListWithSameElements() {
        // when
        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();
        // then
        assertNotNull(copy, "The returned list must not be null");
        assertEquals(1, copy.size(), "The copy should contain exactly one filter");
        assertSame(mockFilter, copy.get(0), "The filter instance in the copy must be the same as the one added");
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsIndependentList() {
        // when
        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();
        // mutate the returned list
        copy.clear();
        // then
        // The internal list inside FilterAttachableImpl must stay untouched.
        List<Filter<String>> freshCopy = attachable.getCopyOfAttachedFiltersList();
        assertEquals(1, freshCopy.size(), "Modifying the returned list must not affect the internal filter collection");
        assertSame(mockFilter, freshCopy.get(0), "The original filter must still be present after external modification of the copy");
    }

    /* --------------------------------------------------------------
     *  Empty filter list group
     * -------------------------------------------------------------- */
    @Test
    void emptyFilterList_returnsEmptyArrayList() {
        // Create a brand‑new instance without adding any filter
        FilterAttachableImpl<String> emptyAttachable = new FilterAttachableImpl<>();
        List<Filter<String>> copy = emptyAttachable.getCopyOfAttachedFiltersList();
        assertNotNull(copy, "Returned list must not be null");
        assertTrue(copy.isEmpty(), "When no filters are added, the copy must be empty");
        assertEquals(ArrayList.class, copy.getClass(), "The implementation should be a mutable ArrayList");
    }

    @Test
    void emptyFilterList_copyIsIndependentFromInternalState() {
        FilterAttachableImpl<String> emptyAttachable = new FilterAttachableImpl<>();
        List<Filter<String>> copy = emptyAttachable.getCopyOfAttachedFiltersList();
        // Mutate the copy – add a dummy mock filter
        Filter<String> dummy = mock(Filter.class);
        copy.add(dummy);
        // Internal state must still be empty
        List<Filter<String>> freshCopy = emptyAttachable.getCopyOfAttachedFiltersList();
        assertTrue(freshCopy.isEmpty(), "Modifying the previously returned list must not affect the internal filter collection");
    }

    /* --------------------------------------------------------------
     *  Non‑empty filter list group – order & independence
     * -------------------------------------------------------------- */
    @Test
    void nonEmptyFilterList_returnsAllAddedFiltersInOrder() {
        // Arrange: add three distinct mock filters
        Filter<String> filterA = mock(Filter.class);
        Filter<String> filterB = mock(Filter.class);
        Filter<String> filterC = mock(Filter.class);
        // start from a clean state
        attachable.clearAllFilters();
        attachable.addFilter(filterA);
        attachable.addFilter(filterB);
        attachable.addFilter(filterC);
        // Act
        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();
        // Assert size & order
        assertEquals(3, copy.size(), "The copy must contain exactly three filters");
        assertSame(filterA, copy.get(0), "First element must be filterA");
        assertSame(filterB, copy.get(1), "Second element must be filterB");
        assertSame(filterC, copy.get(2), "Third element must be filterC");
        // The returned list must be a different instance from the internal COWArrayList
        assertNotSame(attachable.filterList, copy, "Returned list must not be the same object as the internal filter list");
        assertEquals(ArrayList.class, copy.getClass(), "Returned list should be a mutable ArrayList");
    }

    @Test
    void nonEmptyFilterList_copyIndependenceAfterRemoval() {
        // Arrange: three filters already added by @BeforeEach (mockFilter) + two more
        Filter<String> filter2 = mock(Filter.class);
        Filter<String> filter3 = mock(Filter.class);
        attachable.addFilter(filter2);
        attachable.addFilter(filter3);
        // Act: obtain a copy and mutate it
        List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();
        // remove the first element from the copy
        copy.remove(0);
        // Assert: internal list unchanged
        List<Filter<String>> freshCopy = attachable.getCopyOfAttachedFiltersList();
        assertEquals(3, freshCopy.size(), "Internal filter list must remain unchanged after modifying the returned copy");
        assertSame(mockFilter, freshCopy.get(0), "First internal filter must still be the original mockFilter");
    }

    /* --------------------------------------------------------------
     *  Copy independence after internal modification
     * -------------------------------------------------------------- */
    @Test
    void copyRemainsUnchangedWhenNewFilterIsAddedInternally() {
        // Arrange: add two filters
        Filter<String> f1 = mock(Filter.class);
        Filter<String> f2 = mock(Filter.class);
        attachable.clearAllFilters();
        attachable.addFilter(f1);
        attachable.addFilter(f2);
        // Obtain a snapshot
        List<Filter<String>> snapshot = attachable.getCopyOfAttachedFiltersList();
        // Add a third filter internally
        Filter<String> f3 = mock(Filter.class);
        attachable.addFilter(f3);
        // Snapshot must still have size 2
        assertEquals(2, snapshot.size(), "Previously obtained copy must not reflect later internal additions");
        // New call must reflect three filters
        List<Filter<String>> updated = attachable.getCopyOfAttachedFiltersList();
        assertEquals(3, updated.size(), "After adding a new filter, a fresh copy must contain the updated size");
    }

    @Test
    void copyRemainsUnchangedWhenInternalListIsCleared() {
        // Arrange: add two filters
        Filter<String> f1 = mock(Filter.class);
        Filter<String> f2 = mock(Filter.class);
        attachable.clearAllFilters();
        attachable.addFilter(f1);
        attachable.addFilter(f2);
        // Take a snapshot
        List<Filter<String>> snapshot = attachable.getCopyOfAttachedFiltersList();
        // Clear internal list
        attachable.clearAllFilters();
        // Snapshot must still contain the original two filters
        assertEquals(2, snapshot.size(), "Snapshot taken before clear must stay unchanged");
        // Fresh copy must be empty
        List<Filter<String>> fresh = attachable.getCopyOfAttachedFiltersList();
        assertTrue(fresh.isEmpty(), "After clearing internal filters, a new copy must be empty");
    }

    /* --------------------------------------------------------------
     *  Generic type handling
     * -------------------------------------------------------------- */
    @Test
    void genericTypeHandling_stringWorksWithoutClassCastException() {
        // The test class itself already uses <String>.  We just verify that no
        // ClassCastException is thrown when retrieving the copy.
        assertDoesNotThrow(() -> {
            List<Filter<String>> copy = attachable.getCopyOfAttachedFiltersList();
            assertNotNull(copy);
        }, "getCopyOfAttachedFiltersList should work for the generic type String");
    }

    /* --------------------------------------------------------------
     *  Returned list mutability
     * -------------------------------------------------------------- */
    @Test
    void returnedListIsMutable_addAndRemoveOperationsSucceed() {
        // Start with an empty internal list
        FilterAttachableImpl<String> emptyAttachable = new FilterAttachableImpl<>();
        List<Filter<String>> copy = emptyAttachable.getCopyOfAttachedFiltersList();
        // The list must allow add/remove without throwing UnsupportedOperationException
        Filter<String> dummy = mock(Filter.class);
        assertDoesNotThrow(() -> copy.add(dummy), "Adding to the returned list must not throw");
        assertEquals(1, copy.size(), "List size should reflect the added element");
        assertDoesNotThrow(() -> copy.remove(dummy), "Removing from the returned list must not throw");
        assertTrue(copy.isEmpty(), "List should be empty after removal");
    }
}
