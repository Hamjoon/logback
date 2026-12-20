package ch.qos.logback.core.net;

import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the {@link SMTPAppenderBase#setEvaluator(EventEvaluator)} method.
 */
public class SMTPAppenderBase_setEvaluator_35_SDTest {

    @Test
    @SuppressWarnings("unchecked")
    public void testSetEvaluator() throws Exception {
        // Create a mock evaluator
        EventEvaluator<Object> mockEvaluator = Mockito.mock(EventEvaluator.class);

        // Create a real‑method mock of the abstract SMTPAppenderBase.
        // CALLS_REAL_METHODS makes the mock invoke real implementations for non‑stubbed methods.
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Access the (possibly protected) evaluator field via reflection
        Field evaluatorField = SMTPAppenderBase.class.getDeclaredField("evaluator");
        evaluatorField.setAccessible(true);

        // Initially the evaluator should be null
        assertNull("Evaluator should be null before being set", evaluatorField.get(appender));

        // Set the evaluator and verify that the field contains the same instance
        appender.setEvaluator(mockEvaluator);
        assertSame("Field should contain the evaluator that was set", mockEvaluator, evaluatorField.get(appender));

        // Setting a null evaluator should clear the field
        appender.setEvaluator(null);
        assertNull("Evaluator should be null after setting null", evaluatorField.get(appender));
    }
}
