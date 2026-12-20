package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getJndiLocation_41_SBTest {

    @Test
    public void testGetJndiLocation() {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // no‑op for testing
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Minimal implementation sufficient for the test
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                return layout;
            }
        };

        // By default the JNDI location should be null
        assertNull("JNDI location should be null before it is set", appender.getJndiLocation());

        // Set a JNDI location and verify that the getter returns the same value
        String expectedLocation = "java:comp/env/mail";
        appender.setJndiLocation(expectedLocation);
        assertEquals("Getter should return the value set via setter", expectedLocation, appender.getJndiLocation());
    }
}
