package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;

/**
 * Tests the {@link SMTPAppenderBase#setEvaluator(EventEvaluator)} method.
 */
public class SMTPAppenderBase_setEvaluator_35_SDTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} that
     * implements the abstract {@code makeNewToPatternLayout} method.
     */
    private static class TestAppender extends SMTPAppenderBase<Object> {

        // The abstract methods required by SMTPAppenderBase.
        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public Layout<Object> getSubjectLayout() {
            return null;
        }

        // Required abstract method – for the purpose of this test we can return null.
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testSetEvaluator() {
        // Arrange: create the appender and a mock evaluator.
        TestAppender appender = new TestAppender();
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);

        // Act: set the evaluator.
        appender.setEvaluator(mockEvaluator);

        // Assert: the evaluator stored inside the appender is the same instance we passed.
        // SMTPAppenderBase provides a public getter for the evaluator.
        assertSame("The evaluator should be stored unchanged", mockEvaluator, appender.getEvaluator());
    }
}
