package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class COWArrayListTest {

    // Helper to create a fresh COWArrayList for String elements
    private COWArrayList<String> newStringList() {
        return new COWArrayList<>(new String[0]);
    }

    @Test
    public void testInitialState() {
        COWArrayList<String> list = newStringList();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
        assertArrayEquals(new Object[0], list.toArray());
        assertArrayEquals(new String[0], list.asTypedArray());
    }

    @Test
    public void testAddAndFreshness() {
        COWArrayList<String> list = newStringList();

        // first add
        assertTrue(list.add("a"));
        assertEquals(1, list.size());
        assertEquals("a", list.get(0));

        // after first add, fresh flag should be false until we ask for array
        String[] firstArray = list.asTypedArray(); // triggers refresh
        assertArrayEquals(new String[] { "a" }, firstArray);

        // subsequent calls without modification should return the same array instance
        String[] secondArray = list.asTypedArray();
        assertSame(firstArray, secondArray);

        // add another element, should invalidate freshness
        list.add("b");
        String[] thirdArray = list.asTypedArray();
        assertArrayEquals(new String[] { "a", "b" }, thirdArray);
        assertNotSame(firstArray, thirdArray);
    }

    @Test
    public void testAddIfAbsent() {
        COWArrayList<String> list = newStringList();
        list.addIfAbsent("x");
        list.addIfAbsent("x"); // duplicate, should not be added

        assertEquals(1, list.size());
        assertEquals("x", list.get(0));

        String[] arr = list.asTypedArray();
        assertArrayEquals(new String[] { "x" }, arr);
    }

    @Test
    public void testRemoveAndFreshness() {
        COWArrayList<String> list = newStringList();
        list.add("one");
        list.add("two");
        String[] beforeRemove = list.asTypedArray();

        assertTrue(list.remove("one"));
        assertEquals(1, list.size());
        assertEquals("two", list.get(0));

        // after removal, array must be refreshed
        String[] afterRemove = list.asTypedArray();
        assertArrayEquals(new String[] { "two" }, afterRemove);
        assertNotSame(beforeRemove, afterRemove);
    }

    @Test
    public void testAddAllAndRemoveAll() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        List<Integer> toAdd = Arrays.asList(1, 2, 3);
        assertTrue(list.addAll(toAdd));

        assertEquals(3, list.size());
        assertArrayEquals(new Integer[] {1,2,3}, list.asTypedArray());

        // removeAll a subset
        List<Integer> toRemove = Collections.singletonList(2);
        assertTrue(list.removeAll(toRemove));
        assertEquals(2, list.size());
        assertArrayEquals(new Integer[] {1,3}, list.asTypedArray());
    }

    @Test
    public void testRetainAll() {
        COWArrayList<String> list = newStringList();
        list.addAll(Arrays.asList("a", "b", "c"));
        assertTrue(list.retainAll(Collections.singleton("b")));
        assertEquals(1, list.size());
        assertEquals("b", list.get(0));
    }

    @Test
    public void testClear() {
        COWArrayList<String> list = newStringList();
        list.addAll(Arrays.asList("x", "y"));
        assertFalse(list.isEmpty());
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
        assertArrayEquals(new String[0], list.asTypedArray());
    }

    @Test
    public void testSetAndGet() {
        COWArrayList<String> list = newStringList();
        list.add("old");
        String previous = list.set(0, "new");
        assertEquals("old", previous);
        assertEquals("new", list.get(0));

        // after set, array must be refreshed
        String[] arr = list.asTypedArray();
        assertArrayEquals(new String[] { "new" }, arr);
    }

    @Test
    public void testAddAtIndexAndRemoveAtIndex() {
        COWArrayList<String> list = newStringList();
        list.add("first");
        list.add(0, "zero"); // add at beginning
        assertEquals(2, list.size());
        assertEquals("zero", list.get(0));
        assertEquals("first", list.get(1));

        String removed = list.remove(0);
        assertEquals("zero", removed);
        assertEquals(1, list.size());
        assertEquals("first", list.get(0));
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        COWArrayList<String> list = newStringList();
        list.addAll(Arrays.asList("dup", "mid", "dup"));
        assertEquals(0, list.indexOf("dup"));
        assertEquals(2, list.lastIndexOf("dup"));
        assertEquals(1, list.indexOf("mid"));
        assertEquals(-1, list.indexOf("none"));
    }

    @Test
    public void testIteratorAndListIterator() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        list.addAll(Arrays.asList(10, 20, 30));

        Iterator<Integer> it = list.iterator();
        List<Integer> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertEquals(Arrays.asList(10, 20, 30), collected);

        ListIterator<Integer> li = list.listIterator(1);
        assertTrue(li.hasPrevious());
        assertEquals(Integer.valueOf(10), li.previous());
        assertEquals(Integer.valueOf(20), li.next());
        assertEquals(Integer.valueOf(30), li.next());
    }

    @Test
    public void testSubList() {
        COWArrayList<String> list = newStringList();
        list.addAll(Arrays.asList("a", "b", "c", "d"));
        List<String> sub = list.subList(1, 3);
        assertEquals(Arrays.asList("b", "c"), sub);

        // modifications through sublist affect the main list
        sub.set(0, "x");
        assertEquals("x", list.get(1));
        sub.add("y");
        assertEquals(5, list.size());
        assertEquals("y", list.get(3));
    }

    @Test
    public void testToArrayObjectAndTyped() {
        COWArrayList<String> list = newStringList();
        list.addAll(Arrays.asList("one", "two"));

        Object[] objArray = list.toArray();
        assertArrayEquals(new Object[] {"one", "two"}, objArray);
        assertSame(objArray, list.toArray()); // same instance because still fresh

        String[] typedArray = list.toArray(new String[0]);
        assertArrayEquals(new String[] {"one", "two"}, typedArray);
        assertSame(typedArray, list.asTypedArray()); // same underlying copy
    }

    @Test
    public void testContainsAndContainsAll() {
        COWArrayList<String> list = newStringList();
        list.addAll(Arrays.asList("alpha", "beta"));
        assertTrue(list.contains("alpha"));
        assertFalse(list.contains("gamma"));

        Collection<String> coll = Arrays.asList("alpha", "beta");
        assertTrue(list.containsAll(coll));

        coll = Arrays.asList("alpha", "gamma");
        assertFalse(list.containsAll(coll));
    }

    @Test
    public void testNullElements() {
        COWArrayList<String> list = newStringList();
        list.add(null);
        assertEquals(1, list.size());
        assertNull(list.get(0));
        assertTrue(list.contains(null));
        assertTrue(list.remove(null));
        assertTrue(list.isEmpty());
    }
}
