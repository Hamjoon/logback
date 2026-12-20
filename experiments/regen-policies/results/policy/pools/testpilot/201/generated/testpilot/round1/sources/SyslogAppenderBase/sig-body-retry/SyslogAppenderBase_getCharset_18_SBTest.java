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
        Charset utf8 = Charset.forName("UTF-8");
        appender.setCharset(utf8);
        assertNotNull("Charset should not be null after setting a valid value", appender.getCharset());
        assertEquals("Returned charset should match the one that was set", utf8, appender.getCharset());

        // Setting an invalid charset name must result in an IllegalArgumentException (or subclass)
        try {
            Charset invalid = Charset.forName("THIS_CHARSET_DOES_NOT_EXIST");
            appender.setCharset(invalid);
            fail("Expected IllegalArgumentException when setting an unknown charset");
        } catch (IllegalArgumentException ignored) {
            // Expected path
        }
    }
}
