package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setJndiLocation_42_STest {

    @Test
    public void testSetJndiLocation() throws Exception {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            public String getSubject() {
                return null;
            }

            @Override
            public String getFrom() {
                return null;
            }

            @Override
            public String getTo() {
                return null;
            }

            @Override
            public EventEvaluator<Object> getEvaluator() {
                return null;
            }

            @Override
            public Layout<Object> getLayout() {
                return null;
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // Not needed for this test
                return null;
            }
        };

        // Access the private field that stores the JNDI location
        Field jndiField = SMTPAppenderBase.class.getDeclaredField("jndiLocation");
        jndiField.setAccessible(true);

        // 1. Normal value with surrounding whitespace should be trimmed
        String rawLocation = "  java:comp/env/mail/Session  ";
        appender.setJndiLocation(rawLocation);
        Object stored = jndiField.get(appender);
        assertEquals("java:comp/env/mail/Session", stored);

        // 2. Null value should result in a null field (OptionHelper.trim returns null)
        appender.setJndiLocation(null);
        assertNull(jndiField.get(appender));
    }
}
