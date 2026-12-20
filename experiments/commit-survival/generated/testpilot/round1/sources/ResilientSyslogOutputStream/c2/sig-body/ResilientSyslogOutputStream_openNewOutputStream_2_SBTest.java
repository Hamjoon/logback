package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import java.io.OutputStream;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ResilientSyslogOutputStream_openNewOutputStream_2_SBTest {

    @Test
    public void testOpenNewOutputStream() throws Exception {
        // Arrange: create a ResilientSyslogOutputStream with known host and port
        String expectedHost = "localhost";
        int expectedPort = 5140; // an arbitrary non‑privileged port
        ResilientSyslogOutputStream resilient = new ResilientSyslogOutputStream(expectedHost, expectedPort);

        // Act: invoke the method under test
        OutputStream os = resilient.openNewOutputStream();

        // Assert: the returned stream is non‑null and of the correct type
        assertNotNull("openNewOutputStream should not return null", os);
        assertTrue("Returned stream should be a SyslogOutputStream", os instanceof SyslogOutputStream);

        // Use reflection to verify that the SyslogOutputStream was constructed with the expected host and port
        SyslogOutputStream syslogOs = (SyslogOutputStream) os;

        Field hostField = SyslogOutputStream.class.getDeclaredField("syslogHost");
        hostField.setAccessible(true);
        String actualHost = (String) hostField.get(syslogOs);
        assertEquals("SyslogOutputStream should be created with the expected host", expectedHost, actualHost);

        Field portField = SyslogOutputStream.class.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = portField.getInt(syslogOs);
        assertEquals("SyslogOutputStream should be created with the expected port", expectedPort, actualPort);
    }
}
