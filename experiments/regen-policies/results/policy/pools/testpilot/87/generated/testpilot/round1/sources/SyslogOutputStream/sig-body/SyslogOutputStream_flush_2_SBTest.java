package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.lang.reflect.Field;

/**
 * Tests the {@link SyslogOutputStream#flush()} method.
 */
public class SyslogOutputStream_flush_2_SBTest {

    @Test
    public void testFlush() throws Exception {
        // Arrange ------------------------------------------------------------
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 514;

        // Create a real SyslogOutputStream instance.
        SyslogOutputStream sos = new SyslogOutputStream(address, port);

        // Replace the internal DatagramSocket with a Mockito mock.
        DatagramSocket mockSocket = Mockito.mock(DatagramSocket.class);
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        dsField.set(sos, mockSocket);

        // Write some data to the stream.
        byte[] payload = "test‑payload".getBytes(StandardCharsets.UTF_8);
        sos.write(payload);

        // Act ----------------------------------------------------------------
        sos.flush();

        // Assert -------------------------------------------------------------
        // Verify that the socket's send method was invoked exactly once.
        ArgumentCaptor<DatagramPacket> packetCaptor = ArgumentCaptor.forClass(DatagramPacket.class);
        Mockito.verify(mockSocket, Mockito.times(1)).send(packetCaptor.capture());

        DatagramPacket sentPacket = packetCaptor.getValue();

        // The packet must contain the same bytes we wrote.
        assertArrayEquals("Datagram payload differs", payload, sentPacket.getData(), 0, sentPacket.getLength());

        // The packet must be addressed to the expected host and port.
        assertEquals("Wrong destination address", address, sentPacket.getAddress());
        assertEquals("Wrong destination port", port, sentPacket.getPort());

        // After flushing, the internal ByteArrayOutputStream must be empty (reset).
        Field baosField = SyslogOutputStream.class.getDeclaredField("baos");
        baosField.setAccessible(true);
        ByteArrayOutputStream baos = (ByteArrayOutputStream) baosField.get(sos);
        assertThat("ByteArrayOutputStream should be reset after flush", baos.size(), Matchers.is(0));
    }
}
