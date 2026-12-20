package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class COWArrayList_listIterator_2_Test {

    private static final Integer[] MODEL = new Integer[0];

    private COWArrayList<Integer> cowaList;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test
        cowaList = new COWArrayList<>(MODEL);
    }

    /**
     * Parameter provider for valid indexes (0, 2, 4) together with the
     * corresponding list contents.
     */
    private static Stream<Arguments> validIndexProvider() {
        return Stream.of(Arguments.of(0, List.of("x", "y", "z")), Arguments.of(2, List.of("a", "b", "c", "d")), Arguments.of(4, List.of(1, 2, 3, 4)));
    }

    @Test
    void listIteratorTraversesElementsForwardAndBackward() {
        // given
        cowaList.add(10);
        cowaList.add(20);
        cowaList.add(30);
        // when
        ListIterator<Integer> it = cowaList.listIterator(0);
        // then – forward traversal
        assertTrue(it.hasNext());
        assertEquals(10, it.next());
        assertTrue(it.hasNext());
        assertEquals(20, it.next());
        assertTrue(it.hasNext());
        assertEquals(30, it.next());
        assertFalse(it.hasNext());
        // then – backward traversal
        assertTrue(it.hasPrevious());
        assertEquals(30, it.previous());
        assertTrue(it.hasPrevious());
        assertEquals(20, it.previous());
        assertTrue(it.hasPrevious());
        assertEquals(10, it.previous());
        assertFalse(it.hasPrevious());
    }

    @Test
    void listIteratorStartsAtSpecifiedIndex() {
        // given
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(3);
        cowaList.add(4);
        // when
        // should start at element '3'
        ListIterator<Integer> it = cowaList.listIterator(2);
        // then
        assertEquals(2, it.nextIndex());
        assertEquals(2, it.previousIndex());
        assertTrue(it.hasNext());
        // element at index 2
        assertEquals(3, it.next());
        assertEquals(3, it.previousIndex());
        assertTrue(it.hasPrevious());
        // back to element at index 2
        assertEquals(3, it.previous());
    }

    @Test
    void listIteratorThrowsExceptionForInvalidIndex() {
        // given an empty list
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.listIterator(-1));
        // size is 0
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.listIterator(1));
    }

    @ParameterizedTest(name = "listIterator({0}) on list {1}")
    @MethodSource("validIndexProvider")
    void listIteratorBasicFunctionality(int index, List<?> elements) {
        // Populate a COWArrayList with the supplied elements
        COWArrayList<Object> list = new COWArrayList<>(new Object[0]);
        elements.forEach(list::add);
        ListIterator<Object> it = list.listIterator(index);
        if (index < list.size()) {
            // iterator positioned at the element at 'index'
            assertEquals(index, it.nextIndex());
            assertEquals(index - 1, it.previousIndex());
            Object next = it.next();
            assertEquals(elements.get(index), next);
            // after one next() the iterator should be positioned after the returned element
            assertEquals(index + 1, it.nextIndex());
            assertEquals(index, it.previousIndex());
        } else {
            // index == size() → iterator is positioned after the last element
            assertFalse(it.hasNext());
            assertTrue(it.hasPrevious());
            assertEquals(index, it.nextIndex());
            assertEquals(index - 1, it.previousIndex());
        }
    }

    @Test
    void listIteratorInvalidIndexes() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("a");
        list.add("b");
        // negative index
        assertThrows(IndexOutOfBoundsException.class, () -> list.listIterator(-1));
        // index greater than size
        assertThrows(IndexOutOfBoundsException.class, () -> list.listIterator(10));
    }

    @Test
    void iteratorSnapshotIsImmutableAfterAddition() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("first");
        list.add("second");
        // obtain iterator positioned at index 1 (i.e., before "second")
        ListIterator<String> it = list.listIterator(1);
        // modify the underlying list after iterator creation
        list.add("third");
        // iterator should still see only the original two elements
        assertTrue(it.hasNext());
        assertEquals("second", it.next());
        // "third" is not visible
        assertFalse(it.hasNext());
    }

    @Test
    void iteratorRemoveThrowsUnsupportedOperationException() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        list.add(1);
        ListIterator<Integer> it = list.listIterator(0);
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    @Test
    void iteratorAddThrowsUnsupportedOperationException() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("one");
        ListIterator<String> it = list.listIterator(0);
        assertThrows(UnsupportedOperationException.class, () -> it.add("new"));
    }

    @Test
    void iteratorSnapshotIsImmutableAfterRemoval() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("first");
        list.add("second");
        list.add("third");
        // iterator positioned at index 1 (pointing to "second")
        ListIterator<String> it = list.listIterator(1);
        // remove an element that appears before the iterator's current position
        // removes "first"
        list.remove(0);
        // iterator must still return "second" as its next element
        assertTrue(it.hasNext());
        assertEquals("second", it.next());
        // the snapshot still contains the original third element
        assertTrue(it.hasNext());
        assertEquals("third", it.next());
    }

    @Test
    void indexNavigationCorrectness() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.addAll(Arrays.asList("one", "two", "three"));
        ListIterator<String> it = list.listIterator(0);
        // after first next()
        assertEquals("one", it.next());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());
        // after previous()
        assertEquals("one", it.previous());
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
    }

    @Test
    void iteratorAtEndThrowsNoSuchElementExceptionOnNext() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.addAll(Arrays.asList("a", "b", "c"));
        // size == 3
        ListIterator<String> it = list.listIterator(3);
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void iteratorAtStartThrowsNoSuchElementExceptionOnPrevious() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.addAll(Arrays.asList("a", "b", "c"));
        ListIterator<String> it = list.listIterator(0);
        assertFalse(it.hasPrevious());
        assertThrows(NoSuchElementException.class, it::previous);
    }

    @Test
    void emptyListIteratorBehaviour() {
        COWArrayList<Integer> empty = new COWArrayList<>(new Integer[0]);
        ListIterator<Integer> it = empty.listIterator(0);
        assertFalse(it.hasNext());
        assertFalse(it.hasPrevious());
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
        assertThrows(NoSuchElementException.class, it::next);
        assertThrows(NoSuchElementException.class, it::previous);
    }

    @Test
    void iteratorAtLastElementBehaviour() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.addAll(Arrays.asList("alpha", "beta", "gamma"));
        // size - 1 == 2
        ListIterator<String> it = list.listIterator(2);
        // next() should return the last element
        assertTrue(it.hasNext());
        assertEquals("gamma", it.next());
        // after returning the last element there is no further element
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
        // previous() steps back to the same last element
        assertTrue(it.hasPrevious());
        assertEquals("gamma", it.previous());
        // now we are before the last element, previous() should give "beta"
        assertTrue(it.hasPrevious());
        assertEquals("beta", it.previous());
    }
}