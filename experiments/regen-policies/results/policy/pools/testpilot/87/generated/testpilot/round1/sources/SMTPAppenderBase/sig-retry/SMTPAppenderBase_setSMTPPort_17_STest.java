package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSMTPPort_17_STest {

    @Test
    public void testSetSMTPPort() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // No‑op implementation for testing purposes
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // Return a trivial Layout implementation – it will never be used in this test
                return new LayoutBase<Object>() {
                    @Override
                    public String doLayout(Object event) {
                        return "";
                    }
                };
            }
        };

        // Verify the default SMTP port (Logback defaults to 25)
        assertEquals("Default SMTP port should be 25", 25, appender.getSMTPPort());

        // Change the port using the setter
        int newPort = 587;
        appender.setSMTPPort(newPort);

        // Verify that the getter reflects the new value
        assertEquals("SMTP port should be updated to the value set via setSMTPPort",
                     newPort, appender.getSMTPPort());
    }
}
