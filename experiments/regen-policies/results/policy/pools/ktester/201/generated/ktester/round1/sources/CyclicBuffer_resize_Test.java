package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CyclicBuffer_resize_Test {

    /**
     * Helper to assert the logical size of the buffer.
     */
    private void assertSize(CyclicBuffer<String> cb, int expectedSize) {
        assertEquals(expectedSize, cb.length(), "Expected logical size " + expectedSize + " but was " + cb.length());
    }

    /**
     * Reflection helper to write a private field.
     */
    private void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void resizeNegativeThrows() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> cb.resize(-1));
        assertTrue(ex.getMessage().contains("Negative array size"));
    }

    @Test
    void resizeToSameNumElemsDoesNothing() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("zero");
        // 2 elements present, numElems == 2
        cb.add("one");
        assertSize(cb, 2);
        // resize to the current number of elements (2)
        cb.resize(2);
        // state must be unchanged
        assertSize(cb, 2);
        assertEquals(5, cb.getMaxSize(), "Underlying maxSize should stay unchanged");
        List<String> expected = Arrays.asList("zero", "one");
        assertEquals(expected, cb.asList());
    }

    @Test
    void enlargeBufferKeepsExistingElements() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("zero");
        cb.add("one");
        assertSize(cb, 2);
        assertEquals(3, cb.getMaxSize());
        // enlarge to 6
        cb.resize(6);
        assertEquals(6, cb.getMaxSize(), "maxSize should be updated after enlarge");
        // logical size unchanged
        assertSize(cb, 2);
        List<String> expected = Arrays.asList("zero", "one");
        assertEquals(expected, cb.asList());
        // now we can add more elements up to the new capacity
        cb.add("two");
        cb.add("three");
        cb.add("four");
        cb.add("five");
        assertSize(cb, 6);
        List<String> expectedAfterAdds = Arrays.asList("zero", "one", "two", "three", "four", "five");
        assertEquals(expectedAfterAdds, cb.asList());
    }

    @Test
    void shrinkBufferTruncatesOldestElements() {
        // start with capacity 4 and fill it completely
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        cb.add("zero");
        cb.add("one");
        cb.add("two");
        cb.add("three");
        assertSize(cb, 4);
        assertEquals(4, cb.getMaxSize());
        // shrink to size 2 – should keep the two oldest elements ("zero","one")
        cb.resize(2);
        assertEquals(2, cb.getMaxSize(), "maxSize should reflect the new smaller size");
        assertSize(cb, 2);
        List<String> expected = Arrays.asList("zero", "one");
        assertEquals(expected, cb.asList());
        // verify retrieval order after shrink
        assertEquals("zero", cb.get());
        assertEquals("one", cb.get());
        assertSize(cb, 0);
    }

    @Test
    void shrinkWhenBufferNotFullKeepsExistingOrder() {
        // capacity 5, only three elements added
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("zero");
        cb.add("one");
        cb.add("two");
        assertSize(cb, 3);
        assertEquals(5, cb.getMaxSize());
        // shrink to 2 – should retain the first two elements ("zero","one")
        cb.resize(2);
        assertEquals(2, cb.getMaxSize());
        assertSize(cb, 2);
        List<String> expected = Arrays.asList("zero", "one");
        assertEquals(expected, cb.asList());
    }

    /**
     * Reflection helper to read a private field.
     */
    @SuppressWarnings("unchecked")
    private <T> T getPrivateField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void resizeToZeroClearsBuffer() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        cb.add("a");
        cb.add("b");
        cb.add("c");
        assertSize(cb, 3);
        assertEquals(4, cb.getMaxSize());
        // resize to zero
        cb.resize(0);
        // verify all internal state via reflection
        assertEquals(0, cb.getMaxSize(), "maxSize must be 0");
        assertSize(cb, 0);
        assertEquals(0, (int) getPrivateField(cb, "first"));
        assertEquals(0, (int) getPrivateField(cb, "last"));
        // internal array length should be 0
        Object[] internal = getPrivateField(cb, "ea");
        assertNotNull(internal, "Internal array should not be null even when size is 0");
        assertEquals(0, internal.length, "Internal array length must be 0");
    }

    @ParameterizedTest(name = "Enlarge from 5 elems to {0}")
    @CsvSource({ // newSize, numElems, maxSize, first, last
    "10,5,10,5,5", "7,3,7,3,3" })
    void resizeLargerParameterized(int newSize, int expectedNumElems, int expectedMaxSize, int expectedFirst, int expectedLast) {
        // Build a buffer that initially holds 5 elements (or 3 for the second case)
        int initialSize = Math.max(newSize, 5);
        CyclicBuffer<String> cb = new CyclicBuffer<>(initialSize);
        // add elements up to the larger of the two expected counts
        int elemsToAdd = Math.max(expectedNumElems, 5);
        for (int i = 0; i < elemsToAdd; i++) {
            cb.add("e" + i);
        }
        // truncate if we added more than expectedNumElems
        while (cb.length() > expectedNumElems) {
            // remove oldest
            cb.get();
        }
        // perform resize
        cb.resize(newSize);
        // assertions on public state
        assertEquals(expectedMaxSize, cb.getMaxSize(), "maxSize after resize");
        assertSize(cb, expectedNumElems);
        // verify order of elements
        List<String> expected = Arrays.asList(java.util.stream.IntStream.range(0, expectedNumElems).mapToObj(i -> "e" + i).toArray(String[]::new));
        assertEquals(expected, cb.asList());
        // private fields verification
        assertEquals(expectedFirst, (int) getPrivateField(cb, "first"));
        assertEquals(expectedLast, (int) getPrivateField(cb, "last"));
    }

    @Test
    void resizeSameSizeNoChange() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        // fill buffer completely
        for (int i = 0; i < 5; i++) {
            cb.add("e" + i);
        }
        // capture internal array reference before resize
        Object[] before = getPrivateField(cb, "ea");
        int beforeFirst = getPrivateField(cb, "first");
        int beforeLast = getPrivateField(cb, "last");
        int beforeNumElems = getPrivateField(cb, "numElems");
        int beforeMaxSize = getPrivateField(cb, "maxSize");
        // resize to the same number of elements (5)
        cb.resize(5);
        // ensure no allocation happened
        Object[] after = getPrivateField(cb, "ea");
        assertSame(before, after, "Internal array reference should stay unchanged");
        // ensure all other fields unchanged
        assertEquals(beforeFirst, (int) getPrivateField(cb, "first"));
        assertEquals(beforeLast, (int) getPrivateField(cb, "last"));
        assertEquals(beforeNumElems, (int) getPrivateField(cb, "numElems"));
        assertEquals(beforeMaxSize, (int) getPrivateField(cb, "maxSize"));
    }

    @Test
    void resizeSmallerTruncatesOldestElements() {
        // start with capacity 4 and fill it
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        cb.add("e0");
        cb.add("e1");
        cb.add("e2");
        cb.add("e3");
        assertSize(cb, 4);
        // shrink to 3 – oldest three should be kept (e0,e1,e2)
        cb.resize(3);
        assertEquals(3, cb.getMaxSize());
        assertSize(cb, 3);
        List<String> expected = Arrays.asList("e0", "e1", "e2");
        assertEquals(expected, cb.asList());
        assertEquals(0, (int) getPrivateField(cb, "first"));
        // loopLen == newSize => last = 0
        assertEquals(0, (int) getPrivateField(cb, "last"));
    }

    @Test
    void resizeSmallerKeepsMostRecentWhenMoreElementsThanNewSize() {
        // capacity 3, fill with three elements
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        cb.add("e0");
        cb.add("e1");
        cb.add("e2");
        assertSize(cb, 3);
        // shrink to 2 – according to implementation, it copies from current first
        // which points to the oldest element, so the two oldest (e0,e1) are kept.
        cb.resize(2);
        assertEquals(2, cb.getMaxSize());
        assertSize(cb, 2);
        List<String> expected = Arrays.asList("e0", "e1");
        assertEquals(expected, cb.asList());
    }

    @Test
    void resizeWithWraparoundSmaller() {
        // capacity 5, add 5 elements, then add one more to cause wraparound
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        for (int i = 0; i < 5; i++) {
            cb.add("e" + i);
        }
        // add sixth element – this overwrites the oldest (e0)
        // buffer now logically contains e1,e2,e3,e4,e5
        cb.add("e5");
        assertSize(cb, 5);
        // verify wraparound order before resize
        List<String> before = cb.asList();
        assertEquals(Arrays.asList("e1", "e2", "e3", "e4", "e5"), before);
        // shrink to 4 – should keep e1..e4
        cb.resize(4);
        assertEquals(4, cb.getMaxSize());
        assertSize(cb, 4);
        List<String> expected = Arrays.asList("e1", "e2", "e3", "e4");
        assertEquals(expected, cb.asList());
        // internal pointers should be reset
        assertEquals(0, (int) getPrivateField(cb, "first"));
        assertEquals(0, (int) getPrivateField(cb, "last"));
    }

    @Test
    void resizeWithWraparoundLarger() {
        // same wraparound setup as previous test
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        for (int i = 0; i < 5; i++) {
            cb.add("e" + i);
        }
        // now contains e1..e5
        cb.add("e5");
        assertSize(cb, 5);
        assertEquals(5, cb.getMaxSize());
        // enlarge to 6 – all 5 elements must be kept, order preserved
        cb.resize(6);
        assertEquals(6, cb.getMaxSize());
        assertSize(cb, 5);
        List<String> expected = Arrays.asList("e1", "e2", "e3", "e4", "e5");
        assertEquals(expected, cb.asList());
        // after enlarge, first should be 0 and last should point to first free slot (5)
        assertEquals(0, (int) getPrivateField(cb, "first"));
        assertEquals(5, (int) getPrivateField(cb, "last"));
    }

    @Test
    void resizeEmptyBuffer() {
        // start with an empty buffer of capacity 2
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        assertSize(cb, 0);
        assertEquals(2, cb.getMaxSize());
        // resize to 3 – should allocate a larger array but keep it empty
        cb.resize(3);
        assertEquals(3, cb.getMaxSize());
        assertSize(cb, 0);
        assertEquals(0, (int) getPrivateField(cb, "first"));
        assertEquals(0, (int) getPrivateField(cb, "last"));
        Object[] internal = getPrivateField(cb, "ea");
        assertEquals(3, internal.length);
        // resize to 0 – should shrink to an empty array
        cb.resize(0);
        assertEquals(0, cb.getMaxSize());
        assertSize(cb, 0);
        internal = getPrivateField(cb, "ea");
        assertEquals(0, internal.length);
    }

    @Test
    void resizeWhenInternalArrayIsNullThrowsNPE() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        // force internal array to null via reflection
        setPrivateField(cb, "ea", null);
        // any resize (even to same size) will attempt to read ea[first] and NPE
        assertThrows(NullPointerException.class, () -> cb.resize(5));
    }
}
