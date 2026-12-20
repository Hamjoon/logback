package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.Charset;
import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#getCharset()}.
 */
public class SyslogAppenderBase_getCharset_18_SBDTest {

    @Test
    public void testGetCharset() {
        // Create a real‑method mock of the abstract SyslogAppenderBase.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // By default the charset field is not set (null).
        assertNull("Charset should be null before any configuration", appender.getCharset());

        // Configure the charset using the public setter (expects a Charset, not a String).
        Charset utf8 = Charset.forName("UTF-8");
        appender.setCharset(utf8);

        // Verify that getCharset returns the Charset instance that corresponds to the name we set.
        Charset expected = Charset.forName("UTF-8");
        Charset actual = appender.getCharset();

        assertNotNull("Charset should not be null after setting a value", actual);
        assertEquals("Charset returned by getCharset() should match the one set via setCharset()", expected, actual);
    }
}
