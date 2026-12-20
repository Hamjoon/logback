package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TeeOutputStream_toByteArray_Test {

    // -----------------------------------------------------------------------
    @Mock
    PrintStream // dependency injected into the SUT
    mockTarget;

    // system‑under‑test
    TeeOutputStream tee;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor allows a null PrintStream, but we prefer a mock
        // to verify that the stream does not interfere with the byte collection.
        tee = new TeeOutputStream(mockTarget);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC when many tests run.
        tee = null;
    }

    static Stream<Integer> singleByteProvider() {
        // ASCII 'A'
        return Stream.of(0x41);
    }

    // -----------------------------------------------------------------------
    @Test
    void toByteArray_returnsEmptyArrayWhenNothingWritten() {
        // GIVEN – the TeeOutputStream has just been created (setupBeforeEach)
        // WHEN
        byte[] result = tee.toByteArray();
        // THEN
        assertNotNull(result, "Result should never be null");
        assertEquals(0, result.length, "Byte array should be empty when no data has been written");
    }

    @Test
    void toByteArray_returnsExactBytesWritten() throws IOException {
        // GIVEN
        // arbitrary test data
        byte[] payload = "LogbackTest".getBytes();
        // WHEN – write each byte individually (the write(int) method is defined in the class)
        for (byte b : payload) {
            tee.write(b);
        }
        byte[] result = tee.toByteArray();
        // THEN
        assertArrayEquals(payload, result, "The byte array returned by toByteArray must match the data written");
    }

    @Test
    void toByteArray_reflectsMultipleWrites() throws IOException {
        // GIVEN
        byte[] first = "First".getBytes();
        byte[] second = "Second".getBytes();
        // WHEN
        for (byte b : first) {
            tee.write(b);
        }
        for (byte b : second) {
            tee.write(b);
        }
        byte[] result = tee.toByteArray();
        // THEN
        byte[] expected = new byte[first.length + second.length];
        System.arraycopy(first, 0, expected, 0, first.length);
        System.arraycopy(second, 0, expected, first.length, second.length);
        assertArrayEquals(expected, result, "All bytes from successive writes must be concatenated in order");
    }

    /**
     * Single byte write – ASCII 'A' (0x41).
     */
    @Test
    void toByteArray_singleByteWrite() throws IOException {
        // GIVEN
        // 'A'
        byte single = 0x41;
        // WHEN
        tee.write(single);
        byte[] result = tee.toByteArray();
        // THEN
        assertArrayEquals(new byte[] { single }, result, "toByteArray() should contain exactly the single byte that was written");
    }

    /**
     * Multiple writes – verify that two successive calls to toByteArray() return identical data.
     */
    @Test
    void toByteArray_multipleCallsReturnIdenticalArrays() throws IOException {
        // GIVEN
        // 0x48 0x65 0x6C 0x6C 0x6F
        byte[] hello = "Hello".getBytes();
        for (byte b : hello) {
            tee.write(b);
        }
        // WHEN
        byte[] firstCall = tee.toByteArray();
        byte[] secondCall = tee.toByteArray();
        // THEN
        assertArrayEquals(hello, firstCall, "First call should return the bytes that were written");
        assertArrayEquals(firstCall, secondCall, "Second call must return an identical array, proving the buffer is not consumed");
    }

    /**
     * Write directly to the underlying ByteArrayOutputStream and verify reflection.
     */
    @Test
    void toByteArray_reflectsDirectBaosWrites() throws IOException {
        // GIVEN
        byte[] data = new byte[] { 1, 2, 3, 4, 5 };
        // direct write to the public baos field
        tee.baos.write(data);
        // WHEN
        byte[] result = tee.toByteArray();
        // THEN
        assertArrayEquals(data, result, "toByteArray() must reflect data written directly to the internal ByteArrayOutputStream");
    }

    /**
     * Ensure the returned array is a defensive copy – external modification must not affect internal state.
     */
    @Test
    void toByteArray_returnsDefensiveCopy() throws IOException {
        // GIVEN
        byte[] original = "Immutable".getBytes();
        for (byte b : original) {
            tee.write(b);
        }
        byte[] returned = tee.toByteArray();
        // WHEN – mutate the returned array
        returned[0] = 0x00;
        // THEN – a fresh call must yield the untouched original content
        byte[] afterMutation = tee.toByteArray();
        assertArrayEquals(original, afterMutation, "Internal buffer must remain unchanged after the caller modifies the previously returned array");
    }

    /**
     * Write a large amount of data (10 000 bytes) and verify that no truncation occurs.
     */
    @Test
    void toByteArray_handlesLargeData() throws IOException {
        // GIVEN
        final int SIZE = 10_000;
        for (int i = 0; i < SIZE; i++) {
            // values cycle through 0..255
            tee.write(i % 256);
        }
        // WHEN
        byte[] result = tee.toByteArray();
        // THEN
        assertEquals(SIZE, result.length, "Result length must match the number of bytes written");
        for (int i = 0; i < SIZE; i++) {
            assertEquals((byte) (i % 256), result[i], "Byte at position " + i + " should match the value that was written");
        }
    }

    /**
     * Demonstrates a parameterized approach for single‑byte writes.
     * The data provider supplies pairs of (byte value, description) – currently only 'A' is required,
     * but the method can be extended easily.
     */
    @ParameterizedTest(name = "{index} => byte=0x{0}")
    @MethodSource("singleByteProvider")
    void toByteArray_parameterizedSingleByteWrite(int value) throws IOException {
        byte b = (byte) value;
        tee.write(b);
        byte[] result = tee.toByteArray();
        assertArrayEquals(new byte[] { b }, result, "Parameterized test: toByteArray() should contain exactly the byte 0x" + Integer.toHexString(value));
    }
}
