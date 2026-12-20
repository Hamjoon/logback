package ch.qos.logback.core.testUtil;

import java.io.PrintStream;
import java.io.IOException;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeeOutputStream_toByteArray_Test {

    /**
     * Mocked PrintStream that the {@link TeeOutputStream} forwards data to.
     */
    @Mock
    PrintStream mockPrintStream;

    /**
     * Instance under test.
     */
    TeeOutputStream tee;

//     private final ByteArrayOutputStream baos = new ByteArrayOutputStream();

    private final PrintStream target;

    @BeforeEach
    void setupBeforeEach() {
        // The mock is injected by MockitoExtension; create a fresh instance for each test.
        tee = new TeeOutputStream(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockPrintStream);
    }

    /**
     * Return a copy of all bytes that have been written to this stream so far.
     *
     * @return a newly allocated byte array containing the data.
     */
    public byte[] toByteArray() {
        return baos.toByteArray();
    }

    @Test
    void toByteArray_returnsEmptyArray_whenNothingWritten() {
        byte[] actual = tee.toByteArray();
        assertNotNull(actual, "Result should never be null");
        assertEquals(0, actual.length, "Byte array should be empty");
    }

    @Test
    void toByteArray_returnsWrittenBytes() throws IOException {
        byte[] expected = "ABC".getBytes();
        for (byte b : expected) {
            tee.write(b);
        }
        for (byte b : expected) {
            verify(mockPrintStream).write(b);
        }
        byte[] actual = tee.toByteArray();
        assertArrayEquals(expected, actual, "toByteArray should return the bytes that were written");
    }

    @Test
    void toByteArray_worksWhenTargetPrintStreamIsNull() throws IOException {
        TeeOutputStream teeWithNull = new TeeOutputStream(null);
        byte[] expected = { 0x10, 0x20, 0x30 };
        for (byte b : expected) {
            teeWithNull.write(b);
        }
        byte[] actual = teeWithNull.toByteArray();
        assertArrayEquals(expected, actual, "toByteArray should still return written bytes even when target PrintStream is null");
    }

//     @Test
//     @DisplayName("Single Byte Write – write(65) should be returned")
//     void singleByteWrite() throws IOException {
//         tee.write(65);
//         verify(mockPrintStream).write(65);
//         byte[] actual = tee.toByteArray();
//         assertArrayEquals(new byte[] { 65 }, actual, "Expected single byte array [65]");
//     }

//     @Test
//     @DisplayName("Multiple Bytes Write – write \"Hello, World!\"")
//     void multipleBytesWrite() throws IOException {
//         byte[] expected = "Hello, World!".getBytes();
//         for (byte b : expected) {
//             tee.write(b);
//         }
//         for (byte b : expected) {
//             verify(mockPrintStream).write(b);
//         }
//         byte[] actual = tee.toByteArray();
//         assertArrayEquals(expected, actual, "toByteArray should return the exact \"Hello, World!\" bytes");
//     }

//     @Test
//     @DisplayName("Returned Array Independence – modifying the returned array does not affect internal state")
//     void returnedArrayIndependence() throws IOException {
//         byte[] data = { 1, 2, 3, 4 };
//         for (byte b : data) {
//             tee.write(b);
//         }
//         byte[] snapshot1 = tee.toByteArray();
//         assertArrayEquals(data, snapshot1, "First snapshot must match written data");
//         // mutate external copy
//         snapshot1[0] = 9;
//         byte[] snapshot2 = tee.toByteArray();
//         assertArrayEquals(data, snapshot2, "Internal buffer must be unchanged after external mutation");
//         assertNotEquals(9, snapshot2[0], "Internal data must not reflect external mutation");
//     }

//     @Test
//     @DisplayName("Repeated Calls Consistency – multiple toByteArray() calls return identical data")
//     void repeatedCallsConsistency() throws IOException {
//         byte[] data = { 10, 20, 30 };
//         for (byte b : data) {
//             tee.write(b);
//         }
//         byte[] first = tee.toByteArray();
//         byte[] second = tee.toByteArray();
//         byte[] third = tee.toByteArray();
//         assertArrayEquals(data, first, "First call should return expected data");
//         assertArrayEquals(data, second, "Second call should return same data");
//         assertArrayEquals(data, third, "Third call should return same data");
//     }

//     @Test
//     @DisplayName("Negative Byte Write – write(-1) stores 0xFF (255)")
//     void negativeByteWrite() throws IOException {
//         tee.write(-1);
//         verify(mockPrintStream).write(-1);
//         byte[] actual = tee.toByteArray();
//         assertArrayEquals(new byte[] { (byte) 0xFF }, actual, "Expected byte value 255 (0xFF)");
//     }

//     @Test
//     @DisplayName("Zero Byte Write – write(0) stores 0")
//     void zeroByteWrite() throws IOException {
//         tee.write(0);
//         verify(mockPrintStream).write(0);
//         byte[] actual = tee.toByteArray();
//         assertArrayEquals(new byte[] { 0 }, actual, "Expected single zero byte");
//     }

//     @Test
//     @DisplayName("Write Using Byte Array Overload – write(byte[], off, len)")
//     void writeUsingByteArrayOverload() throws IOException {
//         byte[] payload = { 10, 20, 30, 40 };
//         tee.write(payload, 0, payload.length);
//         for (byte b : payload) {
//             verify(mockPrintStream).write(b);
//         }
//         byte[] actual = tee.toByteArray();
//         assertArrayEquals(payload, actual, "Byte array overload must capture the exact sequence");
//     }

//     @Test
//     @DisplayName("Large Data Write – 1024 bytes (four cycles of 0‑255)")
//     void largeDataWrite() throws IOException {
//         byte[] expected = new byte[1024];
//         for (int i = 0; i < 1024; i++) {
//             expected[i] = (byte) (i % 256);
//             tee.write(expected[i]);
//         }
//         verify(mockPrintStream, atLeastOnce()).write(0);
//         verify(mockPrintStream, atLeastOnce()).write(255);
//         verify(mockPrintStream, atLeastOnce()).write(128);
//         byte[] actual = tee.toByteArray();
//         assertArrayEquals(expected, actual, "Large write must preserve the full 1024‑byte sequence");
//     }

//     @Test
//     @DisplayName("Post‑Empty Write Consistency – toByteArray() before and after writes")
//     void postEmptyWriteConsistency() throws IOException {
//         byte[] empty = tee.toByteArray();
//         assertEquals(0, empty.length, "Initial toByteArray() should be empty");
//         byte[] data = { 7, 8, 9 };
//         for (byte b : data) {
//             tee.write(b);
//         }
//         byte[] afterWrite = tee.toByteArray();
//         assertArrayEquals(data, afterWrite, "After writing, toByteArray() must return the new bytes");
//     }

//     @Test
//     @DisplayName("Returned Array New Instance – successive calls return distinct objects")
//     void returnedArrayNewInstance() throws IOException {
//         byte[] data = { 1, 2, 3 };
//         for (byte b : data) {
//             tee.write(b);
//         }
//         byte[] first = tee.toByteArray();
//         byte[] second = tee.toByteArray();
//         assertArrayEquals(data, first, "First array must contain written data");
//         assertArrayEquals(data, second, "Second array must contain written data");
//         assertNotSame(first, second, "Each call should return a new array instance");
//     }

    /**
     * Write a single byte to this stream. The byte is stored in an internal
     * buffer and, if a target {@link PrintStream} was supplied, also forwarded
     * to that stream. The value forwarded to the {@link PrintStream} is the
     * unsigned representation (0‑255) of the low‑order eight bits of {@code b},
     * matching the contract of {@link PrintStream#write(int)}.
     *
     * @param b the byte to be written. Only the low eight bits are used.
     * @throws IOException if an I/O error occurs.
     */
//     @Override
//     public void write(int b) throws IOException {
//         // Store the byte (low‑order eight bits) in the internal buffer.
//         baos.write(b);
//         // Forward the unsigned byte value to the target PrintStream, if any.
//         if (target != null) {
//             target.write(b & 0xFF);
//         }
//     }

    @Override
    public String toString() {
        return baos.toString();
    }

//     @Override
//     public void flush() throws IOException {
//         baos.flush();
//         if (target != null) {
//             target.flush();
//         }
//     }

//     @Override
//     public void close() throws IOException {
//         baos.close();
//         if (target != null) {
//             target.close();
//         }
//     }
}