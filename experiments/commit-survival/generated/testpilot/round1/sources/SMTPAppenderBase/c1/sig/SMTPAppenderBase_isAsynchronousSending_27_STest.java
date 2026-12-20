package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_isAsynchronousSending_27_STest {

    @Test
    public void testIsAsynchronousSending() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String getSubject() {
                return "test-subject";
            }

            @Override
            protected Layout<Object> getLayout() {
                // Simple layout that returns an empty string for any event
                return new PatternLayoutBase<Object>() {
                    @Override
                    public String doLayout(Object event) {
                        return "";
                    }
                };
            }

            @Override
            protected EventEvaluator<Object> getEvaluator() {
                // Dummy evaluator that never triggers
                return new EventEvaluator<Object>() {
                    @Override
                    public boolean evaluate(Object event) throws EvaluationException {
                        return false;
                    }

                    @Override
                    public void start() {
                        // no‑op
                    }

                    @Override
                    public void stop() {
                        // no‑op
                    }

                    @Override
                    public boolean isStarted() {
                        return true;
                    }
                };
            }
        };

        // By default the appender should not use asynchronous sending
        assertFalse("Default asynchronousSending should be false", appender.isAsynchronousSending());

        // Enable asynchronous sending and verify the getter reflects the change
        appender.setAsynchronousSending(true);
        assertTrue("asynchronousSending should be true after setter", appender.isAsynchronousSending());

        // Disable again and verify
        appender.setAsynchronousSending(false);
        assertFalse("asynchronousSending should be false after resetting", appender.isAsynchronousSending());
    }
}
