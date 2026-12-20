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
 * Tests for {@link SyslogAppenderBase#setCharset(Charset)}.
 */
public class SyslogAppenderBase_setCharset_19_SDTest {

    @Test
    public void testSetCharset() {
        // Create a real‑method mock of the abstract SyslogAppenderBase so we can
        // invoke the concrete setCharset/getCharset implementation without needing
        // a concrete subclass.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Verify the default is null (as defined in the source of SyslogAppenderBase)
        assertNull("Charset should be null before it is set", appender.getCharset());

        // Set a specific charset and verify that the getter returns the same instance.
        Charset utf8 = Charset.forName("UTF-8");
        appender.setCharset(utf8);
        assertEquals("Charset should be set to UTF‑8", utf8, appender.getCharset());

        // Change to a different charset and verify the change is reflected.
        Charset iso88591 = Charset.forName("ISO-8859-1");
        appender.setCharset(iso88591);
        assertThat("Charset should now be ISO‑8859‑1", appender.getCharset(),
                Matchers.is(iso88591));
    }
}
