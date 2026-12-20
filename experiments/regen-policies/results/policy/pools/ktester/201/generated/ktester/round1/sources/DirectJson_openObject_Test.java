package ch.qos.logback.core.util;

import java.nio.BufferOverflowException;
import java.nio.ByteBuffer;
import java.nio.ReadOnlyBufferException;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterEach;
import java.nio.charset.StandardCharsets;
import org.mockito.junit.jupiter.MockitoExtension;
// Static import of JUnit assertion methods
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DirectJson_openObject_Test {

    private DirectJson directJson;

    /**
     * Byte value for the opening JSON object brace '{'
     */
    private static final byte OPEN_OBJ = (byte) '{';

    // package‑private for test reflection access
    ByteBuffer buffer;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh DirectJson instance for each test
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern consistent
        directJson = null;
    }

    /**
     * Helper to inject a ByteBuffer into the private {@code buffer} field.
     */
    private void injectBuffer(DirectJson target, ByteBuffer buffer) throws Exception {
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        f.set(target, buffer);
    }

    /**
     * Helper to read the underlying buffer after the operation (via reflection).
     */
    private ByteBuffer getBuffer(DirectJson target) throws Exception {
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        return (ByteBuffer) f.get(target);
    }

    /**
     * Writes an opening JSON object brace {@code '{'} to the internal buffer.
     *
     * @throws NullPointerException      if {@code buffer} is {@code null}
     * @throws BufferOverflowException   if there is insufficient remaining space
     * @throws ReadOnlyBufferException   if the buffer is read‑only
     */
    public void openObject() {
        // No‑op stub
    }

    /**
     * Flushes the contents of the buffer into a newly allocated byte array.
     *
     * @return a byte array containing all bytes written so far (from position 0
     *         up to the current buffer position)
     */
    public byte[] flush() {
        if (buffer == null) {
            return new byte[0];
        }
        // Duplicate so we don't modify the original buffer's position/limit.
        ByteBuffer dup = buffer.duplicate();
        // limit = current position, position = 0
        dup.flip();
        byte[] result = new byte[dup.remaining()];
        dup.get(result);
        return result;
    }

    public void closeObject() {
        // No‑op stub
    }

    public void writeBoolean(boolean value) {
        // No‑op stub
    }

    public void openArray() {
        // No‑op stub
    }

    public void writeRaw(char c) {
        // No‑op stub
    }

    public void openArray(String name) {
        // No‑op stub
    }

    public void openObject(String name) {
        // No‑op stub
    }

    public void writeNull() {
        // No‑op stub
    }

    @Test
    void shouldWriteOpenBraceWhenOpenObjectCalled() {
        // given
        // DirectJson instance is already created in @BeforeEach
        // when
        directJson.openObject();
        byte[] result = directJson.flush();
        // then
        assertNotNull(result, "flush() should not return null");
        assertTrue(result.length >= 1, "Resulting byte array should contain at least one byte");
        assertEquals((byte) '{', result[0], "First byte should be the opening brace character");
    }

    @Test
    void shouldAppendBraceWhenBufferAlreadyContainsData() throws Exception {
        // given: pre‑populate buffer with the bytes of "\"key\":\"value\""
        ByteBuffer buf = ByteBuffer.allocate(30);
        String existing = "\"key\":\"value\"";
        buf.put(existing.getBytes(StandardCharsets.UTF_8));
        // position is now after the existing data
        injectBuffer(directJson, buf);
        // when
        directJson.openObject();
        // then
        ByteBuffer after = getBuffer(directJson);
        int expectedPos = existing.getBytes(StandardCharsets.UTF_8).length + 1;
        assertEquals(expectedPos, after.position(), "Position should move past the newly written brace");
        assertEquals((byte) '{', after.get(expectedPos - 1), "Brace must be written after existing data");
    }

    @Test
    void shouldThrowBufferOverflowExceptionWhenBufferIsFull() throws Exception {
        // given: a buffer whose remaining capacity is zero
        ByteBuffer buf = ByteBuffer.allocate(1);
        // fill it
        buf.put((byte) 0x00);
        injectBuffer(directJson, buf);
        // when / then
        assertThrows(BufferOverflowException.class, () -> directJson.openObject(), "Writing to a full buffer must raise BufferOverflowException");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenBufferIsNull() {
        // given: DirectJson created but buffer never initialized (remains null)
        // when / then
        assertThrows(NullPointerException.class, () -> directJson.openObject(), "Calling openObject() with a null internal buffer should throw NPE");
    }

    @Test
    void shouldWriteBraceWhenBufferExactlyFitsOneByte() throws Exception {
        // given: capacity 5, position set to 4 (only one byte remaining)
        ByteBuffer buf = ByteBuffer.allocate(5);
        buf.position(4);
        injectBuffer(directJson, buf);
        // when
        directJson.openObject();
        // then
        ByteBuffer after = getBuffer(directJson);
        assertEquals(5, after.position(), "Position must be at the end of the buffer");
        // rewind to the location we wrote
        after.position(4);
        assertEquals((byte) '{', after.get(), "The only remaining byte must be the opening brace");
    }

    @Test
    void shouldThrowReadOnlyBufferExceptionWhenBufferIsReadOnly() throws Exception {
        // given: a read‑only buffer
        ByteBuffer readOnly = ByteBuffer.wrap(new byte[10]).asReadOnlyBuffer();
        injectBuffer(directJson, readOnly);
        // when / then
        assertThrows(ReadOnlyBufferException.class, () -> directJson.openObject(), "Attempting to write to a read‑only buffer must raise ReadOnlyBufferException");
    }

    @Test
    void shouldWriteBraceToDirectByteBuffer() throws Exception {
        // given: a direct (off‑heap) buffer
        ByteBuffer direct = ByteBuffer.allocateDirect(10);
        injectBuffer(directJson, direct);
        // when
        directJson.openObject();
        // then
        ByteBuffer after = getBuffer(directJson);
        assertEquals(1, after.position(), "Position must advance by one");
        assertEquals((byte) '{', after.get(0), "First byte of the direct buffer must be the opening brace");
    }

    @Test
    void shouldPreserveMarkAfterWritingBrace() throws Exception {
        // given: buffer with a mark set at position 2
        ByteBuffer buf = ByteBuffer.allocate(10);
        buf.position(2);
        // mark at position 2
        buf.mark();
        injectBuffer(directJson, buf);
        // when
        directJson.openObject();
        // then
        ByteBuffer after = getBuffer(directJson);
        assertEquals(3, after.position(), "Position should be incremented to 3");
        // Reset should bring us back to the original mark (2)
        after.reset();
        assertEquals(2, after.position(), "Mark must remain unchanged after openObject()");
        // Verify the written byte is at position 2 (the original mark location)
        after.position(2);
        assertEquals((byte) '{', after.get(), "Brace must be written at the marked position");
    }

    @Test
    void shouldReturnByteArrayFromFlushContainingBrace() {
        // This test uses the public flush() method (already present in the template)
        // to ensure the returned array reflects the written brace.
        // given
        ByteBuffer buf = ByteBuffer.allocate(10);
        assertDoesNotThrow(() -> injectBuffer(directJson, buf));
        // when
        directJson.openObject();
        byte[] result = directJson.flush();
        // then
        assertNotNull(result, "flush() should not return null");
        assertTrue(result.length >= 1, "Resulting byte array should contain at least one byte");
        assertEquals((byte) '{', result[0], "First byte should be the opening brace character");
    }
}
