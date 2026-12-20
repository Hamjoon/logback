package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.ReadOnlyBufferException;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DirectJson_openObject_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN – a fresh DirectJson instance for each test.
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required; the DirectJson instance will be eligible for GC
        directJson = null;
    }

    /**
     * Helper that injects a {@link ByteBuffer} into the private {@code buffer} field.
     */
    private static void setInternalBuffer(DirectJson instance, ByteBuffer buffer) {
        try {
            Field f = DirectJson.class.getDeclaredField("buffer");
            f.setAccessible(true);
            f.set(instance, buffer);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper that reads the underlying byte array from the buffer (without altering its state).
     */
    private static byte[] snapshotBuffer(DirectJson instance) {
        try {
            Field f = DirectJson.class.getDeclaredField("buffer");
            f.setAccessible(true);
            ByteBuffer buf = (ByteBuffer) f.get(instance);
            if (buf == null) {
                return null;
            }
            // Duplicate to avoid affecting the original position/limit.
            ByteBuffer dup = buf.duplicate();
            // limit = position, position = 0
            dup.flip();
            byte[] data = new byte[dup.remaining()];
            dup.get(data);
            return data;
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void openObject_writesOpeningBrace() {
        // WHEN – the method under test is invoked
        directJson.openObject();
        // THEN – the buffer should contain a single opening brace character
        byte[] result = directJson.flush();
        assertNotNull(result, "flush() should not return null");
        assertEquals(1, result.length, "Exactly one byte should have been written");
        assertEquals('{', (char) result[0], "The written byte should be the opening brace '{'");
    }

    @Test
    void openObject_writesOpeningBrace_whenBufferHasSpace() {
        // GIVEN a buffer with capacity 10 (all space free)
        ByteBuffer buf = ByteBuffer.allocate(10);
        setInternalBuffer(directJson, buf);
        // WHEN
        directJson.openObject();
        // THEN
        assertEquals(1, buf.position(), "Buffer position should advance by one");
        byte[] data = snapshotBuffer(directJson);
        assertNotNull(data);
        assertEquals(1, data.length);
        assertEquals('{', (char) data[0], "First byte must be the opening brace");
    }

    @Test
    void openObject_writesTwoBraces_onTwoConsecutiveCalls() {
        ByteBuffer buf = ByteBuffer.allocate(10);
        setInternalBuffer(directJson, buf);
        // WHEN
        directJson.openObject();
        directJson.openObject();
        // THEN
        assertEquals(2, buf.position(), "Position should be 2 after two writes");
        byte[] data = snapshotBuffer(directJson);
        assertEquals(2, data.length);
        assertEquals('{', (char) data[0]);
        assertEquals('{', (char) data[1]);
    }

    @Test
    void openObject_fillsBufferWhenExactlyOneByteRemaining() {
        // GIVEN a buffer where position == limit-1 (one byte free)
        ByteBuffer buf = ByteBuffer.allocate(5);
        // Fill first four bytes with dummy data
        for (int i = 0; i < 4; i++) {
            buf.put((byte) 'x');
        }
        setInternalBuffer(directJson, buf);
        // WHEN
        directJson.openObject();
        // THEN
        assertEquals(5, buf.position(), "Position should equal capacity after the write");
        byte[] data = snapshotBuffer(directJson);
        assertEquals(5, data.length);
        assertEquals('{', (char) data[4], "Last byte must be the opening brace");
    }

    @Test
    void openObject_throws_BufferOverflowException_whenNoSpaceLeft() {
        // GIVEN a full buffer (position == limit)
        ByteBuffer buf = ByteBuffer.allocate(1);
        // fill it
        buf.put((byte) 'a');
        setInternalBuffer(directJson, buf);
        // WHEN / THEN
        assertThrows(BufferOverflowException.class, () -> directJson.openObject(), "Calling openObject on a full buffer must throw BufferOverflowException");
    }

    @Test
    void openObject_appendsAfterWriteStringValue() {
        // GIVEN a buffer and a prior string value write
        ByteBuffer buf = ByteBuffer.allocate(20);
        setInternalBuffer(directJson, buf);
        // Simulate a prior write using the public API (writeStringValue)
        // expected to write something like "key":"value"
        directJson.writeStringValue("key", "value");
        // WHEN
        directJson.openObject();
        // THEN
        byte[] data = snapshotBuffer(directJson);
        assertNotNull(data);
        // The exact JSON representation is not important; we only verify that a '{' appears
        // after the previously written bytes.
        assertTrue(data[data.length - 1] == '{', "The last byte after writeStringValue + openObject must be the opening brace");
    }

    @Test
    void openObject_sequenceWithOpenArray_andOpenObject() {
        // GIVEN a fresh buffer
        ByteBuffer buf = ByteBuffer.allocate(10);
        setInternalBuffer(directJson, buf);
        // WHEN performing a sequence: openObject, openArray, openObject
        // writes '{'
        directJson.openObject();
        // writes '[' (implementation assumed)
        directJson.openArray();
        // writes '{'
        directJson.openObject();
        // THEN verify exact byte order
        byte[] data = snapshotBuffer(directJson);
        assertEquals(3, data.length);
        assertEquals('{', (char) data[0], "First byte should be '{'");
        assertEquals('[', (char) data[1], "Second byte should be '['");
        assertEquals('{', (char) data[2], "Third byte should be '{'");
        assertEquals(3, buf.position(), "Position should reflect three bytes written");
    }

    @Test
    void openObject_fillsBufferAndThenThrows_OnSubsequentCall() {
        // GIVEN a tiny buffer of capacity 3
        ByteBuffer buf = ByteBuffer.allocate(3);
        setInternalBuffer(directJson, buf);
        // WHEN: fill it completely
        for (int i = 0; i < 3; i++) {
            directJson.openObject();
        }
        // THEN: buffer is full
        assertEquals(3, buf.position());
        // AND: next call throws BufferOverflowException
        assertThrows(BufferOverflowException.class, () -> directJson.openObject(), "After the buffer is full, the next openObject must throw BufferOverflowException");
    }

    @Test
    void openObject_throws_ReadOnlyBufferException_whenBufferIsReadOnly() {
        // GIVEN a read‑only buffer
        ByteBuffer readOnly = ByteBuffer.allocate(5).asReadOnlyBuffer();
        setInternalBuffer(directJson, readOnly);
        // WHEN / THEN
        assertThrows(ReadOnlyBufferException.class, () -> directJson.openObject(), "Attempting to write to a read‑only buffer must raise ReadOnlyBufferException");
    }

    @Test
    void openObject_throws_NullPointerException_whenBufferIsNull() throws Exception {
        // GIVEN the internal buffer set to null via reflection
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        f.set(directJson, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> directJson.openObject(), "Calling openObject with a null internal buffer must throw NullPointerException");
    }

    @ParameterizedTest
    @ValueSource(ints = { 1, 2, 5, 10 })
    void openObject_multipleCalls_upToGivenCount(int count) {
        // GIVEN a buffer large enough for the requested count
        ByteBuffer buf = ByteBuffer.allocate(count + 5);
        setInternalBuffer(directJson, buf);
        // WHEN
        for (int i = 0; i < count; i++) {
            directJson.openObject();
        }
        // THEN
        assertEquals(count, buf.position(), "Position should equal the number of calls");
        byte[] data = snapshotBuffer(directJson);
        assertEquals(count, data.length);
        for (byte b : data) {
            assertEquals('{', (char) b, "All written bytes must be '{'");
        }
    }
}