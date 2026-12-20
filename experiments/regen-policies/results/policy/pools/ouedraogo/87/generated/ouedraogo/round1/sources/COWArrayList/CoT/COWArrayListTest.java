package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

/**
 * Comprehensive JUnit‑4 test suite for {@link COWArrayList}.
 *
 * The tests are grouped by the public API of COWArrayList:
 * <ul>
 *   <li>basic list operations (add, remove, get, set, size, isEmpty, clear)</li>
 *   <li>bulk operations (addAll, removeAll, retainAll, containsAll)</li>
 *   <li>array view methods (toArray, toArray(T[]), asTypedArray)</li>
 *   <li>search operations (contains, indexOf, lastIndexOf)</li>
 *   <li>iterator / listIterator</li>
 *   <li>subList</li>
 *   <li>custom method addIfAbsent</li>
 *   <li>edge‑case and exception handling</li>
 * </ul>
 *
 * The tests deliberately use only the public constructors and methods
 * defined in the source code above; no mocking or subclassing is performed.
 */
public class COWArrayListTest {

    /** Helper to create a fresh list backed by an empty model array. */
    private COWArrayList<Integer> newEmptyList() {
        return new COWArrayList<>(new Integer[0]);
    }

    /** Helper to create a list pre‑populated with the given elements. */
    private COWArrayList<Integer> newList(Integer... elements) {
        COWArrayList<Integer> list = newEmptyList();
        for (Integer e : elements) {
            list.add(e);
        }
        return list;
    }

    // ----------------------------------------------------------------------
    // 1. size(), isEmpty(), contains(), containsAll()
    // ----------------------------------------------------------------------
    @Test
    public void testSizeIsEmptyAndContains() {
        COWArrayList<Integer> list = newEmptyList();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());

        list.add(10);
        assertFalse(list.isEmpty());
        assertEquals(1, list.size());
        assertTrue(list.contains(10));
        assertFalse(list.contains(5));

        List<Integer> other = Arrays.asList(10, 20);
        assertFalse(list.containsAll(other));

