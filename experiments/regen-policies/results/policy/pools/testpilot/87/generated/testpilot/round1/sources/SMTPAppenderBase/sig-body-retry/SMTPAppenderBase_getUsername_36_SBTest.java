package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getUsername_36_SBTest {

    @Test
    public void testGetUsername() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> makeSubjectLayout() {
                return null; // not needed for this test
            }

            @Override
            protected Layout<Object> makeBodyLayout() {
                return null; // not needed for this test
            }

            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // no‑op for this test
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // not needed for this test
                return null;
            }
        };

        String expectedUsername = "alice@example.com";
        appender.setUsername(expectedUsername);

        // Verify that getUsername returns the value set via setUsername
        assertEquals(expectedUsername, appender.getUsername());
    }
}
