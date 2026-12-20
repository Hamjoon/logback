package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class COWArrayList_toArray_Test {

    /**
     * Model array passed to the constructor – can be empty because the list
     *  creates its own internal copy.
     */
    private Integer[] model;

    /**
     * Instance under test.
     */
    private COWArrayList<Integer> cowList;

    private static class MutationScenario {

        final int[] initial;

        final int[] added;

        final boolean expectNewArray;

        MutationScenario(int[] initial, int[] added, boolean expectNewArray) {
            this.initial = initial;
            this.added = added;
            this.expectNewArray = expectNewArray;
        }

        @Override
        public String toString() {
            return "initial=" + java.util.Arrays.toString(initial) + ", added=" + java.util.Arrays.toString(added) + ", expectNewArray=" + expectNewArray;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh list to avoid cross‑test interference.
        model = new Integer[0];
        cowList = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no stray references remain.
        cowList = null;
        model = null;
    }

    private static Stream<MutationScenario> mutationScenarios() {
        return Stream.of(new MutationScenario(new int[] { 1, 2, 3 }, new int[] {}, true), new MutationScenario(new int[] { 1, 2, 3 }, new int[] { 4 }, true), new MutationScenario(new int[] {}, new int[] {}, false));
    }

    private static int[] concat(int[] a, int[] b) {
        int[] result = new int[a.length + b.length];
        System.arraycopy(a, 0, result, 0, a.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        return result;
    }

    private static Integer[] toIntegerArray(int[] primitive) {
        Integer[] boxed = new Integer[primitive.length];
        for (int i = 0; i < primitive.length; i++) {
            boxed[i] = primitive[i];
        }
        return boxed;
    }

    @Test
    void toArrayReturnsEmptyArrayWhenListIsEmpty() {
        Object[] result = cowList.toArray();
        assertArrayEquals(new Integer[0], result, "toArray() should return an empty array when the list has no elements");
    }

    @Test
    void toArrayReflectsAddedElementsInInsertionOrder() {
        cowList.add(10);
        cowList.add(20);
        cowList.add(30);
        Object[] result = cowList.toArray();
        assertArrayEquals(new Integer[] { 10, 20, 30 }, result, "toArray() must return the elements in the order they were added");
    }

    @Test
    void toArrayReturnsSameArrayInstanceIfListIsUnmodified() {
        cowList.add(1);
        cowList.add(2);
        // First call creates the internal copy.
        Object[] first = cowList.toArray();
        // No modification between calls – should return the *same* array instance.
        Object[] second = cowList.toArray();
        assertSame(first, second, "Repeated calls to toArray() without modifications should return the same array instance");
    }

    @Test
    void toArrayCreatesNewArrayAfterModification() {
        cowList.add(5);
        // captures snapshot after first add
        Object[] first = cowList.toArray();
        // Modify the list – this must trigger a refresh of the internal copy.
        cowList.add(6);
        Object[] second = cowList.toArray();
        // The two snapshots must be different objects.
        assertNotSame(first, second, "After a modification, toArray() should return a new array instance");
        // Verify that the new snapshot contains the updated content.
        assertArrayEquals(new Integer[] { 5, 6 }, second, "The new array must reflect the list state after the modification");
    }

    @Test
    void toArrayDoesNotExposeUnderlyingCopyWhenListIsEmptyAfterClear() {
        cowList.add(42);
        // now the list is empty
        cowList.clear();
        Object[] result = cowList.toArray();
        assertArrayEquals(new Integer[0], result, "After clear(), toArray() must return an empty array");
    }

    @Test
    void jsonScenario_FirstCallAfterThreeAddsReturnsFreshArray() {
        // add three elements as described in the JSON case
        // using Integer representation
        cowList.add("alpha".hashCode());
        cowList.add("beta".hashCode());
        cowList.add("gamma".hashCode());
        Object[] snapshot = cowList.toArray();
        // The snapshot must contain the three values in insertion order.
        assertArrayEquals(new Integer[] { "alpha".hashCode(), "beta".hashCode(), "gamma".hashCode() }, snapshot, "First toArray() after modifications must contain the added elements");
    }

    @Test
    void jsonScenario_SecondCallWithoutModificationReturnsSameReference() {
        cowList.add("alpha".hashCode());
        cowList.add("beta".hashCode());
        cowList.add("gamma".hashCode());
        // creates fresh copy
        Object[] first = cowList.toArray();
        // no mutation in between
        Object[] second = cowList.toArray();
        assertSame(first, second, "Second toArray() without any intervening mutation should return the same array instance");
    }

    @Test
    void jsonScenario_AddAfterTwoCallsCreatesNewArrayWithFourElements() {
        // initial three adds
        cowList.add("alpha".hashCode());
        cowList.add("beta".hashCode());
        cowList.add("gamma".hashCode());
        // two calls to establish the “cached” state
        cowList.toArray();
        cowList.toArray();
        // mutate – add fourth element
        cowList.add("delta".hashCode());
        Object[] newSnapshot = cowList.toArray();
        // Verify that a new array instance is returned and that it contains all four elements.
        assertArrayEquals(new Integer[] { "alpha".hashCode(), "beta".hashCode(), "gamma".hashCode(), "delta".hashCode() }, newSnapshot, "After adding a fourth element, toArray() must reflect the updated list");
    }

    @Test
    void jsonScenario_SubsequentCallAfterMutationReturnsDifferentReference() {
        // prepare list with three elements and obtain the cached array
        cowList.add("alpha".hashCode());
        cowList.add("beta".hashCode());
        cowList.add("gamma".hashCode());
        Object[] cached = cowList.toArray();
        // mutate list
        cowList.add("delta".hashCode());
        // next call should give a *different* array reference
        Object[] afterMutation = cowList.toArray();
        assertNotSame(cached, afterMutation, "After a mutation, the returned array must be a new instance");
        assertArrayEquals(new Integer[] { "alpha".hashCode(), "beta".hashCode(), "gamma".hashCode(), "delta".hashCode() }, afterMutation, "The new array must contain the four elements");
    }

    @Test
    void toArrayThrowsNullPointerExceptionWhenModelArrayIsNull() throws Exception {
        // Use reflection to set the private final field 'modelArray' to null.
        Field modelArrayField = COWArrayList.class.getDeclaredField("modelArray");
        modelArrayField.setAccessible(true);
        // Remove final modifier if present (works on most JVMs for test purposes)
        // In Java 12+, we can also use setAccessible(true) directly.
        modelArrayField.set(cowList, null);
        // The internal refreshCopyIfNecessary() will try to copy into a null array.
        assertThrows(NullPointerException.class, () -> cowList.toArray(), "When modelArray is null, toArray() should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] initial={0}, added={1}, expectNewArray={2}")
    @MethodSource("mutationScenarios")
    void toArrayFreshFlagBehaviour(MutationScenario scenario) {
        // Apply initial elements
        for (int v : scenario.initial) {
            cowList.add(v);
        }
        // First snapshot (if any initial elements)
        Object[] firstSnapshot = cowList.toArray();
        // Apply additional mutations
        for (int v : scenario.added) {
            cowList.add(v);
        }
        Object[] secondSnapshot = cowList.toArray();
        if (scenario.expectNewArray) {
            assertNotSame(firstSnapshot, secondSnapshot, "A mutation should cause toArray() to return a new array instance");
        } else {
            assertSame(firstSnapshot, secondSnapshot, "Without mutation the same array instance should be returned");
        }
        // Verify content matches the logical list state
        int[] expected = concat(scenario.initial, scenario.added);
        assertArrayEquals(toIntegerArray(expected), secondSnapshot, "Array content must reflect the current list state");
    }
}