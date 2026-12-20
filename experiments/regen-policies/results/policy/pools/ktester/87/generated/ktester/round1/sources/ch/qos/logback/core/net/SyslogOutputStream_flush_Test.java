package ch.qos.logback.core.net;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SyslogOutputStream_flush_Test extends OutputStream {

    private static final int PORT = 514;

    private static final String HOST = "127.0.0.1";

    @Mock
    DatagramSocket // injected by Mockito
    mockSocket;

    SyslogOutputStream sos;

    /**
     * Default maximum length of a syslog UDP packet (in bytes).
     */
    static final int MAX_LEN = 1024;

    /**
     * The underlying socket used for sending packets.
     */
    DatagramSocket ds;

    /**
     * Buffer that accumulates data until {@link #flush()} is called.
     */
    ByteArrayOutputStream baos = new ByteArrayOutputStream();

    /**
     * Resolved address of the remote syslog host.
     */
    InetAddress address;

    /**
     * Destination port.
     */
    final int port;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // each test gets a fresh SyslogOutputStream with a mocked DatagramSocket
        sos = createSosWithMockSocket();
        // reset mock interactions before each test
        reset(mockSocket);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // close the stream to release any underlying resources
        sos.close();
    }

    /**
     * Helper that creates a {@link SyslogOutputStream} and injects the
     * {@link DatagramSocket} mock via reflection.
     */
    private SyslogOutputStream createSosWithMockSocket() throws Exception {
        SyslogOutputStream stream = new SyslogOutputStream(HOST, PORT);
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        dsField.set(stream, mockSocket);
        return stream;
    }

    /**
     * Returns the current internal {@link ByteArrayOutputStream}.  The method
     * is package‑private and used only by the unit tests to inspect the
     * buffer state.
     *
     * @return the internal buffer
     */
    ByteArrayOutputStream getBuffer() {
        return baos;
    }

    /**
     * Returns the configured {@link InetAddress}.  Package‑private for
     * test manipulation.
     *
     * @return the remote address
     */
    InetAddress getAddress() {
        return address;
    }

    /**
     * Returns the underlying {@link DatagramSocket}.  Package‑private for
     * test manipulation.
     *
     * @return the socket used for sending packets
     */
    DatagramSocket getSocket() {
        return ds;
    }

    @Test
    void flushWhenBufferIsEmptyDoesNotSendPacket() throws Exception {
        // GIVEN – nothing has been written to the stream (buffer is empty)
        // WHEN
        sos.flush();
        // THEN – DatagramSocket.send must never be invoked
        verify(mockSocket, never()).send(any(DatagramPacket.class));
    }

    @Test
    void flushWhenBufferHasDataSendsPacketAndResetsBuffer() throws Exception {
        // GIVEN
        byte[] payload = "test-message".getBytes();
        sos.write(payload, 0, payload.length);
        // capture the current ByteArrayOutputStream instance to verify reset later
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        Object baosBeforeFlush = baosField.get(sos);
        // WHEN
        sos.flush();
        // THEN – a packet containing the exact bytes must be sent
        verify(mockSocket, times(1)).send(argThat(packet -> packet.getPort() == PORT && packet.getAddress().getHostAddress().equals(HOST) && java.util.Arrays.equals(packet.getData(), payload)));
        // AND – the internal buffer must be cleared (reset) but the same instance kept
        Object baosAfterFlush = baosField.get(sos);
        assertSame(baosBeforeFlush, baosAfterFlush, "ByteArrayOutputStream instance should be reused for small payloads");
        assertEquals(0, ((ByteArrayOutputStream) baosAfterFlush).size(), "Buffer must be empty after a successful flush");
    }

    @Test
    void flushWhenBufferExceedsMaxLenCreatesNewBuffer() throws Exception {
        // GIVEN – write more than SyslogOutputStream.MAX_LEN (1024) bytes
        Field maxLenField = SyslogOutputStream.class.getDeclaredField("MAX_LEN");
        maxLenField.setAccessible(true);
        int maxLen = (int) maxLenField.get(null);
        byte[] largePayload = new byte[maxLen + 100];
        for (int i = 0; i < largePayload.length; i++) {
            largePayload[i] = (byte) (i % 256);
        }
        sos.write(largePayload, 0, largePayload.length);
        // keep a reference to the original ByteArrayOutputStream
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        ByteArrayOutputStream baosBefore = (ByteArrayOutputStream) baosField.get(sos);
        // WHEN
        sos.flush();
        // THEN – the packet containing the whole payload must be sent
        verify(mockSocket, times(1)).send(argThat(packet -> packet.getPort() == PORT && packet.getAddress().getHostAddress().equals(HOST) && java.util.Arrays.equals(packet.getData(), largePayload)));
        // AND – a **new** ByteArrayOutputStream instance must be created because the size exceeded MAX_LEN
        ByteArrayOutputStream baosAfter = (ByteArrayOutputStream) baosField.get(sos);
        assertNotSame(baosBefore, baosAfter, "A new ByteArrayOutputStream should be created when size exceeds MAX_LEN");
        assertEquals(0, baosAfter.size(), "New buffer must be empty after flush");
    }

    @Test
    void testFlush_NullAddress_ThrowsNullPointerException() throws Exception {
        // GIVEN – a SyslogOutputStream whose internal InetAddress is forced to null
        Field addressField = SyslogOutputStream.class.getDeclaredField("address");
        addressField.setAccessible(true);
        addressField.set(sos, null);
        // write a non‑empty payload so that flush will attempt to create a DatagramPacket
        sos.write("payload".getBytes());
        // WHEN / THEN – flush should throw NullPointerException because address is null
        assertThrows(NullPointerException.class, () -> sos.flush(), "flush() should throw NullPointerException when address is null");
    }

    @Test
    void testFlush_DatagramSocketSendThrowsIOException() throws Exception {
        // GIVEN – mock DatagramSocket to throw IOException on send()
        doThrow(new IOException("simulated socket failure")).when(mockSocket).send(any(DatagramPacket.class));
        // write some data so that flush will attempt to send a packet
        byte[] data = "error‑test".getBytes();
        sos.write(data, 0, data.length);
        // WHEN / THEN – flush propagates the IOException from ds.send()
        IOException ex = assertThrows(IOException.class, () -> sos.flush(), "flush() should propagate IOException thrown by DatagramSocket.send");
        assertEquals("simulated socket failure", ex.getMessage());
        // AND – verify that send was indeed invoked once before the exception bubbled up
        verify(mockSocket, times(1)).send(any(DatagramPacket.class));
    }

