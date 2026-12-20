package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class EventEvaluatorModel_makeNewInstance_1_STest {

    /**
     * Verify that {@code EventEvaluatorModel#makeNewInstance()} creates a fresh,
     * non‑null instance of {@code EventEvaluatorModel} that is distinct from the
     * caller.
     */
    @Test
    public void testMakeNewInstance() {
        // Subclass that exposes the protected makeNewInstance() method
        class Exposed extends EventEvaluatorModel {
            public EventEvaluatorModel exposeMakeNewInstance() {
                return super.makeNewInstance();
            }
        }

        Exposed caller = new Exposed();
        EventEvaluatorModel newInstance = caller.exposeMakeNewInstance();

        // The new instance must not be null
        assertNotNull("makeNewInstance() returned null", newInstance);
        // It must be a distinct object (not the same reference)
        assertNotSame("makeNewInstance() returned the same instance", caller, newInstance);
        // Its concrete class should be EventEvaluatorModel
        assertEquals("Unexpected class for the created instance",
                EventEvaluatorModel.class, newInstance.getClass());
    }
}
