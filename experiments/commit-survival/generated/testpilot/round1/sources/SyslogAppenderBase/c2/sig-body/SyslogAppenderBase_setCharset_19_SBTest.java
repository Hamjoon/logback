package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.nio.charset.Charset;
import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setCharset(Charset)}.
 */
public class SyslogAppenderBase_setCharset_19_SBTest {

    @Test
    public void testSetCharset() throws Exception {
        // Create a real‑method mock of the abstract class so that the concrete
        // setCharset implementation is executed.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = (SyslogAppenderBase<Object>)
                Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Choose a charset that is different from the default (UTF-8).
        Charset expected = Charset.forName("UTF-16LE");

        // Invoke the method under test.
        appender.setCharset(expected);

        // Use reflection to read the protected 'charset' field.
        Field charsetField = SyslogAppenderBase.class.getDeclaredField("charset");
        charsetField.setAccessible(true);
        Charset actual = (Charset) charsetField.get(appender);

        // Verify that the field was set correctly.
        assertThat("Charset should be set to the value passed to setCharset()", actual, Matchers.is(expected));
    }
}
