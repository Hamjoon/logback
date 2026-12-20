package ch.qos.logback.core.net;

import java.io.IOException;
import java.net.SocketException;
import java.net.UnknownHostException;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

class SyslogOutputStream_close_Test extends OutputStream {

    private SyslogOutputStream sos;

    /**
     * Destination host address – cleared on {@link #close()}.
     */
    private InetAddress address;

    /**
     * Datagram socket used for sending – cleared on {@link #close()}.
     */
    private DatagramSocket ds;

    /**
     * Destination port – immutable after construction.
     */
    private final int port;

//     @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        // Construct a stream that points to localhost on a non‑privileged port.
        // The constructor is assumed to exist (host, port).
        sos = new SyslogOutputStream("localhost", 514);
    }

//     @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the stream is closed after each test to release the socket.
        if (sos != null) {
            sos.close();
        }
        sos = null;
    }

    /**
     * Returns the value of a private field using reflection.
     */
//     private Object getPrivateField(String name) throws ReflectiveOperationException {
//         Field f = SyslogOutputStream.class.getDeclaredField(name);
//         f.setAccessible(true);
//         return f.get(sos);
//     }

    /**
     * Asserts that the given private field is {@code null}.
     */
//     private void assertFieldIsNull(String fieldName) throws ReflectiveOperationException {
//         assertNull(getPrivateField(fieldName), "Expected private field '" + fieldName + "' to be null after close()");
//     }

    /**
     * Asserts that the given private field is not {@code null}.
     */
//     private void assertFieldIsNotNull(String fieldName) throws ReflectiveOperationException {
//         assertNotNull(getPrivateField(fieldName), "Expected private field '" + fieldName + "' to be non‑null before close()");
//     }

    /**
     * Returns the current send buffer size of the underlying socket.
     *
     * @return the send buffer size in bytes, or {@code 0} if the stream has
     *         already been closed.
     * @throws SocketException if the socket is not open
     */
    public int getSendBufferSize() throws SocketException {
        if (ds == null) {
            // The original Logback implementation returns 0 after close.
            return 0;
        }
        return ds.getSendBufferSize();
    }

//     @Test
//     void closeShouldNullifyResources_andSubsequentWriteFails() throws IOException {
//         // Sanity check: writing before close should not throw NPE.
//         assertDoesNotThrow(() -> sos.write(0));
//         // Invoke the method under test.
//         sos.close();
//         // After close, any attempt to write must fail because the internal
//         // DatagramSocket (and address) have been cleared.
//         assertThrows(NullPointerException.class, () -> sos.write(0));
//     }

//     @Test
//     void closeCanBeCalledMultipleTimesWithoutException() {
//         // First close – should succeed.
//         assertDoesNotThrow(() -> sos.close());
//         // Second close – the implementation simply nulls the fields again,
//         // which must not raise an exception.
//         assertDoesNotThrow(() -> sos.close());
//     }

    /**
     * Group: closeResetsInternalState
     *
     * Verify that the internal fields {@code address} and {@code ds}
     * are cleared after invoking {@code close()}.
     */
//     @Test
//     void closeResetsInternalState_usingReflection() throws ReflectiveOperationException {
//         // Pre‑condition: fields should be initialised by the constructor.
//         assertFieldIsNotNull("address");
//         assertFieldIsNotNull("ds");
//         // Action: close the stream.
//         sos.close();
//         // Post‑condition: both fields must be null.
//         assertFieldIsNull("address");
//         assertFieldIsNull("ds");
//     }

    /**
     * Group: closeResetsInternalState
     *
     * Ensure that calling {@code close()} on a freshly created instance
     * does not throw any exception.
     */
//     @Test
//     void closeOnFreshInstanceDoesNotThrow() {
//         assertDoesNotThrow(() -> sos.close(), "close() should be safe to call on a newly created instance");
//     }

    /**
     * Group: closeIsIdempotent
     *
     * The method should be safe to call multiple times – the internal state
     * stays null and no exception is raised.
     */
