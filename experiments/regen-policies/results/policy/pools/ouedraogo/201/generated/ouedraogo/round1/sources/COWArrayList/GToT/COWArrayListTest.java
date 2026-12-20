package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class COWArrayListTest {

    /** Helper to create an empty COWArrayList of Integer **/
    private COWArrayList<Integer> newEmptyList() {
        return new COWArrayList<>(new Integer[0]);
    }

    /** Helper to create a pre‑populated list **/
    private COWArrayList<Integer> newList(Integer... elems) {
        COWArrayList<Integer> list = newEmptyList();
        for (Integer e : elems) {
            list.add(e);
        }
        return list;
    }

    /* --------------------------------------------------------------------- */
    /* Basic contract tests (size, isEmpty, contains, iterator)              */
    /* --------------------------------------------------------------------- */

    @Test
    public void testSizeAndIsEmpty() {
        COWArrayList<Integer> list = newEmptyList();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());

        list.add(1);
        assertFalse(list.isEmpty());
        assertEquals(1, list.size());
    }

    @Test
    public void testContainsAndIterator() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("a");
        list.add("b");
        assertTrue(list.contains("a"));
        assertFalse(list.contains("c"));

        Iterator<String> it = list.iterator();
        List<String> iterated = new ArrayList<>();
        while (it.hasNext()) {
            iterated.add(it.next());
        }
        assertThat(iterated, contains("a", "b"));
    }

    /* --------------------------------------------------------------------- */
    /* toArray / toArray(T[]) / asTypedArray – freshness handling            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToArrayAndAsTypedArrayFreshness() {
        COWArrayList<Integer> list = newList(1, 2, 3);
        Integer[] first = list.asTypedArray();
        // The array should contain the three elements
        assertArrayEquals(new Integer[]{1, 2, 3}, first);

        // Subsequent call without modification must return the same instance
        Integer[] second = list.asTypedArray();
        assertSame(first, second);

        // Modify the list – freshness flag should become false
        list.add(4);
        Integer[] third = list.asTypedArray();
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, third);
        assertNotSame(first, third);
    }

    @Test
    public void testToArrayObjectAndGeneric() {
        COWArrayList<String> list = newList("x", "y");
        Object[] objArray = list.toArray();
        assertArrayEquals(new Object[]{"x", "y"}, objArray);

        String[] typedArray = list.toArray(new String[0]);
        assertArrayEquals(new String[]{"x", "y"}, typedArray);
    }

    /* --------------------------------------------------------------------- */
    /* add, addIfAbsent, add(int, E)                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddAndAddIfAbsent() {
        COWArrayList<Integer> list = newEmptyList();
        assertTrue(list.add(10));
        assertEquals(1, list.size());

        // addIfAbsent should not add duplicate
        list.addIfAbsent(10);
        assertEquals(1, list.size());

        // addIfAbsent with new element
        list.addIfAbsent(20);
        assertEquals(2, list.size());
        assertTrue(list.containsAll(Arrays.asList(10, 20)));
    }

    @Test
    public void testAddAtIndex() {
        COWArrayList<String> list = newList("a", "c");
        list.add(1, "b");
        assertEquals(Arrays.asList("a", "b", "c"), list);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testAddAtInvalidIndex() {
        COWArrayList<String> list = newEmptyList();
        list.add(5, "oops"); // invalid index
    }

    @Test(expected = NullPointerException.class)
    public void testAddNullThrowsNPE() {
        COWArrayList<String> list = newEmptyList();
        list.add(null); // CopyOnWriteArrayList does not allow null
    }

    @Test(expected = NullPointerException.class)
    public void testAddIfAbsentNullThrowsNPE() {
        COWArrayList<String> list = newEmptyList();
        list.addIfAbsent(null);
    }

    /* --------------------------------------------------------------------- */
    /* remove(Object), remove(int)                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testRemoveObjectAndIndex() {
        COWArrayList<Integer> list = newList(1, 2, 3);
        assertTrue(list.remove((Object) 2));
        assertEquals(Arrays.asList(1, 3), list);

        Integer removed = list.remove(0);
        assertEquals(Integer.valueOf(1), removed);
        assertEquals(Collections.singletonList(3), list);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testRemoveInvalidIndex() {
        COWArrayList<Integer> list = newEmptyList();
        list.remove(0);
    }

    /* --------------------------------------------------------------------- */
    /* get, set, indexOf, lastIndexOf                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSetAndIndexMethods() {
        COWArrayList<String> list = newList("first", "second", "first");
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));

        String old = list.set(1, "changed");
        assertEquals("second", old);
        assertEquals("changed", list.get(1));

        assertEquals(0, list.indexOf("first"));
        assertEquals(2, list.lastIndexOf("first"));
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testGetInvalidIndex() {
        COWArrayList<Integer> list = newEmptyList();
        list.get(0);
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testSetInvalidIndex() {
        COWArrayList<Integer> list = newEmptyList();
        list.set(0, 5);
    }

    /* --------------------------------------------------------------------- */
    /* containsAll, addAll, addAll(int, Collection), removeAll, retainAll   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testContainsAllAndBulkOperations() {
        COWArrayList<Integer> list = newList(1, 2, 3);
        assertTrue(list.containsAll(Arrays.asList(1, 2)));
        assertFalse(list.containsAll(Arrays.asList(4)));

        // addAll(Collection)
        Collection<Integer> toAdd = Arrays.asList(4, 5);
        assertTrue(list.addAll(toAdd));
        assertEquals(Arrays.asList(1, 2, 3, 4, 5), list);

        // addAll(int, Collection)
        Collection<Integer> midAdd = Collections.singletonList(99);
        assertTrue(list.addAll(2, midAdd));
        assertEquals(Arrays.asList(1, 2, 99, 3, 4, 5), list);

        // removeAll
        assertTrue(list.removeAll(Arrays.asList(2, 99)));
        assertEquals(Arrays.asList(1, 3, 4, 5), list);

        // retainAll
        assertTrue(list.retainAll(Arrays.asList(1, 5, 42)));
        assertEquals(Arrays.asList(1, 5), list);
    }

    @Test
    public void testBulkOperationsWithEmptyCollections() {
        COWArrayList<Integer> list = newList(1, 2);
        assertFalse(list.addAll(Collections.emptyList()));
        assertFalse(list.addAll(0, Collections.emptyList()));
        assertFalse(list.removeAll(Collections.emptyList()));
        assertFalse(list.retainAll(Collections.emptyList()));
    }

    /* --------------------------------------------------------------------- */
    /* clear, subList, listIterator                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testClearAndSubList() {
        COWArrayList<String> list = newList("a", "b", "c");
        List<String> sub = list.subList(0, 2);
        assertEquals(Arrays.asList("a", "b"), sub);

        // modify sublist and verify original list reflects the change
        sub.remove(0);
        assertEquals(Arrays.asList("b", "c"), list);

        // clear whole list
        list.clear();
        assertTrue(list.isEmpty());
    }

    @Test
    public void testListIterator() {
        COWArrayList<Integer> list = newList(10, 20, 30);
        ListIterator<Integer> it = list.listIterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(10), it.next());

        ListIterator<Integer> itAt2 = list.listIterator(2);
        assertEquals(Integer.valueOf(30), itAt2.next());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void testListIteratorInvalidIndex() {
        COWArrayList<Integer> list = newEmptyList();
        list.listIterator(1); // invalid because list is empty
    }

    /* --------------------------------------------------------------------- */
    /* toArray(T[]) generic type safety test                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToArrayGenericTypeSafety() {
        COWArrayList<String> list = newList("alpha", "beta");
        String[] arr = list.toArray(new String[0]);
        assertArrayEquals(new String[]{"alpha", "beta"}, arr);
    }

    /* --------------------------------------------------------------------- */
    /* Verify that the underlying CopyOnWriteArrayList behavior is preserved */
    /* --------------------------------------------------------------------- */

    @Test
    public void testUnderlyingCopyOnWriteSemantics() throws Exception {
        // Obtain two iterators before a modification – they should see the old state
        COWArrayList<Integer> list = newList(1, 2, 3);
        Iterator<Integer> it1 = list.iterator();
        Iterator<Integer> it2 = list.iterator();

        // modify list
        list.add(4);

        // both iterators should still iterate over the original three elements
        List<Integer> fromIt1 = new ArrayList<>();
        while (it1.hasNext()) fromIt1.add(it1.next());

        List<Integer> fromIt2 = new ArrayList<>();
        while (it2.hasNext()) fromIt2.add(it2.next());

        assertThat(fromIt1, contains(1, 2, 3));
        assertThat(fromIt2, contains(1, 2, 3));

        // Fresh array reflects the new element
        assertArrayEquals(new Integer[]{1,2,3,4}, list.asTypedArray());
    }
}
