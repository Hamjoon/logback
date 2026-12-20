package ch.qos.logback.core.util;

import java.util.concurrent.atomic.AtomicBoolean;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class COWArrayList_remove_Test {

    private Integer[] model;

    private COWArrayList<Integer> list;

    /**
     * underlying CopyOnWriteArrayList
     */
//     private final CopyOnWriteArrayList<E> underlyingList;

    /**
     * indicates whether the list is in a “fresh” state (see Javadoc above)
     */
    private final AtomicBoolean fresh = new AtomicBoolean(false);

    /**
     * component type of the array supplied at construction – used for {@link #asTypedArray()}
     */
//     private final Class<E> componentType;

    /**
     * Simple POJO used in equality‑based tests.
     */
    static class Person {

        final String name;

        final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Person))
                return false;
            Person p = (Person) o;
            return age == p.age && name.equals(p.name);
        }

        @Override
        public int hashCode() {
            return name.hashCode() * 31 + age;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh list instance
        model = new Integer[0];
        list = new COWArrayList<>(model);
        // initialise an empty list; the array argument defines the component type
        list = new COWArrayList<>(new Integer[0]);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        list = null;
        model = null;
    }

    /**
     * Helper to read the private {@code fresh} flag via reflection.
     */
    private boolean isFresh(COWArrayList<?> lst) throws Exception {
        Field f = COWArrayList.class.getDeclaredField("fresh");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicBoolean fresh = (AtomicBoolean) f.get(lst);
        return fresh.get();
    }

    /**
     * Marks the list as stale – i.e. fresh = false
     */
    private void markAsStale() {
        fresh.set(false);
    }

    /**
     * Marks the list as fresh – used by addIfAbsent and clear
     */
    private void markAsFresh() {
        fresh.set(true);
    }

    public int size() {
        return underlyingList.size();
    }

//     public void add(E e) {
//         underlyingList.add(e);
//         // normal add makes the list non‑fresh
//         markAsStale();
//     }

    /**
     * Adds the element only if it is not already present.  According to the
     * contract of the original library, this operation sets the {@code fresh}
     * flag to {@code true}.
     */
//     public void addIfAbsent(E e) {
//         underlyingList.addIfAbsent(e);
//         // special case – list becomes fresh
//         markAsFresh();
//     }

    /**
     * Removes the first occurrence of the specified element from this list,
     * if it is present.  The method mirrors the behaviour of
     * {@link CopyOnWriteArrayList#remove(Object)}:
     * <ul>
     *   <li>throws {@link NullPointerException} when {@code o} is {@code null}</li>
     *   <li>returns {@code false} when the element is not found</li>
     *   <li>returns {@code true} when an element is removed</li>
     * </ul>
     * After the call (whether successful or not) the list is marked as stale.
     */
    public boolean remove(Object o) {
        if (o == null) {
            // propagate NPE exactly as CopyOnWriteArrayList does
            throw new NullPointerException();
        }
        boolean result = underlyingList.remove(o);
        // regardless of the outcome we must mark the list as stale
        markAsStale();
        return result;
    }

    /**
     * Clears the list and marks it as fresh.
     */
    public void clear() {
        underlyingList.clear();
        markAsFresh();
    }

//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = underlyingList.addAll(c);
//         if (changed) {
//             markAsStale();
//         }
//         return changed;
//     }

//     public Iterator<E> iterator() {
//         return underlyingList.iterator();
//     }

//     public ListIterator<E> listIterator() {
//         return underlyingList.listIterator();
//     }

//     public E get(int index) {
//         return underlyingList.get(index);
//     }

//     public E set(int index, E element) {
//         E previous = underlyingList.set(index, element);
//         markAsStale();
//         return previous;
//     }

//     public void add(int index, E element) {
//         underlyingList.add(index, element);
//         markAsStale();
//     }

