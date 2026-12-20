package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.List;

import static org.junit.Assert.*;

public class SyslogOutputStream_flush_2_SBTest {

    @Test
    public void testFlush() throws Exception {
        // arrange – create a SyslogOutputStream that uses a mocked DatagramSocket
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 514;
        SyslogOutputStream sos = new SyslogOutputStream(address, port);

        DatagramSocket mockDs = Mockito.mock(DatagramSocket.class);
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        dsField.set(sos, mockDs);

        // act – write first payload and flush
        byte[] payload1 = "hello".getBytes("UTF-8");
        sos.write(payload1);
        sos.flush();

        // assert – first packet is sent with correct content, address and port
        ArgumentCaptor<DatagramPacket> packetCaptor = ArgumentCaptor.forClass(DatagramPacket.class);
        Mockito.verify(mockDs, Mockito.times(1)).send(packetCaptor.capture());

        DatagramPacket firstPacket = packetCaptor.getValue();
        assertEquals(address, firstPacket.getAddress());
        assertEquals(port, firstPacket.getPort());

        byte[] firstSent = new byte[firstPacket.getLength()];
        System.arraycopy(firstPacket.getData(), firstPacket.getOffset(), firstSent, 0, firstPacket.getLength());
        assertArrayEquals(payload1, firstSent);

        // act – write second payload and flush again
        byte[] payload2 = "world".getBytes("UTF-8");
        sos.write(payload2);
        sos.flush();

        // assert – second packet is also sent correctly
        Mockito.verify(mockDs, Mockito.times(2)).send(Mockito.any(DatagramPacket.class));
        List<DatagramPacket> allPackets = packetCaptor.getAllValues();
        assertEquals(2, allPackets.size());

        DatagramPacket secondPacket = allPackets.get(1);
        assertEquals(address, secondPacket.getAddress());
        assertEquals(port, secondPacket.getPort());

        byte[] secondSent = new byte[secondPacket.getLength()];
        System.arraycopy(secondPacket.getData(), secondPacket.getOffset(), secondSent, 0, secondPacket.getLength());
        assertArrayEquals(payload2, secondSent);

        // act – flush with no data written (empty buffer)
        sos.flush();

        // assert – no additional send should happen for an empty payload
        Mockito.verify(mockDs, Mockito.times(2)).send(Mockito.any(DatagramPacket.class));
    }
}
