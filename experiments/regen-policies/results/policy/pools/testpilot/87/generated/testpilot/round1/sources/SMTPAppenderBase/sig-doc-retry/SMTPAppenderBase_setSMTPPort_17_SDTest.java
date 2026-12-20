package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSMTPPort(int)}.
 */
public class SMTPAppenderBase_setSMTPPort_17_SDTest {

    @Test
    public void testSetSMTPPort() throws Exception {
        // Create a minimal concrete instance of the abstract class.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String makeSubject(Object event) {
                return "subject";
            }

            @Override
            protected void makeBody(Object event, CyclicBuffer<Object> cb, StringBuilder sb) {
                // no‑op for test
            }

            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // no‑op for test
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                layout.setContext(getContext());
                layout.start();
                return layout;
            }
        };

        // Access the private smtpPort field via reflection.
        Field smtpPortField = SMTPAppenderBase.class.getDeclaredField("smtpPort");
        smtpPortField.setAccessible(true);

        // A set of representative port values, including edge cases.
        int[] portsToTest = {25, 587, 2525, 0, -1, 65535};

        for (int port : portsToTest) {
            appender.setSMTPPort(port);
            int actualPort = (int) smtpPortField.get(appender);
            assertEquals("SMTP port should be set to the value passed to setSMTPPort", port, actualPort);
        }
    }
}
