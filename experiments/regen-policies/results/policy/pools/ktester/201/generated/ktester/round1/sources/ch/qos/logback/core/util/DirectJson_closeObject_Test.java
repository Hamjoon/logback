package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.nio.ReadOnlyBufferException;
import java.nio.BufferOverflowException;

@ExtendWith(MockitoExtension.class)
class DirectJson_closeObject_Test {

    /**
     * When the byte preceding the current position is a comma,
     * {@code closeObject()} must replace that comma with a closing brace
     * without increasing the buffer size.
     */
    @Test
    void closeObject_ReplacesCommaWithCloseBrace() {
        // Arrange
        DirectJson directJson = new DirectJson();
        // write "a," into the buffer
        directJson.writeRaw("a,".getBytes(StandardCharsets.UTF_8));
        // Act
        directJson.closeObject();
        // Assert
        byte[] result = directJson.flush();
        // The buffer should contain exactly two bytes: 'a' and '}'
        assertEquals(2, result.length, "Buffer length should stay the same after replacing a comma");
        assertEquals((byte) 'a', result[0], "First byte should remain unchanged");
        assertEquals((byte) '}', result[1], "Comma should be replaced by a closing brace");
    }

    /**
     * When the byte preceding the current position is **not** a comma,
     * {@code closeObject()} must append a closing brace, increasing the buffer size by one.
     */
    @Test
    void closeObject_AppendsCloseBraceWhenNoComma() {
        // Arrange
        DirectJson directJson = new DirectJson();
        // write only "a" into the buffer
        directJson.writeRaw("a".getBytes(StandardCharsets.UTF_8));
        // Act
        directJson.closeObject();
        // Assert
        byte[] result = directJson.flush();
        // The buffer should now contain two bytes: 'a' and '}'
        assertEquals(2, result.length, "Buffer length should increase by one when no comma is present");
        assertEquals((byte) 'a', result[0], "First byte should remain unchanged");
        assertEquals((byte) '}', result[1], "A closing brace should be appended");
    }

    /**
     * Buffer contains an opening brace '{' followed by a comma ','.
     * The method must replace the trailing comma with a closing brace.
     */
    @Test
    void closeObject_ReplacesTrailingCommaAfterOpeningBrace() {
        // Arrange
        DirectJson directJson = new DirectJson();
        // position = 2
        directJson.writeRaw("{,".getBytes(StandardCharsets.UTF_8));
        // Act
        directJson.closeObject();
        // Assert
        byte[] result = directJson.flush();
        assertEquals(2, result.length, "Buffer size must stay unchanged");
        assertEquals((byte) '{', result[0], "Opening brace must stay unchanged");
        assertEquals((byte) '}', result[1], "Trailing comma must be replaced by a closing brace");
    }

    /**
     * Buffer contains only an opening brace '{'.
     * The method must append a closing brace, growing the buffer.
     */
    @Test
    void closeObject_AppendsCloseBraceAfterOpeningBrace() {
        // Arrange
        DirectJson directJson = new DirectJson();
        // position = 1
        directJson.writeRaw("{".getBytes(StandardCharsets.UTF_8));
        // Act
        directJson.closeObject();
        // Assert
        byte[] result = directJson.flush();
        assertEquals(2, result.length, "Buffer size must increase by one");
        assertEquals((byte) '{', result[0], "Opening brace must stay unchanged");
        assertEquals((byte) '}', result[1], "Closing brace must be appended");
    }

    /**
     * Calling {@code closeObject()} on an empty buffer (position == 0)
     * should throw {@link IndexOutOfBoundsException} because the method
     * tries to read at index -1.
     */
    @Test
    void closeObject_ThrowsIndexOutOfBoundsWhenBufferEmpty() {
        // buffer is empty, position == 0
        DirectJson directJson = new DirectJson();
        assertThrows(IndexOutOfBoundsException.class, directJson::closeObject, "Expected IndexOutOfBoundsException when buffer position is 0");
    }

    /**
     * If the internal {@code buffer} field is {@code null}, invoking
     * {@code closeObject()} must result in a {@link NullPointerException}
     * (the method dereferences the field without a null‑check).
     */
    @Test
    void closeObject_ThrowsNullPointerWhenBufferIsNull() throws Exception {
        DirectJson directJson = new DirectJson();
        // Use reflection to set the private field to null
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, null);
        assertThrows(NullPointerException.class, directJson::closeObject, "Expected NullPointerException when internal buffer is null");
    }

    /**
     * When the underlying {@link ByteBuffer} is already at its capacity
     * (position == limit) and there is no trailing comma, {@code closeObject()}
     * tries to {@code put(CLOSE_OBJ)} which must throw {@link BufferOverflowException}.
     */
    @Test
    void closeObject_ThrowsBufferOverflowWhenNoSpace() throws Exception {
        DirectJson directJson = new DirectJson();
        // Prepare a full buffer (capacity = 2, already contains '{' and 'a')
        ByteBuffer fullBuffer = ByteBuffer.allocate(2);
        fullBuffer.put((byte) '{');
        fullBuffer.put((byte) 'a');
        // position == limit == 2
        // set limit = position = 2, then position = 0
        fullBuffer.flip();
        // move position to limit (full)
        fullBuffer.position(fullBuffer.limit());
        // Inject the full buffer via reflection
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, fullBuffer);
        // The preceding byte is 'a' (not a comma) – we expect overflow on append
        assertThrows(BufferOverflowException.class, directJson::closeObject, "Expected BufferOverflowException when buffer has no remaining space");
    }

    /**
     * When the underlying {@link ByteBuffer} is a read‑only view,
     * any attempt to write (replace or append) must throw {@link ReadOnlyBufferException}.
     */
    @Test
    void closeObject_ThrowsReadOnlyBufferException() throws Exception {
        DirectJson directJson = new DirectJson();
        // Create a writable buffer, write a single character, then obtain a read‑only view
        ByteBuffer writable = ByteBuffer.allocate(4);
        writable.put((byte) '{');
        // trailing comma to force a replace operation
        writable.put((byte) ',');
        // prepare for reading/writing
        writable.flip();
        ByteBuffer readOnly = writable.asReadOnlyBuffer();
        // Position is at the end of the written data (2)
        readOnly.position(2);
        // Inject the read‑only buffer
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        bufferField.set(directJson, readOnly);
        // Expect ReadOnlyBufferException regardless of whether we replace or append
        assertThrows(ReadOnlyBufferException.class, directJson::closeObject, "Expected ReadOnlyBufferException when buffer is read‑only");
    }
}
