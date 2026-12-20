package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

class COWArrayList_asTypedArray_Test {

    private COWArrayList<Integer> cowList;

    private Integer[] model;

    @BeforeEach
    void setupBeforeEach() {
        // an empty model array – this is what the COWArrayList uses to create typed arrays
        model = new Integer[0];
        cowList = new COWArrayList<>(model);
    }

    /**
     * Verify that {@code asTypedArray()} returns an empty array when the list is empty.
     */
    @Test
    void asTypedArrayOnEmptyList() {
        Integer[] result = cowList.asTypedArray();
        assertNotNull(result, "Resulting array must not be null");
        assertEquals(0, result.length, "Array length should be 0 for an empty list");
    }

    /**
     * Verify that after adding elements, {@code asTypedArray()} returns an array
     * containing those elements.
     */
    @Test
    void asTypedArrayReflectsAddedElements() {
        cowList.add(10);
        cowList.add(20);
        Integer[] result = cowList.asTypedArray();
        assertArrayEquals(new Integer[] { 10, 20 }, result);
    }

    /**
     * When the list is not modified, consecutive calls to {@code asTypedArray()}
     * must return the *same* array instance (GC‑free guarantee).
     */
    @Test
    void asTypedArrayIsGcFreeIfUnmodified() {
        cowList.add(1);
        cowList.add(2);
        Integer[] firstCall = cowList.asTypedArray();
        Integer[] secondCall = cowList.asTypedArray();
        // Same reference -> no new allocation
        assertSame(firstCall, secondCall, "Consecutive calls without modification should return the same array instance");
    }

    /**
     * After a modification, a fresh array must be created and returned.
     * The new array must contain the updated contents.
     */
    @Test
    void asTypedArrayCreatesNewArrayAfterModification() {
        cowList.add(5);
        Integer[] beforeModification = cowList.asTypedArray();
        // modify the list
        cowList.add(6);
        Integer[] afterModification = cowList.asTypedArray();
        // The array reference must change because the list changed
        assertNotSame(beforeModification, afterModification, "A modification should cause a new array instance to be created");
        // Verify the new array reflects the current state of the list
        assertArrayEquals(new Integer[] { 5, 6 }, afterModification);
    }

    @Test
    @DisplayName("Removal after first call forces refresh")
    void removalAfterFirstCallForcesRefresh() {
        cowList.add(100);
        cowList.add(200);
        Integer[] firstArray = cowList.asTypedArray();
        // remove one element
        cowList.remove(Integer.valueOf(100));
        Integer[] secondArray = cowList.asTypedArray();
        assertNotSame(firstArray, secondArray, "Array reference must change after removal");
        assertArrayEquals(new Integer[] { 200 }, secondArray, "Array must reflect removal");
    }

    @Test
    @DisplayName("Clear list after first call returns empty array")
    void clearListAfterFirstCallReturnsEmptyArray() {
        cowList.add(42);
        cowList.add(84);
        Integer[] firstArray = cowList.asTypedArray();
        cowList.clear();
        Integer[] secondArray = cowList.asTypedArray();
        assertEquals(0, secondArray.length, "Array must be empty after clear()");
        // also ensure a new instance is returned
        assertNotSame(firstArray, secondArray, "Array instance should be refreshed after clear()");
    }

    @Test
    @DisplayName("addIfAbsent adds new element and refreshes")
    void addIfAbsentAddsAndRefreshes() {
        cowList.add(1);
        Integer[] firstArray = cowList.asTypedArray();
        cowList.addIfAbsent(2);
        Integer[] secondArray = cowList.asTypedArray();
        assertNotSame(firstArray, secondArray, "Array must be refreshed after successful addIfAbsent");
        assertArrayEquals(new Integer[] { 1, 2 }, secondArray);
    }

    @Test
    @DisplayName("addIfAbsent does not add duplicate and does not refresh")
    void addIfAbsentDuplicateNoRefresh() {
        cowList.add(5);
        Integer[] firstArray = cowList.asTypedArray();
        // duplicate – should not modify list
        cowList.addIfAbsent(5);
        Integer[] secondArray = cowList.asTypedArray();
        assertSame(firstArray, secondArray, "Array instance must stay the same when duplicate not added");
        assertArrayEquals(new Integer[] { 5 }, secondArray);
    }

