package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;

import java.io.OutputStream;
import java.io.IOException;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ResilientSyslogOutputStream_openNewOutputStream_2_STest {

    @Test
    public void testOpenNewOutputStream() throws IOException, NoSuchFieldException, IllegalAccessException {
        // Arrange: create a ResilientSyslogOutputStream with known host/port
        String expectedHost = "localhost";
        int expectedPort = 514;
        ResilientSyslogOutputStream resilient = new ResilientSyslogOutputStream(expectedHost, expectedPort);

        // Act: open a new underlying SyslogOutputStream
        OutputStream os = resilient.openNewOutputStream();

        // Assert: the returned stream is not null and of the correct type
        assertNotNull("openNewOutputStream should not return null", os);
        assertTrue("Returned stream should be a SyslogOutputStream", os instanceof SyslogOutputStream);

        // Use reflection to verify that the SyslogOutputStream was created with the expected host and port
        SyslogOutputStream syslogStream = (SyslogOutputStream) os;

        Field hostField = SyslogOutputStream.class.getDeclaredField("syslogHost");
        hostField.setAccessible(true);
        String actualHost = (String) hostField.get(syslogStream);
        assertEquals("SyslogOutputStream should be configured with the expected host", expectedHost, actualHost);

        Field portField = SyslogOutputStream.class.getDeclaredField("syslogPort");
        portField.setAccessible(true);
        int actualPort = portField.getInt(syslogStream);
        assertEquals("SyslogOutputStream should be configured with the expected port", expectedPort, actualPort);
    }
}
