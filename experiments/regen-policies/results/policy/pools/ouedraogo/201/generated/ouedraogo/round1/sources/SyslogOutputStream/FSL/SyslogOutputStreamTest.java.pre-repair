package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.*;

public class SyslogOutputStreamTest {

    private static final int TIMEOUT_MS = 2000;

    /**
     * Helper that creates a DatagramSocket bound to the given port on the
     * loop‑back interface and configures a receive timeout.
     */
    private DatagramSocket createReceiver(int port) throws SocketException {
        DatagramSocket ds = new DatagramSocket(port, InetAddress.getLoopbackAddress());
        ds.setSoTimeout(TIMEOUT_MS);
        return ds;
    }

    /**
     * Reads a packet from the supplied receiver socket. Returns {@code null}
     * if the timeout expires.
     */
    private byte[] receivePacket(DatagramSocket receiver) throws IOException {
        byte[] buf = new byte[2048];
        DatagramPacket packet = new DatagramPacket(buf, buf.length);
        try {
            receiver.receive(packet);
            byte[] data = new byte[packet.getLength()];
            System.arraycopy(packet.getData(), packet.getOffset(), data, 0, packet.getLength());
            return data;
        } catch (SocketTimeoutException e) {
            return null;
        }
    }

    @Test
    public void testWriteByteArrayAndFlushSendsData() throws Exception {
        // Choose a free port for the fake syslog server
        DatagramSocket temp = new DatagramSocket(0);
        int port = temp.getLocalPort();
        temp.close();

        try (DatagramSocket receiver = createReceiver(port);
             SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", port)) {

            byte[] payload = "Hello Syslog".getBytes("UTF-8");
            sos.write(payload, 0, payload.length);
            sos.flush();

            byte[] received = receivePacket(receiver);
            assertNotNull("A packet should have been received", received);
            assertArrayEquals("Payload must match", payload, received);
        }
    }

    @Test
    public void testWriteIntAndFlushMultipleTimes() throws Exception {
        DatagramSocket temp = new DatagramSocket(0);
        int port = temp.getLocalPort();
        temp.close();

        try (DatagramSocket receiver = createReceiver(port);
             SyslogOutputStream sos = new SyslogOutputStream("localhost", port)) {

            // first message
            String first = "first";
            for (byte b : first.getBytes("UTF-8")) {
                sos.write(b);
            }
            sos.flush();

            byte[] firstReceived = receivePacket(receiver);
            assertNotNull(firstReceived);
            assertEquals(first, new String(firstReceived, "UTF-8"));

            // second message – buffer should have been cleared by reset()
            String second = "second";
            for (byte b : second.getBytes("UTF-8")) {
                sos.write(b);
            }
            sos.flush();

            byte[] secondReceived = receivePacket(receiver);
            assertNotNull(secondReceived);
            assertEquals(second, new String(secondReceived, "UTF-8"));
        }
    }

    @Test
    public void testFlushCreatesNewBufferWhenSizeExceedsMax() throws Exception {
        DatagramSocket temp = new DatagramSocket(0);
        int port = temp.getLocalPort();
        temp.close();

        try (DatagramSocket receiver = createReceiver(port);
             SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", port)) {

            // Write more than MAX_LEN (1024) bytes
            byte[] bigPayload = new byte[1100];
            for (int i = 0; i < bigPayload.length; i++) {
                bigPayload[i] = (byte) ('A' + (i % 26));
            }
            sos.write(bigPayload, 0, bigPayload.length);
            sos.flush();

            byte[] receivedBig = receivePacket(receiver);
            assertNotNull(receivedBig);
            assertArrayEquals(bigPayload, receivedBig);

            // Now write a small payload; because the previous buffer was replaced,
            // we should receive only the new payload.
            String tiny = "tiny";
            sos.write(tiny.getBytes("UTF-8"));
            sos.flush();

            byte[] receivedTiny = receivePacket(receiver);
            assertNotNull(receivedTiny);
            assertEquals(tiny, new String(receivedTiny, "UTF-8"));
        }
    }

    @Test
    public void testFlushDoesNotSendEmptyPacket() throws Exception {
        DatagramSocket temp = new DatagramSocket(0);
        int port = temp.getLocalPort();
        temp.close();

        try (DatagramSocket receiver = createReceiver(port);
             SyslogOutputStream sos = new SyslogOutputStream("localhost", port)) {

            // No write before flush
            sos.flush();

            byte[] received = receivePacket(receiver);
            assertNull("No packet should be sent when buffer is empty", received);
        }
    }

    @Test
    public void testGetPortReturnsConstructorValue() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", 5514);
        assertEquals(5514, sos.getPort());
        sos.close();
    }

    @Test
    public void testGetSendBufferSizeIsPositive() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("localhost", 514);
        int size = sos.getSendBufferSize();
        assertThat("Send buffer size should be a positive integer", size, greaterThan(0));
        sos.close();
    }

    @Test
    public void testCloseNullifiesInternalFields() throws Exception {
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", 514);
        sos.close();

        // Use reflection to verify that private fields are null after close()
        Field addressField = SyslogOutputStream.class.getDeclaredField("address");
        addressField.setAccessible(true);
        Object address = addressField.get(sos);
        assertNull("address should be null after close()", address);

        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        Object ds = dsField.get(sos);
        assertNull("DatagramSocket (ds) should be null after close()", ds);
    }

    @Test
    public void testWriteByteArrayWithOffsetAndLength() throws Exception {
        DatagramSocket temp = new DatagramSocket(0);
        int port = temp.getLocalPort();
        temp.close();

        try (DatagramSocket receiver = createReceiver(port);
             SyslogOutputStream sos = new SyslogOutputStream("localhost", port)) {

            byte[] source = "ABCDEFGHIJ".getBytes("UTF-8"); // 10 bytes
            // write bytes 2..6 ("CDEFG")
            sos.write(source, 2, 5);
            sos.flush();

            byte[] received = receivePacket(receiver);
            assertNotNull(received);
            assertEquals("CDEFG", new String(received, "UTF-8"));
        }
    }
}
