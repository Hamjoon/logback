package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class CyclicBuffer_get_2_Test {

    private CyclicBuffer<String> buffer;

    @BeforeEach
    void setupBeforeEach() {
        // Default size – individual tests may replace it with a different size
        buffer = new CyclicBuffer<>(3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the template tidy
        buffer = null;
    }

    /**
     * Helper to assert the logical size of the buffer.
     */
    private void assertSize(int expected) {
        assertEquals(expected, buffer.length(), "Expected buffer length to be " + expected + " but was " + buffer.length());
    }

    @Test
    void getWhenBufferIsEmptyShouldReturnNull() {
        assertSize(0);
        assertNull(buffer.get(), "Getting from an empty buffer should return null");
        assertSize(0);
    }

    @Test
    void getShouldReturnElementsInFIFOOrderAndShrinkSize() {
        buffer.add("first");
        buffer.add("second");
        assertSize(2);
        // First get returns the element that was added first
        assertEquals("first", buffer.get(), "First get() should return the oldest element");
        assertSize(1);
        // Second get returns the next element
        assertEquals("second", buffer.get(), "Second get() should return the next element");
        assertSize(0);
    }

    @Test
    void getShouldHandleWrapAroundCorrectly() {
        // Fill the buffer to capacity
        // index 0
        buffer.add("A");
        // index 1
        buffer.add("B");
        // index 2, buffer is now full
        buffer.add("C");
        assertSize(3);
        // Remove one element – this will move 'first' forward
        assertEquals("A", buffer.get());
        assertSize(2);
        // Add another element – this should wrap around to the position vacated by 'A'
        buffer.add("D");
        assertSize(3);
        // Now the logical order is B, C, D
        assertEquals("B", buffer.get());
        assertEquals("C", buffer.get());
        assertEquals("D", buffer.get());
        assertSize(0);
    }

    @Test
    void getShouldReturnNullAfterAllElementsConsumedEvenIfWrapped() {
        // Fill and partially consume to cause wrap‑around
        buffer.add("X");
        buffer.add("Y");
        buffer.add("Z");
        // consume first
        assertEquals("X", buffer.get());
        // wrap‑around insertion
        buffer.add("W");
        assertSize(3);
        // Consume remaining elements
        assertEquals("Y", buffer.get());
        assertEquals("Z", buffer.get());
        assertEquals("W", buffer.get());
        // Buffer is now empty; further get should yield null
        assertNull(buffer.get(), "Getting from an empty, previously wrapped buffer should return null");
        assertSize(0);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testGetFromEmptyBuffer() {
        // A newly created buffer has no elements.
        assertSize(0);
        assertNull(buffer.get(), "Getting from an empty buffer should return null");
        // Size must stay zero after the call.
        assertSize(0);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testGetSingleElement() {
        // Add a single element and retrieve it.
        buffer.add("A");
        assertSize(1);
        assertEquals("A", buffer.get(), "get() should return the only element present");
        // After removal the buffer must be empty and the internal slot cleared.
        assertSize(0);
        // Verify that the internal array slot is indeed null (via reflection).
        try {
            Field eaField = CyclicBuffer.class.getDeclaredField("ea");
            eaField.setAccessible(true);
            Object[] ea = (Object[]) eaField.get(buffer);
            // The element was stored at index 0 (first == 0 before get()).
            assertNull(ea[0], "The backing array slot should be cleared after get()");
        } catch (ReflectiveOperationException e) {
            fail("Reflection failed while checking internal array state", e);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testGetMultipleElementsFIFO() {
        // Buffer size larger than the number of elements to avoid overflow.
        buffer = new CyclicBuffer<>(5);
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");
        assertSize(3);
        // 1st get → "first"
        assertEquals("first", buffer.get(), "First get() should return the oldest element");
        assertSize(2);
        // 2nd get → "second"
        assertEquals("second", buffer.get(), "Second get() should return the next element");
        assertSize(1);
        // 3rd get → "third" (this call also causes first to wrap to 0)
        assertEquals("third", buffer.get(), "Third get() should return the last element and wrap first");
        assertSize(0);
        // 4th get → null (buffer is empty)
        assertNull(buffer.get(), "Getting from an empty buffer should return null");
        assertSize(0);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testGetWrapAroundFirstIndex() {
        // Buffer of size 3, fill it completely.
        // index 0
        buffer.add("A");
        // index 1
        buffer.add("B");
        // index 2
        buffer.add("C");
        assertSize(3);
        // Remove two elements – first moves from 0 → 2.
        assertEquals("A", buffer.get(), "First get() should return A");
        assertSize(2);
        assertEquals("B", buffer.get(), "Second get() should return B");
        assertSize(1);
        // At this point first == 2 (maxSize‑1). Next get() must wrap.
        assertEquals("C", buffer.get(), "Third get() should return C and wrap first to 0");
        assertSize(0);
        // Subsequent get() must return null.
        assertNull(buffer.get(), "After buffer is empty, get() should return null");
        assertSize(0);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testGetAfterResizeAndPartialFill() {
        // Start with a small buffer and then enlarge it.
        buffer = new CyclicBuffer<>(2);
        // enlarge to capacity 4
        buffer.resize(4);
        buffer.add("X");
        buffer.add("Y");
        assertSize(2);
        // First get → X
        assertEquals("X", buffer.get(), "After resize, first get() should return X");
        assertSize(1);
        // Second get → Y
        assertEquals("Y", buffer.get(), "Second get() should return Y");
        assertSize(0);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testGetWithNullArray() throws Exception {
        // Populate the buffer normally.
        buffer.add("Z");
        assertSize(1);
        // Use reflection to set the internal backing array to null while
        // leaving numElems > 0, thereby forcing a NullPointerException.
        Field eaField = CyclicBuffer.class.getDeclaredField("ea");
        eaField.setAccessible(true);
        eaField.set(buffer, null);
        // The call to get() should now throw NPE.
        Executable callGet = () -> buffer.get();
        NullPointerException npe = assertThrows(NullPointerException.class, callGet, "When the internal array is null, get() must throw NullPointerException");
        // Optional: verify the message is not null (implementation detail)
        assertNotNull(npe.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getAfterClearShouldReturnNull() {
        buffer.add("temp");
        assertSize(1);
        // reset internal state
        buffer.clear();
        assertSize(0);
        assertNull(buffer.get(), "After clear(), get() must return null");
    }
}
