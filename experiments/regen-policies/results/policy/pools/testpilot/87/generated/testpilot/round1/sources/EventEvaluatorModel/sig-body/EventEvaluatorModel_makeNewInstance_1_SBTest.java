package ch.qos.logback.core.model;

import ch.qos.logback.core.model.EventEvaluatorModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorModel_makeNewInstance_1_SBTest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance()} method as a public method.
     */
    private static class Exposer extends EventEvaluatorModel {
        public EventEvaluatorModel exposeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a normal instance and an exposer instance.
        EventEvaluatorModel original = new EventEvaluatorModel();
        Exposer exposer = new Exposer();

        // Act: invoke the protected method via the public wrapper.
        EventEvaluatorModel newInstance = exposer.exposeMakeNewInstance();

        // Assert: the returned object is a fresh, non‑null EventEvaluatorModel.
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertTrue("Returned object should be an instance of EventEvaluatorModel",
                newInstance instanceof EventEvaluatorModel);

        // It must not be the same reference as the original or the exposer.
        assertNotSame("makeNewInstance() should create a new instance, not reuse the original",
                original, newInstance);
        assertNotSame("makeNewInstance() should create a new instance, not reuse the caller",
                exposer, newInstance);

        // The class of the new instance must be exactly EventEvaluatorModel (no subclass).
        assertEquals("The class of the created instance should be EventEvaluatorModel",
                EventEvaluatorModel.class, newInstance.getClass());
    }
}
