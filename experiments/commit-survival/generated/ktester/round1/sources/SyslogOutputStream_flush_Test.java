package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.ByteArrayOutputStream;

@ExtendWith(MockitoExtension.class)
class SyslogOutputStream_flush_Test {

    private static final String HOST = "127.0.0.1";

    private static final int PORT = 514;

    private SyslogOutputStream syslogOutputStream;

    @Mock
    private DatagramSocket mockSocket;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // create a real instance (it creates its own DatagramSocket which we will replace)
        syslogOutputStream = new SyslogOutputStream(HOST, PORT);
        injectMockSocket();
        // The constructor creates its own DatagramSocket – we replace it with a mock.
        syslogOutputStream = new SyslogOutputStream(HOST, PORT);
        setDatagramSocketField(mockSocket);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Ensure the stream is closed after each test.
        syslogOutputStream.close();
        syslogOutputStream.close();
    }

    /**
     * Helper to replace the private {@code ds} field with a mock.
     */
    private void injectMockSocket() throws Exception {
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        dsField.set(syslogOutputStream, mockSocket);
    }

    /**
     * Helper to obtain the private {@code baos} field for assertions.
     */
    private ByteArrayOutputStream getBaos() throws Exception {
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        return (ByteArrayOutputStream) baosField.get(syslogOutputStream);
    }

    /**
     * Helper to replace the private {@code ds} field with a mock (or null).
     */
    private void setDatagramSocketField(Object value) throws Exception {
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        dsField.set(syslogOutputStream, value);
    }

    /**
     * Helper to replace the private {@code address} field.
     */
    private void setInetAddressField(InetAddress address) throws Exception {
        Field addressField = SyslogOutputStream.class.getDeclaredField("address");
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
        // write more than MAX_LEN (1024) bytes
        byte[] largePayload = new byte[2000];
        for (int i = 0; i < largePayload.length; i++) {
            largePayload[i] = (byte) (i % 256);
        }
        syslogOutputStream.write(largePayload);
        // keep a reference to the original ByteArrayOutputStream
        ByteArrayOutputStream originalBaos = getBaos();
        // when
        syslogOutputStream.flush();
        // then
        // verify a packet was sent
        verify(mockSocket, times(1)).send(any(DatagramPacket.class));
        // a new ByteArrayOutputStream should have been created because size > MAX_LEN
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
        // then: no interaction with the mock (it is null) and buffer cleared
        verifyNoInteractions(mockSocket);
        assertEquals(0, getBaos().size(), "Buffer must be cleared even when socket is null");
        // the same ByteArrayOutputStream instance should be reused (reset, not new)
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
        // when/then: flush should complete without throwing and no send attempted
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
        // 10 bytes
        byte[] payload = "0123456789".getBytes();
        syslogOutputStream.write(payload);
        ByteArrayOutputStream originalBaos = getBaos();
        // when
        syslogOutputStream.flush();
        // then: packet sent
        ArgumentCaptor<DatagramPacket> captor = ArgumentCaptor.forClass(DatagramPacket.class);
        verify(mockSocket, times(1)).send(captor.capture());
        DatagramPacket sent = captor.getValue();
        assertArrayEquals(payload, sent.getData(), "Sent packet must contain the original payload");
        // buffer instance unchanged and reset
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
}
