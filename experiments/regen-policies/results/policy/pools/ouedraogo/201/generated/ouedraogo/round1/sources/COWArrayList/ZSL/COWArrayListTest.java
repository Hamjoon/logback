package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

/**
 * Comprehensive JUnit‑4 test suite for {@link COWArrayList}.
 */
public class COWArrayListTest {

    /** Helper to create a fresh list with an empty model array. */
    private COWArrayList<Integer> newList() {
        return new COWArrayList<>(new Integer[0]);
    }

    @Test
    public void testInitialState_andEmptyArrayReuse() {
        COWArrayList<Integer> list = newList();

        assertTrue(list.isEmpty());
        assertEquals(0, list.size());

        // First call creates the internal copy
        Object[] arr1 = list.toArray();
        assertEquals(0, arr1.length);

        // Subsequent calls must return the same (GC‑free) array instance
        Object[] arr2 = list.toArray();
        assertSame("Array instance should be reused when list is not modified", arr1, arr2);
    }

    @Test
    public void testAddAndRefreshCopy() {
        COWArrayList<Integer> list = newList();

        list.add(1);
        list.add(2);

        Integer[] a1 = list.asTypedArray();
        assertArrayEquals(new Integer[]{1, 2}, a1);

        // No modification – same array instance
        Integer[] a2 = list.asTypedArray();
        assertSame(a1, a2);

        // Adding another element must invalidate the stale flag → new array
        list.add(3);
        Integer[] a3 = list.asTypedArray();
        assertNotSame("Array instance must change after modification", a1, a3);
        assertArrayEquals(new Integer[]{1, 2, 3}, a3);
    }

