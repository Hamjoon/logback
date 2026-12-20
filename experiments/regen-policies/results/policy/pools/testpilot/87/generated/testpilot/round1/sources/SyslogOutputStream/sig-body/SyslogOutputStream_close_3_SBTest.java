package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SyslogOutputStream_close_3_SBTest {

    @Test
    public void testClose() throws Exception {
        // Create an instance – the constructor may throw UnknownHostException,
        // but the test will fail if it cannot be instantiated.
        SyslogOutputStream sos = new SyslogOutputStream("localhost", 514);

        // Access the private fields that close() is supposed to null‑out.
        Field addressField = SyslogOutputStream.class.getDeclaredField("address");
        addressField.setAccessible(true);
        Field dsField = SyslogOutputStream.class.getDeclaredField("ds");
        dsField.setAccessible(true);

        // Verify the fields are non‑null before close() is invoked.
        assertNotNull("address should be initialized before close()", addressField.get(sos));
        assertNotNull("DatagramSocket (ds) should be initialized before close()", dsField.get(sos));

        // Invoke the method under test.
        sos.close();

        // After close() both fields must be null.
        assertNull("address should be null after close()", addressField.get(sos));
        assertNull("DatagramSocket (ds) should be null after close()", dsField.get(sos));
    }
}
