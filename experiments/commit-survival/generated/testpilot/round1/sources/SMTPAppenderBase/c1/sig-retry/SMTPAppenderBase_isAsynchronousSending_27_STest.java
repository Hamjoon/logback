package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class SMTPAppenderBase_isAsynchronousSending_27_STest {

    @Test
    public void testIsAsynchronousSending() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {

            // -----------------------------------------------------------------
            // Required abstract members from SMTPAppenderBase
            // -----------------------------------------------------------------
            @Override
            public String getSubject() {
                return "test-subject";
            }

            @Override
            public Layout<Object> getLayout() {
                // Simple layout that returns an empty string for any event
                return new PatternLayoutBase<Object>() {
                    @Override
                    public String doLayout(Object event) {
                        return "";
                    }

                    @Override
                    public Map<String, String> getDefaultConverterMap() {
                        return Collections.emptyMap();
                    }
                };
            }

            @Override
            public EventEvaluator<Object> getEvaluator() {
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

                    @Override
                    public void setName(String name) {
                        // no‑op
                    }

                    @Override
                    public String getName() {
                        return null;
                    }
                };
            }

            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
                // Very small implementation – pattern is ignored for the test
                return new PatternLayoutBase<Object>() {
                    @Override
                    public String doLayout(Object event) {
                        return "";
                    }

                    @Override
                    public Map<String, String> getDefaultConverterMap() {
                        return Collections.emptyMap();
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
