package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getFrom_9_SBTest {

    @Test
    public void testGetFrom() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            public String getSubject() { return null; }

            @Override
            public Layout<Object> getLayout() { return null; }

            @Override
            public EventEvaluator<Object> getEvaluator() { return null; }

            @Override
            public CyclicBufferTracker getCyclicBufferTracker() { return null; }

            @Override
            public String getSMTPHost() { return null; }

            @Override
            public int getSMTPPort() { return 0; }

            @Override
            public String getUsername() { return null; }

            @Override
            public String getPassword() { return null; }

            @Override
            public boolean getSTARTTLS() { return false; }

            @Override
            public boolean getSSL() { return false; }
        };

        // By default the 'from' field should be null
        assertNull("Default from address should be null", appender.getFrom());

        // Set a from address and verify that getFrom returns it
        String expectedFrom = "sender@example.com";
        appender.setFrom(expectedFrom);
        assertEquals("getFrom should return the value set via setFrom", expectedFrom, appender.getFrom());
    }
}
