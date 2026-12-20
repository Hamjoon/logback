package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class COWArrayListTest {

    /*** Basic functionality ***/
    @Test
    public void testSizeIsEmptyAndContains() {
        Integer[] model = new Integer[0];
        COWArrayList<Integer> list = new COWArrayList<>(model);
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());

        list.add(10);
        assertFalse(list.isEmpty());
        assertEquals(1, list.size());
        assertTrue(list.contains(10));
        assertFalse(list.contains(99));
    }

    @Test
    public void testToArrayAndAsTypedArray() {
        String[] model = new String[0];
        COWArrayList<String> list = new COWArrayList<>(model);
        list.add("a");
        list.add("b");

        Object[] objArr = list.toArray();
        assertArrayEquals(new Object[]{"a", "b"}, objArr);

        String[] typed = list.asTypedArray();
        assertArrayEquals(new String[]{"a", "b"}, typed);

        // cached array must be reused while the list is unchanged
        assertSame(typed, list.asTypedArray());

        // after a modification a new array instance must be produced
        list.add("c");
        String[] afterMod = list.asTypedArray();
        assertNotSame(typed, afterMod);
        assertArrayEquals(new String[]{"a", "b", "c"}, afterMod);
    }

    @Test
    public void testAddRemoveSetAndIndexOperations() {
        Integer[] model = new Integer[0];
        COWArrayList<Integer> list = new COWArrayList<>(model);
        list.add(1);
        list.add(2);
        list.add(3);               // [1,2,3]

        assertEquals(Integer.valueOf(2), list.get(1));
        assertEquals(Integer.valueOf(2), list.set(1, 20)); // returns old value
        assertEquals(Integer.valueOf(20), list.get(1));

        list.add(1, 15);           // [1,15,20,3]
        assertEquals(Integer.valueOf(15), list.get(1));

        Integer removed = list.remove(2); // removes 20
        assertEquals(Integer.valueOf(20), removed);
        assertEquals(3, list.size());

        assertEquals(0, list.indexOf(1));
        assertEquals(2, list.lastIndexOf(3));
    }

    /*** Edge‑case & exception tests ***/
    @Test(expected = NullPointerException.class)
    public void testAddNullThrowsNPE() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add(null);
    }

    @Test(expected = NullPointerException.class)
    public void testAddIfAbsentNullThrowsNPE() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.addIfAbsent(null);
    }

    @Test(expected = NullPointerException.class)
    public void testAddAllWithNullElementThrowsNPE() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        List<Integer> coll = new ArrayList<>();
        coll.add(1);
        coll.add(null);
        list.addAll(coll);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetWithNegativeIndex() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        list.add(5);
        list.get(-1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetBeyondSize() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        list.add(5);
        list.get(1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSetWithInvalidIndex() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        list.add(10);
        list.set(5, 20);
    }

    @Test
    public void testAddAtValidAndInvalidIndex() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        // valid insert at index 0 when list is empty
        list.add(0, 1);
        assertEquals(Integer.valueOf(1), list.get(0));

        // now list size =1, index 2 is invalid
        try {
            list.add(2, 3);
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testRemoveAtInvalidIndex() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        list.add(1);
        list.remove(2);
    }

    @Test
    public void testIteratorRemoveUnsupported() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("x");
        Iterator<String> it = list.iterator();
        it.next();
        try {
            it.remove();
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // expected
        }
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSubListInvalidRange() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        list.add(1);
        list.add(2);
        list.subList(1, 0); // from > to
    }

    @Test
    public void testClearAndEmptyArray() {
        String[] model = new String[0];
        COWArrayList<String> list = new COWArrayList<>(model);
        list.add("a");
        list.add("b");
        list.clear();

        assertTrue(list.isEmpty());
        assertEquals(0, list.size());

        // after clear, asTypedArray should return an empty array (no NPE)
        String[] empty = list.asTypedArray();
        assertEquals(0, empty.length);
    }

    @Test
    public void testRemoveObjectReturnsFalseWhenAbsent() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        assertFalse(list.remove(Integer.valueOf(99)));
    }

    @Test
    public void testContainsAllAndRetainAll() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        list.addAll(Arrays.asList(1, 2, 3, 4));

        assertTrue(list.containsAll(Arrays.asList(2, 3)));
        assertFalse(list.containsAll(Arrays.asList(5)));

        // retain only 2 and 4
        list.retainAll(Arrays.asList(2, 4));
        assertEquals(2, list.size());
        assertTrue(list.containsAll(Arrays.asList(2, 4)));
    }

    @Test
    public void testAddAllAtIndex() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.addAll(Arrays.asList("a", "b", "c"));
        list.addAll(1, Arrays.asList("x", "y"));
        assertEquals(Arrays.asList("a", "x", "y", "b", "c"), list);
    }

    @Test
    public void testRemoveAll() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.addAll(Arrays.asList("a", "b", "c", "b"));
        boolean changed = list.removeAll(Arrays.asList("b"));
        assertTrue(changed);
        assertEquals(Arrays.asList("a", "c"), list);
    }

    @Test
    public void testListIteratorBasics() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        list.addAll(Arrays.asList(10, 20, 30));
        ListIterator<Integer> it = list.listIterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(10), it.next());
        assertEquals(Integer.valueOf(20), it.next());
        assertTrue(it.hasPrevious());
        assertEquals(Integer.valueOf(20), it.previous());
    }

    @Test
    public void testSubListView() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.addAll(Arrays.asList("a", "b", "c", "d"));
        List<String> sub = list.subList(1, 3);
        assertEquals(Arrays.asList("b", "c"), sub);
        sub.clear();
        // underlying list must reflect the change
        assertEquals(Arrays.asList("a", "d"), list);
    }
}
