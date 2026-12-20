package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.net.DatagramSocket;
import java.net.InetAddress;

/**
 * Tests the {@link SyslogOutputStream#close()} method.
 * The test verifies that the internal {@code address} and {@code ds}
 * fields are cleared (set to {@code null}) after invoking {@code close()}.
 */
public class SyslogOutputStream_close_3_SBTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a SyslogOutputStream that points to localhost.
        SyslogOutputStream sos = new SyslogOutputStream("127.0.0.1", 514);

        // Use reflection to obtain the private fields.
        Field addressField = SyslogOutputStream.class.getDeclaredField("address");
        addressField.setAccessible(true);
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);

        // Pre‑condition: fields should be non‑null after construction.
        assertNotNull("address should be initialised", addressField.get(sos));
        assertNotNull("ds (DatagramSocket) should be initialised", dsField.get(sos));

        // Act: close the stream.
        sos.close();

        // Assert: both fields must now be null.
        assertNull("address should be cleared after close()", addressField.get(sos));
        assertNull("ds should be cleared after close()", dsField.get(sos));
    }
}
