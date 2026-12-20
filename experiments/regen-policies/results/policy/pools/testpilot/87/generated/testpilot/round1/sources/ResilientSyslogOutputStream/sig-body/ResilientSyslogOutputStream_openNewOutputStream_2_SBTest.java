package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.lang.reflect.Field;

/**
 * Tests the {@link ResilientSyslogOutputStream#openNewOutputStream()} method.
 * The test verifies that a {@link SyslogOutputStream} is created with the
 * expected host and port values supplied to the {@link ResilientSyslogOutputStream}
 * constructor.
 */
public class ResilientSyslogOutputStream_openNewOutputStream_2_SBTest {

    @Test
    public void testOpenNewOutputStream() throws Exception {
        // Arrange: define expected host and port
        String expectedHost = "localhost";
        int expectedPort = 514;

        // Create the ResilientSyslogOutputStream under test
        ResilientSyslogOutputStream resilient = new ResilientSyslogOutputStream(expectedHost, expectedPort);

        // Act: invoke the method under test
        java.io.OutputStream os = resilient.openNewOutputStream();

        // Assert: the returned stream is not null and of the correct type
        assertNotNull("openNewOutputStream() must not return null", os);
        assertTrue("Returned stream should be a SyslogOutputStream", os instanceof SyslogOutputStream);

        // Use reflection to verify that the internal host and port are set correctly
        SyslogOutputStream syslogOs = (SyslogOutputStream) os;

        Field hostField = SyslogOutputStream.class.getDeclaredField("syslogHost");
        hostField.setAccessible(true);
        String actualHost = (String) hostField.get(syslogOs);
        assertEquals("SyslogOutputStream should be configured with the expected host", expectedHost, actualHost);

        Field portField = SyslogOutputStream.class.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = portField.getInt(syslogOs);
        assertEquals("SyslogOutputStream should be configured with the expected port", expectedPort, actualPort);
    }
}
