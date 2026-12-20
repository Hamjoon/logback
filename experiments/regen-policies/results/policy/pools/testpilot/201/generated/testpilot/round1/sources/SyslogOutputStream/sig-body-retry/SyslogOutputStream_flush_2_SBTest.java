package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link SyslogOutputStream#flush()} method.
 *
 * The test verifies that:
 * <ul>
 *   <li>A non‑empty buffer is sent as a {@link DatagramPacket} with the correct address and port.</li>
 *   <li>The internal {@code ByteArrayOutputStream} is cleared after a successful flush.</li>
 *   <li>A subsequent flush on an empty buffer does not trigger another send.</li>
 * </ul>
 */
public class SyslogOutputStream_flush_2_SBTest {

    @Test
    public void testFlush() throws Exception {
        // Arrange – create a SyslogOutputStream with a dummy address/port
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 514;
        // SyslogOutputStream expects a host name (String), not an InetAddress
        SyslogOutputStream sos = new SyslogOutputStream(address.getHostAddress(), port);

        // Replace the real DatagramSocket with a Mockito mock
        DatagramSocket mockSocket = Mockito.mock(DatagramSocket.class);
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        dsField.set(sos, mockSocket);

        // Write some data to the stream
        byte[] payload = "Test syslog message".getBytes(StandardCharsets.UTF_8);
        sos.write(payload);

        // Ensure the internal buffer actually contains the data before flushing
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        ByteArrayOutputStream baosBefore = (ByteArrayOutputStream) baosField.get(sos);
        assertThat(baosBefore.size(), is(payload.length));

        // Act – flush the stream (first time, buffer is non‑empty)
        sos.flush();

        // Assert – a packet was sent with the correct content, address and port
        ArgumentCaptor<DatagramPacket> packetCaptor = ArgumentCaptor.forClass(DatagramPacket.class);
        Mockito.verify(mockSocket, Mockito.times(1)).send(packetCaptor.capture());
        DatagramPacket sentPacket = packetCaptor.getValue();

        assertArrayEquals("Sent packet payload should match written bytes", payload, sentPacket.getData());
        assertEquals("Sent packet address should match the configured address", address, sentPacket.getAddress());
        assertEquals("Sent packet port should match the configured port", port, sentPacket.getPort());

        // The internal buffer must be cleared after a successful send
        ByteArrayOutputStream baosAfter = (ByteArrayOutputStream) baosField.get(sos);
        assertThat(baosAfter.size(), is(0));

        // Act – flush again when the buffer is empty
        sos.flush();

        // Assert – no additional send should have occurred (total sends remain 1)
        Mockito.verify(mockSocket, Mockito.times(1)).send(Mockito.any(DatagramPacket.class));
    }
}
