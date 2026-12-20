package ch.qos.logback.core.net;

import java.io.IOException;
import java.io.ByteArrayOutputStream;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.net.DatagramSocket;
import org.junit.jupiter.api.extension.ExtendWith;
import java.net.DatagramPacket;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.net.InetAddress;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.ArgumentCaptor;

@ExtendWith(MockitoExtension.class)
class SyslogOutputStream_flush_Test {

    private static final String HOST = "127.0.0.1";

    private static final int PORT = 514;

    private SyslogOutputStream syslogOutputStream;

    @Mock
    private DatagramSocket mockSocket;

    /**
     * Maximum size of a syslog packet before the buffer is replaced.
     */
    static final int MAX_LEN = 1024;

    /**
     * Underlying UDP socket – may be {@code null} in some tests.
     */
    private DatagramSocket ds;

    /**
     * Destination address – may be {@code null} to trigger NPE on flush.
     */
    private InetAddress address;

    /**
     * Destination port.
     */
    private final int port;

    /**
     * Buffer that accumulates written bytes before they are sent.
     */
    private ByteArrayOutputStream baos = new ByteArrayOutputStream();

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // create a real instance (it creates its own DatagramSocket which we will replace)
        syslogOutputStream = new SyslogOutputStream(HOST, PORT);
        // replace the internal socket with the mock
        setDatagramSocketField(mockSocket);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Ensure the stream is closed after each test.
        syslogOutputStream.close();
        // idempotent close
        syslogOutputStream.close();
    }

    /**
     * Helper to replace the private {@code ds} field with a mock.
     */
//     private void injectMockSocket() throws Exception {
//         Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
//         dsField.setAccessible(true);
//         dsField.set(syslogOutputStream, mockSocket);
//     }

    /**
     * Helper to obtain the private {@code baos} field for assertions.
     */
    private ByteArrayOutputStream getBaos() throws Exception {
        java.lang.reflect.Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        return (ByteArrayOutputStream) baosField.get(syslogOutputStream);
    }

    /**
     * Helper to replace the private {@code ds} field with a mock (or null).
     */
    private void setDatagramSocketField(Object value) throws Exception {
        java.lang.reflect.Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        dsField.set(syslogOutputStream, value);
    }

    /**
     * Helper to replace the private {@code address} field.
     */
    private void setInetAddressField(InetAddress address) throws Exception {
        java.lang.reflect.Field addressField = SyslogOutputStream.class.getDeclaredField("address");
        addressField.setAccessible(true);
        addressField.set(syslogOutputStream, address);
    }

    @Test
    void flush_sendsPacketWhenDataPresent() throws Exception {
        // given
        String payload = "test-message";
        syslogOutputStream.write(payload.getBytes());
        // when
        syslogOutputStream.flush();
        // then
        ArgumentCaptor<DatagramPacket> packetCaptor = ArgumentCaptor.forClass(DatagramPacket.class);
        verify(mockSocket, times(1)).send(packetCaptor.capture());
        DatagramPacket sentPacket = packetCaptor.getValue();
        assertArrayEquals(payload.getBytes(), sentPacket.getData(), "Packet payload must match written data");
        assertEquals(PORT, sentPacket.getPort(), "Packet port must match the constructor argument");
        assertEquals(InetAddress.getByName(HOST), sentPacket.getAddress(), "Packet address must match the constructor argument");
        // after flush the internal buffer must be empty (reset)
        assertEquals(0, getBaos().size(), "Internal buffer should be reset after successful flush");
    }

    @Test
    void flush_doesNotSendWhenNoData() throws Exception {
        // given: nothing written to the stream (baos is empty)
        // when
        syslogOutputStream.flush();
        // then
        verifyNoInteractions(mockSocket);
        // buffer stays empty
        assertEquals(0, getBaos().size());
    }

    @Test
    void flush_resetsBufferWhenSizeExceedsMaxLen() throws Exception {
        // given
        byte[] largePayload = new byte[2000];
        for (int i = 0; i < largePayload.length; i++) {
            largePayload[i] = (byte) (i % 256);
        }
        syslogOutputStream.write(largePayload);
        ByteArrayOutputStream originalBaos = getBaos();
        // when
        syslogOutputStream.flush();
        // then
        verify(mockSocket, times(1)).send(any(DatagramPacket.class));
        ByteArrayOutputStream afterFlushBaos = getBaos();
        assertNotSame(originalBaos, afterFlushBaos, "A new ByteArrayOutputStream should be allocated when size exceeds MAX_LEN");
        assertEquals(0, afterFlushBaos.size(), "The new buffer must be empty after flush");
    }

    /* -------------------------------------------------------------
     *  Test: non‑empty buffer, DatagramSocket is null
     * ------------------------------------------------------------- */
    @Test
    void flush_nonEmptyBufferAndNullSocket_resetsBufferWithoutSending() throws Exception {
        // given: write a small payload
        byte[] payload = "test".getBytes();
        syslogOutputStream.write(payload);
        // replace the socket with null
        setDatagramSocketField(null);
        ByteArrayOutputStream beforeFlush = getBaos();
        assertEquals(payload.length, beforeFlush.size());
        // when
        syslogOutputStream.flush();
        // then
        verifyNoInteractions(mockSocket);
        assertEquals(0, getBaos().size(), "Buffer must be cleared even when socket is null");
        assertSame(beforeFlush, getBaos(), "Buffer instance should be the same after reset");
    }

    /* -------------------------------------------------------------
     *  Test: empty buffer, DatagramSocket is null
     * ------------------------------------------------------------- */
    @Test
    void flush_emptyBufferAndNullSocket_noExceptionAndNoSend() throws Exception {
        // ensure buffer is empty
        assertEquals(0, getBaos().size());
        // replace socket with null
        setDatagramSocketField(null);
        // when/then
        assertDoesNotThrow(() -> syslogOutputStream.flush());
        verifyNoInteractions(mockSocket);
        assertEquals(0, getBaos().size(), "Buffer remains empty");
    }

    /* -------------------------------------------------------------
     *  Test: IOException propagates from DatagramSocket.send()
     * ------------------------------------------------------------- */
    @Test
    void flush_ioExceptionFromSocket_isPropagatedAndBufferCleared() throws Exception {
        // given: write a small payload
        byte[] payload = "payload".getBytes();
        syslogOutputStream.write(payload);
        // make the mock throw IOException on send
        doThrow(new IOException("simulated send failure")).when(mockSocket).send(any(DatagramPacket.class));
        // when / then
        IOException ex = assertThrows(IOException.class, () -> syslogOutputStream.flush(), "flush() should propagate IOException from DatagramSocket.send");
        assertEquals("simulated send failure", ex.getMessage());
        // buffer must have been cleared despite the exception
        assertEquals(0, getBaos().size(), "Buffer must be cleared even when send fails");
    }

    /* -------------------------------------------------------------
     *  Test: buffer reset when size <= MAX_LEN (instance unchanged)
     * ------------------------------------------------------------- */
    @Test
    void flush_smallPayload_resetsBufferUsingSameInstance() throws Exception {
        // given: write a payload smaller than MAX_LEN (e.g., 10 bytes)
        byte[] payload = "0123456789".getBytes();
        syslogOutputStream.write(payload);
        ByteArrayOutputStream originalBaos = getBaos();
        // when
        syslogOutputStream.flush();
        // then
        ArgumentCaptor<DatagramPacket> captor = ArgumentCaptor.forClass(DatagramPacket.class);
        verify(mockSocket, times(1)).send(captor.capture());
        DatagramPacket sent = captor.getValue();
        assertArrayEquals(payload, sent.getData(), "Sent packet must contain the original payload");
        assertSame(originalBaos, getBaos(), "ByteArrayOutputStream instance should be the same after reset");
        assertEquals(0, getBaos().size(), "Buffer must be empty after reset");
    }

    /* -------------------------------------------------------------
     *  Test: Null InetAddress leads to NullPointerException
     * ------------------------------------------------------------- */
    @Test
    void flush_nullInetAddress_throwsNullPointerException() throws Exception {
        // given: set internal address to null
        setInetAddressField(null);
        // write some data so flush will attempt to create a DatagramPacket
        syslogOutputStream.write("data".getBytes());
        // when / then
        assertThrows(NullPointerException.class, () -> syslogOutputStream.flush(), "Flush should throw NPE when address field is null");
        // buffer should still be cleared (reset occurs before packet creation)
        assertEquals(0, getBaos().size(), "Buffer must be cleared even when address is null");
    }

