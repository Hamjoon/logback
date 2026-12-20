package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DirectJson_checkSpace_Test {

    private DirectJson directJson;

    /* --------------------------------------------------------------
     *  Helper class to hold scenario data for the parameterized test.
     * -------------------------------------------------------------- */
    private static class CheckSpaceScenario {

        final int initialCapacity;

        final int initialPosition;

        final int requestedSize;

        final int expectedCapacity;

        final int expectedPosition;

        CheckSpaceScenario(int initCap, int initPos, int reqSize, int expCap, int expPos) {
            this.initialCapacity = initCap;
            this.initialPosition = initPos;
            this.requestedSize = reqSize;
            this.expectedCapacity = expCap;
            this.expectedPosition = expPos;
        }

        @Override
        public String toString() {
            return String.format("cap=%d,pos=%d,size=%d → expCap=%d,expPos=%d", initialCapacity, initialPosition, requestedSize, expectedCapacity, expectedPosition);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // uses the default constructor
        directJson = new DirectJson();
    }

    /**
     * Helper to obtain the current capacity of the internal ByteBuffer via reflection.
     */
    private static int getBufferCapacity(DirectJson dj) throws Exception {
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(dj);
        return buffer.capacity();
    }

    /**
     * Helper to obtain the current position of the internal ByteBuffer via reflection.
     */
    private static int getBufferPosition(DirectJson dj) throws Exception {
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(dj);
        return buffer.position();
    }

    /**
     * Helper to read the private {@code buffer} field.
     */
    private static ByteBuffer getBuffer(DirectJson dj) throws Exception {
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        return (ByteBuffer) f.get(dj);
    }

    /**
     * Helper to replace the private {@code buffer} field with a custom buffer.
     */
    private static void setBuffer(DirectJson dj, ByteBuffer buf) throws Exception {
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        f.set(dj, buf);
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for the "checkSpace" group
     * -------------------------------------------------------------- */
    private static Stream<CheckSpaceScenario> checkSpaceScenarios() {
        return Stream.of(// 1) resize triggered (8+5 >=10)
        new CheckSpaceScenario(// initial capacity
        10, // initial position
        8, // requested size
        5, // expected new capacity ((10+5)*2)
        30, // expected position (unchanged)
        8), // 2) no resize (5+10 <20)
        new CheckSpaceScenario(20, 5, 10, // capacity unchanged
        20, // position unchanged
        5), // 3) edge case equal (5+10 ==15) -> resize
        new CheckSpaceScenario(15, 5, 10, // (15+10)*2
        50, 5), // 4) size = 0 (no resize)
        new CheckSpaceScenario(10, 3, 0, 10, 3));
    }

    @Test
    void checkSpace_doesNotResizeWhenEnoughCapacity() throws Exception {
        // Arrange: ensure the buffer has a known capacity.
        int initialCapacity = getBufferCapacity(directJson);
        // Write a small string so that position advances but still leaves room.
        // internally calls checkSpace(str.length()+3)
        directJson.writeString("abc");
        int capacityAfterWrite = getBufferCapacity(directJson);
        assertEquals(initialCapacity, capacityAfterWrite, "Capacity should stay the same after a write that fits.");
        // Act: request a size that is comfortably within the remaining space.
        int remaining = capacityAfterWrite - getBufferPosition(directJson);
        int requestSize = Math.max(1, remaining / 2);
        directJson.checkSpace(requestSize);
        // Assert: capacity unchanged.
        int finalCapacity = getBufferCapacity(directJson);
        assertEquals(initialCapacity, finalCapacity, "Capacity must remain unchanged when enough space is available.");
    }

    @Test
    void checkSpace_resizesWhenInsufficientCapacity() throws Exception {
        // Arrange: fill the buffer almost to its limit.
        int initialCapacity = getBufferCapacity(directJson);
        // Write a string that occupies (initialCapacity - 10) bytes.
        // Each character written via writeString adds 3 bytes overhead, so we approximate.
        int targetSize = initialCapacity - 10;
        // Create a string whose length plus overhead equals targetSize.
        // Using only ASCII characters, each char is 1 byte.
        // subtract the 3‑byte overhead used by writeString
        int strLen = Math.max(0, targetSize - 3);
        StringBuilder sb = new StringBuilder(strLen);
        for (int i = 0; i < strLen; i++) {
            sb.append('x');
        }
        directJson.writeString(sb.toString());
        int positionBefore = getBufferPosition(directJson);
        assertTrue(positionBefore < initialCapacity, "Buffer should not be full yet.");
        // Act: request more space than the remaining capacity to trigger a resize.
        // 5 bytes beyond the end
        int needed = (initialCapacity - positionBefore) + 5;
        directJson.checkSpace(needed);
        // Assert: a new buffer was allocated with the expected new size.
        int newCapacity = getBufferCapacity(directJson);
        int expectedNewCapacity = (initialCapacity + needed) * 2;
        assertEquals(expectedNewCapacity, newCapacity, "Buffer should be resized to (oldCapacity + needed) * 2.");
        // Verify that the previous data is still present after the resize.
        // The first byte written by writeString is a quote character (0x22).
        // We can read the first byte via reflection.
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(directJson);
        // prepare for reading
        buffer.flip();
        byte firstByte = buffer.get();
        assertEquals((byte) '\"', firstByte, "Data written before resize must be preserved.");
    }

    @ParameterizedTest(name = "capacity={0}, position={1}, size={2} → expectedCap={3}")
    @MethodSource("checkSpaceScenarios")
    void checkSpace_variousScenarios(CheckSpaceScenario s) throws Exception {
        // ----- Arrange -------------------------------------------------
        // create a direct buffer with the required capacity
        ByteBuffer buf = ByteBuffer.allocateDirect(s.initialCapacity);
        // fill it with dummy data to move the position to the desired value
        for (int i = 0; i < s.initialPosition; i++) {
            buf.put((byte) i);
        }
        // inject the buffer into the DirectJson instance
        setBuffer(directJson, buf);
        // ----- Act -----------------------------------------------------
        directJson.checkSpace(s.requestedSize);
        // ----- Assert --------------------------------------------------
        ByteBuffer after = getBuffer(directJson);
        assertEquals(s.expectedCapacity, after.capacity(), "Buffer capacity after checkSpace");
        assertEquals(s.expectedPosition, after.position(), "Buffer position after checkSpace");
        // Verify that previously written bytes are still present when a resize happened
        if (s.expectedCapacity != s.initialCapacity) {
            // prepare for reading from the beginning
            after.flip();
            for (int i = 0; i < s.initialPosition; i++) {
                assertEquals((byte) i, after.get(), "Data at index " + i + " must be preserved after resize");
            }
        }
    }

    /* --------------------------------------------------------------
     *  Test for negative size (no resize expected)
     * -------------------------------------------------------------- */
    @Test
    void checkSpace_negativeSize_noResize() throws Exception {
        // Arrange: buffer with capacity 12, position 5
        ByteBuffer buf = ByteBuffer.allocateDirect(12);
        for (int i = 0; i < 5; i++) {
            buf.put((byte) i);
        }
        setBuffer(directJson, buf);
        // Act
        directJson.checkSpace(-3);
        // Assert: unchanged capacity & position
        ByteBuffer after = getBuffer(directJson);
        assertEquals(12, after.capacity(), "Capacity must stay unchanged for negative size");
        assertEquals(5, after.position(), "Position must stay unchanged for negative size");
    }

    /* --------------------------------------------------------------
     *  Test for null internal buffer (should throw NPE)
     * -------------------------------------------------------------- */
    @Test
    void checkSpace_nullBuffer_throwsNPE() throws Exception {
        // Arrange: force the internal buffer to null
        setBuffer(directJson, null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> directJson.checkSpace(5), "Calling checkSpace when buffer is null must throw NullPointerException");
    }
}
