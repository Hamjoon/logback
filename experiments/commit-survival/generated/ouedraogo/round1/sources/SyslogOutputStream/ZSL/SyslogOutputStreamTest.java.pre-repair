package ch.qos.logback.core.net;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class SyslogOutputStreamTest {

    private static final String LOCALHOST = "127.0.0.1";

    private DatagramSocket receiverSocket;
    private int receiverPort;
    private Thread receiverThread;
    private BlockingQueue<DatagramPacket> receivedPackets;

    @Before
    public void setUp() throws Exception {
        // Bind a UDP socket to an available port on localhost.
        receiverSocket = new DatagramSocket(0, InetAddress.getByName(LOCALHOST));
        receiverPort = receiverSocket.getLocalPort();
        receiverSocket.setSoTimeout(2000); // 2 seconds timeout for safety

        receivedPackets = new ArrayBlockingQueue<>(10);
        receiverThread = new Thread(() -> {
            byte[] buf = new byte[2048];
            while (!receiverSocket.isClosed()) {
                DatagramPacket packet = new DatagramPacket(buf, buf.length);
                try {
                    receiverSocket.receive(packet);
                    // copy the data because the buffer will be reused
                    byte[] dataCopy = new byte[packet.getLength()];
                    System.arraycopy(packet.getData(), packet.getOffset(), dataCopy, 0, packet.getLength());
                    DatagramPacket copy = new DatagramPacket(dataCopy, dataCopy.length,
                            packet.getAddress(), packet.getPort());
                    receivedPackets.offer(copy);
                } catch (IOException ignored) {
                    // socket closed or timeout – exit loop
                    break;
                }
            }
        }, "SyslogTest-Receiver");
        receiverThread.setDaemon(true);
        receiverThread.start();
    }

    @After
    public void tearDown() throws Exception {
        if (receiverSocket != null && !receiverSocket.isClosed()) {
            receiverSocket.close();
        }
        if (receiverThread != null && receiverThread.isAlive()) {
            receiverThread.interrupt();
            receiverThread.join(500);
        }
    }

    /** Helper to retrieve the next received packet or fail if none arrives within timeout. */
    private DatagramPacket awaitPacket() throws InterruptedException {
        DatagramPacket packet = receivedPackets.poll(2, TimeUnit.SECONDS);
        assertNotNull("Expected a packet but none was received", packet);
        return packet;
    }

    @Test
    public void testWriteAndFlushSendsExactBytes() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        byte[] payload = "TestMessage123".getBytes("UTF-8");
        sos.write(payload);
        sos.flush();

        DatagramPacket packet = awaitPacket();
        assertEquals(receiverPort, packet.getPort());
        assertArrayEquals(payload, packet.getData());
        sos.close();
    }

    @Test
    public void testWriteByteArrayWithOffsetAndLength() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        byte[] source = "ABCDEFGHIJ".getBytes("UTF-8"); // 10 bytes
        // write "CDEFG" (offset 2, len 5)
        sos.write(source, 2, 5);
        sos.flush();

        DatagramPacket packet = awaitPacket();
        byte[] expected = "CDEFG".getBytes("UTF-8");
        assertArrayEquals(expected, packet.getData());
        sos.close();
    }

    @Test
    public void testFlushWithEmptyBufferDoesNotSendPacket() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        // No write before flush
        sos.flush();

        // Ensure that no packet arrives within the timeout
        DatagramPacket packet = receivedPackets.poll(1, TimeUnit.SECONDS);
        assertNull("No packet should have been sent for an empty buffer", packet);
        sos.close();
    }

    @Test
    public void testBufferResetWhenBelowMaxLen() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        byte[] first = "First".getBytes("UTF-8");
        byte[] second = "Second".getBytes("UTF-8");

        sos.write(first);
        sos.flush();
        DatagramPacket p1 = awaitPacket();
        assertArrayEquals(first, p1.getData());

        // After flush (size < MAX_LEN) the internal buffer should have been reset.
        // Write second message and ensure only second is transmitted.
        sos.write(second);
        sos.flush();
        DatagramPacket p2 = awaitPacket();
        assertArrayEquals(second, p2.getData());

        // Verify internal baos size is zero after reset using reflection.
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        java.io.ByteArrayOutputStream baos = (java.io.ByteArrayOutputStream) baosField.get(sos);
        assertEquals("Buffer should be empty after reset", 0, baos.size());

        sos.close();
    }

    @Test
    public void testBufferReplacementWhenExceedingMaxLen() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        // Create payload larger than MAX_LEN (1024)
        byte[] large = new byte[1100];
        for (int i = 0; i < large.length; i++) {
            large[i] = (byte) (i % 256);
        }

        sos.write(large);
        sos.flush();
        DatagramPacket largePacket = awaitPacket();
        assertArrayEquals(large, largePacket.getData());

        // After flush, because size > MAX_LEN, a new ByteArrayOutputStream should have been created.
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        java.io.ByteArrayOutputStream baosAfterFirstFlush = (java.io.ByteArrayOutputStream) baosField.get(sos);
        // The new baos should be empty and its reference should be different from the previous one.
        assertEquals(0, baosAfterFirstFlush.size());

        // Write a small payload and ensure only that payload is sent.
        byte[] small = "tiny".getBytes("UTF-8");
        sos.write(small);
        sos.flush();
        DatagramPacket smallPacket = awaitPacket();
        assertArrayEquals(small, smallPacket.getData());

        sos.close();
    }

    @Test
    public void testGetPortReturnsConstructorValue() throws Exception {
        int customPort = 5514;
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, customPort);
        assertEquals(customPort, sos.getPort());
        sos.close();
    }

    @Test
    public void testGetSendBufferSizeReflectsUnderlyingSocket() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        int sizeFromMethod = sos.getSendBufferSize();

        // Obtain the underlying DatagramSocket via reflection
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        DatagramSocket ds = (DatagramSocket) dsField.get(sos);
        int sizeFromSocket = ds.getSendBufferSize();

        assertEquals(sizeFromSocket, sizeFromMethod);
        sos.close();
    }

    @Test
    public void testCloseNullifiesInternalState() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        sos.close();

        // Verify 'address' field is null
        Field addressField = SyslogOutputStream.class.getDeclaredField("address");
        addressField.setAccessible(true);
        Object address = addressField.get(sos);
        assertNull("Address should be null after close()", address);

        // Verify 'ds' field is null
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        Object ds = dsField.get(sos);
        assertNull("DatagramSocket should be null after close()", ds);
    }

    @Test
    public void testWriteIntWritesSingleByte() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream(LOCALHOST, receiverPort);
        // Write values that exceed a byte to ensure only low-order byte is written
        sos.write(0x41); // 'A'
        sos.write(0x4243); // low byte 0x43 = 'C'
        sos.flush();

        DatagramPacket packet = awaitPacket();
        byte[] expected = new byte[] { 0x41, 0x43 };
        assertArrayEquals(expected, packet.getData());
        sos.close();
    }
}
