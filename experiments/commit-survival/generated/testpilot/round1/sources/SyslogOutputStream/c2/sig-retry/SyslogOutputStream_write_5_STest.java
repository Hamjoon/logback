package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link SyslogOutputStream#write(int)}.
 */
public class SyslogOutputStream_write_5_STest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: create a real SyslogOutputStream but replace its internal DatagramSocket with a mock.
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 514; // typical syslog port, value does not matter for the test
        // SyslogOutputStream expects a host name (String), not an InetAddress.
        SyslogOutputStream sos = new SyslogOutputStream(address.getHostAddress(), port);

        // Mock the DatagramSocket that will be used to send packets.
        DatagramSocket mockSocket = Mockito.mock(DatagramSocket.class);

        // Inject the mock into the SyslogOutputStream via reflection.
        Field socketField = SyslogOutputStream.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(sos, mockSocket);

        // Act: write a simple message followed by a newline, which should trigger a send.
        String message = "TestMessage";
        for (char c : message.toCharArray()) {
            sos.write((int) c);
        }
        // The newline character triggers the packet to be sent.
        sos.write('\n');

        // Also write a second message to ensure the buffer resets correctly.
        String secondMessage = "Second";
        for (char c : secondMessage.toCharArray()) {
            sos.write((int) c);
        }
        sos.write('\n');

        // Assert: verify that the mock socket's send method was called twice with the correct data.
        ArgumentCaptor<DatagramPacket> packetCaptor = ArgumentCaptor.forClass(DatagramPacket.class);
        Mockito.verify(mockSocket, Mockito.times(2)).send(packetCaptor.capture());

        // First packet
        DatagramPacket firstPacket = packetCaptor.getAllValues().get(0);
        String firstPayload = new String(firstPacket.getData(), 0, firstPacket.getLength(), StandardCharsets.UTF_8);
        assertThat(firstPayload, Matchers.equalTo(message));
        assertThat(firstPacket.getAddress(), Matchers.equalTo(address));
        assertThat(firstPacket.getPort(), Matchers.equalTo(port));

        // Second packet
        DatagramPacket secondPacket = packetCaptor.getAllValues().get(1);
        String secondPayload = new String(secondPacket.getData(), 0, secondPacket.getLength(), StandardCharsets.UTF_8);
        assertThat(secondPayload, Matchers.equalTo(secondMessage));
        assertThat(secondPacket.getAddress(), Matchers.equalTo(address));
        assertThat(secondPacket.getPort(), Matchers.equalTo(port));
    }
}
