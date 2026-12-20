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
        EventEvaluatorModel copy = original.makeNewInstance();

        // Assert: a new instance is returned
        assertNotNull("makeNewInstance() should not return null", copy);
        // It must be a distinct object, not the same reference
        assertNotSame("makeNewInstance() should return a new object", original, copy);
        // The returned object must be of the exact same runtime type
        assertEquals("Returned object should be of type EventEvaluatorModel",
                EventEvaluatorModel.class, copy.getClass());

        // Optional sanity checks: default state (no side‑effects from the original)
        // Assuming EventEvaluatorModel has a getEvaluatorClassName() accessor; if not, this is a harmless no‑op.
        // The test should still compile even if the method does not exist, so we guard it with reflection.
        try {
            java.lang.reflect.Method getter = EventEvaluatorModel.class.getMethod("getEvaluatorClassName");
            Object originalValue = getter.invoke(original);
            Object copyValue = getter.invoke(copy);
            assertEquals("New instance should have the same default evaluator class name as the original",
                    originalValue, copyValue);
        } catch (NoSuchMethodException ignored) {
            // If the accessor does not exist, we simply skip this part of the verification.
        } catch (Exception e) {
            fail("Unexpected exception while checking default state: " + e);
        }
    }
}
