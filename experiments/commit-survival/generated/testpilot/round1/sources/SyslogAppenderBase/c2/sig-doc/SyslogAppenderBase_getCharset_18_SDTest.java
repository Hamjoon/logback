package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.nio.charset.Charset;

import static org.junit.Assert.*;

public class SyslogAppenderBase_getCharset_18_SDTest {

    @Test
    public void testGetCharset() throws Exception {
        // Create a partial mock that calls real methods (SyslogAppenderBase is abstract)
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = (SyslogAppenderBase<Object>) Mockito.mock(SyslogAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // -----------------------------------------------------------------
        // 1. When no charset is configured, getCharset() should return the
        //    default charset defined by CoreConstants.DEFAULT_CHARSET ("UTF-8").
        // -----------------------------------------------------------------
        // Ensure the private field 'charset' is null (it is by default, but we
        // set it explicitly to avoid any side‑effects from other tests).
        Field charsetField = SyslogAppenderBase.class.getDeclaredField("charset");
        charsetField.setAccessible(true);
        charsetField.set(appender, null);

        Charset defaultCharset = Charset.forName(CoreConstants.DEFAULT_CHARSET);
        assertEquals("Default charset should be UTF‑8 as defined by CoreConstants",
                defaultCharset, appender.getCharset());

        // -----------------------------------------------------------------
        // 2. When a charset is explicitly set, getCharset() must return that
        //    exact instance.
        // -----------------------------------------------------------------
        Charset isoCharset = Charset.forName("ISO-8859-1");
        charsetField.set(appender, isoCharset);

        assertEquals("Explicitly set charset should be returned unchanged",
                isoCharset, appender.getCharset());
    }
}
