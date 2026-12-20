package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSMTPHost_15_SBTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise {@code getSMTPHost()}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            // No subject layout is needed for this test.
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // No pattern layout is needed for this test.
            return null;
        }
    }

    @Test
    public void testGetSMTPHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // By default the SMTP host should be {@code null}.
        assertNull("SMTP host should be null before it is set", appender.getSMTPHost());

        // After setting a host, the getter must return the same value.
        String expectedHost = "mail.example.com";
        appender.setSMTPHost(expectedHost);
        assertEquals("SMTP host getter should return the value set via setter",
                     expectedHost, appender.getSMTPHost());
    }
}
