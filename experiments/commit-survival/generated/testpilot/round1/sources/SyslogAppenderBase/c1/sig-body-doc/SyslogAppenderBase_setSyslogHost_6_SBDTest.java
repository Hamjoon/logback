package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setSyslogHost(String)}.
 */
public class SyslogAppenderBase_setSyslogHost_6_SBDTest {

    @Test
    public void testSetSyslogHost() throws Exception {
        // Create a mock that calls real methods so we can invoke the setter on a concrete instance.
        SyslogAppenderBase<?> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Define a host name and invoke the setter.
        String expectedHost = "log.example.com";
        appender.setSyslogHost(expectedHost);

        // Use reflection to read the protected field 'syslogHost' that the setter should have populated.
        Field syslogHostField = SyslogAppenderBase.class.getDeclaredField("syslogHost");
        syslogHostField.setAccessible(true);
        Object actualHost = syslogHostField.get(appender);

        // Verify that the field now contains the value we set.
        assertEquals("The syslogHost field should contain the value passed to setSyslogHost",
                     expectedHost, actualHost);
    }
}
