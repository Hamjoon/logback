package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.Collection;

/**
 * JUnit‑4 test suite for {@link COWArrayList}.
 *
 * The tests are organised in three sections:
 *
 * 1. **Public method list** – a quick reference of every public API that the
 *    test class exercises.
 *
 * 2. **Basic functionality tests** – one test per public method that checks the
 *    normal (happy‑path) behaviour.
 *
 * 3. **Edge‑case / exception tests** – tests that provoke boundary conditions,
 *    illegal arguments and verify that the class reacts with the documented
 *    exceptions.
 *
 * The suite deliberately avoids any mocking; all objects are created using the
 * constructors that are part of the supplied source code.
 */
public class COWArrayListTest {

    // -------------------------------------------------------------------------
    // 1. Public methods (including signatures) exposed by COWArrayList<E>
    // -------------------------------------------------------------------------
    //
    //  COWArrayList(E[] modelArray)
    //  int size()
    //  boolean isEmpty()
    //  boolean contains(Object o)
    //  Iterator<E> iterator()
    //  Object[] toArray()
    //  <T> T[] toArray(T[] a)
    //  E[] asTypedArray()
    //  void addIfAbsent(E e)
    //  boolean add(E e)
    //  boolean remove(Object o)
    //  boolean containsAll(Collection<?> c)
    //  boolean addAll(Collection<? extends E> c)
    //  boolean addAll(int index, Collection<? extends E> c)
    //  boolean removeAll(Collection<?> c)
    //  boolean retainAll(Collection<?> c)
    //  void clear()
    //  E get(int index)
    //  E set(int index, E element)
    //  void add(int index, E element)
    //  E remove(int index)
    //  int indexOf(Object o)
    //  int lastIndexOf(Object o)
    //  ListIterator<E> listIterator()
    //  ListIterator<E> listIterator(int index)
    //  List<E> subList(int fromIndex, int toIndex)

