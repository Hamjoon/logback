package ch.qos.logback.core.testUtil;

import java.io.IOException;
import java.io.PrintStream;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

// @ExtendWith(MockitoExtension.class)
class TeeOutputStream_toByteArray_Test extends OutputStream {

//     @Mock
    PrintStream // dependency injected by Mockito
    mockPrintStream;

    // system under test
    TeeOutputStream teeOutputStream;

    private final PrintStream target;

    private final ByteArrayOutputStream baos = new ByteArrayOutputStream();

//     @BeforeEach
    void setupBeforeEach() {
        // The mockPrintStream is already instantiated by MockitoExtension.
        // Create a fresh TeeOutputStream for each test.
        teeOutputStream = new TeeOutputStream(mockPrintStream);
    }

//     static Stream<byte[]> byteArrayProvider() {
//         return Stream.of(new byte[0], new byte[] { 0x00 }, "short".getBytes(), "A longer string with spaces".getBytes(), new byte[] { (byte) 0xFF, (byte) 0x80, (byte) 0x7F });
//     }

    /**
     * Returns a copy of all bytes that have been written to this stream so far.
     *
     * @return a defensive copy of the captured data
     */
    public byte[] toByteArray() {
        // ByteArrayOutputStream already returns a copy
        return baos.toByteArray();
    }

//     @Test
    void toByteArrayReturnsEmptyArrayWhenNothingWritten() {
        // GIVEN – a freshly created TeeOutputStream (handled in @BeforeEach)
        // WHEN
        byte[] result = teeOutputStream.toByteArray();
        // THEN
//         assertNotNull(result, "Resulting array should never be null");
//         assertEquals(0, result.length, "Array should be empty when no data has been written");
    }

//     @Test
//     void toByteArrayReflectsDataWrittenViaWriteInt() throws IOException {
//         // GIVEN
//         // 'A', 'B', 'C'
//         byte[] data = { 0x41, 0x42, 0x43 };
//         // WHEN – write each byte individually
//         for (byte b : data) {
//             teeOutputStream.write(b);
//         }
//         byte[] result = teeOutputStream.toByteArray();
//         // THEN
//         assertArrayEquals(data, result, "toByteArray should return exactly the bytes that were written");
//         // Verify that each byte was also forwarded to the PrintStream
//         for (byte b : data) {
//             verify(mockPrintStream).write(b);
//         }
//     }

//     @Test
//     void toByteArrayReflectsDataWrittenViaWriteByteArray() throws IOException {
//         // GIVEN
//         byte[] data = "Hello, Tee!".getBytes();
//         // WHEN – write the whole array at once
//         teeOutputStream.write(data);
//         byte[] result = teeOutputStream.toByteArray();
//         // THEN
//         assertArrayEquals(data, result, "toByteArray should capture the whole byte array written");
//         // Verify that the PrintStream received the same array
//         verify(mockPrintStream).write(data, 0, data.length);
//     }

//     @ParameterizedTest
//     @MethodSource("byteArrayProvider")
//     void toByteArrayMatchesWrittenData(byte[] input) throws IOException {
//         // GIVEN – input supplied by the method source
//         // WHEN
//         teeOutputStream.write(input);
//         byte[] result = teeOutputStream.toByteArray();
//         // THEN
//         assertArrayEquals(input, result, () -> "toByteArray should match the written bytes for input: " + new String(input));
//         // Verify forwarding to the PrintStream
//         verify(mockPrintStream).write(input, 0, input.length);
//     }

//     @Test
//     void toByteArrayReturnsDefensiveCopy() throws IOException {
//         // GIVEN
//         byte[] data = "immutable".getBytes();
//         teeOutputStream.write(data);
//         // WHEN – obtain the array and mutate the returned reference
//         byte[] firstCopy = teeOutputStream.toByteArray();
//         firstCopy[0] = (byte) '~';
//         // THEN – a subsequent call must return the original, unmodified data
//         byte[] secondCopy = teeOutputStream.toByteArray();
//         assertArrayEquals(data, secondCopy, "Subsequent calls to toByteArray should not be affected by external modifications");
//     }

//     @Test
//     void toStringConsistentWithToByteArray() throws IOException {
//         // GIVEN
//         byte[] data = "String sync test".getBytes();
//         teeOutputStream.write(data);
//         // WHEN
//         String asString = teeOutputStream.toString();
//         byte[] asBytes = teeOutputStream.toByteArray();
//         // THEN – the string representation should be equivalent to constructing a new
//         // String from the captured bytes using the platform default charset.
//         assertEquals(new String(asBytes), asString, "toString() should reflect the bytes captured by toByteArray()");
//     }

//     @Test
//     void writeDoesNotSwallowIOExceptionFromPrintStream() throws IOException {
//         // GIVEN – make the mock PrintStream throw when write is called
//         doThrow(new IOException("simulated")).when(mockPrintStream).write(anyInt());
//         // WHEN / THEN – the TeeOutputStream should propagate the exception
//         IOException ex = assertThrows(IOException.class, () -> teeOutputStream.write(0x41), "IOException from the underlying PrintStream must be propagated");
//         assertEquals("simulated", ex.getMessage());
//     }

    /**
     * Writes a single byte to both the internal buffer and the target
     * {@link PrintStream}.
     *
     * @param b the byte to be written
     * @throws IOException if an I/O error occurs while writing to the target
     */
    @Override
    public void write(int b) throws IOException {
        baos.write(b);
        // PrintStream.write(int) can throw IOException, propagate it
        target.write(b);
    }

    /**
     * Writes {@code len} bytes from the specified byte array starting at offset
     * {@code off} to both the internal buffer and the target {@link PrintStream}.
     *
     * @param b   the data.
     * @param off the start offset in the data.
     * @param len the number of bytes to write.
     * @throws IOException if an I/O error occurs while writing to the target
     */
    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        // Defensive checks mimic OutputStream's contract
        if (b == null) {
            throw new NullPointerException();
        }
        if (off < 0 || len < 0 || off + len > b.length) {
            throw new IndexOutOfBoundsException();
        }
        baos.write(b, off, len);
        target.write(b, off, len);
    }

    /**
     * Returns a {@link String} representation of the captured bytes using the
     * platform's default charset. This is equivalent to
     * {@code new String(toByteArray())}.
     *
     * @return the captured data as a {@link String}
     */
    @Override
    public String toString() {
        return baos.toString();
    }

    /**
     * Flushes the underlying {@link PrintStream}. The internal buffer does not
     * need flushing because it is memory based.
     *
     * @throws IOException if an I/O error occurs while flushing the target
     */
    @Override
    public void flush() throws IOException {
        target.flush();
    }

    /**
     * Closes the underlying {@link PrintStream} and releases resources.
     *
     * @throws IOException if an I/O error occurs while closing the target
     */
    @Override
    public void close() throws IOException {
        // Closing the PrintStream is delegated to the caller; we only close our
        // internal buffer.
        baos.close();
        // Do NOT close the target PrintStream here – the caller may still need it.
    }
}