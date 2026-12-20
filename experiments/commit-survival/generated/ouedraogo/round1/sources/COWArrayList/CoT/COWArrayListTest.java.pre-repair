package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class COWArrayListTest {

    /*** ----------------------------------------------------------------------
     *  Helper methods
     * ---------------------------------------------------------------------- */
    private COWArrayList<Integer> newList(Integer... elements) {
        // model array must be of the correct runtime type; use an empty array of Integer
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        for (Integer e : elements) {
            list.add(e);
        }
        return list;
    }

    /*** ----------------------------------------------------------------------
     *  Public method signatures extracted from COWArrayList
     * ---------------------------------------------------------------------- *
     *  COWArrayList(E[] modelArray)
     *  int size()
     *  boolean isEmpty()
     *  boolean contains(Object o)
     *  Iterator<E> iterator()
     *  Object[] toArray()
     *  <T> T[] toArray(T[] a)
     *  E[] asTypedArray()
     *  void addIfAbsent(E e)
     *  boolean add(E e)
     *  boolean remove(Object o)
     *  boolean containsAll(Collection<?> c)
     *  boolean addAll(Collection<? extends E> c)
     *  boolean addAll(int index, Collection<? extends E> col)
     *  boolean removeAll(Collection<?> col)
     *  boolean retainAll(Collection<?> col)
     *  void clear()
     *  E get(int index)
     *  E set(int index, E element)
     *  void add(int index, E element)
     *  E remove(int index)
     *  int indexOf(Object o)
     *  int lastIndexOf(Object o)
     *  ListIterator<E> listIterator()
     *  ListIterator<E> listIterator(int index)
     *  List<E> subList(int fromIndex, int toIndex)
     * ---------------------------------------------------------------------- */

    /*** ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testConstructorAndSize() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
    }

    @Test
    public void testAddAndSize() {
        COWArrayList<Integer> list = newList(1, 2, 3);
        assertEquals(3, list.size());
        assertFalse(list.isEmpty());
    }

    @Test
    public void testContains() {
        COWArrayList<String> list = newList("a", "b", "c");
        assertTrue(list.contains("b"));
        assertFalse(list.contains("z"));
    }

    @Test
    public void testIterator() {
        COWArrayList<Integer> list = newList(10, 20, 30);
        Iterator<Integer> it = list.iterator();
        List<Integer> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertThat(collected, contains(10, 20, 30));
    }

    @Test
    public void testToArray() {
        COWArrayList<String> list = newList("x", "y");
        Object[] arr = list.toArray();
        assertArrayEquals(new Object[]{"x", "y"}, arr);
    }

    @Test
    public void testToArrayWithTypedArray() {
        COWArrayList<Integer> list = newList(5, 6);
        Integer[] supplied = new Integer[0];
        Integer[] result = list.toArray(supplied);
        assertArrayEquals(new Integer[]{5, 6}, result);
        // The returned array should be of the same runtime type as supplied
        assertThat(result, instanceOf(Integer[].class));
    }

    @Test
    public void testAsTypedArrayFreshness() {
        COWArrayList<Integer> list = newList(1, 2);
        Integer[] first = list.asTypedArray();
        // modify list - should mark copy as stale
        list.add(3);
        Integer[] second = list.asTypedArray();
        assertNotSame(first, second);
        assertArrayEquals(new Integer[]{1, 2, 3}, second);
    }

    @Test
    public void testAddIfAbsent() {
        COWArrayList<String> list = newList("a", "b");
        list.addIfAbsent("c"); // new element
        assertTrue(list.contains("c"));
        int sizeAfterFirstAdd = list.size();

        list.addIfAbsent("a"); // duplicate, should not be added
        assertEquals(sizeAfterFirstAdd, list.size());
    }

    @Test
    public void testRemoveObject() {
        COWArrayList<Integer> list = newList(10, 20, 30);
        boolean removed = list.remove(Integer.valueOf(20));
        assertTrue(removed);
        assertFalse(list.contains(20));
        assertEquals(2, list.size());
    }

    @Test
    public void testContainsAll() {
        COWArrayList<Integer> list = newList(1, 2, 3, 4);
        Collection<Integer> sub = Arrays.asList(2, 3);
        assertTrue(list.containsAll(sub));
        Collection<Integer> notSub = Arrays.asList(2, 5);
        assertFalse(list.containsAll(notSub));
    }

    @Test
    public void testAddAllCollection() {
        COWArrayList<String> list = newList("x");
        Collection<String> toAdd = Arrays.asList("y", "z");
        boolean changed = list.addAll(toAdd);
        assertTrue(changed);
        assertThat(list, contains("x", "y", "z"));
    }

    @Test
    public void testAddAllAtIndex() {
        COWArrayList<Integer> list = newList(1, 4);
        List<Integer> toInsert = Arrays.asList(2, 3);
        boolean changed = list.addAll(1, toInsert);
        assertTrue(changed);
        assertThat(list, contains(1, 2, 3, 4));
    }

    @Test
    public void testRemoveAll() {
        COWArrayList<String> list = newList("a", "b", "c", "b");
        Collection<String> toRemove = Arrays.asList("b", "c");
        boolean changed = list.removeAll(toRemove);
        assertTrue(changed);
        assertThat(list, contains("a"));
    }

    @Test
    public void testRetainAll() {
        COWArrayList<Integer> list = newList(1, 2, 3, 4);
        Collection<Integer> toRetain = Arrays.asList(2, 4);
        boolean changed = list.retainAll(toRetain);
        assertTrue(changed);
        assertThat(list, contains(2, 4));
    }

    @Test
    public void testClear() {
        COWArrayList<String> list = newList("a", "b");
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    public void testGetAndSet() {
        COWArrayList<String> list = newList("first", "second");
        assertEquals("first", list.get(0));
        String old = list.set(0, "newFirst");
        assertEquals("first", old);
        assertEquals("newFirst", list.get(0));
    }

    @Test
    public void testAddAtIndex() {
        COWArrayList<Integer> list = newList(1, 3);
        list.add(1, 2);
        assertThat(list, contains(1, 2, 3));
    }

    @Test
    public void testRemoveAtIndex() {
        COWArrayList<String> list = newList("a", "b", "c");
        String removed = list.remove(1);
        assertEquals("b", removed);
        assertThat(list, contains("a", "c"));
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        COWArrayList<String> list = newList("x", "y", "x", "z");
        assertEquals(0, list.indexOf("x"));
        assertEquals(2, list.lastIndexOf("x"));
        assertEquals(-1, list.indexOf("non"));
    }

    @Test
    public void testListIterator() {
        COWArrayList<Integer> list = newList(5, 6, 7);
        ListIterator<Integer> it = list.listIterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(5), it.next());
        assertEquals(Integer.valueOf(6), it.next());
        assertTrue(it.hasPrevious());
        assertEquals(Integer.valueOf(6), it.previous());
    }

    @Test
    public void testListIteratorWithStartIndex() {
        COWArrayList<String> list = newList("a", "b", "c");
        ListIterator<String> it = list.listIterator(2);
        assertTrue(it.hasNext());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
        assertEquals("c", it.previous());
    }

    @Test
    public void testSubList() {
        COWArrayList<Integer> list = newList(10, 20, 30, 40);
        List<Integer> sub = list.subList(1, 3);
        assertThat(sub, contains(20, 30));
        // modifications on the sublist should affect the original list
        sub.set(0, 99);
        assertEquals(Integer.valueOf(99), list.get(1));
    }

    /*** ----------------------------------------------------------------------
     *  Edge‑case and exception handling tests
     * ---------------------------------------------------------------------- */

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetInvalidIndexThrowsException() {
        COWArrayList<String> list = newList("only");
        list.get(5); // out of bounds
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSetInvalidIndexThrowsException() {
        COWArrayList<Integer> list = newList(1, 2);
        list.set(3, 99);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddAtInvalidIndexThrowsException() {
        COWArrayList<String> list = newList("a");
        list.add(2, "b"); // valid indices are 0..size (1)
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testRemoveAtInvalidIndexThrowsException() {
        COWArrayList<Integer> list = newList(1, 2);
        list.remove(-1);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSubListInvalidRangeThrowsException() {
        COWArrayList<String> list = newList("a", "b", "c");
        list.subList(2, 1); // fromIndex > toIndex
    }

    @Test(expected = NullPointerException.class)
    public void testAddAllNullCollectionThrowsNPE() {
        COWArrayList<Integer> list = newList();
        list.addAll((Collection<Integer>) null);
    }

    @Test(expected = NullPointerException.class)
    public void testAddAllAtIndexNullCollectionThrowsNPE() {
        COWArrayList<String> list = newList("a");
        list.addAll(0, null);
    }

    @Test
    public void testAddIfAbsentWithNull() {
        COWArrayList<String> list = newList();
        list.addIfAbsent(null);
        assertTrue(list.contains(null));
        // Adding null again should not increase size
        int sizeBefore = list.size();
        list.addIfAbsent(null);
        assertEquals(sizeBefore, list.size());
    }

    @Test
    public void testToArrayReturnsFreshCopyAfterModification() {
        COWArrayList<Integer> list = newList(1, 2);
        Object[] first = list.toArray();
        list.add(3);
        Object[] second = list.toArray();
        assertNotSame(first, second);
        assertArrayEquals(new Object[]{1, 2, 3}, second);
    }

    @Test
    public void testIteratorReflectsCurrentState() {
        COWArrayList<Integer> list = newList(1, 2);
        Iterator<Integer> it = list.iterator();
        list.add(3); // underlying list changes after iterator creation
        // iterator is a snapshot of the state at creation (CopyOnWriteArrayList semantics)
        List<Integer> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertThat(iterated, contains(1, 2));
    }

    @Test
    public void testListIsThreadSafeForReadOperations() throws Exception {
        // Simple sanity check that concurrent reads do not throw exceptions.
        final COWArrayList<Integer> list = newList();
        for (int i = 0; i < 1000; i++) {
            list.add(i);
        }

        Thread t1 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                assertEquals(Integer.valueOf(i), list.get(i));
            }
        });
        Thread t2 = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                assertTrue(list.contains(i));
            }
        });
        t1.start();
        t2.start();
        t1.join();
        t2.join();
    }
}
