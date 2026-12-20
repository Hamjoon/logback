package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CyclicBuffer_resize_Test {

    private CyclicBuffer<String> buffer;

    @BeforeEach
    void setupBeforeEach() {
        // start each test with a fresh buffer of capacity 5
        buffer = new CyclicBuffer<>(5);
    }

    /**
     * Helper that returns the current content of the buffer as a List.
     */
    private List<String> asList() {
        return buffer.asList();
    }

    /**
     * Utility to set a private field via reflection.
     */
    private void setPrivateField(String name, Object value) {
        try {
            Field f = CyclicBuffer.class.getDeclaredField(name);
            f.setAccessible(true);
            f.set(buffer, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void resizeNegativeThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> buffer.resize(-1));
        assertTrue(ex.getMessage().contains("Negative array size"));
    }

    @Test
    void resizeToSameSizeDoesNothing() {
        buffer.add("zero");
        buffer.add("one");
        int originalSize = buffer.length();
        int originalMax = buffer.getMaxSize();
        // same as current maxSize (5) – no change
        buffer.resize(originalMax);
        assertEquals(originalSize, buffer.length(), "length should stay the same");
        assertEquals(originalMax, buffer.getMaxSize(), "maxSize should stay the same");
        assertEquals(Arrays.asList("zero", "one"), asList());
    }

    @Test
    void resizeLargerKeepsExistingElementsAndUpdatesCapacity() {
        // fill partially
        buffer.add("a");
        buffer.add("b");
        // 3 elements, capacity 5
        buffer.add("c");
        // enlarge
        buffer.resize(8);
        assertEquals(3, buffer.length(), "length must stay the same after enlarging");
        assertEquals(8, buffer.getMaxSize(), "maxSize must be updated to the new size");
        assertEquals(Arrays.asList("a", "b", "c"), asList(), "existing elements must be preserved");
    }

    @Test
    void resizeSmallerTruncatesOldestElementsPreservingOrderFromCurrentFirst() {
        // Fill buffer to capacity 5
        buffer.add("0");
        buffer.add("1");
        buffer.add("2");
        buffer.add("3");
        // buffer now full, first=0, last=0
        buffer.add("4");
        // Remove the first element to change the logical start
        // first becomes 1, length 4
        assertEquals("0", buffer.get());
        // Add a new element, causing wrap‑around
        // now logical order: 1,2,3,4,5
        buffer.add("5");
        // Verify current logical order before resize
        List<String> beforeResize = asList();
        assertEquals(Arrays.asList("1", "2", "3", "4", "5"), beforeResize, "buffer should contain 1..5 in order before shrinking");
        // Shrink to size 3 – should keep the first three logical elements (1,2,3)
        buffer.resize(3);
        assertEquals(3, buffer.length(), "length must reflect the new smaller size");
        assertEquals(3, buffer.getMaxSize(), "maxSize must be updated to the new size");
        assertEquals(Arrays.asList("1", "2", "3"), asList(), "after shrinking, only the first three logical elements must remain");
    }

    /**
     * Utility to read a private field via reflection.
     */
    @SuppressWarnings("unchecked")
    private <T> T getPrivateField(String name) {
        try {
            Field f = CyclicBuffer.class.getDeclaredField(name);
            f.setAccessible(true);
            return (T) f.get(buffer);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void resizeNoChangeWhenNewSizeEqualsNumElems() {
        // Fill buffer with exactly 3 elements (numElems = 3)
        buffer.add("e1");
        buffer.add("e2");
        buffer.add("e3");
        // Capture internal array reference before resize
        Object[] before = getPrivateField("ea");
        // newSize equals current number of elements (3) → method should return immediately
        buffer.resize(3);
        // Verify that nothing changed
        assertEquals(3, buffer.length(), "length should stay unchanged");
        assertEquals(5, buffer.getMaxSize(), "maxSize (capacity) should stay unchanged");
        assertEquals(Arrays.asList("e1", "e2", "e3"), asList(), "elements must stay unchanged");
        Object[] after = getPrivateField("ea");
        assertSame(before, after, "internal array instance must not be replaced");
    }

    @Test
    void resizeToZeroEmptiesBufferCompletely() {
        buffer.add("x");
        buffer.add("y");
        buffer.add("z");
        buffer.resize(0);
        assertEquals(0, buffer.length(), "length must be zero after resizing to zero");
        assertEquals(0, buffer.getMaxSize(), "maxSize must be zero after resizing to zero");
        assertEquals(Integer.valueOf(0), getPrivateField("first"), "first index must be reset to 0");
        assertEquals(Integer.valueOf(0), getPrivateField("last"), "last index must be reset to 0");
        assertEquals(Integer.valueOf(0), getPrivateField("numElems"), "numElems must be zero after resizing to zero");
        Object[] internal = getPrivateField("ea");
        assertEquals(0, internal.length, "internal array length must be zero");
    }

    @Test
    void resizeLargerExactExpansionKeepsElementsAndLeavesNulls() {
        buffer.add("e1");
        buffer.add("e2");
        // 3 elements, capacity 5
        buffer.add("e3");
        // exact expansion to current maxSize
        buffer.resize(5);
        assertEquals(3, buffer.length(), "length must stay the same");
        assertEquals(5, buffer.getMaxSize(), "maxSize must be updated to 5");
        assertEquals(Arrays.asList("e1", "e2", "e3"), asList(), "existing elements must be retained");
        // Verify that the new slots are null
        Object[] internal = getPrivateField("ea");
        assertNull(internal[3], "slot 3 should be null after expansion");
        assertNull(internal[4], "slot 4 should be null after expansion");
    }

    @Test
    void resizeSmallerNoTruncationKeepsAllElementsAndAdjustsLast() {
        buffer.add("e1");
        buffer.add("e2");
        // 3 elements, capacity 5
        buffer.add("e3");
        // shrink but still larger than numElems
        buffer.resize(4);
        assertEquals(3, buffer.length(), "length must stay the same");
        assertEquals(4, buffer.getMaxSize(), "maxSize must be updated to 4");
        assertEquals(Arrays.asList("e1", "e2", "e3"), asList(), "all elements must be retained");
        assertEquals(Integer.valueOf(3), getPrivateField("last"), "last should be set to numElems when newSize > numElems");
    }

    @Test
    void resizeSmallerWithTruncationDiscardsOldestElements() {
        // Fill buffer to capacity 5
        buffer.add("e1");
        buffer.add("e2");
        buffer.add("e3");
        buffer.add("e4");
        // numElems = 5
        buffer.add("e5");
        // Shrink to 3 – should keep the first three logical elements (e1,e2,e3)
        buffer.resize(3);
        assertEquals(3, buffer.length(), "length must be reduced to new size");
        assertEquals(3, buffer.getMaxSize(), "maxSize must be reduced to new size");
        assertEquals(Arrays.asList("e1", "e2", "e3"), asList(), "only first three elements should remain");
        assertEquals(Integer.valueOf(0), getPrivateField("last"), "last should be 0 when loopLen == newSize");
    }

    @Test
    void resizeWithWrappedIndexesPreservesLogicalOrder() {
        // Fill to capacity and cause wrap
        // idx 0
        buffer.add("e1");
        // idx 1
        buffer.add("e2");
        // idx 2
        buffer.add("e3");
        // idx 3
        buffer.add("e4");
        // idx 4 -> buffer full, first=0, last=0
        buffer.add("e5");
        // removes e1, first becomes 1
        assertEquals("e1", buffer.get());
        // placed at index 0 (wrap), logical order: e2,e3,e4,e5,e6
        buffer.add("e6");
        // Verify order before resize
        assertEquals(Arrays.asList("e2", "e3", "e4", "e5", "e6"), asList(), "pre‑resize logical order must be correct");
        // Expand to 6 slots
        buffer.resize(6);
        assertEquals(5, buffer.length(), "length must stay the same after expansion");
        assertEquals(6, buffer.getMaxSize(), "maxSize must be updated to 6");
        assertEquals(Arrays.asList("e2", "e3", "e4", "e5", "e6"), asList(), "elements must preserve logical order after resize");
        assertEquals(Integer.valueOf(0), getPrivateField("first"), "first should be reset to 0 after resize");
        assertEquals(Integer.valueOf(5), getPrivateField("last"), "last should point to the position after the last element");
    }

    @Test
    void resizeWhenInternalArrayIsNullThrowsNullPointerException() throws Exception {
        // Populate buffer so that numElems > 0
        buffer.add("a");
        buffer.add("b");
        // Force internal array to null via reflection
        setPrivateField("ea", null);
        // Now resizing should attempt to read from a null array and throw NPE
        NullPointerException npe = assertThrows(NullPointerException.class, () -> buffer.resize(2));
        // The exact message is JVM‑dependent; we only assert that NPE is thrown
    }

    @ParameterizedTest(name = "resizeNoChange_newSize={0}")
    @ValueSource(ints = { 0, 1, 2, 3, 4, 5 })
    void resizeNoChangeWhenNewSizeEqualsCurrentMaxSize(int newSize) {
        // Fill buffer with some elements (maxSize initially 5)
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        // Ensure the buffer's current maxSize equals its initial capacity (5)
        // For newSize == current maxSize, resize should be a no‑op
        if (newSize == buffer.getMaxSize()) {
            int beforeLength = buffer.length();
            int beforeMax = buffer.getMaxSize();
            List<String> beforeList = asList();
            buffer.resize(newSize);
            assertEquals(beforeLength, buffer.length(), "length unchanged");
            assertEquals(beforeMax, buffer.getMaxSize(), "maxSize unchanged");
            assertEquals(beforeList, asList(), "elements unchanged");
        }
    }
}
