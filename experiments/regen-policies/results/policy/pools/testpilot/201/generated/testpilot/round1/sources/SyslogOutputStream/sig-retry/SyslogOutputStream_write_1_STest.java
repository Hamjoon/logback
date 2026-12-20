package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link SyslogOutputStream#write(byte[], int, int)}.
 */
public class SyslogOutputStream_write_1_STest {

    @Test
    public void testWrite() throws Exception {
        // Prepare a payload and the slice we expect to be sent.
        byte[] payload = "HelloWorld".getBytes(StandardCharsets.UTF_8);
        int offset = 5;               // start at the 'W' of "World"
        int len = 5;                  // length of "World"

        // Create the SyslogOutputStream – it will try to open a real socket,
        // but we will replace that socket with a Mockito mock.
        SyslogOutputStream sos = new SyslogOutputStream("localhost", 514);

        // Mock the underlying DatagramSocket.
        DatagramSocket mockSocket = Mockito.mock(DatagramSocket.class);

        // Inject the mock into the SyslogOutputStream via reflection.
        // The actual field name may differ between Logback versions, so we
        // locate the first field of type DatagramSocket.
        Field socketField = null;
        for (Field f : SyslogOutputStream.class.getDeclaredFields()) {
            if (DatagramSocket.class.isAssignableFrom(f.getType())) {
                socketField = f;
                break;
            }
        }
        assertNotNull("DatagramSocket field not found in SyslogOutputStream", socketField);
        socketField.setAccessible(true);
        socketField.set(sos, mockSocket);

        // Call the method under test.
        sos.write(payload, offset, len);

        // Capture the DatagramPacket that the stream attempted to send.
        ArgumentCaptor<DatagramPacket> packetCaptor = ArgumentCaptor.forClass(DatagramPacket.class);
        Mockito.verify(mockSocket).send(packetCaptor.capture());

        DatagramPacket sentPacket = packetCaptor.getValue();

        // Verify that the packet length matches the requested length.
        assertEquals(len, sentPacket.getLength());

        // Verify that the packet data contains exactly the expected slice.
        byte[] expected = "World".getBytes(StandardCharsets.UTF_8);
        byte[] actual = new byte[len];
        System.arraycopy(sentPacket.getData(), sentPacket.getOffset(), actual, 0, len);
        assertArrayEquals(expected, actual);
    }
}
