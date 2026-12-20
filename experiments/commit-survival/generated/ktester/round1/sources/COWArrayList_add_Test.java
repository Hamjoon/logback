package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;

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
//         model = new Object[0];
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
    }

    @Test
    void addMultipleElementsIncrementsSizeCorrectly() {
        assertTrue(list.add(1));
        assertTrue(list.add(2));
        assertTrue(list.add(3));
        assertEquals(3, list.size(), "size() must match the number of added elements");
        assertArrayEquals(new Integer[] { 1, 2, 3 }, list.asTypedArray(), "asTypedArray() should reflect the current state of the list");
    }

    @Test
    void addNullThrowsNullPointerException() {
        // The original implementation of COWArrayList delegates to
        // CopyOnWriteArrayList which does NOT allow nulls.
        assertThrows(NullPointerException.class, () -> list.add(null), "CopyOnWriteArrayList does not permit null elements, so add(null) must throw NPE");
    }

//     @Test
//     void addNonNullElementBasicFunctionality() {
//         boolean result = list.add("first");
//         assertTrue(result, "add should return true for a non‑null element");
//         assertEquals(1, list.size());
//         assertEquals("first", list.get(0));
//         assertFalse(getFreshFlag(list), "fresh flag must be false after a modification");
//     }

    @Test
    void addNullElementBasicFunctionality() {
        // CopyOnWriteArrayList permits null, so the method should succeed.
        boolean result = list.add(null);
        assertTrue(result, "add should return true for a null element");
        assertEquals(1, list.size());
        assertNull(list.get(0));
        assertFalse(getFreshFlag(list), "fresh flag must be false after a modification");
    }

//     @Test
//     void addDuplicateElementBasicFunctionality() {
//         // first insertion
//         assertTrue(list.add("duplicate"));
//         // second insertion – duplicate is allowed
//         assertTrue(list.add("duplicate"));
//         assertEquals(2, list.size());
//         assertEquals("duplicate", list.get(0));
//         assertEquals("duplicate", list.get(1));
//         assertFalse(getFreshFlag(list), "fresh flag must be false after adding duplicates");
//     }

//     @Test
//     void freshFlagBecomesFalseWhenItWasTrue() {
//         // Populate list and call asTypedArray() to set fresh = true
//         list.add("x");
//         // triggers caching and sets fresh = true
//         list.asTypedArray();
//         assertTrue(getFreshFlag(list), "pre‑condition: fresh flag should be true after asTypedArray()");
//         // Now add a new element – this must clear the flag
//         boolean result = list.add("alpha");
//         assertTrue(result);
//         assertFalse(getFreshFlag(list), "fresh flag must become false after a mutating add");
//         assertEquals("alpha", list.get(list.size() - 1));
//     }

//     @Test
//     void freshFlagRemainsFalseWhenAlreadyFalse() {
//         // Ensure fresh is false initially
//         assertFalse(getFreshFlag(list), "pre‑condition: fresh flag should start as false");
//         // Add element – flag should stay false
//         boolean result = list.add("beta");
//         assertTrue(result);
//         assertFalse(getFreshFlag(list), "fresh flag must stay false after add when it was already false");
//         assertEquals("beta", list.get(list.size() - 1));
//     }

//     @Test
//     void sizeAndOrderFirstElement() {
//         assertTrue(list.add("first"));
//         assertEquals(1, list.size());
//         assertEquals("first", list.get(0));
//         assertFalse(getFreshFlag(list));
//     }

//     @Test
//     void sizeAndOrderSecondElement() {
//         // first element
//         assertTrue(list.add("first"));
//         // second element
//         assertTrue(list.add("second"));
//         assertEquals(2, list.size());
//         assertEquals("first", list.get(0));
//         assertEquals("second", list.get(1));
//         assertFalse(getFreshFlag(list));
//     }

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

//     @Test
//     void addAfterClearResetsFreshAndSize() {
//         // Populate and then clear
//         list.add("temp1");
//         list.add("temp2");
//         // sets fresh = true
//         list.asTypedArray();
//         assertTrue(getFreshFlag(list), "fresh should be true after asTypedArray()");
//         // clear also resets fresh to true according to implementation
//         list.clear();
//         assertTrue(getFreshFlag(list), "fresh should stay true after clear");
//         // Now add a new element
//         boolean result = list.add("readded");
//         assertTrue(result);
//         assertEquals(1, list.size());
//         assertEquals("readded", list.get(0));
//         assertFalse(getFreshFlag(list), "fresh must be false after the post‑clear add");
//     }
}