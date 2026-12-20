package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class COWArrayList_iterator_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> cowList;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test contamination
        cowList = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the list; not strictly required because a new instance is created each time,
        // but it demonstrates good clean‑up practice.
        cowList.clear();
    }

    /**
     * Parameter source for the order‑preserving test using generic Strings.
     */
    private static Stream<List<String>> stringListsProvider() {
        return Stream.of(List.of("a", "b", "c"), List.of("first", "second", "third", "fourth"));
    }

    @Test
    @DisplayName("iterator() on an empty COWArrayList returns an empty iterator")
    void iteratorOnEmptyList() {
        Iterator<Integer> it = cowList.iterator();
        assertNotNull(it, "Iterator should never be null");
        assertFalse(it.hasNext(), "Empty list iterator must report no next element");
    }

    @Test
    @DisplayName("iterator() iterates over elements in insertion order")
    void iteratorIteratesInOrder() {
        // given
        cowList.add(10);
        cowList.add(20);
        cowList.add(30);
        // when
        Iterator<Integer> it = cowList.iterator();
        // then
        List<Integer> observed = new ArrayList<>();
        while (it.hasNext()) {
            observed.add(it.next());
        }
        assertEquals(List.of(10, 20, 30), observed, "Iterator should return elements in the order they were added");
    }

    @Test
    @DisplayName("iterator() provides a snapshot – subsequent modifications are not visible")
    void iteratorSnapshotBehaviour() {
        // given: populate list and obtain an iterator snapshot
        cowList.add(1);
        cowList.add(2);
        Iterator<Integer> snapshot = cowList.iterator();
        // when: modify the underlying list after the iterator has been created
        cowList.add(3);
        cowList.add(4);
        // then: the snapshot iterator must not see the newly added elements
        List<Integer> snapshotElements = new ArrayList<>();
        while (snapshot.hasNext()) {
            snapshotElements.add(snapshot.next());
        }
        assertEquals(List.of(1, 2), snapshotElements, "Iterator should reflect the state of the list at the time of its creation");
    }

    @ParameterizedTest(name = "iterator() returns elements {0} in order")
    @MethodSource("stringListsProvider")
    @DisplayName("iterator() returns elements in insertion order for String lists")
    void iteratorReturnsElementsInOrderForStrings(List<String> elements) {
        // Use a dedicated COWArrayList<String> instance
        COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
        // Populate the list
        elements.forEach(stringList::add);
        // Obtain iterator and collect output
        Iterator<String> it = stringList.iterator();
        List<String> observed = new ArrayList<>();
        while (it.hasNext()) {
            observed.add(it.next());
        }
        assertEquals(elements, observed, "Iterator should preserve insertion order for String elements");
    }

    @Test
    @DisplayName("iterator.remove() throws UnsupportedOperationException")
    void iteratorRemoveUnsupported() {
        // ensure the iterator is non‑empty
        cowList.add(42);
        Iterator<Integer> it = cowList.iterator();
        assertTrue(it.hasNext(), "Iterator should have at least one element");
        assertThrows(UnsupportedOperationException.class, it::remove, "Calling remove() on a CopyOnWriteArrayList iterator must throw UnsupportedOperationException");
    }

    @Test
    @DisplayName("iterator returns a null element when the list contains null")
    void iteratorHandlesNullElement() {
        // add a null value
        cowList.add(null);
        Iterator<Integer> it = cowList.iterator();
        assertTrue(it.hasNext(), "Iterator should report a next element even if it is null");
        assertNull(it.next(), "Iterator should return null for a stored null element");
        assertFalse(it.hasNext(), "After the null element, iterator must report no further elements");
    }

    @Test
    @DisplayName("Two iterators created at different times see different snapshots")
    void iteratorsCaptureDifferentSnapshots() {
        // Use a dedicated list for String values
        COWArrayList<String> stringCowList = new COWArrayList<>(new String[0]);
        // First snapshot after adding "first"
        stringCowList.add("first");
        Iterator<String> iterator1 = stringCowList.iterator();
        // Modify list and obtain second snapshot
        stringCowList.add("second");
        Iterator<String> iterator2 = stringCowList.iterator();
        // Collect elements from both iterators
        List<String> firstIterated = new ArrayList<>();
        while (iterator1.hasNext()) {
            firstIterated.add(iterator1.next());
        }
        List<String> secondIterated = new ArrayList<>();
        while (iterator2.hasNext()) {
            secondIterated.add(iterator2.next());
        }
        assertEquals(List.of("first"), firstIterated, "Iterator1 should only see the state of the list at its creation time");
        assertEquals(List.of("first", "second"), secondIterated, "Iterator2 should see the list after the second element was added");
    }

    @Test
    @DisplayName("iterator() on an empty list throws NoSuchElementException when next() is called")
    void iteratorNextOnEmptyThrows() {
        Iterator<Integer> it = cowList.iterator();
        assertFalse(it.hasNext(), "Empty list iterator must report no next element");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator should throw NoSuchElementException");
    }
}
