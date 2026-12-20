package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.lang.reflect.Field;
import java.util.Arrays;

public class SyslogOutputStream_flush_2_STest {

    @Test
    public void testFlush() throws Exception {
        // Arrange: create a SyslogOutputStream pointing to localhost.
        // The SyslogOutputStream constructor expects a host name (String), not an InetAddress.
        InetAddress address = InetAddress.getByName("127.0.0.1");
        SyslogOutputStream syslogOut = new SyslogOutputStream(address.getHostAddress(), 514);

        // Replace the internal DatagramSocket with a Mockito mock.
        DatagramSocket mockSocket = Mockito.mock(DatagramSocket.class);
        Field socketField = SyslogOutputStream.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(syslogOut, mockSocket);

        // Write some data to the stream (but do not trigger an automatic flush).
        byte[] payload = "hello".getBytes("UTF-8");
        syslogOut.write(payload);

        // Act: explicitly flush the stream.
        syslogOut.flush();

        // Assert: verify that the mock socket's send method was called with a packet containing the payload.
        ArgumentCaptor<DatagramPacket> packetCaptor = ArgumentCaptor.forClass(DatagramPacket.class);
        Mockito.verify(mockSocket).send(packetCaptor.capture());

        DatagramPacket sentPacket = packetCaptor.getValue();
        byte[] sentData = Arrays.copyOfRange(
                sentPacket.getData(),
                sentPacket.getOffset(),
                sentPacket.getOffset() + sentPacket.getLength());

        assertArrayEquals("The data sent via the socket must match the written payload", payload, sentData);

        // Also verify that the internal buffer count has been reset to zero after flush.
        Field countField = SyslogOutputStream.class.getDeclaredField("count");
        countField.setAccessible(true);
        int countAfterFlush = (int) countField.get(syslogOut);
        assertEquals("Buffer count should be reset after flush", 0, countAfterFlush);
    }
}
