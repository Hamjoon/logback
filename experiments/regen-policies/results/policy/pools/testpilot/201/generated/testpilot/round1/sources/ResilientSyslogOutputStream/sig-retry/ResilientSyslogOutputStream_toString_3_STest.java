package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

public class ResilientSyslogOutputStream_toString_3_STest {

    @Test
    public void testToString() throws Exception {
        // Create a ResilientSyslogOutputStream with the constructor that matches the
        // current API (host and port only). No network activity is performed during
        // construction, so this is safe for a unit test.
        ResilientSyslogOutputStream resilient = new ResilientSyslogOutputStream("dummyHost", 12345);

        // Mock the internal SyslogOutputStream.
        SyslogOutputStream mockSyslog = Mockito.mock(SyslogOutputStream.class);
        Mockito.when(mockSyslog.toString()).thenReturn("MockSyslogOutputStream");

        // Inject the mock into the private field of ResilientSyslogOutputStream.
        Field field = ResilientSyslogOutputStream.class.getDeclaredField("syslogOutputStream");
        field.setAccessible(true);
        field.set(resilient, mockSyslog);

        // Verify that ResilientSyslogOutputStream#toString delegates to the mocked SyslogOutputStream.
        String result = resilient.toString();
        assertEquals("MockSyslogOutputStream", result);
    }
}
