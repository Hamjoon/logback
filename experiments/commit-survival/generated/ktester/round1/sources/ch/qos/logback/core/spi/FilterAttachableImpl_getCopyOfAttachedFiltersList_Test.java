package ch.qos.logback.core.spi;

import ch.qos.logback.core.filter.Filter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class FilterAttachableImpl_getCopyOfAttachedFiltersList_Test {

    private FilterAttachableImpl<String> filterAttachable;

    @Mock
    private Filter<String> mockFilter1;

    @Mock
    private Filter<String> mockFilter2;

    @Mock
    private Filter<String> mockFilter3;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        filterAttachable = new FilterAttachableImpl<>();
        // Populate the instance with a couple of mock filters.
        filterAttachable.addFilter(mockFilter1);
        filterAttachable.addFilter(mockFilter2);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        filterAttachable = null;
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsListWithAllFilters() {
        // when
        List<Filter<String>> copy = filterAttachable.getCopyOfAttachedFiltersList();
        // then
        assertNotNull(copy, "Returned list should not be null");
        assertEquals(2, copy.size(), "Returned list should contain the two added filters");
        assertTrue(copy.contains(mockFilter1), "Returned list should contain mockFilter1");
        assertTrue(copy.contains(mockFilter2), "Returned list should contain mockFilter2");
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsIndependentCopy() {
        // when
        List<Filter<String>> firstCopy = filterAttachable.getCopyOfAttachedFiltersList();
        // modify the returned list
        firstCopy.clear();
        // then
        // The internal state must remain unchanged; a new call should still see the two filters.
        List<Filter<String>> secondCopy = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(2, secondCopy.size(), "Modifying the previously returned list must not affect the internal filter list");
        assertTrue(secondCopy.contains(mockFilter1), "Internal list must still contain mockFilter1");
        assertTrue(secondCopy.contains(mockFilter2), "Internal list must still contain mockFilter2");
    }

    @Test
    void getCopyOfAttachedFiltersList_returnsNewInstanceEachCall() {
        // when
        List<Filter<String>> first = filterAttachable.getCopyOfAttachedFiltersList();
        List<Filter<String>> second = filterAttachable.getCopyOfAttachedFiltersList();
        // then
        assertNotSame(first, second, "Each invocation should return a new List instance");
    }

    @Test
    @DisplayName("Empty filter list – returns an empty, new List")
    void emptyFilterList_returnsEmptyNewList() {
        // Arrange: a brand‑new instance with no filters.
        FilterAttachableImpl<String> emptyAttachable = new FilterAttachableImpl<>();
        // Act
        List<Filter<String>> copy = emptyAttachable.getCopyOfAttachedFiltersList();
        // Assert
        assertNotNull(copy, "The returned list must never be null");
        assertTrue(copy.isEmpty(), "When no filters are attached the list should be empty");
        // Verify that a second call yields a different object (new instance)
        List<Filter<String>> secondCopy = emptyAttachable.getCopyOfAttachedFiltersList();
        assertNotSame(copy, secondCopy, "Each call must return a fresh List instance");
    }

    @Test
    @DisplayName("Single filter attached – returns a list of size 1 preserving order")
    void singleFilterAttached_returnsListWithOneElement() {
        // Arrange
        FilterAttachableImpl<String> singleAttachable = new FilterAttachableImpl<>();
        singleAttachable.addFilter(mockFilter1);
        // Act
        List<Filter<String>> copy = singleAttachable.getCopyOfAttachedFiltersList();
        // Assert
        assertEquals(1, copy.size(), "List should contain exactly one filter");
        assertEquals(mockFilter1, copy.get(0), "The sole element must be the filter that was added");
        // Ensure the returned list is a new mutable instance
        assertNotSame(copy, singleAttachable.getCopyOfAttachedFiltersList(), "Subsequent calls must yield distinct List objects");
    }

    @Test
    @DisplayName("Multiple filters attached – order is preserved and list is new")
    void multipleFiltersAttached_preservesInsertionOrder() {
        // Arrange
        FilterAttachableImpl<String> multiAttachable = new FilterAttachableImpl<>();
        multiAttachable.addFilter(mockFilter1);
        multiAttachable.addFilter(mockFilter2);
        multiAttachable.addFilter(mockFilter3);
        // Act
        List<Filter<String>> copy = multiAttachable.getCopyOfAttachedFiltersList();
        // Assert
        assertEquals(3, copy.size(), "List size must match number of added filters");
        assertEquals(mockFilter1, copy.get(0), "First filter should be mockFilter1");
        assertEquals(mockFilter2, copy.get(1), "Second filter should be mockFilter2");
        assertEquals(mockFilter3, copy.get(2), "Third filter should be mockFilter3");
        // Verify a fresh instance on each call
        assertNotSame(copy, multiAttachable.getCopyOfAttachedFiltersList(), "Each invocation should produce a new List object");
    }

    @Test
    @DisplayName("Returned list is independent – modifications do not affect internal state")
    void returnedListIsIndependent_copyModificationNotReflectedInternally() {
        // Arrange: use the default instance prepared by @BeforeEach (contains mockFilter1 & mockFilter2)
        List<Filter<String>> snapshot = filterAttachable.getCopyOfAttachedFiltersList();
        // Act: mutate the snapshot
        // adding a new element to the copy
        snapshot.add(mockFilter3);
        // removing an existing element from the copy
        snapshot.remove(mockFilter1);
        // Assert: internal state unchanged
        List<Filter<String>> afterMutation = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(2, afterMutation.size(), "Internal filter list must remain unchanged after external list mutation");
        assertTrue(afterMutation.contains(mockFilter1), "Internal list must still contain mockFilter1");
        assertTrue(afterMutation.contains(mockFilter2), "Internal list must still contain mockFilter2");
        assertFalse(afterMutation.contains(mockFilter3), "Internal list must not contain mockFilter3");
    }

    @Test
    @DisplayName("Original modifications after copy are not reflected in earlier copy")
    void earlierCopyRemainsUnchangedAfterLaterAdditions() {
        // Arrange: take an initial snapshot
        List<Filter<String>> earlyCopy = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(2, earlyCopy.size(), "Pre‑condition: early copy should contain the two initial filters");
        // Act: add a new filter to the attachable after the snapshot was taken
        filterAttachable.addFilter(mockFilter3);
        // Assert: earlyCopy still reflects the old state
        assertEquals(2, earlyCopy.size(), "Snapshot taken before addition must retain its original size");
        assertTrue(earlyCopy.contains(mockFilter1));
        assertTrue(earlyCopy.contains(mockFilter2));
        assertFalse(earlyCopy.contains(mockFilter3));
        // A fresh snapshot must now see three filters
        List<Filter<String>> laterCopy = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(3, laterCopy.size(), "A later call should reflect the newly added filter");
        assertTrue(laterCopy.contains(mockFilter3));
    }

    @Test
    @DisplayName("Copy is mutable – add/remove operations succeed without affecting internal list")
    void copyIsMutable_operationsDoNotAffectInternalState() {
        // Arrange
        List<Filter<String>> mutableCopy = filterAttachable.getCopyOfAttachedFiltersList();
        // Act: perform mutations
        mutableCopy.add(mockFilter3);
        mutableCopy.remove(mockFilter1);
        // Assert: mutations succeed (no exception) and internal state stays the same
        assertEquals(2, mutableCopy.size(), "Mutable copy should reflect the performed add/remove operations");
        assertTrue(mutableCopy.contains(mockFilter2));
        assertTrue(mutableCopy.contains(mockFilter3));
        assertFalse(mutableCopy.contains(mockFilter1));
        // Verify internal list unchanged
        List<Filter<String>> internalCopy = filterAttachable.getCopyOfAttachedFiltersList();
        assertEquals(2, internalCopy.size(), "Internal filter list must not be altered by mutating the returned copy");
        assertTrue(internalCopy.contains(mockFilter1));
        assertTrue(internalCopy.contains(mockFilter2));
    }
}
