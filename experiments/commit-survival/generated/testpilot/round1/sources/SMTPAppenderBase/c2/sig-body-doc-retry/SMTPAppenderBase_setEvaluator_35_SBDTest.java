package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setEvaluator_35_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it in the test. All abstract methods are stubbed with harmless
     * values – the test only cares about the {@code setEvaluator} behaviour.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
            return "test-subject";
        }

        @Override
        public String getFrom() {
            return "from@example.com";
        }

        @Override
        public String getTo() {
            return "to@example.com";
        }

        @Override
        public String getSMTPHost() {
            return "localhost";
        }

        @Override
        public int getSMTPPort() {
            return 25;
        }

        // The base class does not declare an abstract getLayout() method,
        // so we do not override it here.

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // For the purpose of this test a null layout is sufficient.
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for the evaluator test.
        }
    }

    @Test
    public void testSetEvaluator() throws Exception {
        // Arrange: create the appender and a mock evaluator.
        DummySMTPAppender appender = new DummySMTPAppender();
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = Mockito.mock(EventEvaluator.class);

        // Act: set the evaluator.
        appender.setEvaluator(mockEvaluator);

        // Assert: the protected field 'eventEvaluator' now references the mock.
        Field evaluatorField = SMTPAppenderBase.class.getDeclaredField("eventEvaluator");
        evaluatorField.setAccessible(true);
        Object fieldValue = evaluatorField.get(appender);
        assertSame("The evaluator field should contain the mock instance", mockEvaluator, fieldValue);

        // Act again: clear the evaluator by passing null.
        appender.setEvaluator(null);

        // Assert: the field is now null.
        Object clearedValue = evaluatorField.get(appender);
        assertNull("The evaluator field should be null after setting null", clearedValue);
    }
}