        list.add(20);
        assertTrue(list.containsAll(other));
    }

    // ----------------------------------------------------------------------
    // 2. add(E) and add(int,E)
    // ----------------------------------------------------------------------
    @Test
    public void testAddAndAddAtIndex() {
        COWArrayList<Integer> list = newEmptyList();

        // add(E)
        assertTrue(list.add(1));
        assertTrue(list.add(2));
        assertEquals(Arrays.asList(1, 2), list.subList(0, list.size()));

        // add(int,E) at beginning
        list.add(0, 0);
        assertEquals(Arrays.asList(0, 1, 2), list.subList(0, list.size()));

        // add(int,E) at middle
        list.add(2, 5);
        assertEquals(Arrays.asList(0, 1, 5, 2), list.subList(0, list.size()));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddAtInvalidIndexThrows() {
        COWArrayList<Integer> list = newEmptyList();
        list.add(5, 100); // list is empty, index 5 is invalid
    }

    // ----------------------------------------------------------------------
    // 3. get(int) and set(int,E)
    // ----------------------------------------------------------------------
    @Test
    public void testGetAndSet() {
        COWArrayList<Integer> list = newList(1, 2, 3);
        assertEquals(Integer.valueOf(1), list.get(0));
        assertEquals(Integer.valueOf(3), list.get(2));

        Integer old = list.set(1, 20);
        assertEquals(Integer.valueOf(2), old);
        assertEquals(Integer.valueOf(20), list.get(1));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetInvalidIndexThrows() {
        COWArrayList<Integer> list = newEmptyList();
        list.get(0);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSetInvalidIndexThrows() {
        COWArrayList<Integer> list = newEmptyList();
        list.set(0, 10);
    }

    // ----------------------------------------------------------------------
    // 4. remove(Object) and remove(int)
    // ----------------------------------------------------------------------
    @Test
    public void testRemoveObjectAndRemoveIndex() {
        COWArrayList<Integer> list = newList(5, 10, 15);
        assertTrue(list.remove(Integer.valueOf(10)));
        assertEquals(Arrays.asList(5, 15), list.subList(0, list.size()));

        Integer removed = list.remove(0);
        assertEquals(Integer.valueOf(5), removed);
        assertEquals(Arrays.asList(15), list.subList(0, list.size()));
    }

    @Test
    public void testRemoveNonExistingObject() {
        COWArrayList<Integer> list = newList(1, 2);
        assertFalse(list.remove(Integer.valueOf(99)));
        assertEquals(2, list.size());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testRemoveInvalidIndexThrows() {
        COWArrayList<Integer> list = newEmptyList();
        list.remove(0);
    }

    // ----------------------------------------------------------------------
    // 5. clear()
    // ----------------------------------------------------------------------
    @Test
    public void testClear() {
        COWArrayList<Integer> list = newList(1, 2, 3);
        assertFalse(list.isEmpty());
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    // ----------------------------------------------------------------------
    // 6. addAll(Collection) and addAll(int,Collection)
    // ----------------------------------------------------------------------
    @Test
    public void testAddAllVariants() {
        COWArrayList<Integer> list = newEmptyList();
        List<Integer> toAdd = Arrays.asList(4, 5, 6);
        assertTrue(list.addAll(toAdd));
        assertEquals(toAdd, list.subList(0, list.size()));

        // addAll at index
        List<Integer> more = Arrays.asList(1, 2, 3);
        list.addAll(0, more);
        assertEquals(Arrays.asList(1, 2, 3, 4, 5, 6), list.subList(0, list.size()));
    }

    @Test
    public void testAddAllEmptyCollection() {
        COWArrayList<Integer> list = newList(1);
        assertFalse(list.addAll(Collections.emptyList()));
        assertEquals(1, list.size());
    }

    // ----------------------------------------------------------------------
    // 7. removeAll, retainAll
    // ----------------------------------------------------------------------
    @Test
    public void testRemoveAllAndRetainAll() {
        COWArrayList<Integer> list = newList(1, 2, 3, 4, 5);
        List<Integer> toRemove = Arrays.asList(2, 4);
        assertTrue(list.removeAll(toRemove));
        assertEquals(Arrays.asList(1, 3, 5), list.subList(0, list.size()));

        List<Integer> toRetain = Arrays.asList(1, 5);
        assertTrue(list.retainAll(toRetain));
        assertEquals(Arrays.asList(1, 5), list.subList(0, list.size()));
    }

    // ----------------------------------------------------------------------
    // 8. indexOf, lastIndexOf
    // ----------------------------------------------------------------------
    @Test
    public void testIndexSearches() {
        COWArrayList<Integer> list = newList(7, 8, 7, 9);
        assertEquals(0, list.indexOf(7));
        assertEquals(2, list.lastIndexOf(7));
        assertEquals(-1, list.indexOf(100));
    }

    // ----------------------------------------------------------------------
    // 9. iterator() and listIterator()
    // ----------------------------------------------------------------------
    @Test
    public void testIteratorAndListIterator() {
        COWArrayList<Integer> list = newList(10, 20, 30);
        Iterator<Integer> it = list.iterator();
        List<Integer> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }
        assertEquals(Arrays.asList(10, 20, 30), collected);

        ListIterator<Integer> lit = list.listIterator();
        assertTrue(lit.hasNext());
        assertEquals(Integer.valueOf(10), lit.next());
        assertEquals(Integer.valueOf(20), lit.next());
        assertTrue(lit.hasPrevious());
        assertEquals(Integer.valueOf(20), lit.previous());
    }

    // ----------------------------------------------------------------------
    // 10. subList
    // ----------------------------------------------------------------------
    @Test
    public void testSubList() {
        COWArrayList<Integer> list = newList(0, 1, 2, 3, 4, 5);
        List<Integer> sub = list.subList(2, 5);
        assertEquals(Arrays.asList(2, 3, 4), sub);
        // modifications to the sub‑list are reflected in the original list
        sub.set(0, 20);
        assertEquals(Integer.valueOf(20), list.get(2));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSubListInvalidRangeThrows() {
        COWArrayList<Integer> list = newList(1, 2, 3);
        list.subList(2, 1); // fromIndex > toIndex
    }

    // ----------------------------------------------------------------------
    // 11. toArray() and toArray(T[])
    // ----------------------------------------------------------------------
    @Test
    public void testToArrayVariants() {
        COWArrayList<Integer> list = newList(11, 22, 33);

        // toArray()
        Object[] arr1 = list.toArray();
        assertArrayEquals(new Object[]{11, 22, 33}, arr1);

        // toArray(T[])
        Integer[] target = new Integer[0];
        Integer[] arr2 = list.toArray(target);
        assertArrayEquals(new Integer[]{11, 22, 33}, arr2);
    }

    // ----------------------------------------------------------------------
    // 12. asTypedArray() – freshness semantics
    // ----------------------------------------------------------------------
    @Test
    public void testAsTypedArrayFreshness() {
        COWArrayList<Integer> list = newEmptyList();

        // first call after a modification – array is created
        list.add(1);
        Integer[] a1 = list.asTypedArray();
        assertEquals(1, a1.length);
        assertEquals(Integer.valueOf(1), a1[0]);

        // second call without modification – should return the same instance
        Integer[] a2 = list.asTypedArray();
        assertSame("Array instance should be reused when list is unchanged", a1, a2);

        // after another modification – a new array must be produced
        list.add(2);
        Integer[] a3 = list.asTypedArray();
        assertNotSame("Array instance must be refreshed after modification", a1, a3);
        assertArrayEquals(new Integer[]{1, 2}, a3);
    }

    // ----------------------------------------------------------------------
    // 13. addIfAbsent
    // ----------------------------------------------------------------------
    @Test
    public void testAddIfAbsent() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);

        list.addIfAbsent("alpha");
        assertEquals(1, list.size());
        assertTrue(list.contains("alpha"));

        // second call with same element must not increase size
        list.addIfAbsent("alpha");
        assertEquals(1, list.size());

        // adding a different element works
        list.addIfAbsent("beta");
        assertEquals(2, list.size());
        assertTrue(list.containsAll(Arrays.asList("alpha", "beta")));
    }

    // ----------------------------------------------------------------------
    // 14. Null handling (CopyOnWriteArrayList permits null)
    // ----------------------------------------------------------------------
    @Test
    public void testNullElementsSupported() {
        COWArrayList<String> list = newEmptyList();
        assertTrue(list.add(null));
        assertTrue(list.contains(null));
        assertEquals(1, list.size());

        // get null element
        assertNull(list.get(0));

        // remove null
        assertTrue(list.remove(null));
        assertFalse(list.contains(null));
        assertTrue(list.isEmpty());
    }

    // ----------------------------------------------------------------------
    // 15. Bulk operations with empty collections and edge cases
    // ----------------------------------------------------------------------
    @Test
    public void testBulkOperationsWithEmptyCollections() {
        COWArrayList<Integer> list = newList(1, 2, 3);
        assertFalse(list.addAll(Collections.emptyList()));
        assertFalse(list.removeAll(Collections.emptyList()));
        assertFalse(list.retainAll(Collections.emptyList()));
        // after retainAll with empty collection the list becomes empty
        assertTrue(list.retainAll(Collections.emptyList()));
        assertTrue(list.isEmpty());
    }

    // ----------------------------------------------------------------------
    // 16. Verify that iterator view is not GC‑free (no direct test – just ensure it works)
    // ----------------------------------------------------------------------
    @Test
    public void testIteratorWorksAfterModifications() {
        COWArrayList<Integer> list = newList(1, 2);
        Iterator<Integer> it = list.iterator();

        // modify list after iterator creation
        list.add(3);
        // iterator should still iterate over the snapshot taken at creation time
        List<Integer> snapshot = new ArrayList<>();
        while (it.hasNext()) {
            snapshot.add(it.next());
        }
        assertEquals(Arrays.asList(1, 2), snapshot);
    }
}
