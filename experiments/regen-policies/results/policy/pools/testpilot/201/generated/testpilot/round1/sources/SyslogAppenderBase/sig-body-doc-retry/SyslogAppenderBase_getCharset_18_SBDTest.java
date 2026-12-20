package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.nio.charset.Charset;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getCharset_18_SBDTest {

    @Test
    public void testGetCharset() {
        // Provide a minimal concrete implementation of the abstract SyslogAppenderBase.
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing purposes.
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity value; the actual value is irrelevant for this test.
                return 0;
            }
        };

        // Set a known charset and verify that getCharset returns the same instance.
        Charset charset = Charset.forName("UTF-16");
        appender.setCharset(charset);

        Charset actual = appender.getCharset();

        assertNotNull("Charset should not be null after setting it", actual);
        assertEquals("Returned charset should match the one that was set", charset, actual);
    }
}
