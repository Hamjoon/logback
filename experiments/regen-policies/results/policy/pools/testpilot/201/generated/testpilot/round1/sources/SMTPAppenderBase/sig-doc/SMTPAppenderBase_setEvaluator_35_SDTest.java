package ch.qos.logback.core.net;

import ch.qos.logback.classic.net.SMTPAppender;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;

/**
 * Tests the {@code setEvaluator} method of {@link SMTPAppenderBase}.
 */
public class SMTPAppenderBase_setEvaluator_35_SDTest {

    @Test
    public void testSetEvaluator() {
        // Create a concrete SMTPAppender (it extends SMTPAppenderBase<ILoggingEvent>)
        SMTPAppender appender = new SMTPAppender();

        // Mock an EventEvaluator for ILoggingEvent
        @SuppressWarnings("unchecked")
        EventEvaluator<ILoggingEvent> mockEvaluator = (EventEvaluator<ILoggingEvent>) Mockito.mock(EventEvaluator.class);

        // Set the evaluator
        appender.setEvaluator(mockEvaluator);

        // Verify that the evaluator was stored correctly
        assertSame("The evaluator set via setEvaluator should be returned by getEvaluator",
                mockEvaluator, appender.getEvaluator());
    }
}
