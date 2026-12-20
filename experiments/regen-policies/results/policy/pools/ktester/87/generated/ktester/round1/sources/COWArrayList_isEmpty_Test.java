package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class COWArrayList_isEmpty_Test {

    // Shared test data
    private static Integer[] sharedModel;

    // Instance under test
    private COWArrayList<Integer> cowaList;

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a model array that can be reused by all tests.
        sharedModel = new Integer[0];
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh list for each test to guarantee isolation.
        cowaList = new COWArrayList<>(sharedModel);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        cowaList = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clear static references.
        sharedModel = null;
    }

    @Test
    void isEmpty_ReturnsTrue_ForNewList() {
        // given: a freshly created list (already done in @BeforeEach)
        // when
        boolean empty = cowaList.isEmpty();
        // then
        assertTrue(empty, "A newly created COWArrayList should be empty");
    }

    @Test
    void isEmpty_ReturnsFalse_AfterAddingElement() {
        // given
        cowaList.add(42);
        // when
        boolean empty = cowaList.isEmpty();
        // then
        assertFalse(empty, "COWArrayList should report non‑empty after an element is added");
    }

    @Test
    void isEmpty_ReturnsTrue_AfterClearingList() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        assertFalse(cowaList.isEmpty(), "Pre‑condition: list must be non‑empty before clear");
        // when
        cowaList.clear();
        // then
        assertTrue(cowaList.isEmpty(), "COWArrayList should be empty after clear()");
    }

    @Test
    void isEmpty_ConsistentAfterMultipleOperations() {
        // given
        assertTrue(cowaList.isEmpty(), "Initially empty");
        // when/then: add then remove
        cowaList.add(7);
        assertFalse(cowaList.isEmpty(), "Not empty after add");
        cowaList.remove(Integer.valueOf(7));
        assertTrue(cowaList.isEmpty(), "Empty again after removal");
    }

    @Test
    void isEmpty_afterMultipleAdds() {
        // given: add three distinct elements
        cowaList.add(10);
        cowaList.add(20);
        cowaList.add(30);
        // when
        boolean empty = cowaList.isEmpty();
        // then
        assertFalse(empty, "Adding several elements should keep isEmpty() returning false");
    }

    @Test
    void isEmpty_afterAddNullElement() {
        // given: add a null element (CopyOnWriteArrayList allows nulls)
        cowaList.add(null);
        // when
        boolean empty = cowaList.isEmpty();
        // then
        assertFalse(empty, "List containing a null element is not empty");
    }

    @Test
    void isEmpty_afterAddIfAbsentWhenAbsent() {
        // given: element not present yet
        Integer element = 99;
        // when
        cowaList.addIfAbsent(element);
        // then
        assertFalse(cowaList.isEmpty(), "addIfAbsent should add the element when absent, making list non‑empty");
        assertTrue(cowaList.contains(element), "Element should be present after addIfAbsent");
    }

    @Test
    void isEmpty_afterAddIfAbsentWhenPresent() {
        // given: element already in the list
        Integer element = 55;
        cowaList.add(element);
        assertFalse(cowaList.isEmpty(), "Pre‑condition: list already contains an element");
        // when: attempt to add the same element again
        cowaList.addIfAbsent(element);
        // then: list size unchanged, still non‑empty
        assertFalse(cowaList.isEmpty(), "List should remain non‑empty after addIfAbsent on existing element");
        assertEquals(1, cowaList.size(), "addIfAbsent must not duplicate existing element");
    }

    @Test
    void isEmpty_afterRemoveObjectPresent() {
        // given: a single element
        Integer element = 123;
        cowaList.add(element);
        assertFalse(cowaList.isEmpty(), "Pre‑condition: list is non‑empty before removal");
        // when: remove by object
        boolean removed = cowaList.remove(element);
        // then
        assertTrue(removed, "remove(Object) should return true for present element");
        assertTrue(cowaList.isEmpty(), "List should be empty after removing the only element");
    }

    @Test
    void isEmpty_afterRemoveObjectAbsent() {
        // given: a single element different from the one we will try to remove
        cowaList.add(1);
        assertFalse(cowaList.isEmpty(), "Pre‑condition: list is non‑empty before failed removal");
        // when: attempt to remove a non‑present object
        boolean removed = cowaList.remove(Integer.valueOf(999));
        // then
        assertFalse(removed, "remove(Object) should return false when element is absent");
        assertFalse(cowaList.isEmpty(), "List should stay non‑empty after failed removal");
        assertEquals(1, cowaList.size(), "Size must remain unchanged after failed removal");
    }

    @Test
    void isEmpty_afterRemoveAllElements() {
        // given: populate list with three elements
        List<Integer> toAdd = Arrays.asList(1, 2, 3);
        cowaList.addAll(toAdd);
        assertFalse(cowaList.isEmpty(), "Pre‑condition: list is non‑empty before removeAll");
        // when: remove all of them using a collection containing the same elements
        boolean changed = cowaList.removeAll(toAdd);
        // then
        assertTrue(changed, "removeAll should report that the list changed");
        assertTrue(cowaList.isEmpty(), "List should be empty after removing all elements");
    }

    @Test
    void isEmpty_afterAddAllCollection() {
        // given: a collection of elements
        Collection<Integer> collection = Arrays.asList(7, 8, 9);
        // when
        cowaList.addAll(collection);
        // then
        assertFalse(cowaList.isEmpty(), "addAll(Collection) should make the list non‑empty");
        assertEquals(3, cowaList.size(), "Size must match the number of added elements");
    }

    @Test
    void isEmpty_afterAddAllAtIndex() {
        // given: start with one element
        cowaList.add(0);
        List<Integer> extra = Arrays.asList(1, 2, 3);
        // when: insert collection at index 1 (end of list)
        cowaList.addAll(1, extra);
        // then
        assertFalse(cowaList.isEmpty(), "List remains non‑empty after addAll at specific index");
        assertEquals(4, cowaList.size(), "Size must reflect original + added elements");
        assertEquals(Arrays.asList(0, 1, 2, 3), cowaList);
    }

    @Test
    void isEmpty_afterClearOnAlreadyEmpty() {
        // given: a freshly created (empty) list
        assertTrue(cowaList.isEmpty(), "Pre‑condition: list is already empty");
        // when
        cowaList.clear();
        // then
        assertTrue(cowaList.isEmpty(), "Calling clear() on an empty list should keep it empty");
    }

    @Test
    void isEmpty_afterRemoveLastElementUsingIndex() {
        // given: add a single element
        cowaList.add(555);
        assertFalse(cowaList.isEmpty(), "Pre‑condition: list is non‑empty before removal by index");
        // when: remove it by index
        Integer removed = cowaList.remove(0);
        // then
        assertEquals(Integer.valueOf(555), removed, "Removed element should be the one that was added");
        assertTrue(cowaList.isEmpty(), "List should be empty after removing its last element by index");
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, 1, 5, 10 })
    void isEmpty_afterAddingMultipleElements_Parameterized(int count) {
        // given: add 'count' elements (if count is 0 the list stays empty)
        for (int i = 0; i < count; i++) {
            cowaList.add(i);
        }
        // when
        boolean empty = cowaList.isEmpty();
        // then
        if (count == 0) {
            assertTrue(empty, "List with 0 elements should be empty");
        } else {
            assertFalse(empty, "List with " + count + " elements should not be empty");
        }
    }
}
