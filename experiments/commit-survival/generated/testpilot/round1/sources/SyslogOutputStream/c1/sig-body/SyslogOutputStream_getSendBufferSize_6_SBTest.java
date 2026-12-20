package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.DatagramSocket;
import java.net.SocketException;

/**
 * Tests for {@link SyslogOutputStream#getSendBufferSize()}.
 */
public class SyslogOutputStream_getSendBufferSize_6_SBTest {

    @Test
    public void testGetSendBufferSize() throws Exception {
        // Arrange: create a mock DatagramSocket that returns a known buffer size.
        DatagramSocket mockSocket = Mockito.mock(DatagramSocket.class);
        final int expectedSize = 12345;
        Mockito.when(mockSocket.getSendBufferSize()).thenReturn(expectedSize);

        // SyslogOutputStream normally creates its own DatagramSocket; we replace it via reflection.
        SyslogOutputStream syslogOut = new SyslogOutputStream("localhost", 514);

        // Inject the mock into the private 'ds' field.
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        dsField.set(syslogOut, mockSocket);

        // Act: invoke the method under test.
        int actualSize = syslogOut.getSendBufferSize();

        // Assert: the returned size matches the mock's value and the mock was queried.
        assertEquals("The send buffer size should be delegated to the underlying DatagramSocket",
                     expectedSize, actualSize);
        Mockito.verify(mockSocket).getSendBufferSize();
    }
}
