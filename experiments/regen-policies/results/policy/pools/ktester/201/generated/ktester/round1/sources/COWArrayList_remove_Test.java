package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;

class COWArrayList_remove_Test {

    private Integer[] model;

    private COWArrayList<Integer> list;

    /**
     * Simple POJO with proper {@code equals}/{@code hashCode} for equality tests.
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
        AtomicBoolean fresh = (AtomicBoolean) f.get(lst);
        return fresh.get();
    }

    @Test
    void removeExistingElement_returnsTrueAndElementIsRemoved() {
        // given
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals(3, list.size());
        // when
        boolean result = list.remove(Integer.valueOf(20));
        // then
        assertTrue(result, "remove should return true for an element that exists");
        assertEquals(2, list.size(), "size should decrease after successful removal");
        assertArrayEquals(new Integer[] { 10, 30 }, list.asTypedArray(), "remaining elements should be 10 and 30");
    }

    @Test
    void removeNonExistingElement_returnsFalseAndListUnchanged() {
        // given
        list.add(1);
        list.add(2);
        assertEquals(2, list.size());
        // when
        boolean result = list.remove(Integer.valueOf(99));
        // then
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
        // given
        list.add(42);
        list.add(42);
        list.add(42);
        assertEquals(3, list.size());
        // when
        boolean result = list.remove(Integer.valueOf(42));
        // then
        assertTrue(result, "remove should succeed when element is present");
        assertEquals(2, list.size(), "only one occurrence should be removed");
        assertArrayEquals(new Integer[] { 42, 42 }, list.asTypedArray(), "remaining elements should be the two trailing 42s");
    }

    @Test
    void removeExistingStringElement_marksStaleAndFreshBecomesFalse() throws Exception {
        // initialise with a String list
        COWArrayList<String> strList = new COWArrayList<>(new String[0]);
        strList.add("apple");
        strList.add("banana");
        // sanity check: fresh should be false before any mutating op
        assertFalse(isFresh(strList), "fresh flag should start as false");
        // when
        boolean result = strList.remove("apple");
        // then
        assertTrue(result, "remove should return true for existing element");
        assertFalse(isFresh(strList), "fresh flag must be false after removal (markAsStale)");
        assertArrayEquals(new String[] { "banana" }, strList.asTypedArray(), "remaining element should be 'banana'");
    }

    @Test
    void removeNonExistingStringElement_returnsFalseAndMarksStale() throws Exception {
        COWArrayList<String> strList = new COWArrayList<>(new String[0]);
        strList.add("apple");
        // when
        boolean result = strList.remove("banana");
        // then
        assertFalse(result, "remove should return false for non‑existing element");
        assertFalse(isFresh(strList), "fresh flag must be false even when removal fails");
    }

    @Test
    void removeNullFromStringList_throwsNullPointerExceptionAndMarksStale() throws Exception {
        COWArrayList<String> strList = new COWArrayList<>(new String[0]);
        strList.add("one");
        // The underlying CopyOnWriteArrayList throws NPE for null arguments.
        assertThrows(NullPointerException.class, () -> strList.remove(null), "remove(null) should propagate NullPointerException");
        // Even though an exception is thrown, markAsStale should have been invoked.
        // The fresh flag is set to false by markAsStale, so we verify that.
        assertFalse(isFresh(strList), "fresh flag must be false after exception path");
    }

    @Test
    void removeFromEmptyList_returnsFalseAndMarksStale() throws Exception {
        // list is freshly created and empty
        assertEquals(0, list.size());
        boolean result = list.remove("any");
        assertFalse(result, "remove on empty list must return false");
        assertFalse(isFresh(list), "fresh flag must be false after removal attempt on empty list");
    }

    @Test
    void removeAfterAddIfAbsent_resetsFreshFlag() throws Exception {
        // addIfAbsent is assumed to set fresh = true (as per library contract)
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
        // a different instance with same state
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
        // populate list
        list.add(1);
        list.add(2);
        list.add(3);
        // clear – according to library, clear() sets fresh = true
        list.clear();
        assertTrue(isFresh(list), "fresh flag should be true after clear");
        // attempt removal on now‑empty list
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
        // Integer is unrelated to String elements
        boolean result = strList.remove(Integer.valueOf(12345));
        assertFalse(result, "remove with unrelated type should return false");
        assertFalse(isFresh(strList), "fresh flag must be false after removal attempt");
        assertArrayEquals(new String[] { "apple", "banana" }, strList.asTypedArray(), "list content must stay unchanged");
    }
}
