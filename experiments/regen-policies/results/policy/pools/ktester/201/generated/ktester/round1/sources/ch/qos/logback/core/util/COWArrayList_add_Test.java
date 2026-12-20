package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class COWArrayList_add_Test {

    /**
     * Model array used for constructing the COWArrayList – it can be empty.
     */
    private static final Integer[] EMPTY_MODEL = new Integer[0];

    /**
     * Instance under test.
     */
    private COWArrayList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh list before each test to guarantee isolation.
        list = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the list so that any lingering state does not affect other tests.
        list.clear();
    }

    @Test
    void addShouldReturnTrueWhenElementIsAdded() {
        // given
        Integer element = 42;
        // when
        boolean result = list.add(element);
        // then
        assertTrue(result, "add(E) should return true when the element is successfully added");
    }

    @Test
    void addShouldIncreaseSizeByOne() {
        // given
        assertEquals(0, list.size(), "list should be empty before adding");
        // when
        list.add(7);
        // then
        assertEquals(1, list.size(), "size should be 1 after adding a single element");
        assertEquals(7, list.get(0));
    }

    @Test
    void addMultipleElementsPreservesOrder() {
        // given
        Integer[] elements = { 3, 1, 4, 1, 5 };
        // when
        for (Integer e : elements) {
            list.add(e);
        }
        // then
        assertEquals(elements.length, list.size(), "size should match number of added elements");
        for (int i = 0; i < elements.length; i++) {
            assertEquals(elements[i], list.get(i), "element at index " + i + " should match the added value");
        }
        // also verify that toArray reflects the same order
        Object[] array = list.toArray();
        assertArrayEquals(elements, array);
    }

    @Test
    void addNullElementIsHandled() {
        // given
        assertEquals(0, list.size());
        // when
        boolean result = list.add(null);
        // then
        assertTrue(result, "add(null) should return true");
        assertEquals(1, list.size(), "size should be 1 after adding null");
        assertNull(list.get(0), "the stored element should be null");
    }

    @Test
    void addShouldMakeTypedArrayReflectNewContent() {
        // given
        list.add(10);
        list.add(20);
        // when
        Integer[] typedArray = list.asTypedArray();
        // then
        assertArrayEquals(new Integer[] { 10, 20 }, typedArray, "asTypedArray() must return an array containing all added elements in order");
    }

    @Test
    void addShouldNotExposeInternalCopyDirectly() {
        // given
        list.add(99);
        Integer[] firstCopy = list.asTypedArray();
        // when
        list.add(100);
        Integer[] secondCopy = list.asTypedArray();
        // then
        // The two arrays must be different instances – the list should create a fresh copy
        // after each modification (the implementation does this via markAsStale()).
        assertNotSame(firstCopy, secondCopy, "Each call after a modification should return a new array instance");
        assertArrayEquals(new Integer[] { 99, 100 }, secondCopy);
    }

    @Test
    void addNonNullElementToEmptyList() {
        // description: Add a non‑null element to an empty COWArrayList.
        Integer element = 1;
        boolean result = list.add(element);
        assertTrue(result, "add should return true");
        assertEquals(1, list.size(), "size should become 1");
        assertEquals(element, list.get(0), "element should be retrievable at index 0");
    }

    @Test
    void addNullElementThrowsNullPointerException() {
        // description: Attempt to add a null element. CopyOnWriteArrayList does not permit nulls.
        assertThrows(NullPointerException.class, () -> list.add(null), "add(null) must propagate NullPointerException");
    }

    @Test
    void addDuplicateElement() {
        // description: Add an element that already exists in the list.
        Integer dup = 42;
        list.add(dup);
        boolean result = list.add(dup);
        assertTrue(result, "add should return true for duplicate");
        assertEquals(2, list.size(), "size should increase to 2");
        assertEquals(dup, list.get(0));
        assertEquals(dup, list.get(1));
    }

    @Test
    void addSetsFreshFlagToFalse() throws Exception {
        // description: After a successful add, the internal stale flag (fresh) must be false.
        // Force fresh to true first to make the transition visible.
        Field freshField = COWArrayList.class.getDeclaredField("fresh");
        freshField.setAccessible(true);
        AtomicBoolean fresh = (AtomicBoolean) freshField.get(list);
        // simulate prior stale state
        fresh.set(true);
        list.add(123);
        assertFalse(fresh.get(), "fresh flag must be false after add");
    }

    @Test
    void addSecondElementToNonEmptyList() {
        // description: Add a non‑null element to a COWArrayList that already contains one element.
        list.add(10);
        boolean result = list.add(20);
        assertTrue(result, "add should return true");
        assertEquals(2, list.size(), "size should increase from 1 to 2");
        assertEquals(10, list.get(0));
        assertEquals(20, list.get(1));
    }

    @Test
    void addAfterClear() {
        // description: Add an element after the list has been cleared.
        list.add(5);
        list.clear();
        assertEquals(0, list.size(), "list should be empty after clear");
        boolean result = list.add(99);
        assertTrue(result, "add should return true after clear");
        assertEquals(1, list.size());
        assertEquals(99, list.get(0));
    }

    @Test
    void addToLargeList() {
        // description: Add an element to a COWArrayList that already holds 1,000 elements.
        for (int i = 0; i < 1000; i++) {
            list.add(i);
        }
        assertEquals(1000, list.size(), "precondition: list has 1000 elements");
        boolean result = list.add(1000);
        assertTrue(result, "add should return true for the 1001st element");
        assertEquals(1001, list.size(), "size should become 1001");
        assertEquals(1000, list.get(1000), "new element should be at index 1000");
    }

    @Test
    void addAndIterate() {
        // description: Add an element and then obtain an iterator.
        Integer[] initial = { 1, 2, 3 };
        for (Integer i : initial) {
            list.add(i);
        }
        // element to check at the end
        list.add(4);
        Iterator<Integer> it = list.iterator();
        int idx = 0;
        while (it.hasNext()) {
            Integer val = it.next();
            if (idx < initial.length) {
                assertEquals(initial[idx], val, "iterator element at position " + idx);
            } else {
                assertEquals(4, val, "last iterator element should be the newly added one");
            }
            idx++;
        }
        assertEquals(initial.length + 1, idx, "iterator should have traversed all elements");
    }

    @Test
    void freshFlagResetViaReflection() throws Exception {
        // description: Force the internal fresh flag to true via reflection, then call add(E).
        Field freshField = COWArrayList.class.getDeclaredField("fresh");
        freshField.setAccessible(true);
        AtomicBoolean fresh = (AtomicBoolean) freshField.get(list);
        // simulate prior true state
        fresh.set(true);
        list.add(777);
        assertFalse(fresh.get(), "fresh flag must be false after add regardless of previous state");
    }

    @Test
    void addAndContainsCheck() {
        // description: Add an element and immediately verify that contains(element) returns true.
        Integer element = 555;
        list.add(element);
        assertTrue(list.contains(element), "list should contain the newly added element");
    }
}
