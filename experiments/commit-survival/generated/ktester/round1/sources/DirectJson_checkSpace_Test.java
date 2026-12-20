package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DirectJson_checkSpace_Test {

    private DirectJson directJson;

    // reflective access to the private ByteBuffer
    private Field bufferField;

    @BeforeEach
    void setupBeforeEach() throws NoSuchFieldException {
        directJson = new DirectJson();
        // Obtain the private field `buffer` via reflection and make it accessible.
        bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
    }

    /**
     * Helper to obtain the current capacity of the internal buffer
     */
    private int getBufferCapacity() throws IllegalAccessException {
        ByteBuffer buf = (ByteBuffer) bufferField.get(directJson);
        return buf.capacity();
    }

    /**
     * Helper to obtain the current position of the internal buffer
     */
    private int getBufferPosition() throws IllegalAccessException {
        ByteBuffer buf = (ByteBuffer) bufferField.get(directJson);
        return buf.position();
    }

    /**
     * Initialise the internal ByteBuffer to a known state.
     *
     * @param capacity total capacity of the buffer
     * @param position current write position (must be <= capacity)
     * @param pattern  byte pattern used to fill the first {@code position} bytes
     */
    private void initBuffer(int capacity, int position, byte[] pattern) throws IllegalAccessException {
        ByteBuffer buf = ByteBuffer.allocateDirect(capacity);
        // Fill with the supplied pattern (or a default incremental pattern)
        for (int i = 0; i < position; i++) {
            byte b = (pattern != null && i < pattern.length) ? pattern[i] : (byte) i;
            buf.put(b);
        }
        // Ensure the buffer's position reflects the number of bytes written
        buf.position(position);
        bufferField.set(directJson, buf);
    }

    /**
     * Retrieve a copy of the first {@code length} bytes from the internal buffer
     * without mutating its position/limit.
     */
    private byte[] readFirstBytes(int length) throws IllegalAccessException {
        ByteBuffer buf = (ByteBuffer) bufferField.get(directJson);
        // duplicate shares content but has independent position/limit
        ByteBuffer dup = buf.duplicate();
        // limit = current position, position = 0
        dup.flip();
        byte[] out = new byte[length];
        dup.get(out);
        return out;
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> sufficientSpaceProvider() {
        return Stream.of(// size 10, position 5, capacity 20
        Arguments.of(10, 5, 20, false), // size 0, position 5, capacity 20
        Arguments.of(0, 5, 20, false));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> insufficientSpaceProvider() {
        return Stream.of(// size 15, position 5, capacity 20 -> new capacity >= (20+15)*2 = 70
        Arguments.of(15, 5, 20, 70), // size 30, position 5, capacity 20 -> new capacity >= (20+30)*2 = 100
        Arguments.of(30, 5, 20, 100));
    }

    @Test
    void checkSpaceExpandsWhenInsufficientSpace() throws Exception {
        // Capture the initial capacity.
        int initialCapacity = getBufferCapacity();
        // Build a string that will definitely exceed the remaining space.
        // `writeString` adds 3 extra bytes (quotes + possible escape), so we add a few more chars.
        // length == capacity
        String largeString = "x".repeat(initialCapacity);
        // This call will invoke `checkSpace` internally.
        directJson.writeString(largeString);
        // After writing, the buffer should have grown.
        int newCapacity = getBufferCapacity();
        assertTrue(newCapacity > initialCapacity, "Buffer capacity should increase after writing a string that exceeds current space");
        // Verify that something was actually written (basic sanity check).
        byte[] flushed = directJson.flush();
        assertNotNull(flushed);
        assertTrue(flushed.length > 0, "Flushed output should contain data");
    }

    @Test
    void checkSpaceDoesNotExpandWhenEnoughSpace() throws Exception {
        // Capture the capacity before writing a small string.
        int capacityBefore = getBufferCapacity();
        // Small string that comfortably fits.
        String smallString = "hello";
        // This call also goes through `checkSpace`, but should not need to grow the buffer.
        directJson.writeString(smallString);
        // Capacity should stay the same.
        int capacityAfter = getBufferCapacity();
        assertEquals(capacityBefore, capacityAfter, "Buffer capacity should remain unchanged when there is sufficient space");
        // Verify the content was written correctly.
        byte[] flushed = directJson.flush();
        assertNotNull(flushed);
        assertTrue(flushed.length > 0, "Flushed output should contain data");
    }

    @ParameterizedTest(name = "checkSpace does NOT reallocate when size={0}, position=5, capacity=20")
    @MethodSource("sufficientSpaceProvider")
    void checkSpace_SufficientSpace_NoReallocation(int size, int position, int capacity, boolean expectRealloc) throws Exception {
        // Arrange: buffer with known content
        initBuffer(capacity, position, null);
        ByteBuffer before = (ByteBuffer) bufferField.get(directJson);
        int beforeCapacity = before.capacity();
        // Act
        directJson.checkSpace(size);
        // Assert: same buffer instance, same capacity, same position
        ByteBuffer after = (ByteBuffer) bufferField.get(directJson);
        assertSame(before, after, "Buffer instance should stay unchanged when enough space is available");
        assertEquals(beforeCapacity, after.capacity(), "Capacity must remain unchanged");
        assertEquals(position, after.position(), "Position must stay unchanged");
    }

    @ParameterizedTest(name = "checkSpace triggers reallocation for size={0}")
    @MethodSource("insufficientSpaceProvider")
    void checkSpace_InsufficientSpace_Reallocation(int size, int position, int oldCapacity, int expectedMinNewCapacity) throws Exception {
        // Arrange: fill buffer with a deterministic pattern (0,1,2,...)
        byte[] pattern = new byte[position];
        for (int i = 0; i < position; i++) pattern[i] = (byte) i;
        initBuffer(oldCapacity, position, pattern);
        ByteBuffer oldBuffer = (ByteBuffer) bufferField.get(directJson);
        // Act
        directJson.checkSpace(size);
        // Assert: a new buffer was allocated
        ByteBuffer newBuffer = (ByteBuffer) bufferField.get(directJson);
        assertNotSame(oldBuffer, newBuffer, "A new ByteBuffer should be allocated when space is insufficient");
        assertTrue(newBuffer.capacity() >= expectedMinNewCapacity, "New capacity should be at least the calculated minimum");
        // Verify that the original data (first 'position' bytes) are preserved
        byte[] copied = readFirstBytes(position);
        assertArrayEquals(pattern, copied, "Original bytes must be copied to the new buffer");
        // Position after copy must equal the old position
        assertEquals(position, newBuffer.position(), "Position after reallocation must equal previous position");
    }

    // -----------------------------------------------------------------
    @Test
    void checkSpace_NegativeSize_NoReallocation() throws Exception {
        int size = -5;
        int position = 5;
        int capacity = 20;
        initBuffer(capacity, position, null);
        ByteBuffer before = (ByteBuffer) bufferField.get(directJson);
        int beforeCapacity = before.capacity();
        directJson.checkSpace(size);
        ByteBuffer after = (ByteBuffer) bufferField.get(directJson);
        assertSame(before, after, "Negative size must not trigger reallocation");
        assertEquals(beforeCapacity, after.capacity(), "Capacity must stay unchanged for negative size");
        assertEquals(position, after.position(), "Position must stay unchanged for negative size");
    }

    // -----------------------------------------------------------------
    @Test
    void checkSpace_ZeroSize_BufferFull_TriggersReallocation() throws Exception {
        int size = 0;
        int capacity = 10;
        // buffer is full
        int position = 10;
        // Fill with pattern 0..9
        byte[] pattern = new byte[position];
        for (int i = 0; i < position; i++) pattern[i] = (byte) i;
        initBuffer(capacity, position, pattern);
        ByteBuffer oldBuffer = (ByteBuffer) bufferField.get(directJson);
        directJson.checkSpace(size);
        ByteBuffer newBuffer = (ByteBuffer) bufferField.get(directJson);
        assertNotSame(oldBuffer, newBuffer, "Reallocation must occur when buffer is full even with size 0");
        assertEquals(capacity * 2, newBuffer.capacity(), "New capacity should be exactly double the old capacity when size is zero");
        assertEquals(position, newBuffer.position(), "Position must be preserved after reallocation");
        // Verify data preservation
        byte[] copied = readFirstBytes(position);
        assertArrayEquals(pattern, copied, "All existing bytes must be copied to the new buffer");
    }

    // -----------------------------------------------------------------
    @Test
    void checkSpace_EmptyBuffer_SmallSize_NoReallocation() throws Exception {
        int size = 5;
        int capacity = 20;
        // empty
        int position = 0;
        initBuffer(capacity, position, null);
        ByteBuffer before = (ByteBuffer) bufferField.get(directJson);
        int beforeCapacity = before.capacity();
        directJson.checkSpace(size);
        ByteBuffer after = (ByteBuffer) bufferField.get(directJson);
        assertSame(before, after, "No reallocation should happen for empty buffer with small request");
        assertEquals(beforeCapacity, after.capacity(), "Capacity must stay the same");
        assertEquals(position, after.position(), "Position must stay at 0");
    }

    // -----------------------------------------------------------------
    @Test
    void checkSpace_PositionPreserved_AfterReallocation() throws Exception {
        int size = 6;
        int oldCapacity = 12;
        int position = 7;
        // Fill first 7 bytes with known pattern
        byte[] pattern = new byte[position];
        for (int i = 0; i < position; i++) pattern[i] = (byte) (i + 1);
        initBuffer(oldCapacity, position, pattern);
        ByteBuffer oldBuffer = (ByteBuffer) bufferField.get(directJson);
        directJson.checkSpace(size);
        ByteBuffer newBuffer = (ByteBuffer) bufferField.get(directJson);
        assertNotSame(oldBuffer, newBuffer, "A new buffer should be allocated when size exceeds capacity");
        int expectedMin = (oldCapacity + size) * 2;
        assertTrue(newBuffer.capacity() >= expectedMin, "New capacity must be at least (" + oldCapacity + " + " + size + ") * 2");
        assertEquals(position, newBuffer.position(), "Position after reallocation must equal original position");
        // Verify data preservation
        byte[] copied = readFirstBytes(position);
        assertArrayEquals(pattern, copied, "Original bytes must survive the reallocation");
    }

    // -----------------------------------------------------------------
    @Test
    void checkSpace_LargeSize_ExactCapacityCalculation() throws Exception {
        int size = 40;
        int oldCapacity = 30;
        // buffer full
        int position = 30;
        // Fill with pattern 0..29
        byte[] pattern = new byte[position];
        for (int i = 0; i < position; i++) pattern[i] = (byte) i;
        initBuffer(oldCapacity, position, pattern);
        ByteBuffer oldBuffer = (ByteBuffer) bufferField.get(directJson);
        directJson.checkSpace(size);
        ByteBuffer newBuffer = (ByteBuffer) bufferField.get(directJson);
        assertNotSame(oldBuffer, newBuffer, "Reallocation expected for large size request");
        int expected = (oldCapacity + size) * 2;
        assertEquals(expected, newBuffer.capacity(), "New capacity must match the exact calculation (oldCap + size) * 2");
        assertEquals(position, newBuffer.position(), "Position must be preserved after reallocation");
        // Verify data preservation
        byte[] copied = readFirstBytes(position);
        assertArrayEquals(pattern, copied, "All original bytes must be present in the new buffer");
    }

    // -----------------------------------------------------------------
    @Test
    void checkSpace_NullBuffer_ThrowsNullPointerException() throws Exception {
        // Directly set the internal buffer to null
        bufferField.set(directJson, null);
        assertThrows(NullPointerException.class, () -> directJson.checkSpace(10), "Calling checkSpace when internal buffer is null should throw NPE");
    }
}
