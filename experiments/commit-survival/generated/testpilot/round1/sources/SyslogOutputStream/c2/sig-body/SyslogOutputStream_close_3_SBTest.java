package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.DatagramSocket;

/**
 * Tests the {@link SyslogOutputStream#close()} method.
 * The implementation is expected to null‑out the internal {@code address}
 * and {@code ds} (DatagramSocket) fields.
 */
public class SyslogOutputStream_close_3_SBTest {

    @Test
    public void testClose() throws Exception {
        // Create a SyslogOutputStream that will try to resolve "localhost".
        SyslogOutputStream sos = new SyslogOutputStream("localhost", 514);

        // Access the private fields via reflection.
        Field addressField = SyslogOutputStream.class.getDeclaredField("address");
        addressField.setAccessible(true);
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);

        // Verify that the fields are non‑null after construction.
        Object addressBefore = addressField.get(sos);
        Object dsBefore = dsField.get(sos);
        assertNotNull("address should be initialised before close()", addressBefore);
        assertNotNull("ds (DatagramSocket) should be initialised before close()", dsBefore);
        assertTrue("address should be an InetAddress", addressBefore instanceof InetAddress);
        assertTrue("ds should be a DatagramSocket", dsBefore instanceof DatagramSocket);

        // Invoke the method under test.
        sos.close();

        // After close() the fields must be null.
        Object addressAfter = addressField.get(sos);
        Object dsAfter = dsField.get(sos);
        assertNull("address must be null after close()", addressAfter);
        assertNull("ds (DatagramSocket) must be null after close()", dsAfter);
    }
}
