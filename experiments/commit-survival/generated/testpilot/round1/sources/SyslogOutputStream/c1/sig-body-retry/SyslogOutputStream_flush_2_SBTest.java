package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Arrays;

/**
 * Tests the {@link SyslogOutputStream#flush()} method.
 *
 * The test verifies that:
 * <ul>
 *   <li>A non‑empty buffer results in a {@link DatagramSocket#send(DatagramPacket)} call
 *       with the correct payload.</li>
 *   <li>The internal buffer is cleared after a successful flush.</li>
 *   <li>A subsequent flush on an empty buffer does **not** trigger another send.</li>
 * </ul>
 */
public class SyslogOutputStream_flush_2_SBTest {

    @Test
    public void testFlush() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a SyslogOutputStream instance with a mocked DatagramSocket.
        // --------------------------------------------------------------------
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 514;

        // The public constructor of SyslogOutputStream expects a host name (String),
        // not an InetAddress, so we pass the textual representation.
        SyslogOutputStream sos = new SyslogOutputStream(address.getHostAddress(), port);

        // Replace the real DatagramSocket with a Mockito mock.
        DatagramSocket mockSocket = Mockito.mock(DatagramSocket.class);
        setPrivateField(sos, "ds", mockSocket);

        // --------------------------------------------------------------------
        // 2. Write some data and invoke flush().
        // --------------------------------------------------------------------
        byte[] payload = "test‑message".getBytes("UTF-8");
        sos.write(payload);
        sos.flush(); // first flush – should send the packet

        // Capture the packet that was sent.
        ArgumentCaptor<DatagramPacket> packetCaptor = ArgumentCaptor.forClass(DatagramPacket.class);
        Mockito.verify(mockSocket, Mockito.times(1)).send(packetCaptor.capture());

        DatagramPacket sentPacket = packetCaptor.getValue();
        assertNotNull("DatagramPacket should not be null", sentPacket);
        assertEquals("Destination address must match", address, sentPacket.getAddress());
        assertEquals("Destination port must match", port, sentPacket.getPort());

        // DatagramPacket may contain a larger backing array; compare only the actual length.
        byte[] transmitted = Arrays.copyOf(sentPacket.getData(), sentPacket.getLength());
        assertArrayEquals("Payload must be transmitted unchanged", payload, transmitted);

        // --------------------------------------------------------------------
        // 3. Verify that the internal ByteArrayOutputStream has been cleared.
        // --------------------------------------------------------------------
        ByteArrayOutputStream baos = (ByteArrayOutputStream) getPrivateField(sos, "baos");
        assertEquals("ByteArrayOutputStream should be empty after flush", 0, baos.size());

        // --------------------------------------------------------------------
        // 4. Call flush() again when the buffer is empty – no further send should happen.
        // --------------------------------------------------------------------
        sos.flush(); // second flush – nothing to send

        // Verify that send was still called only once in total.
        Mockito.verify(mockSocket, Mockito.times(1)).send(Mockito.any(DatagramPacket.class));
    }

    // ------------------------------------------------------------------------
    // Helper methods to access private fields via reflection.
    // ------------------------------------------------------------------------
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = getField(target.getClass(), fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = getField(target.getClass(), fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    private static Field getField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }
}
