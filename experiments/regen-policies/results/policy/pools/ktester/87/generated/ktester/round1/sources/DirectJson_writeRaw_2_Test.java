package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.nio.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DirectJson_writeRaw_2_Test {

    private DirectJson directJson;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh DirectJson instance for each test.
        directJson = new DirectJson();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern consistent.
        directJson = null;
    }

    /* -------------------------------------------------------------
     * Helper to inject a ByteBuffer into DirectJson via reflection.
     * ------------------------------------------------------------- */
    private void injectBuffer(ByteBuffer buffer) {
        try {
            Field f = DirectJson.class.getDeclaredField("buffer");
            f.setAccessible(true);
            f.set(directJson, buffer);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to inject buffer", e);
        }
    }

    /* -------------------------------------------------------------
     * Parameterised tests for the normal (non‑exceptional) scenarios.
     * ------------------------------------------------------------- */
    private static Stream<Arguments> normalWriteProvider() {
        return Stream.of(// simple "hello"
        Arguments.of(new byte[] { 72, 101, 108, 108, 111 }, new byte[] { 72, 101, 108, 108, 111 }, "Writes a normal non‑empty byte array."), // empty array
        Arguments.of(new byte[0], new byte[0], "Writes an empty array – should be a no‑op."), // single zero byte
        Arguments.of(new byte[] { 0 }, new byte[] { 0 }, "Writes a minimal one‑byte array."), // signed‑byte values (0xFF,0x80,0x00,0x7F)
        Arguments.of(new byte[] { (byte) 0xFF, (byte) 0x80, 0, 0x7F }, new byte[] { (byte) 0xFF, (byte) 0x80, 0, 0x7F }, "Writes bytes with values outside the positive signed range."), // short typical payload
        Arguments.of(new byte[] { 10, 20, 30 }, new byte[] { 10, 20, 30 }, "Writes a short array when the buffer is initially empty."));
    }

    @Test
    @DisplayName("writeRaw stores a non‑empty byte array")
    void testWriteRawWithData() {
        // given
        byte[] payload = "hello".getBytes(StandardCharsets.UTF_8);
        // when
        directJson.writeRaw(payload);
        byte[] result = directJson.flush();
        // then
        assertNotNull(result, "flush() should not return null");
        assertArrayEquals(payload, result, "The flushed bytes should match the written payload");
    }

    @Test
    @DisplayName("writeRaw appends successive byte arrays")
    void testWriteRawMultipleCalls() {
        injectBuffer(ByteBuffer.allocate(1024));
        byte[] first = "foo".getBytes(StandardCharsets.UTF_8);
        byte[] second = "bar".getBytes(StandardCharsets.UTF_8);
        byte[] expected = "foobar".getBytes(StandardCharsets.UTF_8);
        directJson.writeRaw(first);
        directJson.writeRaw(second);
        byte[] result = directJson.flush();
        assertArrayEquals(expected, result, "Multiple writeRaw calls should concatenate data");
    }

    @Test
    @DisplayName("writeRaw with an empty array results in empty output")
    void testWriteRawEmptyArray() {
        // given
        byte[] empty = new byte[0];
        // when
        directJson.writeRaw(empty);
        byte[] result = directJson.flush();
        // then
        assertNotNull(result, "flush() should not return null even for empty input");
        assertEquals(0, result.length, "Resulting array should be empty");
    }

    @Test
    @DisplayName("writeRaw throws NullPointerException when given null")
    void testWriteRawNullArgument() {
        // given
        byte[] nullArray = null;
        // when / then
        assertThrows(NullPointerException.class, () -> directJson.writeRaw(nullArray), "Calling writeRaw with null should throw NullPointerException");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("normalWriteProvider")
    @DisplayName("writeRaw normal behaviour")
    void testWriteRawNormal(byte[] input, byte[] expected, String description) {
        // Allocate a generous buffer so that overflow cannot happen.
        injectBuffer(ByteBuffer.allocate(1024));
        // when
        directJson.writeRaw(input);
        byte[] result = directJson.flush();
        // then
        assertNotNull(result, "flush() must never return null");
        assertArrayEquals(expected, result, "The flushed bytes must match the written payload");
    }

    /* -------------------------------------------------------------
     * Test that a second write after a first one accumulates correctly.
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("writeRaw accumulates across multiple invocations")
    void testWriteRawAccumulation() {
        injectBuffer(ByteBuffer.allocate(1024));
        byte[] first = { 1, 2, 3 };
        byte[] second = { 4, 5, 6 };
        byte[] expected = { 1, 2, 3, 4, 5, 6 };
        directJson.writeRaw(first);
        directJson.writeRaw(second);
        byte[] result = directJson.flush();
        assertArrayEquals(expected, result, "Buffer should contain concatenated bytes from both calls");
    }

    /* -------------------------------------------------------------
     * Buffer overflow – when remaining capacity is insufficient.
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("writeRaw propagates BufferOverflowException when capacity exceeded")
    void testWriteRawBufferOverflow() {
        // Buffer capacity exactly 5 bytes.
        injectBuffer(ByteBuffer.allocate(5));
        // 6 > 5
        byte[] tooLarge = { 1, 2, 3, 4, 5, 6 };
        assertThrows(BufferOverflowException.class, () -> directJson.writeRaw(tooLarge), "Writing more bytes than remaining capacity must throw BufferOverflowException");
    }

    @Test
    @DisplayName("writeRaw succeeds when data exactly matches remaining capacity")
    void testWriteRawExactFit() {
        injectBuffer(ByteBuffer.allocate(5));
        byte[] exact = { 1, 2, 3, 4, 5 };
        // should not throw
        assertDoesNotThrow(() -> directJson.writeRaw(exact));
        // verify buffer is full and content matches
        byte[] result = directJson.flush();
        assertArrayEquals(exact, result, "Exact‑fit write must store all bytes");
    }

    @Test
    @DisplayName("writeRaw on a full buffer throws BufferOverflowException")
    void testWriteRawOnFullBuffer() {
        // Fill the buffer first.
        ByteBuffer full = ByteBuffer.allocate(3);
        // position == limit
        full.put(new byte[] { 9, 9, 9 });
        // make it appear full for subsequent put attempts
        full.flip();
        injectBuffer(full);
        byte[] data = { 10, 20, 30 };
        assertThrows(BufferOverflowException.class, () -> directJson.writeRaw(data), "Writing to a buffer with zero remaining capacity must throw BufferOverflowException");
    }

    /* -------------------------------------------------------------
     * Internal buffer is null – should result in NPE before any put().
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("writeRaw throws NullPointerException when internal buffer is null")
    void testWriteRawWithNullInternalBuffer() throws Exception {
        // Ensure the private field is explicitly null (it is by default,
        // but we set it via reflection for clarity).
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        f.set(directJson, null);
        assertThrows(NullPointerException.class, () -> directJson.writeRaw(new byte[] { 1, 2, 3 }), "If the internal ByteBuffer is null, writeRaw must throw NullPointerException");
    }

    /* -------------------------------------------------------------
     * Read‑only buffer – put() should throw ReadOnlyBufferException.
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("writeRaw propagates ReadOnlyBufferException for read‑only buffer")
    void testWriteRawReadOnlyBuffer() {
        ByteBuffer readOnly = ByteBuffer.allocate(10).asReadOnlyBuffer();
        injectBuffer(readOnly);
        byte[] data = { 10, 20, 30 };
        assertThrows(ReadOnlyBufferException.class, () -> directJson.writeRaw(data), "Attempting to write to a read‑only ByteBuffer must throw ReadOnlyBufferException");
    }
}
