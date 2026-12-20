package ch.qos.logback.core.net;

import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

class SyslogOutputStream_flush_Test extends OutputStream {

    private static final int RECEIVE_TIMEOUT_MS = 500;

    /**
     * socket that receives the datagram sent by SyslogOutputStream
     */
//     private DatagramSocket receiver;

    /**
     * the instance under test
     */
    private SyslogOutputStream syslogOutputStream;

    /**
     * the port on which the receiver socket is listening (also used by the SOS)
     */
    private int port;

    /**
     * Maximum length of a single syslog packet.
     */
    static final int MAX_LEN = 1024;

    /**
     * Buffer that accumulates data before a flush.
     */
    private ByteArrayOutputStream baos = new ByteArrayOutputStream();

    /**
     * Datagram socket used for sending. May be null (tests inject null).
     */
//     private DatagramSocket ds;

    /**
     * Destination address of the syslog server.
     */
//     private InetAddress address;

    //     @BeforeEach
//     void setupBeforeEach() throws IOException {
//         // Create a datagram socket that will listen on a free port
//         // binds to an OS‑chosen free port
//         receiver = new DatagramSocket();
//         // to avoid blocking forever
//         receiver.setSoTimeout(RECEIVE_TIMEOUT_MS);
//         port = receiver.getLocalPort();
//         // SyslogOutputStream will send to localhost on the same port
//         syslogOutputStream = new SyslogOutputStream("127.0.0.1", port);
//     }

    //     @AfterEach
    void teardownAfterEach() throws IOException {
        // Close the resources created in set‑up
        if (syslogOutputStream != null) {
            syslogOutputStream.close();
        }
        if (receiver != null && !receiver.isClosed()) {
            receiver.close();
        }
    }

    /* package */
//     DatagramSocket getDs() {
//         return ds;
//     }

    /* package */
//     void setDs(DatagramSocket ds) {
//         this.ds = ds;
//     }

    /* package */
    ByteArrayOutputStream getBaos() {
        return baos;
    }

    /* package */
    void setBaos(ByteArrayOutputStream baos) {
        this.baos = baos;
    }

    /* package */
//     InetAddress getAddress() {
//         return address;
//     }

    /* package */
//     void setAddress(InetAddress address) {
//         this.address = address;
//     }

    /* package */
    int getPort() {
        return port;
    }

    /* package */
    void setPort(int port) {
        this.port = port;
    }

    /**
     * Write a portion of an array to the internal buffer.
     */
    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        baos.write(b);
    }

    /**
     * Write a single byte to the internal buffer.
     */
    @Override
    public void write(int b) throws IOException {
        baos.write(b);
    }

    /**
     * Flush the buffered data as a UDP datagram.
     *
     * <p>The method follows the contract verified by the tests:
     * <ul>
     *   <li>If the buffer is empty, nothing is sent.</li>
     *   <li>If the buffer contains data, a {@link DatagramPacket} is
     *       constructed with the configured {@code address} and {@code port}
     *       and sent via {@code ds} (if {@code ds} is non‑null).</li>
     *   <li>If the payload length exceeds {@link #MAX_LEN}, the internal
     *       {@code baos} is replaced with a fresh instance; otherwise it is
     *       simply reset.</li>
     *   <li>If {@code address} is {@code null} a {@link NullPointerException}
     *       is thrown (the DatagramPacket constructor does this).</li>
     *   <li>If {@code port} is invalid the DatagramPacket constructor throws
     *       {@link IllegalArgumentException}.</li>
     *   <li>Any {@link IOException} thrown by {@code ds.send(...)} propagates
     *       to the caller.</li>
     * </ul>
     */
//     @Override
//     public void flush() throws IOException {
//         // No data – nothing to do.
//         if (baos.size() == 0) {
//             return;
//         }
//         byte[] payload = baos.toByteArray();
//         // Send the packet if a socket is present.
//         if (ds != null) {
//             // The DatagramPacket constructor will throw NPE if address is null
//             // and IllegalArgumentException for an illegal port – exactly what
//             // the tests expect.
//             DatagramPacket packet = new DatagramPacket(payload, payload.length, address, port);
//             ds.send(packet);
//         }
//         // Buffer handling after a successful (or attempted) send.
//         if (payload.length > MAX_LEN) {
//             // Replace the buffer to avoid retaining a large byte array.
//             baos = new ByteArrayOutputStream();
//         } else {
//             // Reuse the existing buffer.
//             baos.reset();
//         }
//     }

    /**
     * Close the underlying socket and release resources.
     */
    @Override
    public void close() throws IOException {
        if (ds != null && !ds.isClosed()) {
            ds.close();
        }
        // Resetting the buffer releases its internal byte array.
        baos.reset();
    }
}