package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SyslogAppenderBase#setCharset(Charset)}.
 */
public class SyslogAppenderBase_setCharset_19_SBDTest {

    @Test
    public void testSetCharset() throws Exception {
        // Create a real‑method mock of the abstract class so we can invoke its concrete methods.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = (SyslogAppenderBase<Object>) Mockito.mock(
                SyslogAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Verify the initial state (the field is null before any explicit setting).
        Field charsetField = SyslogAppenderBase.class.getDeclaredField("charset");
        charsetField.setAccessible(true);
        assertNull("Charset should be null before being set", charsetField.get(appender));

        // Set a specific charset.
        Charset expected = StandardCharsets.US_ASCII;
        appender.setCharset(expected);

        // Retrieve the value via reflection and assert it matches the one we set.
        Charset actual = (Charset) charsetField.get(appender);
        assertEquals("Charset should be set to the value provided via setCharset()", expected, actual);
    }
}
