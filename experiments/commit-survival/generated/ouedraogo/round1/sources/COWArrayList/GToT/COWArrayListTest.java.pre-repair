package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ListIterator;

/**
 * Comprehensive JUnit‑4 test suite for {@link COWArrayList}.
 *
 * The tests are organised by public API surface:
 *
 * <ul>
 *   <li>basic contract (size, isEmpty, clear, iterator, subList)</li>
 *   <li>modification operations (add, addIfAbsent, addAll, add(int,…), set, remove, removeAll, retainAll)</li>
 *   <li>query operations (contains, containsAll, indexOf, lastIndexOf, get)</li>
 *   <li>array‑conversion methods (toArray(), toArray(T[]), asTypedArray())</li>
 *   <li>edge‑case and exception scenarios (null handling, duplicate handling, out‑of‑bounds access)</li>
 * </ul>
 *
 * The class under test is deliberately simple; the tests therefore focus on
 * correctness of the fresh‑/stale‑copy handling as well as on behaviour that
 * mirrors {@link java.util.concurrent.CopyOnWriteArrayList}.
 */
public class COWArrayListTest {

    /** Helper to create a list with a concrete model array. */
    private <E> COWArrayList<E> newList(E... elements) {
        // The model array is used only for type information; an empty array of the right type is sufficient.
        @SuppressWarnings("unchecked")
        E[] model = (E[]) java.lang.reflect.Array.newInstance(
                elements.length > 0 ? elements[0].getClass() : Object.class, 0);
        COWArrayList<E> list = new COWArrayList<>(model);
        for (E e : elements) {
            list.add(e);
        }
        return list;
    }