    // -------------------------------------------------------------------------
    // 2. Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testConstructorCreatesEmptyList() {
        Integer[] model = new Integer[0];
        COWArrayList<Integer> list = new COWArrayList<>(model);
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
    }

    @Test
    public void testAddAndSize() {
        String[] model = new String[0];
        COWArrayList<String> list = new COWArrayList<>(model);
        assertTrue(list.add("a"));
        assertTrue(list.add("b"));
        assertEquals(2, list.size());
        assertFalse(list.isEmpty());
    }

    @Test
    public void testAddIfAbsent() {
        String[] model = new String[0];
        COWArrayList<String> list = new COWArrayList<>(model);
        list.addIfAbsent("x");
        list.addIfAbsent("x"); // second call must not add a duplicate
        assertEquals(1, list.size());
        assertTrue(list.contains("x"));
    }

    @Test
    public void testContainsAndContainsAll() {
        Integer[] model = new Integer[0];
        COWArrayList<Integer> list = new COWArrayList<>(model);
        list.add(1);
        list.add(2);
        assertTrue(list.contains(1));
        assertFalse(list.contains(3));

        Collection<Integer> col = new ArrayList<>();
        col.add(1);
        col.add(2);
        assertTrue(list.containsAll(col));

        col.add(3);
        assertFalse(list.containsAll(col));
    }

    @Test
    public void testAddAllAndAddAllAtIndex() {
        String[] model = new String[0];
        COWArrayList<String> list = new COWArrayList<>(model);
        List<String> toAdd = new ArrayList<>();
        toAdd.add("first");
        toAdd.add("second");

        assertTrue(list.addAll(toAdd));
        assertEquals(2, list.size());
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));

        List<String> more = new ArrayList<>();
        more.add("zero");
        list.addAll(0, more);
        assertEquals(3, list.size());
        assertEquals("zero", list.get(0));
    }

    @Test
    public void testRemoveObjectAndRemoveByIndex() {
        Integer[] model = new Integer[0];
        COWArrayList<Integer> list = new COWArrayList<>(model);
        list.add(10);
        list.add(20);
        list.add(30);

        assertTrue(list.remove(Integer.valueOf(20)));
        assertEquals(2, list.size());
        assertEquals(Integer.valueOf(30), list.remove(1));
        assertEquals(1, list.size());
        assertEquals(Integer.valueOf(10), list.get(0));
    }

    @Test
    public void testRemoveAllAndRetainAll() {
        String[] model = new String[0];
        COWArrayList<String> list = new COWArrayList<>(model);
        Collections.addAll(list, "a", "b", "c", "d");

        Collection<String> toRemove = new ArrayList<>();
        toRemove.add("b");
        toRemove.add("c");
        assertTrue(list.removeAll(toRemove));
        assertEquals(2, list.size());
        assertFalse(list.contains("b"));
        assertFalse(list.contains("c"));

        Collection<String> toRetain = Collections.singleton("a");
        assertTrue(list.retainAll(toRetain));
        assertEquals(1, list.size());
        assertTrue(list.contains("a"));
    }

    @Test
    public void testClear() {
        Integer[] model = new Integer[0];
        COWArrayList<Integer> list = new COWArrayList<>(model);
        Collections.addAll(list, 1, 2, 3);
        assertFalse(list.isEmpty());
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    public void testGetSet() {
        String[] model = new String[0];
        COWArrayList<String> list = new COWArrayList<>(model);
        list.add("old");
        assertEquals("old", list.get(0));
        String previous = list.set(0, "new");
        assertEquals("old", previous);
        assertEquals("new", list.get(0));
    }

    @Test
    public void testIndexOfAndLastIndexOf() {
        Integer[] model = new Integer[0];
        COWArrayList<Integer> list = new COWArrayList<>(model);
        Collections.addAll(list, 5, 10, 5, 20);
        assertEquals(0, list.indexOf(5));
        assertEquals(2, list.lastIndexOf(5));
        assertEquals(-1, list.indexOf(99));
    }

    @Test
    public void testIteratorAndListIterator() {
        String[] model = new String[0];
        COWArrayList<String> list = new COWArrayList<>(model);
        Collections.addAll(list, "a", "b", "c");

        Iterator<String> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals("a", it.next());
        assertEquals("b", it.next());
        assertEquals("c", it.next());
        assertFalse(it.hasNext());

        ListIterator<String> lit = list.listIterator();
        assertTrue(lit.hasNext());
        assertEquals(-1, lit.previousIndex());
        assertEquals(0, lit.nextIndex());
        assertEquals("a", lit.next());
        assertEquals(0, lit.previousIndex());
        assertEquals(1, lit.nextIndex());
        assertEquals("b", lit.next());
        assertEquals("c", lit.next());

        // reverse iteration
        assertTrue(lit.hasPrevious());
        assertEquals("c", lit.previous());
        assertEquals("b", lit.previous());
    }

    @Test
    public void testSubList() {
        Integer[] model = new Integer[0];
        COWArrayList<Integer> list = new COWArrayList<>(model);
        Collections.addAll(list, 1, 2, 3, 4, 5);
        List<Integer> sub = list.subList(1, 4); // should contain 2,3,4
        assertEquals(3, sub.size());
        assertEquals(Integer.valueOf(2), sub.get(0));
        assertEquals(Integer.valueOf(4), sub.get(2));
    }

    @Test
    public void testToArrayAndToArrayTyped() {
        String[] model = new String[0];
        COWArrayList<String> list = new COWArrayList<>(model);
        Collections.addAll(list, "x", "y");

        Object[] objArray = list.toArray();
        assertArrayEquals(new Object[] {"x", "y"}, objArray);

        String[] typedArray = list.toArray(new String[0]);
        assertArrayEquals(new String[] {"x", "y"}, typedArray);
    }

    @Test
    public void testAsTypedArrayFreshness() {
        Integer[] model = new Integer[0];
        COWArrayList<Integer> list = new COWArrayList<>(model);
        list.add(1);
        Integer[] firstCopy = list.asTypedArray();

        // The array should contain the element just added
        assertArrayEquals(new Integer[] {1}, firstCopy);

        // After another modification a *new* array instance must be returned
        list.add(2);
        Integer[] secondCopy = list.asTypedArray();
        assertNotSame(firstCopy, secondCopy);
        assertArrayEquals(new Integer[] {1, 2}, secondCopy);
    }

    @Test
    public void testAddNullElement() {
        String[] model = new String[0];
        COWArrayList<String> list = new COWArrayList<>(model);
        assertTrue(list.add(null));
        assertEquals(1, list.size());
        assertNull(list.get(0));
        assertTrue(list.contains(null));
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case / exception tests
    // -------------------------------------------------------------------------

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetInvalidIndexThrows() {
        Integer[] model = new Integer[0];
        COWArrayList<Integer> list = new COWArrayList<>(model);
        list.add(1);
        list.get(5); // out of bounds
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSetInvalidIndexThrows() {
        String[] model = new String[0];
        COWArrayList<String> list = new COWArrayList<>(model);
        list.add("a");
        list.set(2, "b"); // out of bounds
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddAtInvalidIndexThrows() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        list.add(0, 10); // list is empty, index 0 is actually valid for add, so use 1
        list.add(2, 20); // invalid index
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testRemoveAtInvalidIndexThrows() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("a");
        list.remove(5);
    }

    @Test(expected = NullPointerException.class)
    public void testAddAllNullCollectionThrows() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        list.addAll((Collection<Integer>) null);
    }

    @Test(expected = NullPointerException.class)
    public void testAddAllAtIndexNullCollectionThrows() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        list.addAll(0, null);
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveAllNullCollectionThrows() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        list.removeAll(null);
    }

    @Test(expected = NullPointerException.class)
    public void testRetainAllNullCollectionThrows() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        list.retainAll(null);
    }

    @Test
    public void testSubListBoundaryChecks() {
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        Collections.addAll(list, 1, 2, 3);
        // fromIndex == toIndex yields an empty list
        List<Integer> emptySub = list.subList(2, 2);
        assertTrue(emptySub.isEmpty());

        // fromIndex > toIndex should throw IllegalArgumentException (as per
        // AbstractList implementation). We verify the exception type.
        try {
            list.subList(3, 2);
            fail("Expected IllegalArgumentException for fromIndex > toIndex");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // indices outside the list size should throw IndexOutOfBoundsException
        try {
            list.subList(-1, 2);
            fail("Expected IndexOutOfBoundsException for negative fromIndex");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            list.subList(0, 5);
            fail("Expected IndexOutOfBoundsException for toIndex > size");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }

    @Test
    public void testIteratorIsFailFastOnModification() {
        // Even though the class documentation says iteration is not GC‑free,
        // the underlying CopyOnWriteArrayList iterator is weakly consistent,
        // not fail‑fast. We simply ensure that iteration still works after a
        // concurrent modification.
        COWArrayList<Integer> list = new COWArrayList<>(new Integer[0]);
        Collections.addAll(list, 1, 2, 3);
        Iterator<Integer> it = list.iterator();
        assertEquals(Integer.valueOf(1), it.next());

        // modify the list after iterator creation
        list.add(4);

        // iterator should continue over the snapshot taken at creation time
        assertEquals(Integer.valueOf(2), it.next());
        assertEquals(Integer.valueOf(3), it.next());
        assertFalse(it.hasNext());
    }
}
