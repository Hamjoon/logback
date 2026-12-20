package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.nio.charset.Charset;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getCharset_18_SBDTest {

    @Test
    public void testGetCharset() {
        // SyslogAppenderBase is abstract, so we provide a minimal concrete implementation.
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing purposes.
            }
        };

        // Set a known charset and verify that getCharset returns the same instance.
        String charsetName = "UTF-16";
        appender.setCharset(charsetName);
        Charset expected = Charset.forName(charsetName);
        Charset actual = appender.getCharset();

        assertNotNull("Charset should not be null after setting it", actual);
        assertEquals("Returned charset should match the one that was set", expected, actual);
    }
}
