package ch.qos.logback.core.net;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Tests for {@link SyslogAppenderBase#getSyslogHost()}.
 */
public class SyslogAppenderBase_getSyslogHost_5_SBTest {

    @Test
    public void testGetSyslogHost() {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op – we are only interested in the getter/setter behaviour
            }

            @Override
            protected Encoder<Object> buildEncoder() {
                // Return a dummy encoder; its behaviour is irrelevant for this test
                return new Encoder<Object>() {
                    @Override
                    public void init(OutputStream os) { }

                    @Override
                    public void close() { }

                    @Override
                    public void doEncode(Object event) throws IOException { }

                    @Override
                    public byte[] encode(Object event) {
                        return new byte[0];
                    }

                    @Override
                    public boolean isStarted() {
                        return true;
                    }
                };
            }
        };

        // Set a known host name and verify that the getter returns the same value
        String expectedHost = "syslog.example.com";
        appender.setSyslogHost(expectedHost);
        String actualHost = appender.getSyslogHost();

        assertEquals("The syslog host returned by getSyslogHost() should match the value set via setSyslogHost()", 
                     expectedHost, actualHost);
    }
}
