package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

public class COWArrayListTest {

    // Helper to create a fresh list with a given initial content
    private COWArrayList<String> newList(String... elements) {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        for (String e : elements) {
            list.add(e);
        }
        return list;
    }

    @Test
    public void testSizeAndIsEmpty() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());

        list.add("a");
        assertFalse(list.isEmpty());
        assertEquals(1, list.size());

        list.add("b");
        assertEquals(2, list.size());
    }

    @Test
    public void testContains() {
        COWArrayList<String> list = newList("x", "y", "z");
        assertTrue(list.contains("y"));
        assertFalse(list.contains("w"));
    }

    @Test
    public void testIterator() {
        COWArrayList<String> list = newList("one", "two", "three");
        Iterator<String> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals("one", it.next());
        assertEquals("two", it.next());
        assertEquals("three", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    public void testToArrayAndFreshness() {
        COWArrayList<String> list = newList("a", "b");
        Object[] arr1 = list.toArray();
        Object[] arr2 = list.toArray(); // no modification in between
        assertSame("Arrays should be the same instance when list is fresh", arr1, arr2);
        assertArrayEquals(new Object[]{"a", "b"}, arr1);

        // modify list – freshness should be cleared
        list.add("c");
        Object[] arr3 = list.toArray();
        assertNotSame("Array instance must change after modification", arr1, arr3);
        assertArrayEquals(new Object[]{"a", "b", "c"}, arr3);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testToArrayWithTypedArray() {
        COWArrayList<String> list = newList("p", "q");
        String[] typed = list.toArray(new String[0]);
        assertArrayEquals(new String[]{"p", "q"}, typed);

        // second call without modification returns same instance
        String[] typed2 = list.toArray(new String[0]);
        assertSame("Typed array should be same instance when fresh", typed, typed2);

        // after modification a new array is produced
        list.add("r");
        String[] typed3 = list.toArray(new String[0]);
        assertNotSame("Typed array must be new after modification", typed, typed3);
        assertArrayEquals(new String[]{"p", "q", "r"}, typed3);
    }

    @Test
    public void testAsTypedArray() {
        COWArrayList<String> list = newList("alpha", "beta");
        String[] arr1 = list.asTypedArray();
        String[] arr2 = list.asTypedArray(); // still fresh
        assertSame(arr1, arr2);
        assertArrayEquals(new String[]{"alpha", "beta"}, arr1);

        list.add("gamma");
        String[] arr3 = list.asTypedArray();
        assertNotSame(arr1, arr3);
        assertArrayEquals(new String[]{"alpha", "beta", "gamma"}, arr3);
    }

    @Test
    public void testAddIfAbsent() {
        COWArrayList<String> list = newList("x");
        list.addIfAbsent("x"); // already present, should not add duplicate
        assertEquals(1, list.size());

        list.addIfAbsent("y");
        assertEquals(2, list.size());
        assertTrue(list.contains("y"));
    }

    @Test
    public void testAdd() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        assertTrue(list.add("first"));
        assertEquals(1, list.size());
        assertEquals("first", list.get(0));
    }

    @Test
    public void testRemoveObject() {
        COWArrayList<String> list = newList("a", "b", "c");
        assertTrue(list.remove("b"));
        assertEquals(2, list.size());
        assertFalse(list.contains("b"));

        assertFalse("Removing non‑existent element should return false", list.remove("z"));
    }

    @Test
    public void testContainsAll() {
        COWArrayList<String> list = newList("a", "b", "c");
        List<String> subset = Arrays.asList("a", "c");
        List<String> superset = Arrays.asList("a", "b", "c", "d");

        assertTrue(list.containsAll(subset));
        assertFalse(list.containsAll(superset));
    }

    @Test
    public void testAddAllCollection() {
        COWArrayList<String> list = newList("1");
        List<String> toAdd = Arrays.asList("2", "3");
        assertTrue(list.addAll(toAdd));
        assertEquals(3, list.size());
        assertThat(list, contains("1", "2", "3"));
    }

    @Test
    public void testAddAllAtIndex() {
        COWArrayList<String> list = newList("a", "d");
        List<String> middle = Arrays.asList("b", "c");
        assertTrue(list.addAll(1, middle));
        assertEquals(4, list.size());
        assertThat(list, contains("a", "b", "c", "d"));
    }

    @Test
    public void testRemoveAll() {
        COWArrayList<String> list = newList("x", "y", "z");
        List<String> toRemove = Arrays.asList("y", "z", "nonexistent");
        assertTrue(list.removeAll(toRemove));
        assertEquals(1, list.size());
        assertEquals("x", list.get(0));
    }

    @Test
    public void testRetainAll() {
        COWArrayList<String> list = newList("a", "b", "c", "d");
        List<String> retain = Arrays.asList("b", "c", "e");
        assertTrue(list.retainAll(retain));
        assertEquals(2, list.size());
        assertThat(list, contains("b", "c"));
    }

    @Test
    public void testClear() {
        COWArrayList<String> list = newList("foo", "bar");
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
        assertArrayEquals(new Object[0], list.toArray());
    }

    @Test
    public void testGetAndIndexBounds() {
        COWArrayList<String> list = newList("first", "second");
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));

        try {
            list.get(2);
            fail("Expected IndexOutOfBoundsException for get(2)");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }
    }

    @Test
    public void testSet() {
        COWArrayList<String> list = newList("old");
        String previous = list.set(0, "new");
        assertEquals("old", previous);
        assertEquals("new", list.get(0));
    }

    @Test
    public void testAddAtIndex() {
        COWArrayList<String> list = newList("a", "c");
        list.add(1, "b");
        assertThat(list, contains("a", "b", "c"));
    }

    @Test
    public void testRemoveAtIndex() {
        COWArrayList<String> list = newList("x", "y", "z");
        String removed = list.remove(1);
        assertEquals("y", removed);
        assertThat(list, contains("x", "z"));
        assertEquals(2, list.size());
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        COWArrayList<String> list = newList("dup", "unique", "dup");
        assertEquals(0, list.indexOf("dup"));
        assertEquals(2, list.lastIndexOf("dup"));
        assertEquals(1, list.indexOf("unique"));
        assertEquals(-1, list.indexOf("missing"));
    }

    @Test
    public void testListIterator() {
        COWArrayList<String> list = newList("a", "b", "c");
        ListIterator<String> it = list.listIterator();
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertEquals(1, it.nextIndex());

        it.add("x"); // underlying list supports add via iterator
        assertEquals("x", list.get(1));
        assertEquals(4, list.size());
    }

    @Test
    public void testListIteratorWithStartIndex() {
        COWArrayList<String> list = newList("zero", "one", "two", "three");
        ListIterator<String> it = list.listIterator(2);
        assertEquals(2, it.nextIndex());
        assertEquals("two", it.next());
        assertEquals("three", it.next());
        assertFalse(it.hasNext());

        it.previous(); // back to "three"
        assertEquals("three", it.previous());
        assertEquals(2, it.nextIndex());
    }

    @Test
    public void testSubList() {
        COWArrayList<String> list = newList("a", "b", "c", "d", "e");
        List<String> sub = list.subList(1, 4);
        assertEquals(3, sub.size());
        assertThat(sub, contains("b", "c", "d"));

        // modifications on the sublist should reflect in the original list
        sub.set(0, "x");
        assertEquals("x", list.get(1));
    }

    @Test
    public void testStaleFreshFlagBehaviorAcrossMethods() {
        COWArrayList<String> list = newList("a", "b");
        String[] first = list.asTypedArray();

        // invoke a read‑only method that does NOT mark stale
        list.contains("a");
        String[] second = list.asTypedArray();
        assertSame("Fresh flag should stay true after read‑only ops", first, second);

        // invoke a mutating method
        list.add("c");
        String[] third = list.asTypedArray();
        assertNotSame("Array must be refreshed after mutation", first, third);
        assertArrayEquals(new String[]{"a", "b", "c"}, third);
    }
}
