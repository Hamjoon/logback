package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EventEvaluatorBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorBase_stop_5_SBTest {

    @Test
    public void testStop() {
        // Create a concrete instance of the abstract EventEvaluatorBase
        EventEvaluatorBase<Object> evaluator = new EventEvaluatorBase<Object>() {
            @Override
            public boolean evaluate(Object event) {
                return false;
            }
        };

        // Start the evaluator so that the internal 'started' flag becomes true
        evaluator.start();
        assertTrue("Evaluator should be started after start()", evaluator.isStarted());

        // Invoke stop() – the method under test
        evaluator.stop();

        // Verify that the public LifeCycle view reports the evaluator as stopped
        assertFalse("Evaluator should not be started after stop()", evaluator.isStarted());

        // Additionally, verify the internal 'started' field is false via reflection
        try {
            java.lang.reflect.Field startedField = EventEvaluatorBase.class.getDeclaredField("started");
            startedField.setAccessible(true);
            boolean startedValue = (Boolean) startedField.get(evaluator);
            assertFalse("Internal 'started' flag should be false after stop()", startedValue);
        } catch (Exception e) {
            fail("Reflection failed while checking internal state: " + e);
        }
    }
}
