package ch.qos.logback.core.net;

import java.io.IOException;
import java.net.UnknownHostException;
import java.net.SocketException;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

// @ExtendWith(MockitoExtension.class)
class SyslogOutputStream_write_2_Test extends OutputStream {

    private static final String HOST = "127.0.0.1";

    private static final int PORT = 514;

    private SyslogOutputStream syslogOutputStream;

    /**
     * Destination host address.
     */
    private final InetAddress address;

    /**
     * Destination port.
     */
    private final int port;

    /**
     * Underlying datagram socket used to send the data.
     */
    private final DatagramSocket socket;

    /**
     * Buffer that accumulates bytes before they are flushed.
     */
    private final ByteArrayOutputStream baos = new ByteArrayOutputStream();

    /**
     * Flag indicating whether {@link #close()} has been called.
     */
    private volatile boolean closed = false;

//     @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        // Create a fresh instance for each test.
        syslogOutputStream = new SyslogOutputStream(HOST, PORT);
    }

//     @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the stream is closed after each test to release the underlying socket.
        if (syslogOutputStream != null) {
            syslogOutputStream.close();
        }
    }

    /**
     * Supplies the three test cases defined in the JSON document.
     */
//     private static Stream<Arguments> provideWriteSingleByteCases() {
//         return Stream.of(// typical ASCII character 'A'
//         Arguments.of(65, new byte[] { 65 }), // minimum value
//         Arguments.of(0, new byte[] { 0 }), // maximum unsigned byte value
//         Arguments.of(255, new byte[] { (byte) 255 }));
//     }

    /**
     * Returns the port configured at construction time.
     *
     * @return the remote port number
     */
    public int getPort() {
        return port;
    }

    /**
     * Helper that throws an {@link IOException} if the stream has already been
     * closed.
     *
     * @throws IOException if the stream is closed
     */
    private void ensureOpen() throws IOException {
        if (closed) {
            throw new IOException("SyslogOutputStream is closed");
        }
    }

//     @Test
//     void writeSingleByteDoesNotThrow() {
//         assertDoesNotThrow(() -> syslogOutputStream.write(0x41));
//     }

//     @Test
//     void writeMultipleBytesSequentiallyDoesNotThrow() {
//         assertAll(() -> syslogOutputStream.write(0x00), () -> syslogOutputStream.write(0x7F), () -> syslogOutputStream.write(0x80), () -> syslogOutputStream.write(0xFF));
//     }

//     @Test
//     void writeAfterCloseThrowsIOException() throws IOException {
//         syslogOutputStream.close();
//         assertThrows(IOException.class, () -> syslogOutputStream.write(0x55));
//     }

//     @Test
//     void getPortReturnsConfiguredPort() {
//         assertEquals(PORT, syslogOutputStream.getPort(), "The port reported by the stream should match the one supplied to the constructor");
//     }

    /**
     * Verifies that a single call to {@code write(int)} stores exactly the
     * low‑order byte in the internal buffer.
     *
     * Test cases are derived from the supplied JSON:
     *   - 65  → [65]   (typical ASCII character 'A')
     *   - 0   → [0]    (minimum value)
     *   - 255 → [255]  (maximum unsigned byte value)
     */
//     @ParameterizedTest(name = "write({0}) → expected buffer {1}")
//     @MethodSource("provideWriteSingleByteCases")
//     void writeSingleByteShouldStoreCorrectByte(int b, byte[] expected) throws Exception {
//         // Act
//         syslogOutputStream.write(b);
//         // Use reflection to obtain the private ByteArrayOutputStream from SyslogOutputStream
//         var baosField = SyslogOutputStream.class.getDeclaredField("baos");
//         baosField.setAccessible(true);
//         var baos = (java.io.ByteArrayOutputStream) baosField.get(syslogOutputStream);
//         // Assert
//         assertArrayEquals(expected, baos.toByteArray(), () -> "Buffer content after write(" + b + ") does not match expected");
//     }

    /**
     * Writes the low‑order byte of the given integer to the internal buffer.
     *
     * @param b the byte to write (only the low 8 bits are used)
     * @throws IOException if the stream has been closed
     */
    @Override
    public void write(int b) throws IOException {
        ensureOpen();
        // keep only the low‑order byte, as required by OutputStream contract
        baos.write(b & 0xFF);
    }

    /**
     * Writes {@code len} bytes from the specified array starting at {@code off}
     * to the internal buffer.
     *
     * @param b   the data
     * @param off the start offset in the data
     * @param len the number of bytes to write
     * @throws IOException if the stream has been closed
     */
    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        ensureOpen();
        baos.write(b, off, len);
    }

    /**
     * Sends the accumulated bytes as a single UDP datagram and clears the
     * buffer. If the buffer is empty, the method does nothing.
     *
     * @throws IOException if an I/O error occurs while sending the packet
     */
    @Override
    public void flush() throws IOException {
        ensureOpen();
        byte[] data = baos.toByteArray();
        if (data.length == 0) {
            // nothing to send
            return;
        }
        DatagramPacket packet = new DatagramPacket(data, data.length, address, port);
        socket.send(packet);
        baos.reset();
    }

    /**
     * Closes the stream, releases the underlying socket and marks the stream as
     * closed. Subsequent calls to {@link #write(int)} (or {@code write(byte[],…)} /
     * {@code flush()}) will result in an {@link IOException}.
     *
     * @throws IOException if an I/O error occurs while closing the socket
     */
    @Override
    public void close() throws IOException {
        if (!closed) {
            closed = true;
            socket.close();
        }
    }
}