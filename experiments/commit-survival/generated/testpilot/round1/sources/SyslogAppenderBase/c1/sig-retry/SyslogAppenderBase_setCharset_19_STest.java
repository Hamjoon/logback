package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.net.SyslogAppenderBase.Facility;
import org.junit.Test;

import java.nio.charset.Charset;

import static org.junit.Assert.*;

public class SyslogAppenderBase_setCharset_19_STest {

    @Test
    public void testSetCharset() throws Exception {
        // Create a minimal concrete instance of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            public String getSyslogHost() {
                return "localhost";
            }

            @Override
            public int getPort() {
                return 514;
            }

            @Override
            public Facility getFacility() {
                return Facility.LOCAL0;
            }

            @Override
            public String getSuffixPattern() {
                return "";
            }

            @Override
            public int getSeverityForEvent(Object event) {
                // For the purpose of this test the severity is irrelevant.
                return 0;
            }

            @Override
            public Layout<Object> buildLayout() {
                // No layout needed for charset testing.
                return null;
            }
        };

        // 1. Set a non‑null charset and verify it is stored correctly
        Charset utf8 = Charset.forName("UTF-8");
        appender.setCharset(utf8);
        assertEquals("Charset should be set to UTF‑8", utf8, appender.getCharset());

        // 2. Set charset to null and verify the field becomes null
        appender.setCharset(null);
        assertNull("Charset should be null after setting null", appender.getCharset());
    }
}
