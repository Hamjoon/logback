package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;

class COWArrayList_remove_Test {

    private Integer[] model;

    private COWArrayList<Integer> cowaList;

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh list instance
//         model = new String[0];
        cowaList = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC – not strictly required but keeps the pattern consistent
        cowaList = null;
        model = null;
    }

    /* --------------------------------------------------------------------- *
     * Helper to read the private AtomicBoolean 'fresh' field via reflection. *
     * --------------------------------------------------------------------- */
    private static boolean isFreshStale(COWArrayList<?> list) {
        try {
            Field freshField = COWArrayList.class.getDeclaredField("fresh");
            freshField.setAccessible(true);
            AtomicBoolean fresh = (AtomicBoolean) freshField.get(list);
            // The contract of markAsStale() is to set the flag to false.
            // true if stale
            return !fresh.get();
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access fresh flag", e);
        }
    }

//     @Test
//     void removeExistingElement_returnsTrueAndUpdatesList() {
//         // given
//         cowaList.add("10");
//         cowaList.add("20");
//         assertEquals(2, cowaList.size());
//         assertTrue(cowaList.contains("10"));
//         // when
//         boolean result = cowaList.remove("10");
//         // then
//         assertTrue(result, "remove should return true for an existing element");
//         assertEquals(1, cowaList.size(), "size should decrease after removal");
//         assertFalse(cowaList.contains("10"), "removed element should no longer be present");
//         // the remaining element must still be accessible via asTypedArray()
//         String[] array = cowaList.asTypedArray();
//         assertArrayEquals(new String[] { "20" }, array);
//         assertTrue(isFreshStale(cowaList), "fresh flag must be stale after removal");
//     }

//     @Test
//     void removeNonExistingElement_returnsFalseAndLeavesListUnchanged() {
//         // given
//         cowaList.add("1");
//         cowaList.add("2");
//         assertEquals(2, cowaList.size());
//         // when
//         boolean result = cowaList.remove("99");
//         // then
//         assertFalse(result, "remove should return false when element is absent");
//         assertEquals(2, cowaList.size(), "size must stay unchanged");
//         assertArrayEquals(new String[] { "1", "2" }, cowaList.asTypedArray());
//         assertTrue(isFreshStale(cowaList), "fresh flag must be stale after removal");
//     }

//     @Test
//     void removeNullElement_returnsFalseAndLeavesListUnchanged() {
//         // given
//         cowaList.add("5");
//         cowaList.add("6");
//         assertEquals(2, cowaList.size());
//         // when
//         boolean result = cowaList.remove(null);
//         // then
//         assertFalse(result, "remove should return false when null is passed");
//         assertEquals(2, cowaList.size(), "size must stay unchanged after null removal attempt");
//         assertArrayEquals(new String[] { "5", "6" }, cowaList.asTypedArray());
//         assertTrue(isFreshStale(cowaList), "fresh flag must be stale after removal");
//     }

//     @Test
//     void removeWhenMultipleIdenticalElements_removesFirstOccurrence() {
//         // given
//         cowaList.add("42");
//         cowaList.add("42");
//         cowaList.add("99");
//         assertEquals(3, cowaList.size());
//         // when
//         boolean result = cowaList.remove("42");
//         // then
//         assertTrue(result, "remove should succeed for present element");
//         assertEquals(2, cowaList.size(), "size should decrease by one");
//         // verify that only the first 42 was removed
//         String[] expected = new String[] { "42", "99" };
//         assertArrayEquals(expected, cowaList.asTypedArray(), "only the first occurrence of the element should be removed");
//         assertTrue(isFreshStale(cowaList), "fresh flag must be stale after removal");
//     }

//     @Test
//     void removeExistingElement_stringList_updatesStateAndFreshFlag() {
//         // List initially contains ["A", "B", "C"]
//         cowaList.add("A");
//         cowaList.add("B");
//         cowaList.add("C");
//         assertEquals(3, cowaList.size());
//         assertTrue(cowaList.contains("B"));
//         // Remove "B"
//         boolean result = cowaList.remove("B");
//         // Verify contract
//         assertTrue(result, "remove should return true for present element");
//         assertFalse(cowaList.contains("B"), "element B must no longer be present");
//         assertEquals(2, cowaList.size(), "size should be decremented");
//         assertArrayEquals(new String[] { "A", "C" }, cowaList.asTypedArray(), "remaining elements should be A and C");
//         assertTrue(isFreshStale(cowaList), "fresh flag must be stale after removal");
//     }

