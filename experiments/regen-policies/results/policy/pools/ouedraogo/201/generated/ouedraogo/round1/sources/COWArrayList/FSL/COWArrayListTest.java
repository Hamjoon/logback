package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class COWArrayListTest {

    /** Helper to create a COWArrayList of Strings */
    private COWArrayList<String> newStringList() {
        return new COWArrayList<>(new String[0]);
    }

    @Test
    public void testSizeAndIsEmpty() {
        COWArrayList<String> list = newStringList();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());

        list.add("a");
        assertFalse(list.isEmpty());
        assertEquals(1, list.size());

        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    public void testContainsAndContainsAll() {
        COWArrayList<String> list = newStringList();
        list.add("alpha");
        list.add("beta");

        assertTrue(list.contains("alpha"));
        assertFalse(list.contains("gamma"));

        Collection<String> subset = Arrays.asList("alpha", "beta");
        Collection<String> superset = Arrays.asList("alpha", "beta", "delta");
        assertTrue(list.containsAll(subset));
        assertFalse(list.containsAll(superset));
    }

    @Test
    public void testAddIfAbsent() {
        COWArrayList<String> list = newStringList();
        list.addIfAbsent("x");
        assertEquals(1, list.size());
        assertTrue(list.contains("x"));

        // Adding the same element again must not change size
        list.addIfAbsent("x");
        assertEquals(1, list.size());
    }

    @Test
    public void testAddRemoveObject() {
        COWArrayList<String> list = newStringList();
        assertTrue(list.add("one"));
        assertTrue(list.add("two"));
        assertEquals(2, list.size());

        assertTrue(list.remove("one"));
        assertFalse(list.contains("one"));
        assertEquals(1, list.size());

        // Removing non‑existing element returns false
        assertFalse(list.remove("nonexistent"));
        assertEquals(1, list.size());
    }

    @Test
    public void testAddAllAndAddAllAtIndex() {
        COWArrayList<String> list = newStringList();
        List<String> toAdd = Arrays.asList("a", "b", "c");
        assertTrue(list.addAll(toAdd));
        assertEquals(3, list.size());
        assertEquals("a", list.get(0));
        assertEquals("c", list.get(2));

        List<String> more = Arrays.asList("x", "y");
        list.addAll(1, more); // insert at index 1
        assertEquals(5, list.size());
        assertEquals("a", list.get(0));
        assertEquals("x", list.get(1));
        assertEquals("y", list.get(2));
        assertEquals("b", list.get(3));
    }

    @Test
    public void testRemoveAllAndRetainAll() {
        COWArrayList<String> list = newStringList();
        list.addAll(Arrays.asList("a", "b", "c", "d"));

        // removeAll
        assertTrue(list.removeAll(Arrays.asList("b", "c")));
        assertEquals(2, list.size());
        assertFalse(list.contains("b"));
        assertFalse(list.contains("c"));

        // retainAll
        assertTrue(list.retainAll(Collections.singleton("a")));
        assertEquals(1, list.size());
        assertTrue(list.contains("a"));
    }

    @Test
    public void testClear() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        list.addAll(Arrays.asList(1, 2, 3));
        assertFalse(list.isEmpty());

        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    public void testGetSetAddRemoveByIndex() {
        COWArrayList<String> list = newStringList();
        list.add("first");
        list.add("second");
        list.add("third");

        // get
        assertEquals("second", list.get(1));

        // set
        String old = list.set(1, "newSecond");
        assertEquals("second", old);
        assertEquals("newSecond", list.get(1));

        // add at index
        list.add(1, "inserted");
        assertEquals(4, list.size());
        assertEquals("inserted", list.get(1));
        assertEquals("newSecond", list.get(2));

        // remove by index
        String removed = list.remove(2);
        assertEquals("newSecond", removed);
        assertEquals(3, list.size());
        assertFalse(list.contains("newSecond"));
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        COWArrayList<String> list = newStringList();
        list.addAll(Arrays.asList("dup", "unique", "dup", "dup"));
        assertEquals(0, list.indexOf("dup"));
        assertEquals(3, list.lastIndexOf("dup"));
        assertEquals(1, list.indexOf("unique"));
        assertEquals(-1, list.indexOf("missing"));
    }

    @Test
    public void testIteratorSnapshotBehavior() {
        COWArrayList<String> list = newStringList();
        list.addAll(Arrays.asList("a", "b"));
        Iterator<String> it = list.iterator(); // snapshot of current state

        // modify underlying list after iterator creation
        list.add("c");
        list.remove("a");

        // iterator should still see the original snapshot ("a", "b")
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertEquals(Arrays.asList("a", "b"), iterated);
    }

    @Test
    public void testListIteratorAndSubList() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        list.addAll(Arrays.asList(10, 20, 30, 40));

        ListIterator<Integer> lit = list.listIterator(2);
        assertTrue(lit.hasNext());
        assertEquals(Integer.valueOf(30), lit.next());

        List<Integer> sub = list.subList(1, 3);
        assertEquals(2, sub.size());
        assertEquals(Integer.valueOf(20), sub.get(0));
        assertEquals(Integer.valueOf(30), sub.get(1));
    }

    @Test
    public void testToArrayAndTypedArrayFreshness() {
        COWArrayList<String> list = newStringList();
        list.addAll(Arrays.asList("x", "y"));

        // First call creates a fresh copy
        String[] arr1 = list.asTypedArray();
        assertArrayEquals(new String[]{"x", "y"}, arr1);
        // The same instance should be returned if no modification occurs
        String[] arr2 = list.asTypedArray();
        assertSame(arr1, arr2);

        // Modify the list – this should mark the copy as stale
        list.add("z");

        // Next call must return a new array instance reflecting the change
        String[] arr3 = list.asTypedArray();
        assertArrayEquals(new String[]{"x", "y", "z"}, arr3);
        assertNotSame(arr1, arr3);

        // toArray() without generic type should also respect freshness
        Object[] objArr1 = list.toArray();
        assertSame(arr3, objArr1); // underlying copy is the same object

        // toArray(T[]) should return the same internal array (cast)
        String[] objArr2 = list.toArray(new String[0]);
        assertSame(arr3, objArr2);
    }

    @Test(expected = ArrayIndexOutOfBoundsException.class)
    public void testGetOutOfBoundsThrows() {
        COWArrayList<String> list = newStringList();
        list.add("only");
        // this should throw because index 1 is out of range
        list.get(1);
    }

    @Test
    public void testMultipleModificationsMaintainFreshFlagCorrectly() {
        COWArrayList<String> list = newStringList();
        list.add("a");
        String[] first = list.asTypedArray();

        list.addIfAbsent("b");
        String[] second = list.asTypedArray();
        assertNotSame(first, second);
        assertArrayEquals(new String[]{"a", "b"}, second);

        // add duplicate via addIfAbsent – copy should be stale but size unchanged
        list.addIfAbsent("b");
        String[] third = list.asTypedArray();
        // because the underlying list did not change, the array reference may stay the same
        // but the contract only guarantees GC‑free if no modification; duplicate addIfAbsent is a no‑op,
        // still marks stale, so a new array is produced.
        assertNotSame(second, third);
        assertArrayEquals(new String[]{"a", "b"}, third);
    }
}