//     @Test
//     void closeIsIdempotent_multipleCalls() throws ReflectiveOperationException {
//         // First call – normal behaviour.
//         assertDoesNotThrow(() -> sos.close());
//         assertFieldIsNull("address");
//         assertFieldIsNull("ds");
//         // Second call – should be a no‑op and not throw.
//         assertDoesNotThrow(() -> sos.close());
//         // Fields must still be null.
//         assertFieldIsNull("address");
//         assertFieldIsNull("ds");
//     }

    /**
     * Group: closeAfterWriteDoesNotAffectSubsequentOperations
     *
     * After a successful write, closing the stream must render it unusable.
     * The subsequent write should fail with {@link NullPointerException}.
     */
//     @Test
//     void writeAfterCloseThrowsNPE() throws IOException {
//         // Write a single byte – this should succeed because the socket is alive.
//         assertDoesNotThrow(() -> sos.write(0));
//         // Close the stream.
//         sos.close();
//         // Any further write must fail due to cleared internal resources.
//         assertThrows(NullPointerException.class, () -> sos.write(0), "write(int) after close() should throw NullPointerException");
//     }

    /**
     * Group: closeAfterWriteDoesNotAffectSubsequentOperations
     *
     * After closing, calling {@code flush()} must also fail because the
     * underlying {@link DatagramSocket} reference is null.
     */
//     @Test
//     void flushAfterCloseThrowsNPE() throws IOException {
//         // Ensure the stream works before closing.
//         assertDoesNotThrow(() -> sos.flush());
//         // Close the stream.
//         sos.close();
//         // Flush should now throw NPE.
//         assertThrows(NullPointerException.class, () -> sos.flush(), "flush() after close() should throw NullPointerException");
//     }

    /**
     * Sends a single byte as a UDP datagram.
     *
     * @param b the byte to send (only the low eight bits are used)
     * @throws IOException          if an I/O error occurs while sending
     * @throws NullPointerException if the stream has been closed
     */
    @Override
    public void write(int b) throws IOException {
        // The tests expect a NPE when the stream is closed.
        if (address == null || ds == null) {
            throw new NullPointerException("SyslogOutputStream is closed");
        }
        byte[] payload = new byte[] { (byte) b };
        DatagramPacket packet = new DatagramPacket(payload, payload.length, address, port);
        ds.send(packet);
    }

    /**
     * Sends a sub‑array of bytes as a UDP datagram.
     *
     * @param b   the data buffer
     * @param off the start offset in the buffer
     * @param len the number of bytes to send
     * @throws IOException          if an I/O error occurs while sending
     * @throws NullPointerException if the stream has been closed
     */
    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        if (address == null || ds == null) {
            throw new NullPointerException("SyslogOutputStream is closed");
        }
        // Defensive checks – they are not required for the tests but make the
        // implementation robust.
        if (b == null) {
            throw new NullPointerException("byte array is null");
        }
        if (off < 0 || len < 0 || off + len > b.length) {
            throw new IndexOutOfBoundsException("Invalid offset/length");
        }
        DatagramPacket packet = new DatagramPacket(b, off, len, address, port);
        ds.send(packet);
    }

    /**
     * Flushes the stream.  For a UDP based stream there is nothing to flush,
     * but the method must still throw {@link NullPointerException} when the
     * stream is closed, as required by the unit tests.
     *
     * @throws NullPointerException if the stream has been closed
     */
    @Override
    public void flush() {
        if (address == null || ds == null) {
            throw new NullPointerException("SyslogOutputStream is closed");
        }
        // No buffering – nothing to do.
    }

    /**
     * Closes the underlying socket and clears internal references.
     * The method is idempotent – calling it multiple times has no effect
     * after the first invocation.
     */
    @Override
    public void close() {
        // Close the socket if it is still open.
        if (ds != null) {
            try {
                ds.close();
            } finally {
                // Ensure fields are cleared even if close() throws.
                ds = null;
                address = null;
            }
        } else {
            // Even if the socket is already null we still clear the address
            // to guarantee idempotent behaviour.
            address = null;
        }
    }
}