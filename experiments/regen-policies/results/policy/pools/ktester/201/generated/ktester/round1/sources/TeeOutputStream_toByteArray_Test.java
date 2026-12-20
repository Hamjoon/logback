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
import org.mockito.ArgumentCaptor;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeeOutputStream_toByteArray_Test {

    @Mock
    PrintStream // dependency injected by Mockito
    mockPrintStream;

    // system under test
    TeeOutputStream teeOutputStream;

    @BeforeEach
    void setupBeforeEach() {
        // The mockPrintStream is already instantiated by MockitoExtension.
        // Create a fresh TeeOutputStream for each test.
        teeOutputStream = new TeeOutputStream(mockPrintStream);
    }

    static Stream<byte[]> byteArrayProvider() {
        return Stream.of(new byte[0], new byte[] { 0x00 }, "short".getBytes(), "A longer string with spaces".getBytes(), // include non‑ASCII bytes
        new byte[] { (byte) 0xFF, (byte) 0x80, (byte) 0x7F });
    }

    @Test
    void toByteArrayReturnsEmptyArrayWhenNothingWritten() {
        // GIVEN – a freshly created TeeOutputStream (handled in @BeforeEach)
        // WHEN
        byte[] result = teeOutputStream.toByteArray();
        // THEN
        assertNotNull(result, "Resulting array should never be null");
        assertEquals(0, result.length, "Array should be empty when no data has been written");
    }

    @Test
    void toByteArrayReflectsDataWrittenViaWriteInt() throws IOException {
        // GIVEN
        // 'A', 'B', 'C'
        byte[] data = { 0x41, 0x42, 0x43 };
        // WHEN – write each byte individually
        for (byte b : data) {
            teeOutputStream.write(b);
        }
        byte[] result = teeOutputStream.toByteArray();
        // THEN
        assertArrayEquals(data, result, "toByteArray should return exactly the bytes that were written");
        // Verify that each byte was also forwarded to the PrintStream
        for (byte b : data) {
            verify(mockPrintStream).write(b);
        }
    }

    @Test
    void toByteArrayReflectsDataWrittenViaWriteByteArray() throws IOException {
        // GIVEN
        byte[] data = "Hello, Tee!".getBytes();
        // WHEN – write the whole array at once
        teeOutputStream.write(data);
        byte[] result = teeOutputStream.toByteArray();
        // THEN
        assertArrayEquals(data, result, "toByteArray should capture the whole byte array written");
        // Verify that the PrintStream received the same array (write(byte[], int, int) is used internally)
        verify(mockPrintStream).write(data, 0, data.length);
    }

    /**
     * Parameterized test that writes several different byte patterns and checks
     * that {@code toByteArray()} returns an exact copy.
     */
    @ParameterizedTest
    @MethodSource("byteArrayProvider")
    void toByteArrayMatchesWrittenData(byte[] input) throws IOException {
        // GIVEN – input supplied by the method source
        // WHEN
        teeOutputStream.write(input);
        byte[] result = teeOutputStream.toByteArray();
        // THEN
        assertArrayEquals(input, result, () -> "toByteArray should match the written bytes for input: " + new String(input));
        // Verify forwarding to the PrintStream
        verify(mockPrintStream).write(input, 0, input.length);
    }

    @Test
    void toByteArrayReturnsDefensiveCopy() throws IOException {
        // GIVEN
        byte[] data = "immutable".getBytes();
        teeOutputStream.write(data);
        // WHEN – obtain the array and mutate the returned reference
        byte[] firstCopy = teeOutputStream.toByteArray();
        firstCopy[0] = (byte) '~';
        // THEN – a subsequent call must return the original, unmodified data
        byte[] secondCopy = teeOutputStream.toByteArray();
        assertArrayEquals(data, secondCopy, "Subsequent calls to toByteArray should not be affected by external modifications");
    }

    @Test
    void toStringConsistentWithToByteArray() throws IOException {
        // GIVEN
        byte[] data = "String sync test".getBytes();
        teeOutputStream.write(data);
        // WHEN
        String asString = teeOutputStream.toString();
        byte[] asBytes = teeOutputStream.toByteArray();
        // THEN – the string representation should be equivalent to constructing a new
        // String from the captured bytes using the platform default charset.
        assertEquals(new String(asBytes), asString, "toString() should reflect the bytes captured by toByteArray()");
    }

    @Test
    void writeDoesNotSwallowIOExceptionFromPrintStream() throws IOException {
        // GIVEN – make the mock PrintStream throw when write is called
        doThrow(new IOException("simulated")).when(mockPrintStream).write(anyInt());
        // WHEN / THEN – the TeeOutputStream should propagate the exception
        IOException ex = assertThrows(IOException.class, () -> teeOutputStream.write(0x41), "IOException from the underlying PrintStream must be propagated");
        assertEquals("simulated", ex.getMessage());
    }
}
