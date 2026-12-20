package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.nio.charset.Charset;

/**
 * Tests for {@link SyslogAppenderBase#getCharset()}.
 */
public class SyslogAppenderBase_getCharset_18_SDTest {

    @Test
    public void testGetCharset() {
        // Create a real‑method mock of the abstract SyslogAppenderBase.
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // 1. Verify the default charset (when none has been set) is UTF‑8.
        Charset defaultCharset = appender.getCharset();
        assertEquals("Default charset should be UTF-8", Charset.forName("UTF-8"), defaultCharset);

        // 2. Set a specific charset and verify that getCharset() returns it.
        appender.setCharset(Charset.forName("ISO-8859-1"));
        Charset isoCharset = appender.getCharset();
        assertEquals("Charset should reflect the value set via setCharset()", Charset.forName("ISO-8859-1"), isoCharset);
    }
}
