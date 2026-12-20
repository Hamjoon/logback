package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

/**
 * Comprehensive JUnit‑4 test suite for {@link COWArrayList}.
 * The tests exercise every public method, verify the copy‑on‑write semantics
 * (fresh vs. stale arrays) and check that the list behaves like a normal
 * {@link java.util.List}.
 */
public class COWArrayListTest {

    /** Helper to create an empty COWArrayList of Integer. */
    private COWArrayList<Integer> newEmptyList() {
        return new COWArrayList<>(new Integer[0]);
    }

    /** Helper to create a list pre‑populated with the supplied values. */
    private COWArrayList<Integer> newList(Integer... values) {
        COWArrayList<Integer> list = newEmptyList();
        for (Integer v : values) {
            list.add(v);
        }
        return list;
    }

    @Test
    public void testAddAndSize_isEmpty() {
        COWArrayList<Integer> list = newEmptyList();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());

        list.add(10);
        list.add(20);
        assertFalse(list.isEmpty());
        assertEquals(2, list.size());
        assertTrue(list.contains(10));
        assertTrue(list.contains(20));
    }

    @Test
    public void testAddIfAbsent() {
        COWArrayList<Integer> list = newEmptyList();
        list.addIfAbsent(1);
        list.addIfAbsent(2);
        list.addIfAbsent(1); // duplicate – should be ignored

        assertEquals(2, list.size());
        assertTrue(list.containsAll(Arrays.asList(1, 2)));
    }

    @Test
    public void testRemoveObject() {
        COWArrayList<Integer> list = newList(1, 2, 3);
        boolean removed = list.remove(Integer.valueOf(2));
        assertTrue(removed);
        assertEquals(2, list.size());
        assertFalse(list.contains(2));

        // after removal, a fresh array must be produced
        Integer[] arr1 = list.asTypedArray();
        list.add(4);
        Integer[] arr2 = list.asTypedArray();
        assertNotSame("Array should be refreshed after modification", arr1, arr2);
        assertArrayEquals(new Integer[]{1, 3, 4}, arr2);
    }

    @Test
    public void testToArray_and_ToArray_Typed() {
        COWArrayList<Integer> list = newList(5, 6, 7);

        // Object[] version
        Object[] objArray = list.toArray();
        assertArrayEquals(new Object[]{5, 6, 7}, objArray);

        // Typed version – should return the same internal array instance
        Integer[] typedArray = list.asTypedArray();
        assertSame("toArray() and asTypedArray() should share the same fresh copy",
                objArray, typedArray);

        // Generic T[] version
        Integer[] genericArray = list.toArray(new Integer[0]);
        assertSame("toArray(T[]) should return the internal fresh copy", typedArray, genericArray);
        assertArrayEquals(new Integer[]{5, 6, 7}, genericArray);
    }

    @Test
    public void testArrayRefreshAfterModifications() {
        COWArrayList<Integer> list = newList(1, 2);
        Integer[] first = list.asTypedArray();

        // add a new element – should stale the copy
        list.add(3);
        Integer[] second = list.asTypedArray();
        assertNotSame(first, second);
        assertArrayEquals(new Integer[]{1, 2, 3}, second);

        // set an element – also stale the copy
        list.set(0, 10);
        Integer[] third = list.asTypedArray();
        assertNotSame(second, third);
        assertArrayEquals(new Integer[]{10, 2, 3}, third);
    }

    @Test
    public void testGetAndSet() {
        COWArrayList<Integer> list = newList(100, 200);
        assertEquals(Integer.valueOf(100), list.get(0));
        assertEquals(Integer.valueOf(200), list.get(1));

        Integer old = list.set(1, 250);
        assertEquals(Integer.valueOf(200), old);
        assertEquals(Integer.valueOf(250), list.get(1));
    }

    @Test
    public void testAddAtIndex() {
        COWArrayList<Integer> list = newList(1, 3);
        list.add(1, 2); // insert 2 at position 1
        assertArrayEquals(new Integer[]{1, 2, 3}, list.asTypedArray());
    }

    @Test
    public void testRemoveAtIndex() {
        COWArrayList<Integer> list = newList(10, 20, 30);
        Integer removed = list.remove(1);
        assertEquals(Integer.valueOf(20), removed);
        assertArrayEquals(new Integer[]{10, 30}, list.asTypedArray());
    }

    @Test
    public void testContainsAndContainsAll() {
        COWArrayList<Integer> list = newList(4, 5, 6);
        assertTrue(list.contains(5));
        assertFalse(list.contains(99));

        List<Integer> sub = Arrays.asList(4, 6);
        assertTrue(list.containsAll(sub));

        List<Integer> notSub = Arrays.asList(4, 99);
        assertFalse(list.containsAll(notSub));
    }

    @Test
    public void testAddAllCollection() {
        COWArrayList<Integer> list = newList(1);
        List<Integer> toAdd = Arrays.asList(2, 3, 4);
        boolean changed = list.addAll(toAdd);
        assertTrue(changed);
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, list.asTypedArray());
    }

    @Test
    public void testAddAllAtIndex() {
        COWArrayList<Integer> list = newList(1, 4);
        List<Integer> toAdd = Arrays.asList(2, 3);
        boolean changed = list.addAll(1, toAdd);
        assertTrue(changed);
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, list.asTypedArray());
    }

    @Test
    public void testRemoveAll() {
        COWArrayList<Integer> list = newList(1, 2, 3, 4);
        List<Integer> toRemove = Arrays.asList(2, 4);
        boolean changed = list.removeAll(toRemove);
        assertTrue(changed);
        assertArrayEquals(new Integer[]{1, 3}, list.asTypedArray());
    }

    @Test
    public void testRetainAll() {
        COWArrayList<Integer> list = newList(1, 2, 3, 4);
        List<Integer> toRetain = Arrays.asList(2, 3);
        boolean changed = list.retainAll(toRetain);
        assertTrue(changed);
        assertArrayEquals(new Integer[]{2, 3}, list.asTypedArray());
    }

    @Test
    public void testClear() {
        COWArrayList<Integer> list = newList(5, 6, 7);
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
        assertArrayEquals(new Integer[0], list.asTypedArray());
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        COWArrayList<Integer> list = newList(1, 2, 3, 2, 1);
        assertEquals(0, list.indexOf(1));
        assertEquals(4, list.lastIndexOf(1));
        assertEquals(1, list.indexOf(2));
        assertEquals(3, list.lastIndexOf(2));
        assertEquals(-1, list.indexOf(99));
    }

    @Test
    public void testIteratorAndListIterator() {
        COWArrayList<Integer> list = newList(10, 20, 30);
        // iterator
        List<Integer> collected = new ArrayList<>();
        for (Integer i : list) {
            collected.add(i);
        }
        assertEquals(Arrays.asList(10, 20, 30), collected);

        // listIterator forward
        ListIterator<Integer> it = list.listIterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(10), it.next());
        assertEquals(Integer.valueOf(20), it.next());
        assertEquals(Integer.valueOf(30), it.next());
        assertFalse(it.hasNext());

        // listIterator starting at index 1
        ListIterator<Integer> it2 = list.listIterator(1);
        assertEquals(Integer.valueOf(20), it2.next());
        assertEquals(Integer.valueOf(30), it2.next());
        assertFalse(it2.hasNext());
        assertTrue(it2.hasPrevious());
        assertEquals(Integer.valueOf(30), it2.previous());
    }

    @Test
    public void testSubList() {
        COWArrayList<Integer> list = newList(0, 1, 2, 3, 4);
        List<Integer> sub = list.subList(1, 4); // should contain 1,2,3
        assertEquals(3, sub.size());
        assertThat(sub, contains(1, 2, 3));

        // modifications via sublist should affect the original list
        sub.set(0, 10);
        assertEquals(Integer.valueOf(10), list.get(1));
        assertArrayEquals(new Integer[]{0, 10, 2, 3, 4}, list.asTypedArray());
    }

    @Test
    public void testStaleBehaviorWhenNoModification() {
        COWArrayList<Integer> list = newList(42);
        Integer[] first = list.asTypedArray();
        // calling asTypedArray again without any modification should return the same array
        Integer[] second = list.asTypedArray();
        assertSame(first, second);
    }
}
