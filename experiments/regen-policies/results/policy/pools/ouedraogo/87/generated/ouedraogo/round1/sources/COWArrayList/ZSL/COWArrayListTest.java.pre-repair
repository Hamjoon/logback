package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

/**
 * Comprehensive JUnit4 test suite for {@link COWArrayList}.
 */
public class COWArrayListTest {

    /** Helper to create an empty COWArrayList of Integers. */
    private COWArrayList<Integer> newEmptyList() {
        return new COWArrayList<>(new Integer[0]);
    }

    /** Helper to create a pre‑populated COWArrayList. */
    private COWArrayList<Integer> newList(Integer... elems) {
        COWArrayList<Integer> list = newEmptyList();
        for (Integer e : elems) {
            list.add(e);
        }
        return list;
    }

    @Test
    public void testSizeAndIsEmpty() {
        COWArrayList<Integer> list = newEmptyList();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());

        list.add(1);
        assertFalse(list.isEmpty());
        assertEquals(1, list.size());

        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    public void testContainsAndContainsAll() {
        COWArrayList<Integer> list = newList(1, 2, 3);
        assertTrue(list.contains(2));
        assertFalse(list.contains(5));

        Collection<Integer> col = Arrays.asList(1, 3);
        assertTrue(list.containsAll(col));

        Collection<Integer> col2 = Arrays.asList(1, 4);
        assertFalse(list.containsAll(col2));
    }

    @Test
    public void testIteratorAndListIterator() {
        COWArrayList<Integer> list = newList(10, 20, 30);
        Iterator<Integer> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(10), it.next());
        assertEquals(Integer.valueOf(20), it.next());
        assertEquals(Integer.valueOf(30), it.next());
        assertFalse(it.hasNext());

        ListIterator<Integer> lit = list.listIterator();
        assertTrue(lit.hasNext());
        assertEquals(Integer.valueOf(10), lit.next());
        assertTrue(lit.hasPrevious());
        assertEquals(Integer.valueOf(10), lit.previous());

