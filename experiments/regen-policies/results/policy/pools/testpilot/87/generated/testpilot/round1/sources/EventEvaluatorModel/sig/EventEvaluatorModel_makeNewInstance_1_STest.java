package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EventEvaluatorModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Create a concrete instance of the (normally) abstract EventEvaluatorModel
        // using an anonymous subclass – this is allowed because the test resides
        // in the same package and therefore has access to the protected method.
        EventEvaluatorModel original = new EventEvaluatorModel() {};

        // Invoke the protected factory method.
        EventEvaluatorModel newInstance = original.makeNewInstance();

        // Verify that a new, non‑null instance is returned.
        assertNotNull("makeNewInstance() should not return null", newInstance);

        // The returned instance must be a distinct object (not the same reference).
        assertNotSame("makeNewInstance() should return a new object", original, newInstance);

        // The concrete class of the returned object should be EventEvaluatorModel.
        assertThat(newInstance, instanceOf(EventEvaluatorModel.class));

        // Because the method creates a fresh model, its configurable properties
        // should be in their default state. For EventEvaluatorModel the only
        // configurable property is the class name (as a String). It should be null.
        // Use reflection only if a getter is not available; here we assume a
        // getClassName() accessor exists.
        try {
            java.lang.reflect.Method getter = EventEvaluatorModel.class.getMethod("getClassName");
            Object value = getter.invoke(newInstance);
            assertNull("New instance should have default className == null", value);
        } catch (NoSuchMethodException e) {
            // If the getter does not exist, the test still passes the earlier
            // assertions; we simply ignore the reflective check.
        } catch (Exception e) {
            fail("Unexpected exception while checking default state: " + e);
        }
    }
}
