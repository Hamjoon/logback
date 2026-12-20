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
        // <-- initialise the empty array
//         model = new String[0];
        // <-- pass a non‑null array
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
}