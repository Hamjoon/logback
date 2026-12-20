package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Array;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class CyclicBuffer_add_Test {

    /**
     * Buffer used by the tests – created fresh for each test method.
     */
    private CyclicBuffer<String> buffer;

    /**
     * Fixed size used for the buffer in most tests.
     */
    private static final int CAPACITY = 3;

    /* --------------------------------------------------------------------- */
    @Nested
    class BehaviouralTests {

        private static final int CAPACITY = 3;

        @BeforeEach
        void init() {
            buffer = new CyclicBuffer<>(CAPACITY);
        }

        @Test
        void addWithinCapacity() {
            Assertions.assertEquals(0, buffer.length());
            buffer.add("A");
            Assertions.assertEquals(1, buffer.length());
            Assertions.assertEquals("A", buffer.get());
            buffer.add("B");
            Assertions.assertEquals(2, buffer.length());
            Assertions.assertEquals("B", buffer.get());
            buffer.add("C");
            Assertions.assertEquals(3, buffer.length());
            Assertions.assertEquals("C", buffer.get());
            List<String> expected = Arrays.asList("A", "B", "C");
            Assertions.assertEquals(expected, buffer.asList());
        }

        @Test
        void addBeyondCapacity() {
            buffer.add("zero");
            buffer.add("one");
            buffer.add("two");
            Assertions.assertEquals(3, buffer.length());
            buffer.add("three");
            Assertions.assertEquals(3, buffer.length());
            Assertions.assertEquals("three", buffer.get());
            List<String> expected = Arrays.asList("one", "two", "three");
            Assertions.assertEquals(expected, buffer.asList());
            Assertions.assertEquals("one", buffer.get(0));
            Assertions.assertEquals("two", buffer.get(1));
            Assertions.assertEquals("three", buffer.get(2));
        }

        @Test
        void addMultipleWrapArounds() {
            String[] elements = { "A", "B", "C", "D", "E", "F", "G" };
            for (String e : elements) {
                buffer.add(e);
            }
            List<String> expected = Arrays.asList("E", "F", "G");
            Assertions.assertEquals(expected, buffer.asList());
            Assertions.assertEquals("G", buffer.get());
            Assertions.assertEquals("E", buffer.get(0));
            Assertions.assertEquals("F", buffer.get(1));
            Assertions.assertEquals("G", buffer.get(2));
        }

        @Test
        void addNullElement() {
            buffer.add(null);
            Assertions.assertEquals(1, buffer.length());
            Assertions.assertNull(buffer.get());
            buffer.add("value");
            Assertions.assertEquals(2, buffer.length());
            Assertions.assertEquals("value", buffer.get());
            List<String> expected = Arrays.asList(null, "value");
            Assertions.assertEquals(expected, buffer.asList());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The concrete capacity will be chosen inside each test method.
        buffer = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern symmetrical.
        buffer = null;
    }

    /**
     * Helper to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /**
     * Helper to write a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Adding elements while the buffer is not yet full should increase its length
     * and preserve insertion order.
     */
    @Test
    void addWithinCapacity() {
        Assertions.assertEquals(0, buffer.length());
        buffer.add("A");
        Assertions.assertEquals(1, buffer.length());
        Assertions.assertEquals("A", buffer.get());
        buffer.add("B");
        Assertions.assertEquals(2, buffer.length());
        Assertions.assertEquals("B", buffer.get());
        // The buffer still has room for one more element.
        buffer.add("C");
        Assertions.assertEquals(3, buffer.length());
        Assertions.assertEquals("C", buffer.get());
        // Verify the whole content via asList() – order is from the oldest to the newest.
        List<String> expected = Arrays.asList("A", "B", "C");
        Assertions.assertEquals(expected, buffer.asList());
    }

    /**
     * When the buffer is full, adding a new element should overwrite the oldest
     * one and move the internal “first” pointer forward.
     */
    @Test
    void addBeyondCapacity() {
        // Fill the buffer completely.
        buffer.add("zero");
        buffer.add("one");
        buffer.add("two");
        Assertions.assertEquals(3, buffer.length());
        // Adding a fourth element overwrites “zero”.
        buffer.add("three");
        // still full
        Assertions.assertEquals(3, buffer.length());
        // The newest element is now at the head (returned by get()).
        Assertions.assertEquals("three", buffer.get());
        // The remaining elements, from oldest to newest, should be:
        // "one", "two", "three"
        List<String> expected = Arrays.asList("one", "two", "three");
        Assertions.assertEquals(expected, buffer.asList());
        // Verify random access via get(int)
        Assertions.assertEquals("one", buffer.get(0));
        Assertions.assertEquals("two", buffer.get(1));
        Assertions.assertEquals("three", buffer.get(2));
    }

    /**
     * Adding many elements forces the internal indices to wrap around more than
     * once. The buffer should still behave as a proper cyclic structure.
     */
    @Test
    void addMultipleWrapArounds() {
        // Add 7 elements to a capacity‑3 buffer – this will cause two full cycles.
        String[] elements = { "A", "B", "C", "D", "E", "F", "G" };
        for (String e : elements) {
            buffer.add(e);
        }
        // After the last addition the buffer must contain the three most recent
        // elements: "E", "F", "G".
        List<String> expected = Arrays.asList("E", "F", "G");
        Assertions.assertEquals(expected, buffer.asList());
        // get() returns the newest element.
        Assertions.assertEquals("G", buffer.get());
        // Verify indexed access.
        Assertions.assertEquals("E", buffer.get(0));
        Assertions.assertEquals("F", buffer.get(1));
        Assertions.assertEquals("G", buffer.get(2));
    }

    /**
     * Adding {@code null} is allowed – the buffer should store the null reference
     * and treat it like any other element.
     */
    @Test
    void addNullElement() {
        buffer.add(null);
        Assertions.assertEquals(1, buffer.length());
        Assertions.assertNull(buffer.get());
        buffer.add("value");
        Assertions.assertEquals(2, buffer.length());
        Assertions.assertEquals("value", buffer.get());
        List<String> expected = Arrays.asList(null, "value");
        Assertions.assertEquals(expected, buffer.asList());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addWhenNotFull_lastDoesNotWrap() throws Exception {
        // Buffer size = 5, initially empty.
        buffer = new CyclicBuffer<>(5);
        // Verify initial internal state.
        Assertions.assertEquals(0, getPrivateField(buffer, "first"));
        Assertions.assertEquals(0, getPrivateField(buffer, "last"));
        Assertions.assertEquals(0, getPrivateField(buffer, "numElems"));
        Assertions.assertEquals(5, getPrivateField(buffer, "maxSize"));
        // Perform the operation.
        buffer.add("A");
        // Expected state after addition.
        Assertions.assertEquals(0, getPrivateField(buffer, "first"), "first should remain 0");
        Assertions.assertEquals(1, getPrivateField(buffer, "last"), "last should advance to 1 (no wrap)");
        Assertions.assertEquals(1, getPrivateField(buffer, "numElems"), "numElems should become 1");
        // Verify the element is stored at index 0.
        Object[] ea = (Object[]) getPrivateField(buffer, "ea");
        Assertions.assertEquals("A", ea[0], "ea[0] should contain the added element");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addWhenNotFull_lastWraps() throws Exception {
        // Buffer size = 3, initially empty.
        buffer = new CyclicBuffer<>(3);
        // Fill two slots so that last == 2 before the test addition.
        buffer.add("A");
        buffer.add("B");
        // Verify pre‑condition.
        Assertions.assertEquals(0, getPrivateField(buffer, "first"));
        Assertions.assertEquals(2, getPrivateField(buffer, "last"));
        Assertions.assertEquals(2, getPrivateField(buffer, "numElems"));
        // Add the third element – this should cause last to wrap to 0.
        buffer.add("C");
        // Expected internal state.
        Assertions.assertEquals(0, getPrivateField(buffer, "first"), "first stays 0");
        Assertions.assertEquals(0, getPrivateField(buffer, "last"), "last wraps to 0 after reaching maxSize");
        Assertions.assertEquals(3, getPrivateField(buffer, "numElems"), "numElems reaches maxSize");
        // Verify the element was stored at index 2.
        Object[] ea = (Object[]) getPrivateField(buffer, "ea");
        Assertions.assertEquals("C", ea[2], "ea[2] should contain the newly added element");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addWhenFull_firstAdvancesNoWrap() throws Exception {
        // Buffer size = 3, fill it completely.
        buffer = new CyclicBuffer<>(3);
        buffer.add("A");
        buffer.add("B");
        buffer.add("C");
        // Verify full‑buffer pre‑condition.
        Assertions.assertEquals(0, getPrivateField(buffer, "first"));
        Assertions.assertEquals(0, getPrivateField(buffer, "last"));
        Assertions.assertEquals(3, getPrivateField(buffer, "numElems"));
        // Add a fourth element – this overwrites the oldest (index 0).
        buffer.add("D");
        // Expected state after overwrite.
        Assertions.assertEquals(1, getPrivateField(buffer, "first"), "first should advance to 1");
        Assertions.assertEquals(1, getPrivateField(buffer, "last"), "last should advance to 1");
        Assertions.assertEquals(3, getPrivateField(buffer, "numElems"), "numElems stays at maxSize");
        // Verify the overwritten slot.
        Object[] ea = (Object[]) getPrivateField(buffer, "ea");
        Assertions.assertEquals("D", ea[0], "ea[0] should now contain the new element");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addWhenFull_firstWraps() throws Exception {
        // Buffer size = 3.
        buffer = new CyclicBuffer<>(3);
        // Fill it.
        // idx0
        buffer.add("A");
        // idx1
        buffer.add("B");
        // idx2 -> buffer full, first=0, last=0
        buffer.add("C");
        // Perform two overwrites to move first to 2.
        // overwrites idx0, first=1, last=1
        buffer.add("D");
        // overwrites idx1, first=2, last=2
        buffer.add("E");
        // Verify that we are in the state described in the JSON case:
        // first=2, last=2, numElems=3.
        Assertions.assertEquals(2, getPrivateField(buffer, "first"));
        Assertions.assertEquals(2, getPrivateField(buffer, "last"));
        Assertions.assertEquals(3, getPrivateField(buffer, "numElems"));
        // Now add the element that should cause both last and first to wrap.
        // overwrite idx2
        buffer.add("E2");
        // Expected post‑condition.
        Assertions.assertEquals(0, getPrivateField(buffer, "first"), "first wraps to 0");
        Assertions.assertEquals(0, getPrivateField(buffer, "last"), "last wraps to 0");
        Assertions.assertEquals(3, getPrivateField(buffer, "numElems"), "numElems stays full");
        // Verify that the overwritten slot (index 2) now holds the new value.
        Object[] ea = (Object[]) getPrivateField(buffer, "ea");
        Assertions.assertEquals("E2", ea[2], "ea[2] should contain the newly added element");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addNullWhenNotFull() throws Exception {
        buffer = new CyclicBuffer<>(5);
        buffer.add(null);
        // Expected internal state.
        Assertions.assertEquals(0, getPrivateField(buffer, "first"));
        Assertions.assertEquals(1, getPrivateField(buffer, "last"));
        Assertions.assertEquals(1, getPrivateField(buffer, "numElems"));
        // Verify that the null reference is stored at index 0.
        Object[] ea = (Object[]) getPrivateField(buffer, "ea");
        Assertions.assertNull(ea[0], "ea[0] should be null after adding a null element");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addToSizeOneBuffer() throws Exception {
        buffer = new CyclicBuffer<>(1);
        buffer.add("X");
        // After first insertion the indices wrap because maxSize == 1.
        Assertions.assertEquals(0, getPrivateField(buffer, "first"), "first stays 0");
        Assertions.assertEquals(0, getPrivateField(buffer, "last"), "last wraps back to 0");
        Assertions.assertEquals(1, getPrivateField(buffer, "numElems"), "numElems stays 1");
        Object[] ea = (Object[]) getPrivateField(buffer, "ea");
        Assertions.assertEquals("X", ea[0], "ea[0] should contain the inserted element");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addWhenInternalArrayIsNull_throwsNullPointerException() throws Exception {
        // Create a normal buffer first, then nullify its backing array.
        buffer = new CyclicBuffer<>(3);
        // force the NPE condition
        setPrivateField(buffer, "ea", null);
        // The add should now throw NullPointerException because ea is null.
        Assertions.assertThrows(NullPointerException.class, () -> buffer.add("X"));
    }
}
