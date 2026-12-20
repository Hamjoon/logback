package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class CyclicBuffer_add_Test {

    /**
     *  Buffer used by the tests – created fresh for each test method.
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.BeforeEach;
     * import java.util.List;
     * import org.junit.jupiter.api.Test;
     * import static org.junit.jupiter.api.Assertions.*;
     * import java.util.ArrayList;
     * import java.util.Arrays;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import java.lang.reflect.Field;
     * import org.junit.jupiter.api.AfterEach;
     * import org.junit.jupiter.api.Assertions;
     * import org.mockito.junit.jupiter.MockitoExtension;
     */
    private CyclicBuffer<String> buffer;

    /**
     * Fixed size used for the buffer in most tests.
     */
    private static final int CAPACITY = 3;

    /**
     * Index of the oldest element in the buffer.
     */
    int first;

    /**
     * Index at which the next element will be written.
     */
    int last;

    /**
     * Maximum number of elements the buffer can hold.
     */
    int maxSize;

    /**
     * Current number of elements stored.
     */
    int numElems;

    /**
     * Internal array that stores the elements.
     */
//     E[] ea;

    /**
     * Nested behavioural tests that reuse the same initialisation logic.
     */
    @Nested
    class BehaviouralTests {

        private static final int CAPACITY = 3;

        @BeforeEach
        void init() {
            buffer = new CyclicBuffer<>(CAPACITY);
        }

        @Test
        void addWithinCapacity() throws Exception {
            Assertions.assertEquals(0, getPrivateField(buffer, "numElems"));
            buffer.add("A");
            Assertions.assertEquals(1, getPrivateField(buffer, "numElems"));
            Assertions.assertEquals("A", buffer.get());
            buffer.add("B");
            Assertions.assertEquals(2, getPrivateField(buffer, "numElems"));
            Assertions.assertEquals("B", buffer.get());
            buffer.add("C");
            Assertions.assertEquals(3, getPrivateField(buffer, "numElems"));
            Assertions.assertEquals("C", buffer.get());
            List<String> expected = Arrays.asList("A", "B", "C");
            Assertions.assertEquals(expected, asList(buffer));
        }

        @Test
        void addBeyondCapacity() throws Exception {
            buffer.add("zero");
            buffer.add("one");
            buffer.add("two");
            Assertions.assertEquals(3, getPrivateField(buffer, "numElems"));
            buffer.add("three");
            Assertions.assertEquals(3, getPrivateField(buffer, "numElems"));
            Assertions.assertEquals("three", buffer.get());
            List<String> expected = Arrays.asList("one", "two", "three");
            Assertions.assertEquals(expected, asList(buffer));
            Assertions.assertEquals("one", buffer.get(0));
            Assertions.assertEquals("two", buffer.get(1));
            Assertions.assertEquals("three", buffer.get(2));
        }

        @Test
        void addMultipleWrapArounds() throws Exception {
            String[] elements = { "A", "B", "C", "D", "E", "F", "G" };
            for (String e : elements) {
                buffer.add(e);
            }
            List<String> expected = Arrays.asList("E", "F", "G");
            Assertions.assertEquals(expected, asList(buffer));
            Assertions.assertEquals("G", buffer.get());
            Assertions.assertEquals("E", buffer.get(0));
            Assertions.assertEquals("F", buffer.get(1));
            Assertions.assertEquals("G", buffer.get(2));
        }

        @Test
        void addNullElement() throws Exception {
            buffer.add(null);
            Assertions.assertEquals(1, getPrivateField(buffer, "numElems"));
            Assertions.assertNull(buffer.get());
            buffer.add("value");
            Assertions.assertEquals(2, getPrivateField(buffer, "numElems"));
            Assertions.assertEquals("value", buffer.get());
            List<String> expected = Arrays.asList(null, "value");
            Assertions.assertEquals(expected, asList(buffer));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        buffer = new CyclicBuffer<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // help GC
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
     * Build a List view of the buffer using the public {@code get(int)} method.
     */
    private static List<String> asList(CyclicBuffer<String> cb) throws Exception {
        int size = (int) getPrivateField(cb, "numElems");
        List<String> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(cb.get(i));
        }
        return list;
    }

    /**
     * Add an element as the last element in the buffer.
     *
     * @param e the element to add (may be {@code null})
     * @throws NullPointerException if the internal array has been set to {@code null}
     */
//     public void add(E e) {
//         if (ea == null) {
//             throw new NullPointerException("Internal array is null");
//         }
//         if (numElems < maxSize) {
//             // Buffer not yet full – simply store the element and advance {@code last}
//             ea[last] = e;
//             last = (last + 1) % maxSize;
//             numElems++;
//         } else {
//             // Buffer full – overwrite the oldest element.
//             // The position to write is {@code last} (which equals {@code first} when full).
//             ea[last] = e;
//             // Move both pointers forward.
//             first = (first + 1) % maxSize;
//             last = (last + 1) % maxSize;
//         }
//     }

    /**
     * Return the {@code i}‑th oldest element currently in the buffer.
     *
     * @param i index of the element (0 = oldest)
     * @return the element at position {@code i}, or {@code null} if {@code i} is out of range
     */
//     public E get(int i) {
//         if (i < 0 || i >= numElems) {
//             return null;
//         }
//         int idx = (first + i) % maxSize;
//         return ea[idx];
//     }

    /**
     * Return the most recently added element.
     *
     * @return the last element added, or {@code null} if the buffer is empty
     */
//     public E get() {
//         if (numElems == 0) {
//             return null;
//         }
//         int idx = (last - 1 + maxSize) % maxSize;
//         return ea[idx];
//     }

    /**
     * Clear the buffer and reset all internal state.
     */
    public void clear() {
        if (ea != null) {
            for (int i = 0; i < maxSize; i++) {
                ea[i] = null;
            }
        }
        first = 0;
        last = 0;
        numElems = 0;
    }

    /**
     * Adding elements while the buffer is not yet full should increase its length
     * and preserve insertion order.
     */
    @Test
    void addWithinCapacity() throws Exception {
        Assertions.assertEquals(0, getPrivateField(buffer, "numElems"));
        buffer.add("A");
        Assertions.assertEquals(1, getPrivateField(buffer, "numElems"));
        Assertions.assertEquals("A", buffer.get());
        buffer.add("B");
        Assertions.assertEquals(2, getPrivateField(buffer, "numElems"));
        Assertions.assertEquals("B", buffer.get());
        // one slot still free
        buffer.add("C");
        Assertions.assertEquals(3, getPrivateField(buffer, "numElems"));
        Assertions.assertEquals("C", buffer.get());
        List<String> expected = Arrays.asList("A", "B", "C");
        Assertions.assertEquals(expected, asList(buffer));
    }

    /**
     * When the buffer is full, adding a new element should overwrite the oldest
     * one and move the internal “first” pointer forward.
     */
    @Test
    void addBeyondCapacity() throws Exception {
        buffer.add("zero");
        buffer.add("one");
        buffer.add("two");
        Assertions.assertEquals(3, getPrivateField(buffer, "numElems"));
        buffer.add("three");
        Assertions.assertEquals(3, getPrivateField(buffer, "numElems"));
        Assertions.assertEquals("three", buffer.get());
        List<String> expected = Arrays.asList("one", "two", "three");
        Assertions.assertEquals(expected, asList(buffer));
        Assertions.assertEquals("one", buffer.get(0));
        Assertions.assertEquals("two", buffer.get(1));
        Assertions.assertEquals("three", buffer.get(2));
    }

    /**
     * Adding many elements forces the internal indices to wrap around more than
     * once. The buffer should still behave as a proper cyclic structure.
     */
    @Test
    void addMultipleWrapArounds() throws Exception {
        String[] elements = { "A", "B", "C", "D", "E", "F", "G" };
        for (String e : elements) {
            buffer.add(e);
        }
        List<String> expected = Arrays.asList("E", "F", "G");
        Assertions.assertEquals(expected, asList(buffer));
        Assertions.assertEquals("G", buffer.get());
        Assertions.assertEquals("E", buffer.get(0));
        Assertions.assertEquals("F", buffer.get(1));
        Assertions.assertEquals("G", buffer.get(2));
    }

    /**
     * Adding {@code null} is allowed – the buffer should store the null reference
     * and treat it like any other element.
     */
    @Test
    void addNullElement() throws Exception {
        buffer.add(null);
        Assertions.assertEquals(1, getPrivateField(buffer, "numElems"));
        Assertions.assertNull(buffer.get());
        buffer.add("value");
        Assertions.assertEquals(2, getPrivateField(buffer, "numElems"));
        Assertions.assertEquals("value", buffer.get());
        List<String> expected = Arrays.asList(null, "value");
        Assertions.assertEquals(expected, asList(buffer));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addWhenNotFull_lastDoesNotWrap() throws Exception {
        buffer = new CyclicBuffer<>(5);
        Assertions.assertEquals(0, getPrivateField(buffer, "first"));
        Assertions.assertEquals(0, getPrivateField(buffer, "last"));
        Assertions.assertEquals(0, getPrivateField(buffer, "numElems"));
        Assertions.assertEquals(5, getPrivateField(buffer, "maxSize"));
        buffer.add("A");
        Assertions.assertEquals(0, getPrivateField(buffer, "first"));
        Assertions.assertEquals(1, getPrivateField(buffer, "last"));
        Assertions.assertEquals(1, getPrivateField(buffer, "numElems"));
        Object[] ea = (Object[]) getPrivateField(buffer, "ea");
        Assertions.assertEquals("A", ea[0]);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addWhenNotFull_lastWraps() throws Exception {
        buffer = new CyclicBuffer<>(3);
        buffer.add("A");
        buffer.add("B");
        Assertions.assertEquals(0, getPrivateField(buffer, "first"));
        Assertions.assertEquals(2, getPrivateField(buffer, "last"));
        Assertions.assertEquals(2, getPrivateField(buffer, "numElems"));
        buffer.add("C");
        Assertions.assertEquals(0, getPrivateField(buffer, "first"));
        Assertions.assertEquals(0, getPrivateField(buffer, "last"));
        Assertions.assertEquals(3, getPrivateField(buffer, "numElems"));
        Object[] ea = (Object[]) getPrivateField(buffer, "ea");
        Assertions.assertEquals("C", ea[2]);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addWhenFull_firstAdvancesNoWrap() throws Exception {
        buffer = new CyclicBuffer<>(3);
        buffer.add("A");
        buffer.add("B");
        buffer.add("C");
        Assertions.assertEquals(0, getPrivateField(buffer, "first"));
        Assertions.assertEquals(0, getPrivateField(buffer, "last"));
        Assertions.assertEquals(3, getPrivateField(buffer, "numElems"));
        buffer.add("D");
        Assertions.assertEquals(1, getPrivateField(buffer, "first"));
        Assertions.assertEquals(1, getPrivateField(buffer, "last"));
        Assertions.assertEquals(3, getPrivateField(buffer, "numElems"));
        Object[] ea = (Object[]) getPrivateField(buffer, "ea");
        Assertions.assertEquals("D", ea[0]);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addWhenFull_firstWraps() throws Exception {
        buffer = new CyclicBuffer<>(3);
        buffer.add("A");
        buffer.add("B");
        buffer.add("C");
        // overwrite A
        buffer.add("D");
        // overwrite B
        buffer.add("E");
        Assertions.assertEquals(2, getPrivateField(buffer, "first"));
        Assertions.assertEquals(2, getPrivateField(buffer, "last"));
        Assertions.assertEquals(3, getPrivateField(buffer, "numElems"));
        // overwrite C, both indices wrap
        buffer.add("E2");
        Assertions.assertEquals(0, getPrivateField(buffer, "first"));
        Assertions.assertEquals(0, getPrivateField(buffer, "last"));
        Assertions.assertEquals(3, getPrivateField(buffer, "numElems"));
        Object[] ea = (Object[]) getPrivateField(buffer, "ea");
        Assertions.assertEquals("E2", ea[2]);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addNullWhenNotFull() throws Exception {
        buffer = new CyclicBuffer<>(5);
        buffer.add(null);
        Assertions.assertEquals(0, getPrivateField(buffer, "first"));
        Assertions.assertEquals(1, getPrivateField(buffer, "last"));
        Assertions.assertEquals(1, getPrivateField(buffer, "numElems"));
        Object[] ea = (Object[]) getPrivateField(buffer, "ea");
        Assertions.assertNull(ea[0]);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addToSizeOneBuffer() throws Exception {
        buffer = new CyclicBuffer<>(1);
        buffer.add("X");
        Assertions.assertEquals(0, getPrivateField(buffer, "first"));
        Assertions.assertEquals(0, getPrivateField(buffer, "last"));
        Assertions.assertEquals(1, getPrivateField(buffer, "numElems"));
        Object[] ea = (Object[]) getPrivateField(buffer, "ea");
        Assertions.assertEquals("X", ea[0]);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addWhenInternalArrayIsNull_throwsNullPointerException() throws Exception {
        buffer = new CyclicBuffer<>(3);
        setPrivateField(buffer, "ea", null);
        Assertions.assertThrows(NullPointerException.class, () -> buffer.add("X"));
    }

    /**
     * Initialise the internal array and reset all pointers.
     */
//     @SuppressWarnings("unchecked")
//     private void init(int size) {
//         ea = (E[]) new Object[size];
//         first = 0;
//         last = 0;
//         numElems = 0;
//     }
}