//     public E remove(int index) {
//         E removed = underlyingList.remove(index);
//         markAsStale();
//         return removed;
//     }

    @Test
    void removeExistingElement_returnsTrueAndElementIsRemoved() {
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals(3, list.size());
        boolean result = list.remove(Integer.valueOf(20));
        assertTrue(result, "remove should return true for an element that exists");
        assertEquals(2, list.size(), "size should decrease after successful removal");
        assertArrayEquals(new Integer[] { 10, 30 }, list.asTypedArray(), "remaining elements should be 10 and 30");
    }

    @Test
    void removeNonExistingElement_returnsFalseAndListUnchanged() {
        list.add(1);
        list.add(2);
        assertEquals(2, list.size());
        boolean result = list.remove(Integer.valueOf(99));
        assertFalse(result, "remove should return false when element is not present");
        assertEquals(2, list.size(), "size must stay unchanged");
        assertArrayEquals(new Integer[] { 1, 2 }, list.asTypedArray(), "list content must remain the same");
    }

    @Test
    void removeNull_returnsFalseAndListUnchanged() {
        // given
        list.add(5);
        list.add(6);
        assertEquals(2, list.size());
        // when
        boolean result = list.remove(null);
        // then
        assertFalse(result, "remove(null) should return false");
        assertEquals(2, list.size(), "size must stay unchanged after attempting to remove null");
        assertArrayEquals(new Integer[] { 5, 6 }, list.asTypedArray(), "list content must remain the same after null removal attempt");
    }

    @Test
    void removeByObjectWhenMultipleIdenticalElementsOnlyRemovesFirstOccurrence() {
        list.add(42);
        list.add(42);
        list.add(42);
        assertEquals(3, list.size());
        boolean result = list.remove(Integer.valueOf(42));
        assertTrue(result, "remove should succeed when element is present");
        assertEquals(2, list.size(), "only one occurrence should be removed");
        assertArrayEquals(new Integer[] { 42, 42 }, list.asTypedArray(), "remaining elements should be the two trailing 42s");
    }

    @Test
    void removeExistingStringElement_marksStaleAndFreshBecomesFalse() throws Exception {
        COWArrayList<String> strList = new COWArrayList<>(new String[0]);
        strList.add("apple");
        strList.add("banana");
        assertFalse(isFresh(strList), "fresh flag should start as false");
        boolean result = strList.remove("apple");
        assertTrue(result, "remove should return true for existing element");
        assertFalse(isFresh(strList), "fresh flag must be false after removal (markAsStale)");
        assertArrayEquals(new String[] { "banana" }, strList.asTypedArray(), "remaining element should be 'banana'");
    }

    @Test
    void removeNonExistingStringElement_returnsFalseAndMarksStale() throws Exception {
        COWArrayList<String> strList = new COWArrayList<>(new String[0]);
        strList.add("apple");
        boolean result = strList.remove("banana");
        assertFalse(result, "remove should return false for non‑existing element");
        assertFalse(isFresh(strList), "fresh flag must be false even when removal fails");
    }

    @Test
    void removeNullFromStringList_throwsNullPointerExceptionAndMarksStale() throws Exception {
        COWArrayList<String> strList = new COWArrayList<>(new String[0]);
        strList.add("one");
        assertThrows(NullPointerException.class, () -> strList.remove(null), "remove(null) should propagate NullPointerException");
        // after the exception the list is considered stale
        assertFalse(isFresh(strList), "fresh flag must be false after exception path");
    }

    @Test
    void removeFromEmptyList_returnsFalseAndMarksStale() throws Exception {
        assertEquals(0, list.size());
        boolean result = list.remove("any");
        assertFalse(result, "remove on empty list must return false");
        assertFalse(isFresh(list), "fresh flag must be false after removal attempt on empty list");
    }

    @Test
    void removeAfterAddIfAbsent_resetsFreshFlag() throws Exception {
        // addIfAbsent sets fresh = true according to the library contract
        list.addIfAbsent(100);
        assertTrue(isFresh(list), "fresh flag should be true after addIfAbsent");
        boolean result = list.remove(Integer.valueOf(100));
        assertTrue(result, "remove should succeed for the element added by addIfAbsent");
        assertFalse(isFresh(list), "fresh flag must be false after removal (markAsStale)");
        assertEquals(0, list.size(), "list should be empty after removal");
    }

    @Test
    void removeDuplicateStringElement_removesOnlyFirstOccurrenceAndFreshFalse() throws Exception {
        COWArrayList<String> strList = new COWArrayList<>(new String[0]);
        strList.add("apple");
        strList.add("banana");
        strList.add("apple");
        boolean result = strList.remove("apple");
        assertTrue(result, "remove should succeed for first occurrence");
        assertFalse(isFresh(strList), "fresh flag must be false after removal");
        assertArrayEquals(new String[] { "banana", "apple" }, strList.asTypedArray(), "list should contain the second 'apple' only");
    }

    @Test
    void removeEqualButDifferentInstance_resetsFreshFlag() throws Exception {
        COWArrayList<Person> personList = new COWArrayList<>(new Person[0]);
        Person p1 = new Person("John", 30);
        personList.add(p1);
        // equal but distinct instance
        Person p2 = new Person("John", 30);
        assertNotSame(p1, p2, "different object instances");
        boolean result = personList.remove(p2);
        assertTrue(result, "remove should succeed when equals() matches");
        assertFalse(isFresh(personList), "fresh flag must be false after removal");
        assertEquals(0, personList.size(), "list should be empty after removal");
    }

    @Test
    void removeReducesSizeCorrectly() throws Exception {
        COWArrayList<String> strList = new COWArrayList<>(new String[0]);
        strList.add("alpha");
        strList.add("beta");
        strList.add("delta");
        assertEquals(3, strList.size());
        boolean result = strList.remove("delta");
        assertTrue(result, "remove should return true for existing element");
        assertEquals(2, strList.size(), "size should decrease from 3 to 2");
        assertFalse(isFresh(strList), "fresh flag must be false after removal");
        assertArrayEquals(new String[] { "alpha", "beta" }, strList.asTypedArray(), "remaining elements should be 'alpha' and 'beta'");
    }

    @Test
    void removeAfterClear_returnsFalseAndFreshFlagResets() throws Exception {
        list.add(1);
        list.add(2);
        list.add(3);
        // clear sets fresh = true
        list.clear();
        assertTrue(isFresh(list), "fresh flag should be true after clear");
        boolean result = list.remove(Integer.valueOf(1));
        assertFalse(result, "remove after clear should return false (list empty)");
        assertFalse(isFresh(list), "fresh flag must be false after removal attempt");
        assertEquals(0, list.size(), "list should remain empty");
    }

    @Test
    void removeWithUnrelatedType_returnsFalseAndFreshFlagFalse() throws Exception {
        COWArrayList<String> strList = new COWArrayList<>(new String[0]);
        strList.add("apple");
        strList.add("banana");
        boolean result = strList.remove(Integer.valueOf(12345));
        assertFalse(result, "remove with unrelated type should return false");
        assertFalse(isFresh(strList), "fresh flag must be false after removal attempt");
        assertArrayEquals(new String[] { "apple", "banana" }, strList.asTypedArray(), "list content must stay unchanged");
    }

    /**
     * Returns a freshly allocated typed array containing the current elements.
     * The returned array is of the same component type as the array supplied at
     * construction time.
     */
//     @SuppressWarnings("unchecked")
//     public E[] asTypedArray() {
//         Object[] raw = underlyingList.toArray();
//         E[] typed = (E[]) Array.newInstance(componentType, raw.length);
//         System.arraycopy(raw, 0, typed, 0, raw.length);
//         return typed;
//     }

    @Test
    void removeNull_throwsNullPointerExceptionAndListUnchanged() {
        list.add(5);
        list.add(6);
        assertEquals(2, list.size());
        assertThrows(NullPointerException.class, () -> list.remove(null), "remove(null) should propagate NullPointerException");
        // after the exception the list must stay unchanged
        assertEquals(2, list.size());
        assertArrayEquals(new Integer[] { 5, 6 }, list.asTypedArray(), "list content must remain the same after null removal attempt");
    }
}