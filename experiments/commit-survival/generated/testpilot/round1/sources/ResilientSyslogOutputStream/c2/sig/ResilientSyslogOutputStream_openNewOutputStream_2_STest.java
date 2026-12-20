package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ResilientSyslogOutputStream_openNewOutputStream_2_STest {

    @Test
    public void testOpenNewOutputStream() throws Exception {
        // Arrange: create a mock SyslogOutputStream and a ResilientSyslogOutputStream that
        // returns the mock when it tries to create a new SyslogOutputStream.
        final SyslogOutputStream mockSyslog = Mockito.mock(SyslogOutputStream.class);

        ResilientSyslogOutputStream resilient = new ResilientSyslogOutputStream(
                "dummyHost",               // host – not used because we override creation
                12345,                     // port – not used
                SyslogOutputStream.FACILITY_LOCAL0) { // facility
            @Override
            protected SyslogOutputStream createSyslogOutputStream() {
                // Return the mock instead of a real SyslogOutputStream
                return mockSyslog;
            }
        };

        // Act: invoke the (possibly protected) openNewOutputStream() method via reflection.
        Method openMethod = ResilientSyslogOutputStream.class
                .getDeclaredMethod("openNewOutputStream");
        openMethod.setAccessible(true);
        OutputStream result = (OutputStream) openMethod.invoke(resilient);

        // Assert: the method should return the mock we supplied.
        assertSame("openNewOutputStream should return the SyslogOutputStream created by createSyslogOutputStream",
                mockSyslog, result);
    }
}
