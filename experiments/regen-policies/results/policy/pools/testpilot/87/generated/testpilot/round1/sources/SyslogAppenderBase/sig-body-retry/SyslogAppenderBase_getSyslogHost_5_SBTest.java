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
                    public void init(OutputStream os) {
                        // no‑op
                    }

                    @Override
                    public void close() {
                        // no‑op
                    }

                    @Override
                    public void doEncode(Object event) throws IOException {
                        // no‑op
                    }

                    @Override
                    public byte[] encode(Object event) {
                        return new byte[0];
                    }

                    @Override
                    public boolean isStarted() {
                        return true;
                    }

                    @Override
                    public byte[] headerBytes() {
                        return new byte[0];
                    }

                    @Override
                    public byte[] footerBytes() {
                        return new byte[0];
                    }
                };
            }

            @Override
            protected int getSeverityForEvent(Object eventObject) {
                // Return a dummy severity; the actual value is irrelevant for this test
                return 0;
            }
        };

        // Set a known host name and verify that the getter returns the same value
        String expectedHost = "syslog.example.com";
        appender.setSyslogHost(expectedHost);
        String actualHost = appender.getSyslogHost();

        assertEquals(
                "The syslog host returned by getSyslogHost() should match the value set via setSyslogHost()",
                expectedHost,
                actualHost);
    }
}
