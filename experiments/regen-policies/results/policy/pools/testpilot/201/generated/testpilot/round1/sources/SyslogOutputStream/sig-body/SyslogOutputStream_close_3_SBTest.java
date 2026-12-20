package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.DatagramSocket;
import java.net.InetAddress;

import static org.junit.Assert.*;

public class SyslogOutputStream_close_3_SBTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a SyslogOutputStream instance
        SyslogOutputStream sos = new SyslogOutputStream("localhost", 514);

        // Inject a mock DatagramSocket and a real InetAddress via reflection
        DatagramSocket mockSocket = Mockito.mock(DatagramSocket.class);
        InetAddress address = InetAddress.getByName("localhost");

        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);
        dsField.set(sos, mockSocket);

        Field addressField = SyslogOutputStream.class.getDeclaredField("address");
        addressField.setAccessible(true);
        addressField.set(sos, address);

        // Pre‑condition checks
        assertNotNull("DatagramSocket should be set before close()", dsField.get(sos));
        assertNotNull("Address should be set before close()", addressField.get(sos));

        // Act: invoke close()
        sos.close();

        // Assert: both fields must be null after close()
        assertNull("DatagramSocket should be null after close()", dsField.get(sos));
        assertNull("Address should be null after close()", addressField.get(sos));
    }
}
