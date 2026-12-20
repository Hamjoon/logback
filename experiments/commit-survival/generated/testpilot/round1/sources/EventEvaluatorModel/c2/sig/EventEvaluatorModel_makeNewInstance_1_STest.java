package ch.qos.logback.core.model;

import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a model instance
        EventEvaluatorModel original = new EventEvaluatorModel();

        // Act: invoke the protected makeNewInstance() method
        EventEvaluatorModel newInstance = original.makeNewInstance();

        // Assert: a new, non‑null instance of the same type is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a different object", original, newInstance);
        assertEquals("Returned instance should be of type EventEvaluatorModel",
                EventEvaluatorModel.class, newInstance.getClass());
    }
}
