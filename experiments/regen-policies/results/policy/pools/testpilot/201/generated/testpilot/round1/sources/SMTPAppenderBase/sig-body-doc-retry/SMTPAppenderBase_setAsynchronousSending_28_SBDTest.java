package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setAsynchronousSending_28_SBDTest {

    @Test
    public void testSetAsynchronousSending() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> makeSubjectLayout() {
                // Not needed for this test
                return null;
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // Not needed for this test
                return null;
            }
        };

        // By default Logback configures asynchronous sending to true
        assertTrue("Default asynchronousSending should be true", appender.isAsynchronousSending());

        // Switch to synchronous sending and verify
        appender.setAsynchronousSending(false);
        assertFalse("asynchronousSending should be false after setting to false", appender.isAsynchronousSending());

        // Switch back to asynchronous sending and verify
        appender.setAsynchronousSending(true);
        assertTrue("asynchronousSending should be true after setting to true", appender.isAsynchronousSending());
    }
}
