package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.ReadOnlyBufferException;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeEntrySep_Test {

    private DirectJson directJson;

    // a buffer we control via reflection
    private ByteBuffer testBuffer;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        directJson = new DirectJson();
        // Allocate a direct buffer with enough capacity for the tests.
        testBuffer = ByteBuffer.allocateDirect(16);
        // Fill the buffer with a known pattern (0x00) – the actual value does not matter.
        for (int i = 0; i < testBuffer.capacity(); i++) {
            testBuffer.put(i, (byte) 0x00);
        }
        // Inject the prepared buffer into the DirectJson instance.
        injectBuffer(directJson, testBuffer);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; no external resources to release.
        directJson = null;
        testBuffer = null;
    }

    /**
     * Reflectively inject a {@link ByteBuffer} into {@link DirectJson}.
     * This allows us to set the buffer's content and position without
     * accessing any private members directly in the production code.
     */
    private static void injectBuffer(DirectJson target, ByteBuffer buffer) throws Exception {
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(target, buffer);
    }

    /**
     * Verifies that {@code writeEntrySep()} writes the entry separator (':')
     * at the byte immediately before the current buffer position.
     */
    @Test
    void writeEntrySep_ReplacesPreviousByteWithColon() throws Exception {
        // Arrange: set the buffer position to 5 (so index 4 will be overwritten)
        testBuffer.position(5);
        // Put a distinct value at index 4 so we can see the change.
        testBuffer.put(4, (byte) 0x7F);
        // Act
        directJson.writeEntrySep();
        // Assert: the byte at index 4 must now be ':' (ASCII 58)
        // same as DirectJson.ENTRY_SEP
        byte expected = ':';
        byte actual = testBuffer.get(4);
        assertEquals(expected, actual, "writeEntrySep should place ':' at position-1");
    }

    /**
     * When the buffer position is at the start (0), {@code writeEntrySep()}
     * attempts to write at index -1 and therefore throws {@link IndexOutOfBoundsException}.
     */
    @Test
    void writeEntrySep_ThrowsWhenPositionIsZero() throws Exception {
        // Arrange: ensure position is 0 (default after allocation)
        testBuffer.position(0);
        // Act & Assert
        assertThrows(IndexOutOfBoundsException.class, () -> directJson.writeEntrySep(), "writeEntrySep should throw IndexOutOfBoundsException when position is 0");
    }

    /**
     * If the internal buffer reference is {@code null}, any attempt to write should
     * result in a {@link NullPointerException}.
     */
    @Test
    void testWriteEntrySep_NullBuffer() throws Exception {
        // Arrange: inject a null buffer into the DirectJson instance.
        injectBuffer(directJson, null);
        // Set a non‑zero position to avoid the IndexOutOfBoundsException path.
        // (The NPE should be thrown before the position is consulted.)
        // No need to touch the buffer because it is null.
        // Act & Assert
        assertThrows(NullPointerException.class, () -> directJson.writeEntrySep(), "writeEntrySep should throw NullPointerException when buffer is null");
    }

    /**
     * When the buffer's position is beyond its limit, the calculated index
     * (position‑1) is outside the writable range, causing {@link IndexOutOfBoundsException}.
     */
//     @Test
//     void testWriteEntrySep_PositionBeyondLimit() throws Exception {
//         // Create a real direct buffer with a small capacity.
//         ByteBuffer realBuf = ByteBuffer.allocateDirect(8);
//         // Set limit to a known value.
//         realBuf.limit(5);
//         // Use reflection to set the protected 'position' field (declared in Buffer) to 6 (> limit).
//         Field posField = Buffer.class.getDeclaredField("position");
//         posField.setAccessible(true);
//         // position = 6, limit = 5
//         posField.setInt(realBuf, 6);
//         // Inject the malformed buffer.
//         injectBuffer(directJson, realBuf);
//         // Act & Assert: writeEntrySep should now throw IndexOutOfBoundsException.
//         assertThrows(IndexOutOfBoundsException.class, () -> directJson.writeEntrySep(), "writeEntrySep should throw IndexOutOfBoundsException when position-1 >= limit");
//     }

    /**
     * A read‑only {@link ByteBuffer} does not allow {@code put} operations.
     * Attempting to write the entry separator should therefore throw
     * {@link ReadOnlyBufferException}.
     */
    @Test
    void testWriteEntrySep_ReadOnlyBuffer() throws Exception {
        // Arrange: create a read‑only view of a buffer.
        ByteBuffer readOnly = ByteBuffer.allocateDirect(16).asReadOnlyBuffer();
        // Position must be >0 to avoid the zero‑position case.
        readOnly.position(3);
        // Inject the read‑only buffer.
        injectBuffer(directJson, readOnly);
        // Act & Assert
        assertThrows(ReadOnlyBufferException.class, () -> directJson.writeEntrySep(), "writeEntrySep should throw ReadOnlyBufferException when buffer is read‑only");
    }
}