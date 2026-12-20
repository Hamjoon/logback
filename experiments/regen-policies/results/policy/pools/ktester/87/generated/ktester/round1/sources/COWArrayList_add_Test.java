package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;

class COWArrayList_add_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> list;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh list for each test to avoid cross‑test interference
        list = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicit cleanup is not required; the list will be garbage‑collected
        list = null;
    }

    /* --------------------------------------------------------------------- */
    private static boolean isFresh(COWArrayList<?> list) {
        try {
            Field f = COWArrayList.class.getDeclaredField("fresh");
            f.setAccessible(true);
            AtomicBoolean fresh = (AtomicBoolean) f.get(list);
            return fresh.get();
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to access fresh flag", e);
        }
    }

    @Test
    void addShouldReturnTrueAndIncreaseSize() {
        // given
        Integer element = 42;
        // when
        boolean result = list.add(element);
        // then
        assertTrue(result, "add(E) should return true when the element is added");
        assertEquals(1, list.size(), "size() should reflect the added element");
        assertArrayEquals(new Integer[] { element }, list.toArray(), "toArray() should contain the newly added element");
        assertFalse(isFresh(list), "fresh flag must be false after a successful add");
    }

    @Test
    void addMultipleElementsPreservesOrder() {
        // given
        Integer first = 1;
        Integer second = 2;
        Integer third = 3;
        // when
        list.add(first);
        list.add(second);
        list.add(third);
        // then
        assertEquals(3, list.size(), "size() should be 3 after adding three elements");
        assertArrayEquals(new Integer[] { first, second, third }, list.toArray(), "Elements should be stored in insertion order");
        assertFalse(isFresh(list), "fresh flag must be false after multiple adds");
    }

    @Test
    void addNullShouldThrowNullPointerException() {
        // given
        Integer nullElement = null;
        // when / then
        assertThrows(NullPointerException.class, () -> list.add(nullElement), "add(null) is expected to throw NullPointerException because the underlying CopyOnWriteArrayList does not permit nulls");
        assertEquals(0, list.size(), "size must stay 0 after failed add");
        assertTrue(isFresh(list), "fresh flag should stay true when add fails");
    }

    @Test
    void addShouldUpdateTypedArrayView() {
        // given
        Integer element = 7;
        // when
        list.add(element);
        Integer[] typedArray = list.asTypedArray();
        // then
        assertNotNull(typedArray, "asTypedArray() should never return null");
        assertArrayEquals(new Integer[] { element }, typedArray, "Typed array view should reflect the added element");
        assertFalse(isFresh(list), "fresh flag must be false after add");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] add({0}) → true, size={1}")
    @CsvSource({ "'first', 1", "'second', 2" })
    void addNormalAdditions(String elementStr, int expectedSize) {
        // Convert the string to an Integer (the list is typed Integer)
        Integer element = Integer.valueOf(elementStr.replaceAll("[^0-9-]", ""));
        // For the purpose of the test we treat the literal strings as numbers;
        // the actual value does not matter – only that it is non‑null.
        // when
        boolean result = list.add(element);
        // then
        assertTrue(result, "add(E) must return true for a non‑null element");
        assertEquals(expectedSize, list.size(), "size should be " + expectedSize + " after adding element '" + elementStr + "'");
        assertFalse(isFresh(list), "fresh flag must be false after add");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addAfterClear() {
        // pre‑condition: populate list, then clear it
        list.add(99);
        list.clear();
        assertEquals(0, list.size(), "list must be empty after clear()");
        assertTrue(isFresh(list), "fresh flag should be true after clear (list is fresh again)");
        // when
        boolean result = list.add(123);
        // then
        assertTrue(result, "add after clear must return true");
        assertEquals(1, list.size(), "size must be 1 after adding post‑clear");
        assertFalse(isFresh(list), "fresh flag must be false after the add");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addToLargePrepopulatedList() {
        // pre‑populate with 1000 distinct integers
        for (int i = 0; i < 1000; i++) {
            list.add(i);
        }
        assertEquals(1000, list.size(), "pre‑population must result in size 1000");
        assertFalse(isFresh(list), "fresh flag should already be false after pre‑population");
        // when: add the 1001st element
        boolean result = list.add(1000);
        // then
        assertTrue(result, "add should succeed for the 1001st element");
        assertEquals(1001, list.size(), "size must be 1001 after the addition");
        assertFalse(isFresh(list), "fresh flag must remain false after the add");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void sequentialAddsVerifyFreshFlagStaysFalse() {
        // first addition
        assertTrue(list.add(1), "first add should return true");
        assertEquals(1, list.size(), "size after first add");
        assertFalse(isFresh(list), "fresh flag must be false after first add");
        // second addition
        assertTrue(list.add(2), "second add should return true");
        assertEquals(2, list.size(), "size after second add");
        assertFalse(isFresh(list), "fresh flag must stay false after second add");
        // third addition
        assertTrue(list.add(3), "third add should return true");
        assertEquals(3, list.size(), "size after third add");
        assertFalse(isFresh(list), "fresh flag must stay false after third add");
    }
}
