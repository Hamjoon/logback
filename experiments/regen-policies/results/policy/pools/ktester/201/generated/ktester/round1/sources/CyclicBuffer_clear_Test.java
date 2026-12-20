package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class CyclicBuffer_clear_Test {

    private static final int BUFFER_CAPACITY = 3;

    private CyclicBuffer<String> buffer;

    private static final int DEFAULT_CAPACITY = 3;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh buffer for each test case.
        buffer = new CyclicBuffer<>(BUFFER_CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        buffer = null;
    }

    /**
     * Helper to assert the current logical length of the buffer.
     */
    private void assertSize(int expectedSize) {
        assertEquals(expectedSize, buffer.length(), "Buffer length should be " + expectedSize);
    }

    /**
     * Retrieve a private int field from the buffer via reflection.
     */
    private int getPrivateInt(String fieldName) throws Exception {
        Field f = CyclicBuffer.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getInt(buffer);
    }

    /**
     * Set a private int field on the buffer via reflection.
     */
    private void setPrivateInt(String fieldName, int value) throws Exception {
        Field f = CyclicBuffer.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setInt(buffer, value);
    }

    @Test
    void clearEmptiesBuffer() {
        // Fill the buffer to capacity.
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        assertSize(3);
        // Clear the buffer.
        buffer.clear();
        assertSize(0);
        // After clear, get() should return null (no element).
        assertNull(buffer.get(), "Buffer should return null after being cleared");
    }

    @Test
    void bufferReusableAfterClear() {
        // Add two elements, then clear.
        buffer.add("first");
        buffer.add("second");
        assertSize(2);
        buffer.clear();
        assertSize(0);
        // Add new elements after clear and verify ordering.
        buffer.add("new1");
        buffer.add("new2");
        assertSize(2);
        assertEquals("new1", buffer.get(), "First element after reuse should be 'new1'");
        assertEquals("new2", buffer.get(), "Second element after reuse should be 'new2'");
        assertSize(0);
    }

    @Test
    void clearDoesNotAffectClonedBuffer() {
        // Populate original buffer.
        buffer.add("zero");
        buffer.add("one");
        // Clone the buffer using the copy‑constructor.
        CyclicBuffer<String> clone = new CyclicBuffer<>(buffer);
        // Verify both buffers have the same content before clear.
        List<String> expected = Arrays.asList("zero", "one");
        assertEquals(expected, buffer.asList(), "Original buffer content before clear");
        assertEquals(expected, clone.asList(), "Cloned buffer content before clear");
        // Clear only the original buffer.
        buffer.clear();
        // Original buffer should be empty, clone should retain its data.
        assertSize(0);
        assertEquals(expected, clone.asList(), "Cloned buffer should remain unchanged after original is cleared");
    }

    @Test
    void clearOnNewEmptyBufferLeavesItEmpty() {
        // Buffer is freshly created and empty.
        assertSize(0);
        assertTrue(buffer.asList().isEmpty(), "asList() should be empty");
        buffer.clear();
        assertSize(0);
        assertTrue(buffer.asList().isEmpty(), "asList() should still be empty after clear");
        assertEquals(DEFAULT_CAPACITY, buffer.getMaxSize(), "maxSize must stay unchanged after clear");
    }

    @Test
    void clearAfterAddingFewElementsEmptiesBuffer() {
        buffer.add("x");
        buffer.add("y");
        assertSize(2);
        assertNotNull(buffer.get(0));
        assertNotNull(buffer.get(1));
        buffer.clear();
        assertSize(0);
        assertTrue(buffer.asList().isEmpty(), "Buffer content must be empty after clear");
        assertNull(buffer.get(0), "get(0) should return null after clear");
        assertNull(buffer.get(), "parameter‑less get() should return null after clear");
    }

    @Test
    void clearAfterWrapAroundResetsPointers() throws Exception {
        // Fill to capacity and then add extra elements to force wrap‑around.
        buffer.add("e0");
        buffer.add("e1");
        // buffer full now
        buffer.add("e2");
        // overwrites e0
        buffer.add("e3");
        // overwrites e1
        buffer.add("e4");
        // At this point the logical length is still maxSize (3)
        assertSize(DEFAULT_CAPACITY);
        // internal pointers before clear
        int firstBefore = getPrivateInt("first");
        int lastBefore = getPrivateInt("last");
        assertNotEquals(0, firstBefore, "first should have moved due to wrap‑around");
        assertNotEquals(0, lastBefore, "last should have moved due to wrap‑around");
        buffer.clear();
        assertSize(0);
        assertTrue(buffer.asList().isEmpty());
        // after clear internal pointers must be reset to zero
        assertEquals(0, getPrivateInt("first"), "first must be reset to 0 after clear");
        assertEquals(0, getPrivateInt("last"), "last must be reset to 0 after clear");
    }

    @Test
    void clearRetainsResizedMaxSize() {
        // enlarge the buffer
        buffer.resize(10);
        assertEquals(10, buffer.getMaxSize());
        // add a few elements
        buffer.add("a");
        buffer.add("b");
        assertSize(2);
        // clear – maxSize should stay at 10
        buffer.clear();
        assertSize(0);
        assertTrue(buffer.asList().isEmpty());
        assertEquals(10, buffer.getMaxSize(), "maxSize must remain the resized value after clear");
    }

    @Test
    void clearIsIdempotent() throws Exception {
        // first clear on an already empty buffer
        buffer.clear();
        assertSize(0);
        int first1 = getPrivateInt("first");
        int last1 = getPrivateInt("last");
        int max1 = buffer.getMaxSize();
        // second clear – state must stay identical
        buffer.clear();
        assertSize(0);
        assertEquals(first1, getPrivateInt("first"));
        assertEquals(last1, getPrivateInt("last"));
        assertEquals(max1, buffer.getMaxSize(), "maxSize must stay unchanged after a second clear");
    }

    @Test
    void clearAfterResizeToSmallerCapacity() {
        // shrink the buffer
        buffer.resize(2);
        assertEquals(2, buffer.getMaxSize());
        buffer.add("a");
        buffer.add("b");
        assertSize(2);
        buffer.clear();
        assertSize(0);
        assertTrue(buffer.asList().isEmpty());
        assertEquals(2, buffer.getMaxSize(), "After shrinking, clear must keep the new smaller maxSize");
    }

    @Test
    void clearOnZeroCapacityBuffer() {
        CyclicBuffer<String> zeroBuf = new CyclicBuffer<>(0);
        assertEquals(0, zeroBuf.getMaxSize());
        // our helper works on the field 'buffer' – we test via zeroBuf directly
        assertSize(0);
        zeroBuf.clear();
        assertEquals(0, zeroBuf.length(), "Length must stay 0 after clear");
        assertTrue(zeroBuf.asList().isEmpty(), "asList() must be empty");
        assertEquals(0, zeroBuf.getMaxSize(), "maxSize must remain 0");
    }

    @Test
    void clearAfterFillingExactCapacity() {
        // Fill exactly to capacity (no overwrite)
        buffer.add("v0");
        buffer.add("v1");
        buffer.add("v2");
        assertSize(DEFAULT_CAPACITY);
        assertEquals(DEFAULT_CAPACITY, buffer.getMaxSize());
        buffer.clear();
        assertSize(0);
        assertTrue(buffer.asList().isEmpty());
        assertEquals(DEFAULT_CAPACITY, buffer.getMaxSize(), "maxSize must stay unchanged after clear");
    }

    @Test
    void clearRemovesNullAndNonNullElements() {
        buffer.add(null);
        buffer.add("notNull");
        buffer.add(null);
        assertSize(3);
        assertEquals(Arrays.asList(null, "notNull", null), buffer.asList());
        buffer.clear();
        assertSize(0);
        assertTrue(buffer.asList().isEmpty());
        // any attempt to read must return null (not throw)
        assertNull(buffer.get(0), "get(0) should return null after clear");
        assertNull(buffer.get(), "parameter‑less get() should return null after clear");
    }

    @Test
    void clearWithNegativeMaxSizeThrowsNegativeArraySizeException() throws Exception {
        // set maxSize to a negative value via reflection
        setPrivateInt("maxSize", -5);
        // The call to clear() will invoke init(-5) which tries to allocate a
        // negative sized array – this should raise NegativeArraySizeException.
        assertThrows(NegativeArraySizeException.class, () -> buffer.clear(), "clear() with negative maxSize must throw NegativeArraySizeException");
    }

    /**
     * This test deliberately attempts to allocate a huge internal array.
     * On most JVMs the allocation will fail with {@link OutOfMemoryError}.
     * The test is marked as {@code @Disabled} to avoid flaky failures on
     * environments with abundant memory; it can be enabled when running
     * on a constrained JVM.
     */
    @Test
    @Disabled("Enabling this test may crash the JVM; run only in a controlled environment.")
    void clearWithHugeMaxSizeThrowsOutOfMemoryError() throws Exception {
        // Use a size that is very likely to exhaust heap.
        // close to the limit
        int hugeSize = Integer.MAX_VALUE - 8;
        setPrivateInt("maxSize", hugeSize);
        assertThrows(OutOfMemoryError.class, () -> buffer.clear(), "clear() with an excessively large maxSize should throw OutOfMemoryError");
    }
}
