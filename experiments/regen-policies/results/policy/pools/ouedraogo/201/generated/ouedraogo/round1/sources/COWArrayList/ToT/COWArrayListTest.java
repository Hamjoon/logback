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

    @Test
    public void testSizeAndIsEmpty() {
        COWArrayList<Integer> empty = new COWArrayList<>(new Integer[0]);
        assertTrue(empty.isEmpty());
        assertEquals(0, empty.size());

        empty.add(1);
        assertFalse(empty.isEmpty());
        assertEquals(1, empty.size());
    }

    @Test
    public void testContainsAndContainsAll() {
        COWArrayList<Integer> list = newList(1, 2, 3);
        assertTrue(list.contains(2));
        assertFalse(list.contains(5));

        assertTrue(list.containsAll(Arrays.asList(1, 3)));
        assertFalse(list.containsAll(Arrays.asList(1, 4)));
    }

    @Test
    public void testIteratorAndListIterator() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("a");
        list.add("b");
        list.add("c");

        Iterator<String> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());

        ListIterator<String> lit = list.listIterator(1);
        assertEquals(1, lit.nextIndex());
        assertEquals("b", lit.next());
        assertEquals("a", lit.previous());
    }

    @Test
    public void testAddAndAddIfAbsent() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("x");
        assertEquals(1, list.size());
        assertTrue(list.contains("x"));

        // addIfAbsent should not add duplicate
        list.addIfAbsent("x");
        assertEquals(1, list.size());

        // adding a different element works
        list.addIfAbsent("y");
        assertEquals(2, list.size());
        assertTrue(list.containsAll(Arrays.asList("x", "y")));
    }

    @Test(expected = NullPointerException.class)
    public void testAddNullThrowsNPE() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add(null); // CopyOnWriteArrayList does not allow null
    }

    @Test
    public void testRemoveObjectAndRemoveByIndex() {
        COWArrayList<Integer> list = newList(10, 20, 30);
        assertTrue(list.remove((Object) 20));
        assertEquals(2, list.size());
        assertFalse(list.contains(20));

        Integer removed = list.remove(0);
        assertEquals(Integer.valueOf(10), removed);
        assertEquals(1, list.size());
        assertEquals(Integer.valueOf(30), list.get(0));
    }

    @Test
    public void testAddAllAndAddAllAtIndex() {
        COWArrayList<Integer> list = newList(1, 2);
        list.addAll(Arrays.asList(3, 4));
        assertEquals(Arrays.asList(1, 2, 3, 4), list.subList(0, list.size()));

        list.addAll(2, Arrays.asList(5, 6));
        assertEquals(Arrays.asList(1, 2, 5, 6, 3, 4), list.subList(0, list.size()));
    }

    @Test
    public void testRemoveAllAndRetainAll() {
        COWArrayList<String> list = newList("a", "b", "c", "d");
        list.removeAll(Arrays.asList("b", "c"));
        assertEquals(Arrays.asList("a", "d"), list.subList(0, list.size()));

        list.retainAll(Collections.singleton("a"));
        assertEquals(1, list.size());
        assertEquals("a", list.get(0));
    }

    @Test
    public void testClear() {
        COWArrayList<Integer> list = newList(1, 2, 3);
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    public void testGetSetAddAtIndex() {
        COWArrayList<String> list = newList("first", "second");
        list.add(1, "middle");
        assertEquals("middle", list.get(1));
        assertEquals("second", list.get(2));

        String old = list.set(2, "last");
        assertEquals("second", old);
        assertEquals("last", list.get(2));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetOutOfBoundsThrows() {
        COWArrayList<Integer> list = newList(1, 2);
        list.get(5);
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        COWArrayList<Integer> list = newList(5, 10, 5, 20);
        assertEquals(0, list.indexOf(5));
        assertEquals(2, list.lastIndexOf(5));
        assertEquals(-1, list.indexOf(99));
    }

    @Test
    public void testToArrayAndToArrayTyped() {
        COWArrayList<String> list = newList("x", "y");
        // first call creates fresh copy
        Object[] arr1 = list.toArray();
        assertArrayEquals(new Object[]{"x", "y"}, arr1);

        // second call without modification should return same instance (GC‑free)
        Object[] arr2 = list.toArray();
        assertSame(arr1, arr2);

        // typed version
        String[] typed1 = list.asTypedArray();
        assertArrayEquals(new String[]{"x", "y"}, typed1);
        assertSame(typed1, list.asTypedArray()); // still same instance

        // generic toArray(T[])
        String[] generic = list.toArray(new String[0]);
        assertSame(typed1, generic); // implementation casts ourCopy
    }

    @Test
    public void testFreshFlagBehaviourAfterModification() {
        COWArrayList<Integer> list = newList(1, 2);
        Integer[] first = list.asTypedArray();

        // modify the list
        list.add(3);
        Integer[] second = list.asTypedArray();

        // should be a new array instance
        assertNotSame(first, second);
        assertArrayEquals(new Integer[]{1, 2, 3}, second);
    }

    @Test
    public void testSubListReflectsChangesAndStaleBehavior() {
        COWArrayList<Integer> list = newList(0, 1, 2, 3, 4);
        List<Integer> sub = list.subList(1, 4); // view of 1,2,3
        assertEquals(Arrays.asList(1,2,3), sub);

        // modify through sublist
        sub.set(0, 10);
        assertEquals(Integer.valueOf(10), list.get(1));

        // after sublist modification, the copy must be stale
        Integer[] before = list.asTypedArray();
        sub.remove(1); // removes element '2' from original list
        Integer[] after = list.asTypedArray();

        assertNotSame(before, after);
        assertArrayEquals(new Integer[]{0,10,3,4}, after);
    }
}
