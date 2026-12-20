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
        // Arrange: create a SyslogOutputStream instance with dummy parameters.
        SyslogOutputStream sos = new SyslogOutputStream("localhost", 0);

        // Create a mock DatagramSocket that returns a known buffer size.
        DatagramSocket mockSocket = Mockito.mock(DatagramSocket.class);
        final int expectedSize = 12345;
        Mockito.when(mockSocket.getSendBufferSize()).thenReturn(expectedSize);

        // Inject the mock into the SyslogOutputStream via reflection.
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        dsField.set(sos, mockSocket);

        // Act: invoke the method under test.
        int actualSize = sos.getSendBufferSize();

        // Assert: the returned size matches the mock's value and the mock was consulted.
        assertEquals("The send buffer size should be the value provided by the mocked DatagramSocket",
                expectedSize, actualSize);
        Mockito.verify(mockSocket, Mockito.times(1)).getSendBufferSize();
    }
}
