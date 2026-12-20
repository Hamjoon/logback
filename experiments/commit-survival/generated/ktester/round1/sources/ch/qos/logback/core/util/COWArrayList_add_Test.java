package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;

class COWArrayList_add_Test {

    /**
     * Model array used only to satisfy the constructor contract.
     */
    private static Integer[] model;

    /**
     * Instance under test.
     */
    private COWArrayList<Integer> list;

    /**
     * Simple POJO used to verify that arbitrary objects can be stored.
     */
    private static final class CustomObject {

        private final String value;

        CustomObject(String value) {
            this.value = value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomObject))
                return false;
            CustomObject that = (CustomObject) o;
            return value.equals(that.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }

        @Override
        public String toString() {
            return "CustomObject{" + "value='" + value + '\'' + '}';
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a zero‑length model array – the concrete type is irrelevant for the tests
        model = new Integer[0];
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh instance for each test to avoid cross‑test interference
        list = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // No external resources to release; clear the list to be explicit
        list.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Nullify static reference – helps the GC in long‑running test suites
        model = null;
    }

    /**
     * Returns the current value of the private {@code fresh} flag.
     *
     * @param cowList the list whose flag we want to inspect
     * @return {@code true} if the cached array is fresh, {@code false} otherwise
     */
    private static boolean getFreshFlag(COWArrayList<?> cowList) {
        try {
            Field freshField = COWArrayList.class.getDeclaredField("fresh");
            freshField.setAccessible(true);
            AtomicBoolean fresh = (AtomicBoolean) freshField.get(cowList);
            return fresh.get();
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to access fresh flag via reflection", e);
        }
    }

    @Test
    void addReturnsTrueAndElementIsStored() {
        boolean result = list.add(42);
        assertTrue(result, "add(E) should return true when the element is added");
        assertEquals(1, list.size(), "size() should reflect the added element");
        assertEquals(42, list.get(0), "the element added should be retrievable via get(int)");
        assertFalse(getFreshFlag(list), "fresh flag must be false after a modification");
    }

    @Test
    void addMultipleElementsIncrementsSizeCorrectly() {
        assertTrue(list.add(1));
        assertTrue(list.add(2));
        assertTrue(list.add(3));
        assertEquals(3, list.size(), "size() must match the number of added elements");
        assertArrayEquals(new Integer[] { 1, 2, 3 }, list.asTypedArray(), "asTypedArray() should reflect the current state of the list");
        assertFalse(getFreshFlag(list), "fresh flag must be false after modifications");
    }

    @Test
    void addNullThrowsNullPointerException() {
        // CopyOnWriteArrayList does NOT allow nulls.
        assertThrows(NullPointerException.class, () -> list.add(null), "CopyOnWriteArrayList does not permit null elements, so add(null) must throw NPE");
    }

    @Test
    void addNullElementBasicFunctionality() {
        // Verify that the contract (null not allowed) is enforced.
        assertThrows(NullPointerException.class, () -> list.add(null), "add(null) must throw NullPointerException");
        // The list should remain unchanged and the fresh flag should stay false.
        assertEquals(0, list.size(), "list size must remain 0 after failed add");
        assertFalse(getFreshFlag(list), "fresh flag must stay false after a failed add");
    }

    @Test
    @SuppressWarnings("unchecked")
    void addIntegerToRawTypedList() {
        // Use raw type to bypass compile‑time generic checks
        COWArrayList rawList = new COWArrayList(model);
        assertTrue(rawList.add(new Integer(42)));
        assertEquals(1, rawList.size());
        assertEquals(42, rawList.get(0));
        assertFalse(getFreshFlag(rawList));
    }

    @Test
    @SuppressWarnings("unchecked")
    void addCustomObjectToRawTypedList() {
        COWArrayList rawList = new COWArrayList(model);
        CustomObject obj = new CustomObject("x");
        assertTrue(rawList.add(obj));
        assertEquals(1, rawList.size());
        assertEquals(obj, rawList.get(0));
        assertFalse(getFreshFlag(rawList));
    }
}