    @Test
    @DisplayName("addAll collection adds multiple elements and refreshes")
    void addAllCollectionAddsAndRefreshes() {
        cowList.add(10);
        Integer[] firstArray = cowList.asTypedArray();
        cowList.addAll(Arrays.asList(20, 30, 40));
        Integer[] secondArray = cowList.asTypedArray();
        assertNotSame(firstArray, secondArray, "Array must be refreshed after addAll");
        assertArrayEquals(new Integer[] { 10, 20, 30, 40 }, secondArray);
    }

    @Test
    @DisplayName("addAll at specific index inserts correctly and refreshes")
    void addAllAtIndexInsertsAndRefreshes() {
        cowList.add(1);
        cowList.add(4);
        Integer[] firstArray = cowList.asTypedArray();
        cowList.addAll(1, Arrays.asList(2, 3));
        Integer[] secondArray = cowList.asTypedArray();
        assertNotSame(firstArray, secondArray, "Array must be refreshed after indexed addAll");
        assertArrayEquals(new Integer[] { 1, 2, 3, 4 }, secondArray);
    }

    @Test
    @DisplayName("set replaces element and forces refresh")
    void setReplacesAndRefreshes() {
        cowList.add(100);
        cowList.add(200);
        Integer[] firstArray = cowList.asTypedArray();
        cowList.set(0, 150);
        Integer[] secondArray = cowList.asTypedArray();
        assertNotSame(firstArray, secondArray, "Array must be refreshed after set()");
        assertArrayEquals(new Integer[] { 150, 200 }, secondArray);
    }

    @Test
    @DisplayName("remove by index forces refresh")
    void removeByIndexRefreshes() {
        cowList.add(7);
        cowList.add(8);
        cowList.add(9);
        Integer[] firstArray = cowList.asTypedArray();
        // removes element 8
        cowList.remove(1);
        Integer[] secondArray = cowList.asTypedArray();
        assertNotSame(firstArray, secondArray, "Array must be refreshed after remove(int)");
        assertArrayEquals(new Integer[] { 7, 9 }, secondArray);
    }

    @Test
    @DisplayName("Typed array has correct runtime component type")
    void typedArrayHasCorrectComponentType() {
        COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
        stringList.add("alpha");
        stringList.add("beta");
        String[] arr = stringList.asTypedArray();
        assertEquals(String.class, arr.getClass().getComponentType(), "Component type of returned array must be String.class");
        assertArrayEquals(new String[] { "alpha", "beta" }, arr);
    }

    @Test
    @DisplayName("Returned array is a defensive copy (modifying it does not affect list)")
    void returnedArrayIsDefensiveCopy() {
        cowList.add(42);
        Integer[] arr1 = cowList.asTypedArray();
        // mutate the returned array
        arr1[0] = 99;
        // a subsequent call must still reflect the original list content
        Integer[] arr2 = cowList.asTypedArray();
        assertEquals(42, arr2[0], "Modifying the returned array must not affect the underlying list");
        assertEquals(99, arr1[0], "Local mutation should be visible only in the mutated copy");
    }

    @Test
    @DisplayName("Null element handling")
    void nullElementHandling() {
        cowList.add(null);
        cowList.add(1);
        Integer[] arr = cowList.asTypedArray();
        assertArrayEquals(new Integer[] { null, 1 }, arr, "Array must contain null in the correct position");
    }

    @Test
    @DisplayName("Multiple modifications between calls produce latest snapshot")
    void multipleModificationsProduceLatestSnapshot() {
        cowList.add(10);
        cowList.add(20);
        Integer[] first = cowList.asTypedArray();
        // a series of modifications
        cowList.add(30);
        cowList.remove(Integer.valueOf(10));
        // replaces 20 with 25
        cowList.set(0, 25);
        Integer[] second = cowList.asTypedArray();
        assertNotSame(first, second, "Array must be refreshed after multiple modifications");
        assertArrayEquals(new Integer[] { 25, 30 }, second, "Final snapshot must reflect all changes");
    }
}