        ListIterator<Integer> litAt1 = list.listIterator(1);
        assertEquals(Integer.valueOf(20), litAt1.next());
    }

    @Test
    public void testToArrayAndTypedArrayFreshness() {
        COWArrayList<Integer> list = newList(5, 6);
        Object[] arr1 = list.toArray();
        Object[] arr2 = list.toArray();
        // No modification -> same reference (GC‑free)
        assertSame(arr1, arr2);

        Integer[] typed1 = list.asTypedArray();
        Integer[] typed2 = list.asTypedArray();
        assertSame(typed1, typed2);

        // Modify list, arrays should become stale and new copies returned
        list.add(7);
        Object[] arr3 = list.toArray();
        assertNotSame(arr1, arr3);
        assertArrayEquals(new Object[]{5, 6, 7}, arr3);

        Integer[] typed3 = list.asTypedArray();
        assertNotSame(typed1, typed3);
        assertArrayEquals(new Integer[]{5, 6, 7}, typed3);
    }

    @Test
    public void testAddAndAddIfAbsent() {
        COWArrayList<Integer> list = newEmptyList();
        assertTrue(list.add(1));
        assertTrue(list.add(2));
        assertEquals(2, list.size());

        // addIfAbsent should not add duplicate
        list.addIfAbsent(2);
        assertEquals(2, list.size());

        // addIfAbsent adds new element
        list.addIfAbsent(3);
        assertEquals(3, list.size());
        assertTrue(list.contains(3));
    }

    @Test
    public void testRemoveObjectAndRemoveIndex() {
        COWArrayList<Integer> list = newList(1, 2, 3);
        assertTrue(list.remove(Integer.valueOf(2)));
        assertEquals(2, list.size());
        assertFalse(list.contains(2));

        Integer removed = list.remove(0);
        assertEquals(Integer.valueOf(1), removed);
        assertEquals(1, list.size());
        assertEquals(Integer.valueOf(3), list.get(0));
    }

    @Test
    public void testAddAllVariants() {
        COWArrayList<Integer> list = newList(1, 2);
        Collection<Integer> addCol = Arrays.asList(3, 4);
        assertTrue(list.addAll(addCol));
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, list.asTypedArray());

        // addAll at index
        Collection<Integer> addCol2 = Arrays.asList(5, 6);
        assertTrue(list.addAll(2, addCol2));
        assertArrayEquals(new Integer[]{1, 2, 5, 6, 3, 4}, list.asTypedArray());
    }

    @Test
    public void testRemoveAllAndRetainAll() {
        COWArrayList<Integer> list = newList(1, 2, 3, 4, 5);
        Collection<Integer> toRemove = Arrays.asList(2, 4);
        assertTrue(list.removeAll(toRemove));
        assertArrayEquals(new Integer[]{1, 3, 5}, list.asTypedArray());

        Collection<Integer> toRetain = Arrays.asList(1, 5);
        assertTrue(list.retainAll(toRetain));
        assertArrayEquals(new Integer[]{1, 5}, list.asTypedArray());
    }

    @Test
    public void testClear() {
        COWArrayList<Integer> list = newList(10, 20);
        assertFalse(list.isEmpty());
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
        assertArrayEquals(new Integer[0], list.asTypedArray());
    }

    @Test
    public void testGetSetAddAtIndex() {
        COWArrayList<Integer> list = newList(100, 200);
        assertEquals(Integer.valueOf(200), list.get(1));

        // set returns old value
        Integer old = list.set(1, 250);
        assertEquals(Integer.valueOf(200), old);
        assertEquals(Integer.valueOf(250), list.get(1));

        // add at specific index
        list.add(1, 150);
        assertArrayEquals(new Integer[]{100, 150, 250}, list.asTypedArray());
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        COWArrayList<Integer> list = newList(9, 8, 9, 7);
        assertEquals(0, list.indexOf(9));
        assertEquals(2, list.lastIndexOf(9));
        assertEquals(-1, list.indexOf(5));
    }

    @Test
    public void testSubListView() {
        COWArrayList<Integer> list = newList(1, 2, 3, 4, 5);
        List<Integer> sub = list.subList(1, 4); // should be [2,3,4]
        assertEquals(Arrays.asList(2, 3, 4), sub);

        // modify sublist
        sub.remove(Integer.valueOf(3));
        assertEquals(Arrays.asList(2, 4), sub);
        // underlying list reflects the change
        assertArrayEquals(new Integer[]{1, 2, 4, 5}, list.asTypedArray());
    }

    @Test
    public void testToArrayWithSuppliedArray() {
        COWArrayList<Integer> list = newList(11, 22);
        Integer[] target = new Integer[2];
        Integer[] result = list.toArray(target);
        // The implementation returns its internal copy, not the supplied array
        assertSame(list.asTypedArray(), result);
        assertArrayEquals(new Integer[]{11, 22}, result);
    }

    @Test
    public void testFreshFlagBehaviorAfterMultipleOperations() {
        COWArrayList<Integer> list = newEmptyList();

        // First call creates fresh copy
        Integer[] arr1 = list.asTypedArray();
        assertNotNull(arr1);
        assertEquals(0, arr1.length);

        // Add element -> stale
        list.add(42);
        Integer[] arr2 = list.asTypedArray();
        assertNotSame(arr1, arr2);
        assertArrayEquals(new Integer[]{42}, arr2);

        // Remove element -> stale again
        list.remove(Integer.valueOf(42));
        Integer[] arr3 = list.asTypedArray();
        assertNotSame(arr2, arr3);
        assertEquals(0, arr3.length);
    }

    @Test
    public void testIteratorReflectsCurrentState() {
        COWArrayList<Integer> list = newList(1, 2, 3);
        Iterator<Integer> it = list.iterator();
        assertEquals(Integer.valueOf(1), it.next());

        // Modify list after iterator obtained
        list.add(4);
        // The iterator from underlying CopyOnWriteArrayList sees snapshot at creation,
        // so it should not see the new element.
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertFalse(it.hasNext());
    }
}
