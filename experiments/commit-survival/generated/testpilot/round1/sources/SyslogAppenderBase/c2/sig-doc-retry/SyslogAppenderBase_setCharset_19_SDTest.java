package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.Charset;

/**
 * Tests for {@link SyslogAppenderBase#setCharset(Charset)}.
 */
public class SyslogAppenderBase_setCharset_19_SDTest {

    @Test
    public void testSetCharset() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op – we only need the instance to call setCharset
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a default severity (e.g., INFO = 6) – the actual value is irrelevant for this test
                return 6;
            }
        };

        // Choose a non‑default charset
        Charset isoCharset = Charset.forName("ISO-8859-1");

        // Invoke the method under test
        appender.setCharset(isoCharset);

        // Try to obtain the charset via a public getter if it exists,
        // otherwise fall back to reflection on the private field.
        Charset actualCharset = null;
        try {
            Method getter = SyslogAppenderBase.class.getMethod("getCharset");
            actualCharset = (Charset) getter.invoke(appender);
        } catch (NoSuchMethodException ignored) {
            // No public getter – use reflection on the private field
            try {
                Field field = SyslogAppenderBase.class.getDeclaredField("charset");
                field.setAccessible(true);
                actualCharset = (Charset) field.get(appender);
            } catch (Exception e) {
                fail("Unable to access charset field via reflection: " + e);
            }
        } catch (Exception e) {
            fail("Unexpected exception when invoking getCharset(): " + e);
        }

        // Verify that the charset was correctly stored
        assertEquals("SyslogAppenderBase should store the charset supplied via setCharset()", isoCharset, actualCharset);
    }
}
