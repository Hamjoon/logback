package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import java.io.OutputStream;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ResilientSyslogOutputStream_openNewOutputStream_2_SBTest {

    @Test
    public void testOpenNewOutputStream() throws Exception {
        // Arrange: expected host/port values
        String expectedHost = "example.com";
        int expectedPort = 12345;

        // The ResilientSyslogOutputStream constructor requires host and port
        ResilientSyslogOutputStream resilient = new ResilientSyslogOutputStream(expectedHost, expectedPort);

        // Act: invoke the method under test
        OutputStream os = resilient.openNewOutputStream();

        // Assert: the returned stream is a SyslogOutputStream with the same host/port
        assertNotNull("openNewOutputStream should not return null", os);
        assertTrue("Returned stream should be an instance of SyslogOutputStream", os instanceof SyslogOutputStream);

        // Verify the internal state of the SyslogOutputStream via reflection
        Field syslogHostField = SyslogOutputStream.class.getDeclaredField("syslogHost");
        syslogHostField.setAccessible(true);
        String actualHost = (String) syslogHostField.get(os);

        Field syslogPortField = SyslogOutputStream.class.getDeclaredField("port");
        syslogPortField.setAccessible(true);
        int actualPort = syslogPortField.getInt(os);

        assertEquals("SyslogOutputStream should be created with the expected host", expectedHost, actualHost);
        assertEquals("SyslogOutputStream should be created with the expected port", expectedPort, actualPort);
    }
}
