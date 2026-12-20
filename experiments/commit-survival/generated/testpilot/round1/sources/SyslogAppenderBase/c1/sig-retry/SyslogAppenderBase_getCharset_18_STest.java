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
public class SyslogAppenderBase_getCharset_18_STest {

    @Test
    public void testGetCharset() {
        // Create a mock that calls real methods for SyslogAppenderBase.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // 1. When no charset is configured, the default charset should be returned.
        Charset expectedDefault = Charset.defaultCharset();
        assertThat("Default charset should be used when none is set",
                appender.getCharset(),
                Matchers.equalTo(expectedDefault));

        // 2. After configuring a charset via the public setter, getCharset() must return it.
        String charsetName = "US-ASCII";
        Charset charset = Charset.forName(charsetName);
        appender.setCharset(charset);
        Charset expected = charset;
        assertThat("Configured charset should be returned after setCharset",
                appender.getCharset(),
                Matchers.equalTo(expected));
    }
}
