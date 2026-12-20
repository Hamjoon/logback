package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.OutputStream;
import java.lang.reflect.Field;

/**
 * Tests for {@link ResilientSyslogOutputStream#openNewOutputStream()}.
 */
public class ResilientSyslogOutputStream_openNewOutputStream_2_STest {

    @Test
    public void testOpenNewOutputStream() throws Exception {
        // Arrange – create a ResilientSyslogOutputStream with known host/port
        String expectedHost = "127.0.0.1";
        int expectedPort = 12345;
        ResilientSyslogOutputStream resilient = new ResilientSyslogOutputStream(expectedHost, expectedPort);

        // Act – open a new underlying SyslogOutputStream
        OutputStream first = resilient.openNewOutputStream();

        // Assert – the returned stream is a SyslogOutputStream with the correct configuration
        assertNotNull("openNewOutputStream() must not return null", first);
        assertThat(first, Matchers.instanceOf(SyslogOutputStream.class));

        SyslogOutputStream syslogFirst = (SyslogOutputStream) first;

        // Use reflection to verify the private host and port fields of SyslogOutputStream
        Field hostField = SyslogOutputStream.class.getDeclaredField("syslogHost");
        hostField.setAccessible(true);
        String actualHost = (String) hostField.get(syslogFirst);
        assertEquals("SyslogOutputStream should be created with the expected host", expectedHost, actualHost);

        Field portField = SyslogOutputStream.class.getDeclaredField("syslogPort");
        portField.setAccessible(true);
        int actualPort = portField.getInt(syslogFirst);
        assertEquals("SyslogOutputStream should be created with the expected port", expectedPort, actualPort);

        // Act – request a second stream and verify that a new instance is created each time
        OutputStream second = resilient.openNewOutputStream();
        assertNotNull("Second call to openNewOutputStream() must not return null", second);
        assertThat(second, Matchers.instanceOf(SyslogOutputStream.class));
        assertNotSame("Each call to openNewOutputStream() should return a distinct instance",
                first, second);
    }
}
