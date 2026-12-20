package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.ReadOnlyBufferException;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeEntrySep_Test {

    private DirectJson directJson;

    // cached reflective access to the private field
    private static Field bufferField;

    @BeforeAll
    static void setupBeforeAll() throws NoSuchFieldException {
        // Obtain the private 'buffer' field once for the whole test class.
        bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh DirectJson instance for every test.
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the test tidy.
        directJson = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Reset the accessibility flag (good practice when using reflection).
        if (bufferField != null) {
            bufferField.setAccessible(false);
        }
    }

    /**
     * Verifies that {@code writeEntrySep()} writes the ':' byte at the index
     * {@code buffer.position() - 1}.
     *
     * The test prepares a direct {@link ByteBuffer} with a known state,
     * injects it into the {@link DirectJson} instance via reflection,
     * invokes {@code writeEntrySep()}, and then checks the resulting byte.
     */
    @Test
    void writeEntrySep_placesColonAtPreviousPosition() throws Exception {
        // --- GIVEN ------------------------------------------------------------
        // Prepare a direct buffer of size 10, fill first 5 bytes with dummy data.
        ByteBuffer testBuffer = ByteBuffer.allocateDirect(10);
        // 5 bytes
        byte[] dummy = "ABCDE".getBytes(StandardCharsets.US_ASCII);
        testBuffer.put(dummy);
        // Position is now 5 (right after the dummy data)
        assertEquals(5, testBuffer.position());
        // Inject the prepared buffer into the DirectJson instance.
        bufferField.set(directJson, testBuffer);
        // --- WHEN -------------------------------------------------------------
        directJson.writeEntrySep();
        // --- THEN -------------------------------------------------------------
        // The byte at index 4 (position - 1) must now be ':' (ASCII 58).
        // Retrieve the buffer again (same instance) and read the byte.
        ByteBuffer after = (ByteBuffer) bufferField.get(directJson);
        // Position should be unchanged.
        assertEquals(5, after.position());
        // Read the byte at index 4 without altering the buffer's position.
        byte actual = after.get(4);
        assertEquals((byte) ':', actual, "writeEntrySep should write ':' at position-1");
    }

    /**
     * Edge‑case test: when the buffer position is 0, calling {@code writeEntrySep()}
     * should throw an {@link IndexOutOfBoundsException} because the target index
     * would be -1.
     */
    @Test
    void writeEntrySep_withZeroPosition_throwsException() throws Exception {
        // --- GIVEN ------------------------------------------------------------
        ByteBuffer emptyBuffer = ByteBuffer.allocateDirect(10);
        // Position is 0 by default.
        bufferField.set(directJson, emptyBuffer);
        // --- WHEN & THEN ------------------------------------------------------
        assertThrows(IndexOutOfBoundsException.class, () -> directJson.writeEntrySep(), "Calling writeEntrySep with position 0 should throw IndexOutOfBoundsException");
    }

    /**
     * When the buffer position equals its limit, the method should replace the
     * last byte (index limit‑1) with ':'.
     */
    @Test
    void writeEntrySep_atLimit_replacesLastByte() throws Exception {
        // --- GIVEN ------------------------------------------------------------
        ByteBuffer buf = ByteBuffer.allocateDirect(4);
        // Fill with ASCII '1','2','3','4' (0x31..0x34)
        buf.put(new byte[] { 0x31, 0x32, 0x33, 0x34 });
        // position == limit
        assertEquals(4, buf.position());
        bufferField.set(directJson, buf);
        // --- WHEN -------------------------------------------------------------
        directJson.writeEntrySep();
        // --- THEN -------------------------------------------------------------
        ByteBuffer after = (ByteBuffer) bufferField.get(directJson);
        assertEquals(4, after.position(), "Position must remain unchanged");
        // Verify only the last byte changed.
        assertEquals((byte) ':', after.get(3), "Last byte should be ':'");
        assertEquals((byte) 0x31, after.get(0));
        assertEquals((byte) 0x32, after.get(1));
        assertEquals((byte) 0x33, after.get(2));
    }

    /**
     * If the internal buffer reference is {@code null}, invoking the method
     * must raise a {@link NullPointerException}.
     */
    @Test
    void writeEntrySep_nullBuffer_throwsNPE() throws Exception {
        // --- GIVEN ------------------------------------------------------------
        bufferField.set(directJson, null);
        // --- WHEN & THEN ------------------------------------------------------
        assertThrows(NullPointerException.class, () -> directJson.writeEntrySep(), "Null buffer should cause NullPointerException");
    }

    /**
     * A read‑only {@link ByteBuffer} should cause a {@link ReadOnlyBufferException}
     * when the method attempts to write.
     */
    @Test
    void writeEntrySep_readOnlyBuffer_throwsReadOnlyBufferException() throws Exception {
        // --- GIVEN ------------------------------------------------------------
        ByteBuffer readOnly = ByteBuffer.allocate(5).asReadOnlyBuffer();
        // Set position to 3 so the target index will be 2.
        readOnly.position(3);
        bufferField.set(directJson, readOnly);
        // --- WHEN & THEN ------------------------------------------------------
        assertThrows(ReadOnlyBufferException.class, () -> directJson.writeEntrySep(), "Attempting to write into a read‑only buffer must throw ReadOnlyBufferException");
    }

    /**
     * Single‑element buffer where position = 1. The sole byte (index 0) must be
     * replaced with ':' without any exception.
     */
    @Test
    void writeEntrySep_singleElementBuffer_replacesByte() throws Exception {
        // --- GIVEN ------------------------------------------------------------
        ByteBuffer buf = ByteBuffer.allocateDirect(1);
        // position now 1 (limit)
        buf.put((byte) 0x00);
        assertEquals(1, buf.position());
        bufferField.set(directJson, buf);
        // --- WHEN -------------------------------------------------------------
        directJson.writeEntrySep();
        // --- THEN -------------------------------------------------------------
        ByteBuffer after = (ByteBuffer) bufferField.get(directJson);
        assertEquals(1, after.position(), "Position must stay at 1");
        assertEquals((byte) ':', after.get(0), "The only byte should be ':'");
    }
}
