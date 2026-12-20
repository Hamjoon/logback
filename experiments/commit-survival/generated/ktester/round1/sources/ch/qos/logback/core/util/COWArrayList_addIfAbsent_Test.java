package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class COWArrayList_addIfAbsent_Test{

    private Integer[] model;
    private COWArrayList<Integer> cowArrayList;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources to initialise
    }

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh list instance
        model = new Integer[0];
        cowArrayList = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // nothing to clean up for this class
        cowArrayList = null;
        model = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required
    }

    @Test
    void addIfAbsentAddsWhenElementIsMissing() {
        // given
        assertTrue(cowArrayList.isEmpty(), "List should start empty");

        // when
        cowArrayList.addIfAbsent(42);

        // then
        assertEquals(1, cowArrayList.size(), "List size should be 1 after adding a new element");
        assertTrue(cowArrayList.contains(42), "List should contain the newly added element");
    }

    @Test
    void addIfAbsentDoesNotAddDuplicate() {
        // given
        cowArrayList.addIfAbsent(7);
        assertEquals(1, cowArrayList.size(), "Pre‑condition: list should contain one element");

        // when
        cowArrayList.addIfAbsent(7); // attempt to add the same element again

        // then
        assertEquals(1, cowArrayList.size(), "List size should remain 1 after attempting to add duplicate");
        assertTrue(cowArrayList.contains(7), "List should still contain the element");
    }

    @Test
    void addIfAbsentPreservesOrderAndAllowsOtherElements() {
        // given
        cowArrayList.addIfAbsent(1);
        cowArrayList.addIfAbsent(2);
        cowArrayList.addIfAbsent(3);

        // when
        cowArrayList.addIfAbsent(2); // duplicate, should be ignored

        // then
        assertEquals(3, cowArrayList.size(), "List size should be 3 after adding three distinct elements");
        assertArrayEquals(new Integer[]{1, 2, 3}, cowArrayList.toArray(new Integer[0]),
                "Elements should appear in insertion order without duplicates");
    }
}