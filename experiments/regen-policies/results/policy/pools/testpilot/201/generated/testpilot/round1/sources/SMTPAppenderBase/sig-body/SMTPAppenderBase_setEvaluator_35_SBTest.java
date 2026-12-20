package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setEvaluator_35_SBTest {

    /**
     * Verify that {@link SMTPAppenderBase#setEvaluator(EventEvaluator)} correctly stores the
     * supplied evaluator. The test creates a concrete subclass of the abstract
     * {@code SMTPAppenderBase}, injects a mock {@code EventEvaluator} and then uses reflection
     * to read the private {@code eventEvaluator} field, asserting that it is the same instance
     * that was supplied.
     */
    @Test
    public void testSetEvaluator() throws Exception {
        // Arrange – a mock evaluator and a minimal concrete appender
        @SuppressWarnings("unchecked")
        EventEvaluator<String> mockEvaluator = Mockito.mock(EventEvaluator.class);

        SMTPAppenderBase<String> appender = new SMTPAppenderBase<String>() {
            @Override
            public Layout<String> getLayout() {
                // a trivial layout that just returns the message unchanged
                return new Layout<String>() {
                    @Override public String doLayout(String event) { return event; }
                    @Override public void start() {}
                    @Override public void stop() {}
                    @Override public boolean isStarted() { return true; }
                    @Override public void setContext(ch.qos.logback.core.Context context) {}
                    @Override public ch.qos.logback.core.Context getContext() { return null; }
                    @Override public void addError(String msg) {}
                    @Override public void addError(String msg, Throwable ex) {}
                    @Override public void addInfo(String msg) {}
                    @Override public void addInfo(String msg, Throwable ex) {}
                    @Override public void addWarn(String msg) {}
                    @Override public void addWarn(String msg, Throwable ex) {}
                    @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
                };
            }

            @Override
            public Layout<String> getSubjectLayout() {
                return null; // not needed for this test
            }

            @Override
            public Class<? extends EventEvaluator<String>> getEvaluatorClass() {
                return null; // not needed for this test
            }

            @Override
            protected void append(String eventObject) {
                // no‑op – not used in this test
            }
        };

        // Act – set the evaluator
        appender.setEvaluator(mockEvaluator);

        // Assert – the private field must now reference the mock evaluator
        Field evaluatorField = SMTPAppenderBase.class.getDeclaredField("eventEvaluator");
        evaluatorField.setAccessible(true);
        Object storedEvaluator = evaluatorField.get(appender);
        assertSame("The evaluator stored inside SMTPAppenderBase should be the one supplied via setEvaluator",
                mockEvaluator, storedEvaluator);
    }
}
