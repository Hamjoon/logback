package ch.qos.logback.core.net;

import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setEvaluator_35_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise {@code setEvaluator}.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
            return "dummy-subject";
        }

        @Override
        public String getBody() {
            return "dummy-body";
        }

        @Override
        public String getFrom() {
            return "dummy-from@example.com";
        }

        @Override
        public String getTo() {
            return "dummy-to@example.com";
        }

        @Override
        public String getSMTPHost() {
            return "localhost";
        }

        @Override
        public int getSMTPPort() {
            return 25;
        }

        @Override
        public String getUsername() {
            return null;
        }

        @Override
        public String getPassword() {
            return null;
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            // A very simple PatternLayout; the actual pattern is irrelevant for this test.
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            return layout;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are not testing the actual sending logic.
        }
    }

    @Test
    public void testSetEvaluator() {
        // Arrange: create the appender and a mock evaluator.
        DummySMTPAppender appender = new DummySMTPAppender();
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = Mockito.mock(EventEvaluator.class);

        // Act: set the evaluator.
        appender.setEvaluator(mockEvaluator);

        // Assert: the private field `eventEvaluator` must now reference the mock.
        try {
            java.lang.reflect.Field field = SMTPAppenderBase.class.getDeclaredField("eventEvaluator");
            field.setAccessible(true);
            Object actual = field.get(appender);
            assertSame("SMTPAppenderBase#setEvaluator should store the supplied evaluator",
                    mockEvaluator, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while verifying the evaluator field: " + e);
        }
    }
}
