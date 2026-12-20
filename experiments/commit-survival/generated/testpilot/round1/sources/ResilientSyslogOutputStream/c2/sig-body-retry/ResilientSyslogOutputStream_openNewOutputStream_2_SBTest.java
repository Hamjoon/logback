package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;

import java.io.OutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ResilientSyslogOutputStream_openNewOutputStream_2_SBTest {

    @Test
    public void testOpenNewOutputStream() throws Exception {
        // Arrange: create a ResilientSyslogOutputStream with a known host and port
        String expectedHost = "localhost";
        int expectedPort = 5140; // an arbitrary non‑privileged port
        ResilientSyslogOutputStream resilient = new ResilientSyslogOutputStream(expectedHost, expectedPort);

        // Act: invoke the method under test
        OutputStream os = resilient.openNewOutputStream();

        // Assert: the returned stream is non‑null and of the correct type
        assertNotNull("openNewOutputStream should not return null", os);
        assertTrue("Returned stream should be a SyslogOutputStream", os instanceof SyslogOutputStream);

        // Use reflection to verify that the SyslogOutputStream was constructed with the expected host and port.
        // The actual field names may differ between Logback versions, so we locate them by type instead of name.
        SyslogOutputStream syslogOs = (SyslogOutputStream) os;

        String actualHost = null;
        int actualPort = -1;

        for (Field field : SyslogOutputStream.class.getDeclaredFields()) {
            field.setAccessible(true);
            if (field.getType() == String.class) {
                actualHost = (String) field.get(syslogOs);
            } else if (field.getType() == int.class) {
                actualPort = field.getInt(syslogOs);
            }
        }

        assertNotNull("Could not locate the host field in SyslogOutputStream", actualHost);
        assertEquals("SyslogOutputStream should be created with the expected host", expectedHost, actualHost);
        assertEquals("SyslogOutputStream should be created with the expected port", expectedPort, actualPort);
    }
}
