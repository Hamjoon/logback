package ch.qos.logback.core.net;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setEvaluator_35_SBDTest {

    @Test
    public void testSetEvaluator() throws Exception {
        // Create a mock EventEvaluator
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);

        // Create a real‑method mock of the abstract SMTPAppenderBase
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Invoke the method under test
        appender.setEvaluator(mockEvaluator);

        // Use reflection to read the protected field 'eventEvaluator'
        Field evaluatorField = SMTPAppenderBase.class.getDeclaredField("eventEvaluator");
        evaluatorField.setAccessible(true);
        Object fieldValue = evaluatorField.get(appender);

        // Verify that the field was set to the mock evaluator
        assertSame("The evaluator should be stored in the internal field", mockEvaluator, fieldValue);
    }
}
