package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import java.io.IOException;
import java.net.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.io.ByteArrayOutputStream;
import java.util.Arrays;

class SyslogOutputStream_flush_Test {

    private static final int RECEIVE_TIMEOUT_MS = 500;

    /**
     * socket that receives the datagram sent by SyslogOutputStream
     */
    private DatagramSocket receiver;

    /**
     * the instance under test
     */
    private SyslogOutputStream syslogOutputStream;

    /**
     * the port on which the receiver socket is listening (also used by the SOS)
     */
    private int port;

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a datagram socket that will listen on a free port
        // binds to an OS‑chosen free port
        receiver = new DatagramSocket();
        // to avoid blocking forever
        receiver.setSoTimeout(RECEIVE_TIMEOUT_MS);
        port = receiver.getLocalPort();
        // SyslogOutputStream will send to localhost on the same port
        syslogOutputStream = new SyslogOutputStream("127.0.0.1", port);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Close the resources created in set‑up
        if (syslogOutputStream != null) {
            syslogOutputStream.close();
        }
        if (receiver != null && !receiver.isClosed()) {
            receiver.close();
        }
    }

    /**
     * Sets a private field of {@code syslogOutputStream} via reflection.
     */
    private void setPrivateField(String name, Object value) throws Exception {
        Field f = SyslogOutputStream.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(syslogOutputStream, value);
    }

    /**
     * Retrieves a private field value via reflection.
     */
    private Object getPrivateField(String name) throws Exception {
        Field f = SyslogOutputStream.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(syslogOutputStream);
    }

    /**
     * Verify that a non‑empty buffer results in a datagram being sent and that the
     * internal buffer is cleared after the call.
     */
    @Test
    void flush_sendsPacketWhenDataPresent() throws Exception {
        // GIVEN – a small message written to the stream
        String msg = "hello syslog";
        byte[] data = msg.getBytes();
        syslogOutputStream.write(data, 0, data.length);
        // WHEN – flush is invoked
        syslogOutputStream.flush();
        // THEN – a packet is received that contains exactly the written bytes
        byte[] buf = new byte[1024];
        DatagramPacket packet = new DatagramPacket(buf, buf.length);
        // will throw SocketTimeoutException if nothing is sent
        receiver.receive(packet);
        assertEquals(port, packet.getPort(), "packet should be addressed to the expected port");
        assertEquals(InetAddress.getByName("127.0.0.1"), packet.getAddress(), "packet should be addressed to localhost");
        assertArrayEquals(data, Arrays.copyOfRange(packet.getData(), 0, packet.getLength()), "the payload of the sent packet must match the data written to the stream");
    }

    /**
     * Verify that flushing an empty buffer does **not** result in a datagram being sent.
     */
    @Test
    void flush_doesNotSendWhenBufferIsEmpty() throws Exception {
        // GIVEN – nothing written to the stream (buffer stays empty)
        // WHEN – flush is invoked
        syslogOutputStream.flush();
        // THEN – no packet should be received (timeout expected)
        byte[] buf = new byte[1024];
        DatagramPacket packet = new DatagramPacket(buf, buf.length);
        assertThrows(SocketTimeoutException.class, () -> receiver.receive(packet), "flush on an empty buffer must not send any datagram");
    }

    /**
     * Verify that after flushing a buffer whose size exceeds {@code MAX_LEN},
     * the internal buffer is replaced, i.e. subsequent writes are not concatenated
     * with the previous large payload.
     */
    @Test
    void flush_resetsBufferAfterLargeMessage() throws Exception {
        // GIVEN – a payload larger than SyslogOutputStream.MAX_LEN (1024)
        byte[] largePayload = new byte[1500];
        for (int i = 0; i < largePayload.length; i++) {
            largePayload[i] = (byte) (i % 128);
        }
        syslogOutputStream.write(largePayload, 0, largePayload.length);
        // first flush – should send the large payload
        syslogOutputStream.flush();
        // receive the first packet
        byte[] buf1 = new byte[2000];
        DatagramPacket packet1 = new DatagramPacket(buf1, buf1.length);
        receiver.receive(packet1);
        assertEquals(largePayload.length, packet1.getLength(), "first packet must contain the whole large payload");
        // GIVEN – a second, small message after the large one
        String secondMsg = "second";
        byte[] secondPayload = secondMsg.getBytes();
        syslogOutputStream.write(secondPayload, 0, secondPayload.length);
        // second flush – should contain only the second payload
        syslogOutputStream.flush();
        // receive the second packet
        byte[] buf2 = new byte[1024];
        DatagramPacket packet2 = new DatagramPacket(buf2, buf2.length);
        receiver.receive(packet2);
        assertEquals(secondPayload.length, packet2.getLength(), "second packet must contain only the data written after the large flush");
        assertArrayEquals(secondPayload, Arrays.copyOfRange(packet2.getData(), 0, packet2.getLength()), "payload of the second packet must match the second message");
    }

    @Test
    void flushWhenBufferIsEmpty() throws Exception {
        // -------------------------------------------------------------
        // Group: flushWhenBufferIsEmpty
        // Description: empty baos, ds is non‑null (real socket from setup)
        // Expected: DatagramSocket.send is never invoked; method returns.
        // -------------------------------------------------------------
        // Ensure buffer is empty – nothing written.
        // Spy on the real DatagramSocket to verify no send().
        DatagramSocket spyDs = Mockito.spy(receiver);
        setPrivateField("ds", spyDs);
        syslogOutputStream.flush();
        // verify that send() was never called
        Mockito.verify(spyDs, Mockito.never()).send(Mockito.any(DatagramPacket.class));
    }

    @Test
    void flushWhenBufferIsEmptyAndSocketIsNull() throws Exception {
        // -------------------------------------------------------------
        // Group: flushWhenBufferIsEmptyAndSocketIsNull
        // Description: empty baos, ds == null.
        // Expected: method returns normally without NPE.
        // -------------------------------------------------------------
        // explicitly nullify the socket
        setPrivateField("ds", null);
        // No exception expected
        assertDoesNotThrow(() -> syslogOutputStream.flush(), "flush on empty buffer with null socket must not throw");
    }

    @Test
    void flushWithSmallPayloadAndSocketPresent() throws Exception {
        // -------------------------------------------------------------
        // Group: flushWithSmallPayloadAndSocketPresent
        // Description: write short payload, ds is a mock.
        // Expected: send() invoked once with matching payload; baos cleared.
        // -------------------------------------------------------------
        // Create a mock DatagramSocket and inject it
        DatagramSocket mockDs = Mockito.mock(DatagramSocket.class);
        setPrivateField("ds", mockDs);
        byte[] payload = "hello".getBytes();
        syslogOutputStream.write(payload, 0, payload.length);
        syslogOutputStream.flush();
        // Capture the packet sent to the mock
        ArgumentCaptor<DatagramPacket> captor = ArgumentCaptor.forClass(DatagramPacket.class);
        Mockito.verify(mockDs, Mockito.times(1)).send(captor.capture());
        DatagramPacket sent = captor.getValue();
        assertArrayEquals(payload, Arrays.copyOfRange(sent.getData(), 0, sent.getLength()), "packet payload must match the data written to the stream");
        // Verify that the internal baos has been reset (size == 0)
        ByteArrayOutputStream baosAfter = (ByteArrayOutputStream) getPrivateField("baos");
        assertEquals(0, baosAfter.size(), "baos should be empty after successful flush");
    }

    @Test
    void flushWithSmallPayloadAndSocketNull() throws Exception {
        // -------------------------------------------------------------
        // Group: flushWithSmallPayloadAndSocketNull
        // Description: write short payload, ds == null.
        // Expected: no exception, baos cleared.
        // -------------------------------------------------------------
        setPrivateField("ds", null);
        byte[] payload = "world".getBytes();
        syslogOutputStream.write(payload, 0, payload.length);
        assertDoesNotThrow(() -> syslogOutputStream.flush(), "flush with non‑empty buffer and null socket must not throw");
        // Verify baos cleared
        ByteArrayOutputStream baosAfter = (ByteArrayOutputStream) getPrivateField("baos");
        assertEquals(0, baosAfter.size(), "baos should be empty after flush even when socket is null");
    }

    @Test
    void flushWithLargePayloadExceedingMaxLen() throws Exception {
        // -------------------------------------------------------------
        // Group: flushWithLargePayloadExceedingMaxLen
        // Description: write >1024 bytes, ds is a mock.
        // Expected: send() invoked once with full payload; baos replaced.
        // -------------------------------------------------------------
        DatagramSocket mockDs = Mockito.mock(DatagramSocket.class);
        setPrivateField("ds", mockDs);
        byte[] largePayload = new byte[1500];
        for (int i = 0; i < largePayload.length; i++) {
            largePayload[i] = (byte) (i % 256);
        }
        // Keep reference to the original baos
        ByteArrayOutputStream originalBaos = (ByteArrayOutputStream) getPrivateField("baos");
        syslogOutputStream.write(largePayload, 0, largePayload.length);
        syslogOutputStream.flush();
        // Verify send called once with the large payload
        ArgumentCaptor<DatagramPacket> captor = ArgumentCaptor.forClass(DatagramPacket.class);
        Mockito.verify(mockDs, Mockito.times(1)).send(captor.capture());
        DatagramPacket sent = captor.getValue();
        assertEquals(largePayload.length, sent.getLength(), "sent packet must contain the full large payload");
        assertArrayEquals(largePayload, Arrays.copyOfRange(sent.getData(), 0, sent.getLength()), "packet data must match the written large payload");
        // Verify that a new ByteArrayOutputStream instance was created
        ByteArrayOutputStream baosAfter = (ByteArrayOutputStream) getPrivateField("baos");
        assertNotSame(originalBaos, baosAfter, "baos reference should be replaced after flushing a payload larger than MAX_LEN");
        assertEquals(0, baosAfter.size(), "new baos must be empty");
    }

    @Test
    void flushWithLargePayloadAndSocketNull() throws Exception {
        // -------------------------------------------------------------
        // Group: flushWithLargePayloadAndSocketNull
        // Description: write >1024 bytes, ds == null.
        // Expected: no exception, baos replaced.
        // -------------------------------------------------------------
        setPrivateField("ds", null);
        byte[] largePayload = new byte[1500];
        for (int i = 0; i < largePayload.length; i++) {
            largePayload[i] = (byte) (i % 128);
        }
        ByteArrayOutputStream originalBaos = (ByteArrayOutputStream) getPrivateField("baos");
        syslogOutputStream.write(largePayload, 0, largePayload.length);
        assertDoesNotThrow(() -> syslogOutputStream.flush(), "flush with large payload and null socket must not throw");
        ByteArrayOutputStream baosAfter = (ByteArrayOutputStream) getPrivateField("baos");
        assertNotSame(originalBaos, baosAfter, "baos should be replaced even when socket is null");
        assertEquals(0, baosAfter.size(), "new baos must be empty");
    }

    @Test
    void flushPropagatesIOExceptionFromSocket() throws Exception {
        // -------------------------------------------------------------
        // Group: flushPropagatesIOExceptionFromSocket
        // Description: mock DatagramSocket.send throws IOException.
        // Expected: IOException propagates out of flush().
        // -------------------------------------------------------------
        DatagramSocket mockDs = Mockito.mock(DatagramSocket.class);
        Mockito.doThrow(new IOException("simulated I/O error")).when(mockDs).send(Mockito.any(DatagramPacket.class));
        setPrivateField("ds", mockDs);
        byte[] payload = "boom".getBytes();
        syslogOutputStream.write(payload, 0, payload.length);
        IOException thrown = assertThrows(IOException.class, () -> syslogOutputStream.flush(), "flush should propagate IOException from DatagramSocket.send");
        assertEquals("simulated I/O error", thrown.getMessage());
    }

    @Test
    void flushWhenAddressIsNull() throws Exception {
        // -------------------------------------------------------------
        // Group: flushWhenAddressIsNull
        // Description: address field set to null, non‑empty payload.
        // Expected: NullPointerException from DatagramPacket constructor.
        // -------------------------------------------------------------
        setPrivateField("address", null);
        byte[] payload = "test".getBytes();
        syslogOutputStream.write(payload, 0, payload.length);
        NullPointerException npe = assertThrows(NullPointerException.class, () -> syslogOutputStream.flush(), "flush should throw NPE when address is null");
        // Message may be null; we only verify the type.
    }

    @Test
    void flushWhenPortIsNegative() throws Exception {
        // -------------------------------------------------------------
        // Group: flushWhenPortIsNegative
        // Description: set port to -1 via reflection.
        // Expected: IllegalArgumentException from DatagramPacket constructor.
        // -------------------------------------------------------------
        setPrivateField("port", -1);
        byte[] payload = "negative".getBytes();
        syslogOutputStream.write(payload, 0, payload.length);
        IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> syslogOutputStream.flush(), "flush should throw IllegalArgumentException for negative port");
        // Verify that the exception message mentions the port range (optional)
        assertTrue(iae.getMessage().contains("-1") || iae.getMessage().contains("port"), "exception message should reference the invalid port");
    }

    @Test
    void flushWhenPortExceedsMax() throws Exception {
        // -------------------------------------------------------------
        // Group: flushWhenPortExceedsMax
        // Description: set port to 70000 (> 65535).
        // Expected: IllegalArgumentException from DatagramPacket constructor.
        // -------------------------------------------------------------
        setPrivateField("port", 70000);
        byte[] payload = "overflow".getBytes();
        syslogOutputStream.write(payload, 0, payload.length);
        IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> syslogOutputStream.flush(), "flush should throw IllegalArgumentException for out‑of‑range port");
        assertTrue(iae.getMessage().contains("70000") || iae.getMessage().contains("port"), "exception message should reference the invalid port");
    }

    @Test
    void flushPropagatesSocketExceptionFromSocket() throws Exception {
        // -------------------------------------------------------------
        // Group: flushPropagatesSocketExceptionFromSocket
        // Description: mock DatagramSocket.send throws SocketException.
        // Expected: SocketException (subclass of IOException) propagates.
        // -------------------------------------------------------------
        DatagramSocket mockDs = Mockito.mock(DatagramSocket.class);
        Mockito.doThrow(new SocketException("simulated socket error")).when(mockDs).send(Mockito.any(DatagramPacket.class));
        setPrivateField("ds", mockDs);
        byte[] payload = "socket".getBytes();
        syslogOutputStream.write(payload, 0, payload.length);
        SocketException thrown = assertThrows(SocketException.class, () -> syslogOutputStream.flush(), "flush should propagate SocketException from DatagramSocket.send");
        assertEquals("simulated socket error", thrown.getMessage());
    }
}
