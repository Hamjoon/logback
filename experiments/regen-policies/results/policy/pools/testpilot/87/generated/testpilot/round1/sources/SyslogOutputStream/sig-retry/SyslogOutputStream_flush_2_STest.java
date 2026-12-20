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
 * Tests for {@link SyslogOutputStream#flush()}.
 */
public class SyslogOutputStream_flush_2_STest {

    @Test
    public void testFlush() throws Exception {
        // Create a SyslogOutputStream that would normally try to send to localhost:514
        SyslogOutputStream stream = new SyslogOutputStream("localhost", 514);

        // Replace the internal DatagramSocket with a Mockito mock.
        // The field name may differ between Logback versions, so locate it by type.
        Field socketField = null;
        for (Field f : SyslogOutputStream.class.getDeclaredFields()) {
            if (DatagramSocket.class.isAssignableFrom(f.getType())) {
                socketField = f;
                break;
            }
        }
        assertNotNull("DatagramSocket field not found in SyslogOutputStream", socketField);
        socketField.setAccessible(true);
        DatagramSocket mockSocket = Mockito.mock(DatagramSocket.class);
        socketField.set(stream, mockSocket);

        // Write a known payload
        byte[] payload = "test-message".getBytes("UTF-8");
        stream.write(payload);
        // Now invoke flush()
        stream.flush();

        // Capture the DatagramPacket that was sent
        ArgumentCaptor<DatagramPacket> packetCaptor = ArgumentCaptor.forClass(DatagramPacket.class);
        Mockito.verify(mockSocket, Mockito.times(1)).send(packetCaptor.capture());

        DatagramPacket sentPacket = packetCaptor.getValue();

        // Verify the packet contains exactly the bytes we wrote
        assertEquals("Packet length should match payload length", payload.length, sentPacket.getLength());
        byte[] packetData = new byte[sentPacket.getLength()];
        System.arraycopy(sentPacket.getData(),
                         sentPacket.getOffset(),
                         packetData,
                         0,
                         sentPacket.getLength());
        assertArrayEquals("Packet payload must be identical to written data", payload, packetData);

        // Verify that a second flush without new data does not cause another send
        Mockito.reset(mockSocket);
        stream.flush(); // nothing new written
        Mockito.verify(mockSocket, Mockito.never()).send(Mockito.any(DatagramPacket.class));
    }
}
