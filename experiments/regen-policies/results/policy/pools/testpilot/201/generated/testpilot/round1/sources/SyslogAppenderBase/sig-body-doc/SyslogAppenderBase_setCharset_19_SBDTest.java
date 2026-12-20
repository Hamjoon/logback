package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class SyslogAppenderBase_setCharset_19_SBDTest {

    @Test
    public void testSetCharset() throws Exception {
        // Create a mock of the abstract SyslogAppenderBase that calls real methods
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Choose a charset and set it
        Charset expected = StandardCharsets.UTF_8;
        appender.setCharset(expected);

        // Use reflection to read the private 'charset' field
        Field charsetField = SyslogAppenderBase.class.getDeclaredField("charset");
        charsetField.setAccessible(true);
        Object actual = charsetField.get(appender);

        // Verify that the field was correctly updated
        assertSame("The charset field should be set to the value passed to setCharset()", expected, actual);
    }
}
