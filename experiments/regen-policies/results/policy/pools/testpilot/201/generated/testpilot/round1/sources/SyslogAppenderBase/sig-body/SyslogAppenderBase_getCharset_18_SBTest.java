package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.nio.charset.Charset;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#getCharset()}.
 */
public class SyslogAppenderBase_getCharset_18_SBTest {

    @Test
    public void testGetCharset() {
        // Create a partial mock that calls real methods for SyslogAppenderBase
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // By default the charset should be null
        assertNull("Charset should be null before it is set", appender.getCharset());

        // Set a known charset and verify that getCharset returns the same instance
        appender.setCharset("UTF-8");
        Charset expected = Charset.forName("UTF-8");
        assertNotNull("Charset should not be null after setting a valid value", appender.getCharset());
        assertEquals("Returned charset should match the one that was set", expected, appender.getCharset());

        // Setting an invalid charset name must result in an IllegalArgumentException (or subclass)
        try {
            appender.setCharset("THIS_CHARSET_DOES_NOT_EXIST");
            fail("Expected IllegalArgumentException when setting an unknown charset");
        } catch (IllegalArgumentException ignored) {
            // Expected path
        }
    }
}