//     @Test
//     void removeAbsentElement_stringList_returnsFalseAndLeavesListUnchanged() {
//         // List initially contains ["A", "B", "C"]
//         cowaList.add("A");
//         cowaList.add("B");
//         cowaList.add("C");
//         assertEquals(3, cowaList.size());
//         // Attempt to remove "Z"
//         boolean result = cowaList.remove("Z");
//         // Verify contract
//         assertFalse(result, "remove should return false for absent element");
//         assertEquals(3, cowaList.size(), "size must stay unchanged");
//         assertArrayEquals(new String[] { "A", "B", "C" }, cowaList.asTypedArray(), "list content must stay the same");
//         assertTrue(isFreshStale(cowaList), "fresh flag must be stale after removal");
//     }

//     @Test
//     void removeNullWhenPresent_stringList_returnsTrueAndUpdatesState() {
//         // List initially contains [null, "A", "B"]
//         cowaList.add(null);
//         cowaList.add("A");
//         cowaList.add("B");
//         assertEquals(3, cowaList.size());
//         assertTrue(cowaList.contains(null));
//         // Remove null
//         boolean result = cowaList.remove(null);
//         // Verify contract
//         assertTrue(result, "remove should return true when null is present");
//         assertFalse(cowaList.contains(null), "null must no longer be present");
//         assertEquals(2, cowaList.size(), "size should be decremented");
//         assertArrayEquals(new String[] { "A", "B" }, cowaList.asTypedArray(), "remaining elements should be A and B");
//         assertTrue(isFreshStale(cowaList), "fresh flag must be stale after removal");
//     }

//     @Test
//     void removeNullWhenAbsent_stringList_returnsFalseAndLeavesListUnchanged() {
//         // List initially contains ["A", "B", "C"]
//         cowaList.add("A");
//         cowaList.add("B");
//         cowaList.add("C");
//         assertEquals(3, cowaList.size());
//         assertFalse(cowaList.contains(null));
//         // Attempt to remove null
//         boolean result = cowaList.remove(null);
//         // Verify contract
//         assertFalse(result, "remove should return false when null is absent");
//         assertEquals(3, cowaList.size(), "size must stay unchanged");
//         assertArrayEquals(new String[] { "A", "B", "C" }, cowaList.asTypedArray(), "list content must stay the same");
//         assertTrue(isFreshStale(cowaList), "fresh flag must be stale after removal");
//     }

    @Test
    void removeFromEmptyList_returnsFalseAndFreshFlagStale() {
        // List is empty
        assertEquals(0, cowaList.size());
        // Attempt to remove "A"
        boolean result = cowaList.remove("A");
        // Verify contract
        assertFalse(result, "remove should return false on empty list");
        assertEquals(0, cowaList.size(), "size must remain zero");
        assertArrayEquals(new String[0], cowaList.asTypedArray(), "asTypedArray should return an empty array");
        assertTrue(isFreshStale(cowaList), "fresh flag must be stale after removal");
    }

//     @Test
//     void removeDuplicateElement_stringList_removesFirstOccurrenceOnly() {
//         // List initially contains ["D", "E", "D", "F"]
//         cowaList.add("D");
//         cowaList.add("E");
//         cowaList.add("D");
//         cowaList.add("F");
//         assertEquals(4, cowaList.size());
//         assertEquals(2, cowaList.stream().filter(e -> "D".equals(e)).count(), "list should contain two D's before removal");
//         // Remove "D"
//         boolean result = cowaList.remove("D");
//         // Verify contract
//         assertTrue(result, "remove should succeed for present duplicate element");
//         assertEquals(3, cowaList.size(), "size should be decremented by one");
//         // Only one D should remain
//         assertEquals(1, cowaList.stream().filter(e -> "D".equals(e)).count(), "exactly one D must remain after removal");
//         assertArrayEquals(new String[] { "E", "D", "F" }, cowaList.asTypedArray(), "order must be preserved with first D removed");
//         assertTrue(isFreshStale(cowaList), "fresh flag must be stale after removal");
//     }

//     @Test
//     void removeDifferentType_returnsFalseAndLeavesListUnchanged() {
//         // List of Strings: ["A", "B", "C"]
//         cowaList.add("A");
//         cowaList.add("B");
//         cowaList.add("C");
//         assertEquals(3, cowaList.size());
//         // Attempt to remove an Integer (different type)
//         // Cast to Object to ensure the remove(Object) overload is chosen
//         boolean result = cowaList.remove((Object) Integer.valueOf(1));
//         // Verify contract
//         assertFalse(result, "remove should return false when type does not match");
//         assertEquals(3, cowaList.size(), "size must stay unchanged");
//         assertArrayEquals(new String[] { "A", "B", "C" }, cowaList.asTypedArray(), "list content must stay the same");
//         assertTrue(isFreshStale(cowaList), "fresh flag must be stale after removal");
//     }
}