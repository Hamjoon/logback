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

/**
 * Tests the {@link SyslogOutputStream#write(int)} method.
 * The test injects a mocked {@link DatagramSocket} into the
 * {@link SyslogOutputStream} instance and verifies that a packet is
 * sent when a newline character is written.
 */
public class SyslogOutputStream_write_5_STest {

    @Test
    public void testWrite() throws Exception {
        // Arrange: create a SyslogOutputStream with dummy parameters
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", 514, 0, null);

        // Mock the DatagramSocket that the stream will use to send packets
        DatagramSocket mockSocket = Mockito.mock(DatagramSocket.class);

        // Inject the mock into the private field 'datagramSocket' via reflection
        Field dsField = SyslogOutputStream.class.getDeclaredField("datagramSocket");
        dsField.setAccessible(true);
        dsField.set(sos, mockSocket);

        // Act: write a short message followed by a newline, which should trigger a send()
        sos.write('h');
        sos.write('i');
        sos.write('\n'); // newline triggers the packet send

        // Assert: verify that the mocked socket's send method was called exactly once
        ArgumentCaptor<DatagramPacket> packetCaptor = ArgumentCaptor.forClass(DatagramPacket.class);
        Mockito.verify(mockSocket, Mockito.times(1)).send(packetCaptor.capture());

        // Extract the packet that was sent
        DatagramPacket sentPacket = packetCaptor.getValue();
        assertNotNull("Sent packet should not be null", sentPacket);

        // The payload should contain the bytes we wrote before the newline ("hi")
        byte[] payload = sentPacket.getData();
        int length = sentPacket.getLength(); // actual length of the data in the packet
        String message = new String(payload, 0, length, "UTF-8");

        // The message may be prefixed with facility information; we only assert that it ends with "hi"
        assertThat(message, Matchers.endsWith("hi"));
    }
}
