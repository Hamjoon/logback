package ch.qos.logback.core.net;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.*;

import static org.junit.Assert.*;

public class SyslogOutputStreamTest {

    private static final String LOCALHOST = "127.0.0.1";

    private DatagramSocket receiverSocket;
    private int receiverPort;

    @Before
    public void setUp() throws Exception {
        // Bind a datagram socket to a free port that will act as the syslog server.
        receiverSocket = new DatagramSocket(0, InetAddress.getByName(LOCALHOST));
        receiverPort = receiverSocket.getLocalPort();
        // Use a short timeout so that tests that expect *no* packet can finish quickly.
        receiverSocket.setSoTimeout(500);
    }

    @After
    public void tearDown() {
        if (receiverSocket != null && !receiverSocket.isClosed()) {
            receiverSocket.close();
        }
    }

    /**
     * Helper that receives a UDP packet and returns its payload as a byte array.
     */
    private byte[] receivePacket() throws IOException {
        byte[] buffer = new byte[65535];
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
        receiverSocket.receive(packet);
        byte[] data = new byte[packet.getLength()];
        System.arraycopy(packet.getData(), packet.getOffset(), data, 0, packet.getLength());
        return data;
    }

    @Test
    public void testWriteByteArrayAndFlushSendsPacket() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        byte[] payload = "hello syslog".getBytes("UTF-8");
        sos.write(payload, 0, payload.length);
        sos.flush();

        byte[] received = receivePacket();
        assertArrayEquals(payload, received);
    }

    @Test
    public void testWriteIntAndFlushSendsPacket() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        String msg = "world";
        for (byte b : msg.getBytes("UTF-8")) {
            sos.write(b);
        }
        sos.flush();

        byte[] received = receivePacket();
        assertArrayEquals(msg.getBytes("UTF-8"), received);
    }

    @Test
    public void testFlushWithoutDataDoesNotSendPacket() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        // No write performed.
        sos.flush();

        // Expect a timeout because no packet should be sent.
        try {
            receivePacket();
            fail("Expected a timeout because no packet should have been sent.");
        } catch (SocketTimeoutException expected) {
            // success
        }
    }

    @Test
    public void testBaosIsResetWhenBelowMaxLen() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);

        ByteArrayOutputStream baosBefore = (ByteArrayOutputStream) baosField.get(sos);
        sos.write("abc".getBytes("UTF-8"));
        sos.flush();

        // After flush the buffer size was <= MAX_LEN, so the same ByteArrayOutputStream instance should be reused.
        ByteArrayOutputStream baosAfter = (ByteArrayOutputStream) baosField.get(sos);
        assertSame("Baos should be the same instance after reset", baosBefore, baosAfter);

        // Verify that a second write after the reset works correctly.
        sos.write("def".getBytes("UTF-8"));
        sos.flush();

        byte[] received = receivePacket();
        assertArrayEquals("def".getBytes("UTF-8"), received);
    }

    @Test
    public void testBaosIsRecreatedWhenAboveMaxLen() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);

        ByteArrayOutputStream baosBefore = (ByteArrayOutputStream) baosField.get(sos);

        // Write more than MAX_LEN (1024) bytes.
        byte[] largePayload = new byte[2000];
        for (int i = 0; i < largePayload.length; i++) {
            largePayload[i] = (byte) 'x';
        }
        sos.write(largePayload, 0, largePayload.length);
        sos.flush();

        // After flush the buffer should have been replaced with a new instance.
        ByteArrayOutputStream baosAfter = (ByteArrayOutputStream) baosField.get(sos);
        assertNotSame("Baos should be a new instance after exceeding MAX_LEN", baosBefore, baosAfter);

        // Verify that the large packet was actually sent.
        byte[] received = receivePacket();
        assertArrayEquals(largePayload, received);
    }

    @Test
    public void testGetPortReturnsConstructorValue() throws Exception {
        int customPort = 5140;
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, customPort);
        assertEquals(customPort, sos.getPort());
    }

    @Test
    public void testGetSendBufferSizeReturnsPositiveValue() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        int size = sos.getSendBufferSize();
        assertTrue("Send buffer size should be positive", size > 0);
    }

    @Test
    public void testCloseInvalidatesAndFlushThrowsNPE() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        sos.write("test".getBytes("UTF-8"));
        sos.close();

        // After close, address and ds are set to null. flush should throw NPE when trying to build the packet.
        try {
            sos.flush();
            fail("Expected NullPointerException after close");
        } catch (NullPointerException expected) {
            // success
        }
    }
}
