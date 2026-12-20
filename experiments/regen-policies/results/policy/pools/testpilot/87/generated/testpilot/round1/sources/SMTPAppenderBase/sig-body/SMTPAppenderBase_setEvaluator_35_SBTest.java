package ch.qos.logback.core.net;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setEvaluator_35_SBTest {

    @Test
    public void testSetEvaluator() throws Exception {
        // Create a mock evaluator
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = (EventEvaluator<Object>) Mockito.mock(EventEvaluator.class);

        // Create a mock of the abstract SMTPAppenderBase that calls real methods
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Initially the protected field should be null
        Field field = SMTPAppenderBase.class.getDeclaredField("eventEvaluator");
        field.setAccessible(true);
        assertNull("eventEvaluator should be null before setEvaluator()", field.get(appender));

        // Set the evaluator and verify the field is updated
        appender.setEvaluator(mockEvaluator);
        assertSame("eventEvaluator should be the instance passed to setEvaluator()", mockEvaluator, field.get(appender));

        // Setting a null evaluator should clear the field
        appender.setEvaluator(null);
        assertNull("eventEvaluator should be null after setting null", field.get(appender));
    }
}