    @Test
    public void testAddIfAbsent() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);

        list.addIfAbsent("alpha");
        list.addIfAbsent("alpha"); // duplicate – should be ignored

        assertEquals(1, list.size());
        assertEquals("alpha", list.get(0));

        // Verify array reflects the single element
        String[] arr = list.asTypedArray();
        assertArrayEquals(new String[]{"alpha"}, arr);
    }

    @Test
    public void testRemoveObjectAndArrayRefresh() {
        COWArrayList<Integer> list = newList();

        list.add(10);
        list.add(20);
        list.add(30);

        // Remove middle element
        boolean removed = list.remove(Integer.valueOf(20));
        assertTrue(removed);
        assertEquals(2, list.size());

        Integer[] arr = list.asTypedArray();
        assertArrayEquals(new Integer[]{10, 30}, arr);
    }

    @Test
    public void testAddAll_andAddAllAtIndex() {
        COWArrayList<Integer> list = newList();

        Collection<Integer> coll = Arrays.asList(5, 6, 7);
        list.addAll(coll);
        assertArrayEquals(new Integer[]{5, 6, 7}, list.asTypedArray());

        // Insert a collection at index 1
        Collection<Integer> more = Arrays.asList(1, 2);
        list.addAll(1, more);
        assertArrayEquals(new Integer[]{5, 1, 2, 6, 7}, list.asTypedArray());
    }

    @Test
    public void testRemoveAll_andRetainAll() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);

        list.addAll(Arrays.asList("a", "b", "c", "d", "e"));

        // removeAll
        boolean changed = list.removeAll(Arrays.asList("b", "d", "x"));
        assertTrue(changed);
        assertArrayEquals(new String[]{"a", "c", "e"}, list.asTypedArray());

        // retainAll – keep only "c" and "e"
        changed = list.retainAll(Arrays.asList("c", "e", "z"));
        assertTrue(changed);
        assertArrayEquals(new String[]{"c", "e"}, list.asTypedArray());
    }

    @Test
    public void testClear() {
        COWArrayList<Integer> list = newList();

        list.addAll(Arrays.asList(1, 2, 3));
        assertFalse(list.isEmpty());

        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());

        // after clear the internal array must be empty and reused
        Object[] arr1 = list.toArray();
        Object[] arr2 = list.toArray();
        assertSame(arr1, arr2);
        assertEquals(0, arr1.length);
    }

    @Test
    public void testSetAndGet() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);

        list.addAll(Arrays.asList("x", "y", "z"));
        assertArrayEquals(new String[]{"x", "y", "z"}, list.asTypedArray());

        // set index 1
        String old = list.set(1, "newY");
        assertEquals("y", old);
        // after set the copy is stale – next get must refresh it
        assertEquals("newY", list.get(1));

        // Verify the refreshed array reflects the change
        String[] arr = list.asTypedArray();
        assertArrayEquals(new String[]{"x", "newY", "z"}, arr);
    }

    @Test
    public void testAddAtIndex_andRemoveAtIndex() {
        COWArrayList<Integer> list = newList();

        list.addAll(Arrays.asList(10, 20, 30));
        list.add(1, 15); // insert at index 1
        assertArrayEquals(new Integer[]{10, 15, 20, 30}, list.asTypedArray());

        Integer removed = list.remove(2); // remove element '20'
        assertEquals(Integer.valueOf(20), removed);
        assertArrayEquals(new Integer[]{10, 15, 30}, list.asTypedArray());
    }

    @Test
    public void testContains_andContainsAll() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);

        list.addAll(Arrays.asList("foo", "bar"));
        assertTrue(list.contains("foo"));
        assertFalse(list.contains("baz"));

        Collection<String> subset = Arrays.asList("foo", "bar");
        Collection<String> superset = Arrays.asList("foo", "bar", "qux");
        assertTrue(list.containsAll(subset));
        assertFalse(list.containsAll(superset));
    }

    @Test
    public void testIndexOf_andLastIndexOf() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);

        list.addAll(Arrays.asList("a", "b", "a", "c", "a"));
        assertEquals(0, list.indexOf("a"));
        assertEquals(4, list.lastIndexOf("a"));
        assertEquals(1, list.indexOf("b"));
        assertEquals(-1, list.indexOf("z"));
    }

    @Test
    public void testIterator_andListIterator() {
        COWArrayList<Integer> list = newList();
        list.addAll(Arrays.asList(1, 2, 3));

        // iterator
        Iterator<Integer> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(1), it.next());
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertFalse(it.hasNext());

        // listIterator from start
        ListIterator<Integer> lit = list.listIterator();
        assertTrue(lit.hasNext());
        assertEquals(Integer.valueOf(1), lit.next());
        lit.previous(); // move back
        assertEquals(Integer.valueOf(1), lit.next());

        // listIterator from index 2
        ListIterator<Integer> lit2 = list.listIterator(2);
        assertEquals(Integer.valueOf(3), lit2.next());
    }

    @Test
    public void testSubListReflectsUnderlyingChanges() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.addAll(Arrays.asList("zero", "one", "two", "three", "four"));

        List<String> sub = list.subList(1, 4); // ["one","two","three"]
        assertEquals(Arrays.asList("one", "two", "three"), sub);

        // Modify the original list and verify sublist view updates accordingly
        list.set(2, "TWO");
        assertEquals("TWO", list.get(2));
        assertEquals(Arrays.asList("one", "TWO", "three"), sub);
    }

    @Test
    public void testToArray_andToArrayGenericReuse() {
        COWArrayList<Integer> list = newList();
        list.addAll(Arrays.asList(100, 200));

        // toArray()
        Object[] objArr1 = list.toArray();
        Object[] objArr2 = list.toArray();
        assertSame("Object[] array should be reused when list unchanged", objArr1, objArr2);
        assertArrayEquals(new Object[]{100, 200}, objArr1);

        // toArray(T[])
        Integer[] target = new Integer[0];
        Integer[] intArr1 = list.toArray(target);
        Integer[] intArr2 = list.toArray(target);
        assertSame("Typed array should be reused when list unchanged", intArr1, intArr2);
        assertArrayEquals(new Integer[]{100, 200}, intArr1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetOutOfBoundsThrows() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("only");
        list.get(5); // should throw
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddAtIndexOutOfBoundsThrows() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add(2, "oops");
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testRemoveAtIndexOutOfBoundsThrows() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.remove(0);
    }
}
