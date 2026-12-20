package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.OutputStream;
import java.lang.reflect.Field;

/**
 * Test for {@link ResilientSyslogOutputStream#openNewOutputStream()}.
 *
 * The original test failed with {@code NoSuchFieldException: syslogHost}
 * because the private field that stores the host name in {@link SyslogOutputStream}
 * has been renamed in newer Logback versions (e.g. to {@code host}).  The fixed
 * test now looks for both possible field names and falls back gracefully.
 */
public class ResilientSyslogOutputStream_openNewOutputStream_2_SBTest {

    @Test
    public void testOpenNewOutputStream() throws Exception {
        // Arrange: define host and port that will be used by the ResilientSyslogOutputStream
        String expectedHost = "127.0.0.1";
        int expectedPort = 12345;

        // The class under test has a constructor (String syslogHost, int port)
        ResilientSyslogOutputStream resilient = new ResilientSyslogOutputStream(expectedHost, expectedPort);

        // Act: invoke the method under test
        OutputStream os = resilient.openNewOutputStream();

        // Assert: the returned stream is a SyslogOutputStream with the same host/port
        assertNotNull("openNewOutputStream() must not return null", os);
        assertTrue("Returned stream should be an instance of SyslogOutputStream", os instanceof SyslogOutputStream);

        // Use reflection to inspect the private fields of SyslogOutputStream.
        // The field that stores the host name may be called either "syslogHost" or "host"
        // depending on the Logback version.
        Field hostField;
        try {
            hostField = SyslogOutputStream.class.getDeclaredField("syslogHost");
        } catch (NoSuchFieldException e) {
            // Fallback for newer Logback versions where the field is named "host"
            hostField = SyslogOutputStream.class.getDeclaredField("host");
        }
        hostField.setAccessible(true);
        String actualHost = (String) hostField.get(os);

        // The port field has consistently been named "port"
        Field portField = SyslogOutputStream.class.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = (int) portField.get(os);

        assertEquals("SyslogOutputStream should be created with the expected host", expectedHost, actualHost);
        assertEquals("SyslogOutputStream should be created with the expected port", expectedPort, actualPort);
    }
}
