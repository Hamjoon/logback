package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public class COWArrayListTest {

    /** Helper to create a fresh list with given elements */
    private COWArrayList<Integer> newList(Integer... elems) {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        for (Integer e : elems) {
            list.add(e);
        }
        return list;
    }

    /* ----------------------------------------------------------------------
     * size(), isEmpty(), contains()
     * ---------------------------------------------------------------------- */
    @Test
    public void testSizeIsEmptyAndContains() {
        COWArrayList<Integer> list = newList();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());

        list.add(10);
        assertFalse(list.isEmpty());
        assertEquals(1, list.size());
        assertTrue(list.contains(10));
        assertFalse(list.contains(5));

        list.addIfAbsent(10); // duplicate should not be added
        assertEquals(1, list.size());
    }

    /* ----------------------------------------------------------------------
     * iterator()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIteratorTraversal() {
        COWArrayList<Integer> list = newList(1, 2, 3);
        Iterator<Integer> it = list.iterator();

        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(1), it.next());
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(2), it.next());
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(3), it.next());
        assertFalse(it.hasNext());
    }

    /* ----------------------------------------------------------------------
     * toArray() and toArray(T[])
     * ---------------------------------------------------------------------- */
    @Test
    public void testToArrayCopiesAreFreshAndGCFree() {
        COWArrayList<Integer> list = newList(5, 6, 7);
        Object[] arr1 = list.toArray();
        Object[] arr2 = list.toArray();
        assertSame("Consecutive toArray() without modification should return same instance", arr1, arr2);

        // after modification, a new array must be produced
        list.add(8);
        Object[] arr3 = list.toArray();
        assertNotSame("Array must be refreshed after modification", arr1, arr3);
        assertArrayEquals(new Object[]{5,6,7,8}, arr3);
    }

    @Test
    public void testTypedToArray() {
        COWArrayList<Integer> list = newList(9, 10);
        Integer[] typed = list.asTypedArray();
        assertArrayEquals(new Integer[]{9,10}, typed);

        // ensure fresh flag works across asTypedArray and toArray
        list.add(11);
        Integer[] typed2 = list.asTypedArray();
        assertNotSame(typed, typed2);
        assertArrayEquals(new Integer[]{9,10,11}, typed2);
    }

    @Test
    public void testToArrayWithSuppliedArray() {
        COWArrayList<Integer> list = newList(1, 2, 3);
        Integer[] supplied = new Integer[0];
        Integer[] result = list.toArray(supplied);
        // The implementation casts ourCopy, so result should be the same instance as ourCopy
        assertArrayEquals(new Integer[]{1,2,3}, result);
        // Changing list should give a new array instance
        list.add(4);
        Integer[] result2 = list.toArray(supplied);
        assertNotSame(result, result2);
        assertArrayEquals(new Integer[]{1,2,3,4}, result2);
    }

    /* ----------------------------------------------------------------------
     * addIfAbsent(), add(E), remove(Object)
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddIfAbsentAndAddAndRemoveObject() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.addIfAbsent("a");
        assertEquals(1, list.size());
        assertTrue(list.contains("a"));

        // duplicate via addIfAbsent should be ignored
        list.addIfAbsent("a");
        assertEquals(1, list.size());

        // normal add allows duplicates
        list.add("a");
        assertEquals(2, list.size());

        // remove by object removes first occurrence
        assertTrue(list.remove("a"));
        assertEquals(1, list.size());
        assertTrue(list.contains("a")); // second "a" still present

        // remove non‑existent returns false
        assertFalse(list.remove("z"));
    }

    /* ----------------------------------------------------------------------
     * containsAll()
     * ---------------------------------------------------------------------- */
    @Test
    public void testContainsAll() {
        COWArrayList<Integer> list = newList(1, 2, 3, 4);
        assertTrue(list.containsAll(Arrays.asList(2, 3)));
        assertFalse(list.containsAll(Arrays.asList(2, 5)));
        assertTrue(list.containsAll(Collections.emptyList()));
    }

    /* ----------------------------------------------------------------------
     * addAll(Collection) and addAll(int, Collection)
     * ---------------------------------------------------------------------- */
    @Test
    public void testAddAllVariants() {
        COWArrayList<Integer> list = newList(1);
        assertTrue(list.addAll(Arrays.asList(2, 3)));
        assertArrayEquals(new Integer[]{1,2,3}, list.asTypedArray());

        // addAll at specific index
        list.addAll(1, Arrays.asList(9, 8));
        assertArrayEquals(new Integer[]{1,9,8,2,3}, list.asTypedArray());
    }

    /* ----------------------------------------------------------------------
     * removeAll() and retainAll()
     * ---------------------------------------------------------------------- */
    @Test
    public void testRemoveAllAndRetainAll() {
        COWArrayList<String> list = newList("a", "b", "c", "d");
        assertTrue(list.removeAll(Arrays.asList("b", "c", "x"))); // x not present
        assertArrayEquals(new String[]{"a","d"}, list.asTypedArray());

        // retainAll keeps only specified elements
        list.addAll(Arrays.asList("e","f"));
        assertTrue(list.retainAll(Arrays.asList("a","e")));
        assertArrayEquals(new String[]{"a","e"}, list.asTypedArray());
    }

    /* ----------------------------------------------------------------------
     * clear()
     * ---------------------------------------------------------------------- */
    @Test
    public void testClearEmptiesList() {
        COWArrayList<Integer> list = newList(1,2,3);
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
        // after clear, fresh copy should be refreshed on next read
        Object[] arr = list.toArray();
        assertEquals(0, arr.length);
    }

    /* ----------------------------------------------------------------------
     * get(int), set(int, E), add(int, E), remove(int)
     * ---------------------------------------------------------------------- */
    @Test
    public void testRandomAccessAndMutations() {
        COWArrayList<Integer> list = newList(10,20,30);
        assertEquals(Integer.valueOf(20), list.get(1));

        // set returns old value
        Integer old = list.set(1, 25);
        assertEquals(Integer.valueOf(20), old);
        assertEquals(Integer.valueOf(25), list.get(1));

        // add at index
        list.add(1, 15);
        assertArrayEquals(new Integer[]{10,15,25,30}, list.asTypedArray());

        // remove at index returns removed element
        Integer removed = list.remove(2);
        assertEquals(Integer.valueOf(25), removed);
        assertArrayEquals(new Integer[]{10,15,30}, list.asTypedArray());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetOutOfBoundsThrows() {
        COWArrayList<Integer> list = newList(1,2);
        list.get(5);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddAtInvalidIndexThrows() {
        COWArrayList<Integer> list = newList(1);
        list.add(5, 99);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testRemoveAtInvalidIndexThrows() {
        COWArrayList<Integer> list = newList(1);
        list.remove(-1);
    }

    /* ----------------------------------------------------------------------
     * indexOf() and lastIndexOf()
     * ---------------------------------------------------------------------- */
    @Test
    public void testIndexSearches() {
        COWArrayList<String> list = newList("x","y","x","z");
        assertEquals(0, list.indexOf("x"));
        assertEquals(2, list.lastIndexOf("x"));
        assertEquals(-1, list.indexOf("q"));
    }

    /* ----------------------------------------------------------------------
     * listIterator() and listIterator(int)
     * ---------------------------------------------------------------------- */
    @Test
    public void testListIterators() {
        COWArrayList<Integer> list = newList(5,6,7);
        ListIterator<Integer> it = list.listIterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(5), it.next());
        assertEquals(Integer.valueOf(6), it.next());
        assertEquals(Integer.valueOf(7), it.next());
        assertFalse(it.hasNext());

        // iterator starting at index 1
        ListIterator<Integer> it2 = list.listIterator(1);
        assertEquals(Integer.valueOf(6), it2.next());
        assertTrue(it2.hasPrevious());
        assertEquals(Integer.valueOf(6), it2.previous());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testListIteratorInvalidStartThrows() {
        COWArrayList<Integer> list = newList(1,2,3);
        list.listIterator(5);
    }

    /* ----------------------------------------------------------------------
     * subList()
     * ---------------------------------------------------------------------- */
    @Test
    public void testSubListView() {
        COWArrayList<String> list = newList("a","b","c","d");
        List<String> sub = list.subList(1,3);
        assertEquals(Arrays.asList("b","c"), sub);
        // modifications on sublist affect the underlying list
        sub.remove(0);
        assertArrayEquals(new String[]{"a","c","d"}, list.asTypedArray());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSubListInvalidRangeThrows() {
        COWArrayList<Integer> list = newList(1,2,3);
        list.subList(2,1);
    }

    /* ----------------------------------------------------------------------
     * Stale/Fresh behavior verification across multiple read methods
     * ---------------------------------------------------------------------- */
    @Test
    public void testFreshFlagAcrossMethods() {
        COWArrayList<Integer> list = newList(1,2);
        // First read establishes a fresh copy
        Integer[] a1 = list.asTypedArray();
        // Subsequent reads without modification should return same array instance
        Integer[] a2 = list.toArray(new Integer[0]);
        Integer[] a3 = list.toArray();
        assertSame(a1, a2);
        assertSame(a1, a3);

        // Modification invalidates freshness
        list.add(3);
        Integer[] a4 = list.asTypedArray();
        assertNotSame(a1, a4);
        assertArrayEquals(new Integer[]{1,2,3}, a4);
    }

    /* ----------------------------------------------------------------------
     * Null handling – the underlying CopyOnWriteArrayList permits null elements
     * ---------------------------------------------------------------------- */
    @Test
    public void testNullElements() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add(null);
        assertEquals(1, list.size());
        assertTrue(list.contains(null));
        assertNull(list.get(0));

        // remove null
        assertTrue(list.remove(null));
        assertTrue(list.isEmpty());
    }
}
