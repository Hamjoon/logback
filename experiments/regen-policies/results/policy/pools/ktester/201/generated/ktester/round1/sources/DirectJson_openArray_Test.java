package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.ReadOnlyBufferException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DirectJson_openArray_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        directJson = null;
    }

    /**
     * Injects the supplied {@link ByteBuffer} into the {@code DirectJson}
     * instance using reflection.
     */
    private void setInternalBuffer(ByteBuffer buf) {
        try {
            Field bufferField = DirectJson.class.getDeclaredField("buffer");
            bufferField.setAccessible(true);
            bufferField.set(directJson, buf);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to set internal buffer via reflection", e);
        }
    }

    /**
     * Retrieves the current internal {@link ByteBuffer} from the
     * {@code DirectJson} instance.
     */
    private ByteBuffer getInternalBuffer() {
        try {
            Field bufferField = DirectJson.class.getDeclaredField("buffer");
            bufferField.setAccessible(true);
            return (ByteBuffer) bufferField.get(directJson);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to get internal buffer via reflection", e);
            // unreachable
            return null;
        }
    }

    @Test
    void openArray_writesOpeningBracket() {
        // given
        // (directJson already instantiated in @BeforeEach)
        // when
        directJson.openArray();
        byte[] output = directJson.flush();
        // then
        assertNotNull(output, "flush() should not return null");
        assertTrue(output.length > 0, "Output should contain at least one byte");
        assertEquals('[', (char) output[0], "The first byte written by openArray() should be the '[' character");
    }

    @Test
    @DisplayName("openArray – normal operation: writes '[' and advances position")
    void openArray_normalOperation() {
        // given: a writable buffer with ample space
        ByteBuffer buf = ByteBuffer.allocate(10);
        setInternalBuffer(buf);
        // when
        directJson.openArray();
        // then
        ByteBuffer after = getInternalBuffer();
        assertEquals(1, after.position(), "Buffer position should advance by 1 after writing '['");
        assertEquals((byte) '[', after.get(0), "The first byte written should be the ASCII '[' (91)");
    }

    @Test
    @DisplayName("openArray – exact fit: writes '[' when remaining capacity is exactly 1")
    void openArray_exactFit() {
        // given: a buffer whose remaining space is exactly one byte
        ByteBuffer buf = ByteBuffer.allocate(1);
        setInternalBuffer(buf);
        // when
        directJson.openArray();
        // then
        ByteBuffer after = getInternalBuffer();
        assertEquals(1, after.position(), "Position should be 1 (equals limit) after writing with exact fit");
        assertEquals((byte) '[', after.get(0), "Byte '[' should be written at position 0");
    }

    @Test
    @DisplayName("openArray – multiple sequential calls: three '[' bytes are written")
    void openArray_multipleSequentialCalls() {
        // given: a buffer with capacity for three bytes
        ByteBuffer buf = ByteBuffer.allocate(3);
        setInternalBuffer(buf);
        // when: call openArray three times
        directJson.openArray();
        directJson.openArray();
        directJson.openArray();
        // then
        ByteBuffer after = getInternalBuffer();
        assertEquals(3, after.position(), "Buffer position should be 3 after three writes");
        for (int i = 0; i < 3; i++) {
            assertEquals((byte) '[', after.get(i), "Byte at position " + i + " should be '['");
        }
    }

    @Test
    @DisplayName("openArray – buffer overflow: throws BufferOverflowException")
    void openArray_bufferOverflow() {
        // given: a buffer that is already full (position == limit)
        ByteBuffer buf = ByteBuffer.allocate(1);
        // fill the buffer
        buf.position(1);
        setInternalBuffer(buf);
        // when / then
        assertThrows(BufferOverflowException.class, () -> directJson.openArray(), "Calling openArray on a full buffer should throw BufferOverflowException");
    }

    @Test
    @DisplayName("openArray – null buffer: throws NullPointerException")
    void openArray_nullBuffer() {
        // given: internal buffer set to null
        setInternalBuffer(null);
        // when / then
        assertThrows(NullPointerException.class, () -> directJson.openArray(), "Calling openArray when internal buffer is null should throw NullPointerException");
    }

    @Test
    @DisplayName("openArray – read‑only buffer: throws ReadOnlyBufferException")
    void openArray_readOnlyBuffer() {
        // given: a read‑only ByteBuffer
        ByteBuffer readOnly = ByteBuffer.allocate(5).asReadOnlyBuffer();
        setInternalBuffer(readOnly);
        // when / then
        assertThrows(ReadOnlyBufferException.class, () -> directJson.openArray(), "Calling openArray on a read‑only buffer should throw ReadOnlyBufferException");
    }
}