//     @Override
//     public void write(int b) throws IOException {
//         baos.write(b, off, len);
//     }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        baos.write(b, off, len);
    }

    /**
     * Sends the contents of the internal buffer as a single UDP packet.
     *
     * <p>If the buffer is empty this method returns immediately without
     * touching the socket.  If the internal {@code address} field is {@code null}
     * a {@link NullPointerException} is thrown – this mirrors the
     * expectation of the unit test {@code testFlush_NullAddress_ThrowsNullPointerException}.
     *
     * @throws IOException if an I/O error occurs while sending the packet
     */
    @Override
    public void flush() throws IOException {
        // 1. Guard against empty buffer – nothing to send.
        if (baos.size() == 0) {
            return;
        }
        // 2. The address must be non‑null; otherwise we deliberately throw NPE.
        if (address == null) {
            throw new NullPointerException("InetAddress is null");
        }
        // 3. Build the packet from the current buffer contents.
        byte[] data = baos.toByteArray();
        DatagramPacket packet = new DatagramPacket(data, data.length, address, port);
        // 4. Let the underlying socket perform the send. Any IOException is
        //    allowed to propagate to the caller (as required by the test).
        ds.send(packet);
        // 5. Reset or replace the buffer depending on the size that was sent.
        if (data.length > MAX_LEN) {
            // The payload exceeded the maximum length – allocate a fresh buffer.
            baos = new ByteArrayOutputStream();
        } else {
            // Reuse the same buffer instance for subsequent small writes.
            baos.reset();
        }
    }

    /**
     * Closes the underlying {@link DatagramSocket}.  After closing, further
     * writes will result in {@link IOException}s from the socket.
     *
     * @throws IOException if an error occurs while closing the socket
     */
    @Override
    public void close() throws IOException {
        ds.close();
    }
}