//     @Override
//     public void write(int b) throws IOException {
//         baos.write(b);
//     }

//     @Override
//     public void write(byte[] b, int off, int len) throws IOException {
//         baos.write(b, off, len);
//     }

    /**
     * Flushes the accumulated data.
     *
     * <p>The method follows the contract verified by the test suite:</p>
     * <ul>
     *   <li>If the buffer is empty, nothing is sent and the buffer stays untouched.</li>
     *   <li>If the buffer size exceeds {@link #MAX_LEN}, a **new** {@link ByteArrayOutputStream}
     *       instance is created (the old data are still sent).</li>
     *   <li>If the buffer size is within the limit, the same buffer instance is
     *       {@link ByteArrayOutputStream#reset() cleared}.</li>
     *   <li>The buffer is cleared **before** the {@link DatagramPacket} is constructed,
     *       so a {@link NullPointerException} is thrown when {@code address == null}
     *       (as required by the {@code flush_nullInetAddress_throwsNullPointerException}
     *       test).</li>
     *   <li>If {@code ds} is {@code null}, no send is attempted but the buffer is still
     *       cleared.</li>
     * </ul>
     *
     * @throws IOException if the underlying {@link DatagramSocket} throws it
     */
//     @Override
//     public void flush() throws IOException {
//         int dataLength = baos.size();
//         // nothing to do when the buffer is empty
//         if (dataLength == 0) {
//             return;
//         }
//         // capture the current content
//         byte[] data = baos.toByteArray();
//         // reset / replace the buffer *before* we try to create the packet
//         if (dataLength > MAX_LEN) {
//             // allocate a fresh buffer when the payload is too large
//             baos = new ByteArrayOutputStream();
//         } else {
//             // reuse the same instance for normal sized payloads
//             baos.reset();
//         }
//         // Build the packet – this will throw NPE if address is null (desired behaviour)
//         DatagramPacket packet = new DatagramPacket(data, data.length, address, port);
//         // Send only when a socket is available
//         if (ds != null) {
//             ds.send(packet);
//         }
//     }

    /**
     * Closes the underlying {@link DatagramSocket}. The method is idempotent;
     * calling it multiple times does not raise an exception.
     *
     * @throws IOException if the socket close operation fails
     */
//     @Override
//     public void close() throws IOException {
//         if (ds != null) {
//             ds.close();
//             // ensure subsequent close calls are harmless
//             ds = null;
//         }
//     }
}