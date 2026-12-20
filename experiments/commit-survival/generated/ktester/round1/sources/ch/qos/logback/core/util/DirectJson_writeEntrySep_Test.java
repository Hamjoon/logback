package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeEntrySep_Test {

    private DirectJson directJson;

    private static final byte ORIGINAL_BYTE = (byte) 'x';

    // DirectJson.ENTRY_SEP
    private static final byte EXPECTED_BYTE = ':';

    @BeforeEach
    void setupBeforeEach() throws Exception {
        directJson = new DirectJson();
        // Prepare a direct ByteBuffer with known content.
        // We'll allocate a small buffer, put some bytes and set the position
        // such that the byte just before the current position can be verified.
        ByteBuffer testBuffer = ByteBuffer.allocateDirect(10);
        // Fill first 5 positions with known values.
        // index 0
        testBuffer.put((byte) 'a');
        // index 1
        testBuffer.put((byte) 'b');
        // index 2
        testBuffer.put((byte) 'c');
        // index 3
        testBuffer.put((byte) 'd');
        // index 4 – this is the byte that should be replaced
        testBuffer.put(ORIGINAL_BYTE);
        // Position is now 5.
        // The buffer is ready for the method under test.
        injectBuffer(directJson, testBuffer);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up; the DirectJson instance will be GC‑ed.
        directJson = null;
    }

    /**
     * Helper that uses reflection to replace the private {@code buffer}
     * field of {@link DirectJson} with a controllable {@link ByteBuffer}.
     */
    private static void injectBuffer(DirectJson target, ByteBuffer buffer) throws Exception {
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(target, buffer);
    }

    /**
     * Supplies a stream of arguments for {@link #writeEntrySep_ParameterizedNormalOperation(byte[], int)}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>a byte array representing the buffer content before the call, and</li>
     *   <li>the buffer position after those bytes have been written.</li>
     * </ul>
     *
     * The test cases mirror the JSON description and add a few extra variations.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideNormalBuffers() {
        return Stream.of(// Example from the JSON spec: bytes [10,20,30,40], position 3 (index 2 will be replaced)
        org.junit.jupiter.params.provider.Arguments.of(new byte[] { 10, 20, 30, 40 }, 3), // Different values, position at the end of the array
        org.junit.jupiter.params.provider.Arguments.of(new byte[] { (byte) 0xAA, (byte) 0xBB, (byte) 0xCC }, 3), // Include the ORIGINAL_BYTE to ensure replacement works on non‑ASCII data
        org.junit.jupiter.params.provider.Arguments.of(new byte[] { 5, 6, ORIGINAL_BYTE, 9, 10 }, 4));
    }

    @Test
    void writeEntrySep_ReplacesPreviousByteWithColon() throws Exception {
        // Pre‑condition: verify the byte before the current position is the original one.
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer bufferBefore = (ByteBuffer) bufferField.get(directJson);
        assertEquals(ORIGINAL_BYTE, bufferBefore.get(bufferBefore.position() - 1), "Setup failure – the byte to be replaced is not as expected.");
        // Act: invoke the method under test.
        directJson.writeEntrySep();
        // Retrieve the buffer again to inspect the result.
        ByteBuffer bufferAfter = (ByteBuffer) bufferField.get(directJson);
        byte actual = bufferAfter.get(bufferAfter.position() - 1);
        assertEquals(EXPECTED_BYTE, actual, "writeEntrySep should replace the byte preceding the current position with ':'");
    }

    /**
     * Parameterized test that runs the normal‑operation scenario with several
     * different buffer contents and positions.
     *
     * @param initialBytes the bytes to pre‑populate the buffer with
     * @param position     the buffer position after the pre‑population
     */
    @ParameterizedTest(name = "[{index}] position={1}, bytes={0}")
    @MethodSource("provideNormalBuffers")
    void writeEntrySep_ParameterizedNormalOperation(byte[] initialBytes, int position) throws Exception {
        // Arrange ------------------------------------------------------------
        ByteBuffer buffer = ByteBuffer.allocateDirect(initialBytes.length + 5);
        // Fill the buffer with the supplied bytes.
        for (byte b : initialBytes) {
            buffer.put(b);
        }
        // Ensure the buffer's position matches the test case.
        buffer.position(position);
        // Keep a copy of the original state for later comparison.
        byte[] snapshot = new byte[buffer.capacity()];
        for (int i = 0; i < buffer.capacity(); i++) {
            snapshot[i] = buffer.get(i);
        }
        injectBuffer(directJson, buffer);
        // Act ---------------------------------------------------------------
        directJson.writeEntrySep();
        // Assert ------------------------------------------------------------
        // The byte at (position-1) must be ':'.
        assertEquals(EXPECTED_BYTE, buffer.get(position - 1), "Byte at position-1 should be replaced with ':'");
        // All other bytes must stay unchanged.
        for (int i = 0; i < buffer.capacity(); i++) {
            // already checked
            if (i == position - 1)
                continue;
            assertEquals(snapshot[i], buffer.get(i), "Byte at index " + i + " should remain unchanged");
        }
    }

    /**
     * Verifies that calling {@code writeEntrySep()} when the buffer position is zero
     * results in an {@link IndexOutOfBoundsException}.
     */
    @Test
    void writeEntrySep_PositionZero_ThrowsIndexOutOfBoundsException() throws Exception {
        // Arrange: create a fresh DirectJson with an empty buffer positioned at 0.
        DirectJson json = new DirectJson();
        // capacity is irrelevant
        ByteBuffer emptyBuffer = ByteBuffer.allocateDirect(5);
        // Position is already 0; no need to put any data.
        injectBuffer(json, emptyBuffer);
        // Act & Assert
        assertThrows(IndexOutOfBoundsException.class, json::writeEntrySep, "When buffer position is 0, writeEntrySep should attempt to write at index -1 and throw IndexOutOfBoundsException");
    }
}
