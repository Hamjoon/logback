package ch.qos.logback.core.net;

import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;

/**
 * Tests the {@code setEvaluator} method of {@link SMTPAppenderBase}.
 */
public class SMTPAppenderBase_setEvaluator_35_SDTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     * It simply implements the abstract {@code append} method with a no‑op.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<DeferredProcessingAware> {
        @Override
        protected void append(DeferredProcessingAware eventObject) {
            // no‑op for test purposes
        }
    }

    @Test
    public void testSetEvaluator() {
        // Create a concrete SMTPAppenderBase implementation
        TestSMTPAppender appender = new TestSMTPAppender();

        // Mock an EventEvaluator for DeferredProcessingAware
        @SuppressWarnings("unchecked")
        EventEvaluator<DeferredProcessingAware> mockEvaluator =
                (EventEvaluator<DeferredProcessingAware>) Mockito.mock(EventEvaluator.class);

        // Set the evaluator
        appender.setEvaluator(mockEvaluator);

        // Verify that the evaluator was stored correctly
        assertSame("The evaluator set via setEvaluator should be returned by getEvaluator",
                mockEvaluator, appender.getEvaluator());
    }
}
