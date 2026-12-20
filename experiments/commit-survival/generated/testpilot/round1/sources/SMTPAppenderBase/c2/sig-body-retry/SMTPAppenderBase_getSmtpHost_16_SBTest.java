package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSmtpHost_16_SBTest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            return null;
        }

        @Override
        protected Layout<Object> makeBodyLayout() {
            return null;
        }

        @Override
        protected EventEvaluator<Object> makeEvaluator() {
            return null;
        }

        @Override
        protected CyclicBufferTracker<Object> makeCyclicBufferTracker() {
            return null;
        }

        // New abstract method introduced in SMTPAppenderBase
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testGetSmtpHost() {
        DummySMTPAppender appender = new DummySMTPAppender();
        String expectedHost = "smtp.example.com";
        appender.setSmtpHost(expectedHost);
        assertEquals(expectedHost, appender.getSmtpHost());
    }
}
