package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setEvaluator_35_SBTest {

    @Test
    public void testSetEvaluator() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            public Layout<Object> getLayout() {
                return null;
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // no‑op for testing
                return null;
            }
        };

        // Mock an EventEvaluator
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = Mockito.mock(EventEvaluator.class);

        // Invoke the method under test
        appender.setEvaluator(mockEvaluator);

        // Verify that the internal field was set correctly via reflection
        try {
            Field evaluatorField = SMTPAppenderBase.class.getDeclaredField("eventEvaluator");
            evaluatorField.setAccessible(true);
            Object fieldValue = evaluatorField.get(appender);
            assertSame(
                "The evaluator set via setEvaluator should be stored in the internal field",
                mockEvaluator,
                fieldValue
            );
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while accessing eventEvaluator field: " + e);
        }
    }
}
