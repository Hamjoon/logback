package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setJndiLocation_42_STest {

    // Minimal concrete subclass to allow instantiation of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected String getSubjectStr(Object event) {
            return null;
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null;
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testSetJndiLocation() {
        TestSMTPAppender appender = new TestSMTPAppender();

        String expectedLocation = "java:comp/env/mail/Session";
        appender.setJndiLocation(expectedLocation);

        // Verify that the JNDI location was stored correctly
        assertEquals("JNDI location should be set to the value passed to setJndiLocation",
                expectedLocation, appender.getJndiLocation());
    }
}
