package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class COWArrayListTest {

    /** Helper to create a fresh list with a given initial content */
    private COWArrayList<String> createList(String... elements) {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        for (String e : elements) {
            list.add(e);
        }
        return list;
    }

    @Test
    public void testSizeAndIsEmpty() {
        COWArrayList<String> empty = new COWArrayList<>(new String[0]);
        assertTrue(empty.isEmpty());
        assertEquals(0, empty.size());

        COWArrayList<String> list = createList("a", "b", "c");
        assertFalse(list.isEmpty());
        assertEquals(3, list.size());
    }

    @Test
    public void testContainsAndContainsAll() {
        COWArrayList<String> list = createList("x", "y", "z");
        assertTrue(list.contains("y"));
        assertFalse(list.contains("not"));

        Collection<String> sub = Arrays.asList("x", "z");
        assertTrue(list.containsAll(sub));

        Collection<String> sup = Arrays.asList("x", "y", "z", "extra");
        assertFalse(list.containsAll(sup));
    }

    @Test
    public void testIterator() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        list.add(1);
        list.add(2);
        list.add(3);

        Iterator<Integer> it = list.iterator();
        List<Integer> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertEquals(Arrays.asList(1, 2, 3), collected);
    }

    @Test
    public void testToArrayAndFreshness() {
        COWArrayList<String> list = createList("a", "b");
        Object[] first = list.toArray();
        Object[] second = list.toArray();

        // No modification between calls → same array instance (GC‑free)
        assertSame(first, second);

        // After a modification the copy must be refreshed
        list.add("c");
        Object[] third = list.toArray();
        assertNotSame(first, third);
        assertArrayEquals(new Object[]{"a", "b", "c"}, third);
    }

    @Test
    public void testToArrayWithTypedParameter() {
        COWArrayList<String> list = createList("one", "two");
        String[] arr1 = list.toArray(new String[0]);
        String[] arr2 = list.toArray(new String[0]);

        // Same instance because list hasn't changed
        assertSame(arr1, arr2);

        // Modify list and ensure a new array is produced
        list.add("three");
        String[] arr3 = list.toArray(new String[0]);
        assertNotSame(arr1, arr3);
        assertArrayEquals(new String[]{"one", "two", "three"}, arr3);
    }

    @Test
    public void testAsTypedArrayFreshness() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        list.add(10);
        Integer[] a1 = list.asTypedArray();
        Integer[] a2 = list.asTypedArray();
        assertSame(a1, a2); // still fresh

        list.add(20);
        Integer[] a3 = list.asTypedArray();
        assertNotSame(a1, a3);
        assertArrayEquals(new Integer[]{10, 20}, a3);
    }

    @Test
    public void testAddIfAbsent() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.addIfAbsent("dup");
        list.addIfAbsent("dup"); // should not add a second time

        assertEquals(1, list.size());
        assertEquals("dup", list.get(0));
    }

    @Test
    public void testAddRemoveAndSet() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("first");
        list.add("second");
        assertEquals(2, list.size());

        // remove by object
        assertTrue(list.remove("first"));
        assertEquals(1, list.size());
        assertEquals("second", list.get(0));

        // set at index
        String old = list.set(0, "new");
        assertEquals("second", old);
        assertEquals("new", list.get(0));

        // add at specific index
        list.add(0, "head");
        assertEquals("head", list.get(0));
        assertEquals("new", list.get(1));
    }

    @Test
    public void testRemoveByIndex() {
        COWArrayList<String> list = createList("a", "b", "c");
        String removed = list.remove(1);
        assertEquals("b", removed);
        assertEquals(2, list.size());
        assertEquals("c", list.get(1));
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        COWArrayList<String> list = createList("x", "y", "x", "z");
        assertEquals(0, list.indexOf("x"));
        assertEquals(2, list.lastIndexOf("x"));
        assertEquals(-1, list.indexOf("not"));
    }

    @Test
    public void testAddAllAndAddAllAtIndex() {
        COWArrayList<String> list = createList("a", "b");
        Collection<String> toAdd = Arrays.asList("c", "d");
        assertTrue(list.addAll(toAdd));
        assertEquals(Arrays.asList("a", "b", "c", "d"), list.asTypedArray());

        // addAll at index
        Collection<String> more = Arrays.asList("x", "y");
        assertTrue(list.addAll(1, more));
        assertEquals(Arrays.asList("a", "x", "y", "b", "c", "d"), list.asTypedArray());
    }

    @Test
    public void testRemoveAllAndRetainAll() {
        COWArrayList<String> list = createList("1", "2", "3", "4");
        Collection<String> toRemove = Arrays.asList("2", "4");
        assertTrue(list.removeAll(toRemove));
        assertEquals(Arrays.asList("1", "3"), list.asTypedArray());

        // retain only "1"
        Collection<String> toRetain = Collections.singleton("1");
        assertTrue(list.retainAll(toRetain));
        assertEquals(Collections.singletonList("1"), list.asTypedArray());
    }

    @Test
    public void testClear() {
        COWArrayList<String> list = createList("a", "b");
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());

        // after clear, fresh should be false → new array on next call
        Object[] arr1 = list.toArray();
        list.add("new");
        Object[] arr2 = list.toArray();
        assertNotSame(arr1, arr2);
        assertArrayEquals(new Object[]{"new"}, arr2);
    }

    @Test
    public void testListIteratorAndSubList() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        for (int i = 0; i < 5; i++) {
            list.add(i);
        }

        ListIterator<Integer> it = list.listIterator();
        int sum = 0;
        while (it.hasNext()) {
            sum += it.next();
        }
        assertEquals(10, sum); // 0+1+2+3+4

        List<Integer> sub = list.subList(1, 4); // should contain 1,2,3
        assertEquals(Arrays.asList(1, 2, 3), sub);
    }

    @Test
    public void testNullElements() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add(null);
        list.add("notnull");
        assertEquals(2, list.size());
        assertNull(list.get(0));
        assertTrue(list.contains(null));

        // remove null
        assertTrue(list.remove(null));
        assertEquals(1, list.size());
        assertEquals("notnull", list.get(0));
    }

    @Test
    public void testFreshFlagBehaviourIndirectly() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        // first call creates fresh copy
        String[] first = list.asTypedArray();
        assertSame(first, list.asTypedArray());

        // modify via set (does not change size)
        list.set(0, "x"); // list is empty, set will throw IndexOutOfBounds, so we add first
        // to avoid exception we add then set
        list.add("a");
        String old = list.set(0, "b");
        assertEquals("a", old);
        // after set, fresh should be false → new array
        String[] afterSet = list.asTypedArray();
        assertNotSame(first, afterSet);
        assertArrayEquals(new String[]{"b"}, afterSet);
    }
}
