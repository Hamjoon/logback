package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link ResilientSyslogOutputStream#getDescription()}.
 */
public class ResilientSyslogOutputStream_getDescription_1_STest {

    @Test
    public void testGetDescription() throws Exception {
        // Create a ResilientSyslogOutputStream with dummy parameters.
        ResilientSyslogOutputStream resilient =
                new ResilientSyslogOutputStream("dummyHost", 12345, 2);

        // Mock the internal SyslogOutputStream that actually provides the description.
        SyslogOutputStream mockSyslog = Mockito.mock(SyslogOutputStream.class);
        Mockito.when(mockSyslog.getDescription()).thenReturn("MockSyslog(dummyHost:12345)");

        // Inject the mock into the ResilientSyslogOutputStream via reflection.
        java.lang.reflect.Field field = ResilientSyslogOutputStream.class
                .getDeclaredField("syslogOutputStream");
        field.setAccessible(true);
        field.set(resilient, mockSyslog);

        // Exercise the method under test.
        String description = resilient.getDescription();

        // Verify that the description is delegated to the mocked SyslogOutputStream.
        assertEquals("MockSyslog(dummyHost:12345)", description);
        Mockito.verify(mockSyslog).getDescription();
    }
}