    /* --------------------------------------------------------------------- */
    /*  Basic contract: size, isEmpty, clear, iterator, subList               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSizeAndIsEmpty() {
        COWArrayList<String> empty = newList();
        assertTrue(empty.isEmpty());
        assertEquals(0, empty.size());

        COWArrayList<String> list = newList("a", "b", "c");
        assertFalse(list.isEmpty());
        assertEquals(3, list.size());

        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    public void testIteratorAndListIterator() {
        COWArrayList<Integer> list = newList(1, 2, 3);
        Iterator<Integer> it = list.iterator();
        List<Integer> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertEquals(Arrays.asList(1, 2, 3), collected);

        ListIterator<Integer> lit = list.listIterator();
        assertTrue(lit.hasNext());
        assertEquals(Integer.valueOf(1), lit.next());
        assertEquals(Integer.valueOf(2), lit.next());
        assertTrue(lit.hasPrevious());
        assertEquals(Integer.valueOf(2), lit.previous());

        ListIterator<Integer> litAt2 = list.listIterator(2);
        assertEquals(Integer.valueOf(3), litAt2.next());
        assertFalse(litAt2.hasNext());
    }

    @Test
    public void testSubList() {
        COWArrayList<String> list = newList("zero", "one", "two", "three");
        List<String> sub = list.subList(1, 3);
        assertEquals(Arrays.asList("one", "two"), sub);
        // modifications on the sub‑list must reflect in the underlying list
        sub.set(0, "ONE");
        assertEquals("ONE", list.get(1));
    }

    /* --------------------------------------------------------------------- */
    /*  Modification operations                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddAndGet() {
        COWArrayList<String> list = newList();
        assertTrue(list.add("first"));
        assertTrue(list.add("second"));
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));
    }

    @Test
    public void testAddIfAbsent() {
        COWArrayList<String> list = newList("a");
        list.addIfAbsent("b");
        list.addIfAbsent("a"); // duplicate – should not be added
        assertEquals(2, list.size());
        assertEquals(Arrays.asList("a", "b"), list.asTypedArray() != null ? Arrays.asList(list.asTypedArray()) : Collections.emptyList());
    }

    @Test
    public void testAddAllAndAddAllAtIndex() {
        COWArrayList<Integer> list = newList(1, 2);
        List<Integer> extra = Arrays.asList(3, 4);
        assertTrue(list.addAll(extra));
        assertEquals(Arrays.asList(1, 2, 3, 4), Arrays.asList(list.asTypedArray()));

        COWArrayList<Integer> list2 = newList(10, 20);
        List<Integer> more = Arrays.asList(30, 40);
        assertTrue(list2.addAll(1, more));
        assertEquals(Arrays.asList(10, 30, 40, 20), Arrays.asList(list2.asTypedArray()));
    }

    @Test
    public void testRemoveByObjectAndByIndex() {
        COWArrayList<String> list = newList("x", "y", "z");
        assertTrue(list.remove("y"));
        assertFalse(list.remove("non‑existent"));
        assertEquals(2, list.size());
        assertEquals("z", list.remove(1)); // remove by index, returns removed element
        assertEquals(1, list.size());
        assertEquals("x", list.get(0));
    }

    @Test
    public void testSet() {
        COWArrayList<String> list = newList("old");
        String previous = list.set(0, "new");
        assertEquals("old", previous);
        assertEquals("new", list.get(0));
    }

    @Test
    public void testRemoveAllAndRetainAll() {
        COWArrayList<Integer> list = newList(1, 2, 3, 4, 5);
        assertTrue(list.removeAll(Arrays.asList(2, 4)));
        assertEquals(Arrays.asList(1, 3, 5), Arrays.asList(list.asTypedArray()));

        assertTrue(list.retainAll(Collections.singleton(3)));
        assertEquals(Collections.singletonList(3), Arrays.asList(list.asTypedArray()));
    }

    @Test
    public void testClear() {
        COWArrayList<String> list = newList("a", "b");
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    /* --------------------------------------------------------------------- */
    /*  Query operations                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testContainsAndContainsAll() {
        COWArrayList<String> list = newList("alpha", "beta");
        assertTrue(list.contains("alpha"));
        assertFalse(list.contains("gamma"));
        assertTrue(list.containsAll(Arrays.asList("alpha", "beta")));
        assertFalse(list.containsAll(Arrays.asList("alpha", "gamma")));
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        COWArrayList<String> list = newList("dup", "single", "dup");
        assertEquals(0, list.indexOf("dup"));
        assertEquals(2, list.lastIndexOf("dup"));
        assertEquals(1, list.indexOf("single"));
        assertEquals(-1, list.indexOf("missing"));
    }

    /* --------------------------------------------------------------------- */
    /*  Array conversion methods                                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToArrayAndToArrayTyped() {
        COWArrayList<String> list = newList("a", "b");
        // first call – creates fresh copy
        Object[] arr1 = list.toArray();
        assertArrayEquals(new Object[]{"a", "b"}, arr1);

        // second call without modification – should return the same cached array instance
        Object[] arr2 = list.toArray();
        assertSame(arr1, arr2);

        // modify the list → stale flag cleared, new array must be created
        list.add("c");
        Object[] arr3 = list.toArray();
        assertNotSame(arr1, arr3);
        assertArrayEquals(new Object[]{"a", "b", "c"}, arr3);
    }

    @Test
    public void testToArrayWithTypedArgument() {
        COWArrayList<Integer> list = newList(5, 6);
        Integer[] empty = new Integer[0];
        Integer[] result = list.toArray(empty);
        assertArrayEquals(new Integer[]{5, 6}, result);
        // ensure the returned array is the internal copy (no extra allocation)
        Integer[] again = list.toArray(empty);
        assertSame(result, again);
    }

    @Test
    public void testAsTypedArrayFreshness() {
        COWArrayList<String> list = newList("x", "y");
        String[] first = list.asTypedArray();
        assertArrayEquals(new String[]{"x", "y"}, first);

        // No modification – subsequent call returns same array
        String[] second = list.asTypedArray();
        assertSame(first, second);

        // After a modification, a new array must be produced
        list.add("z");
        String[] third = list.asTypedArray();
        assertNotSame(first, third);
        assertArrayEquals(new String[]{"x", "y", "z"}, third);
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case and exception handling                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testNullElementsHandling() {
        COWArrayList<String> list = newList();
        assertTrue(list.add(null));
        assertTrue(list.contains(null));
        assertTrue(list.remove(null));
        assertFalse(list.contains(null));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetOutOfBoundsThrows() {
        COWArrayList<String> list = newList("only");
        // The internal array copy is refreshed lazily; the call below should trigger
        // an ArrayIndexOutOfBoundsException which is a subclass of IndexOutOfBoundsException.
        list.get(5);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddAtInvalidIndexThrows() {
        COWArrayList<Integer> list = newList(1, 2);
        list.add(5, 99); // invalid index
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSetAtInvalidIndexThrows() {
        COWArrayList<String> list = newList("a");
        list.set(2, "b");
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testRemoveAtInvalidIndexThrows() {
        COWArrayList<String> list = newList("a");
        list.remove(3);
    }

    @Test(expected = NullPointerException.class)
    public void testAddAllNullCollectionThrows() {
        COWArrayList<String> list = newList();
        list.addAll((Collection<String>) null);
    }

    @Test(expected = NullPointerException.class)
    public void testAddAllAtIndexNullCollectionThrows() {
        COWArrayList<String> list = newList();
        list.addAll(0, null);
    }

    @Test
    public void testContainsAllWithEmptyCollection() {
        COWArrayList<String> list = newList("a", "b");
        assertTrue(list.containsAll(Collections.emptyList()));
    }

    @Test
    public void testRemoveAllWithEmptyCollectionDoesNotMarkStale() {
        COWArrayList<String> list = newList("x");
        Object[] before = list.toArray();
        assertFalse(list.removeAll(Collections.emptyList()));
        Object[] after = list.toArray();
        // No modification → same cached array instance
        assertSame(before, after);
    }

    @Test
    public void testRetainAllWithEmptyCollectionEmptiesList() {
        COWArrayList<String> list = newList("keep");
        assertTrue(list.retainAll(Collections.emptyList()));
        assertTrue(list.isEmpty());
    }
}
