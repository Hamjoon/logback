package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_makeNewInstance_1_SBTest {

    /**
     * A concrete subclass that simply exposes the protected {@code makeNewInstance}
     * method so it can be invoked from the test.
     */
    private static class TestNamedModel extends NamedModel {
        NamedModel invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance of the subclass
        TestNamedModel original = new TestNamedModel();

        // Act: call the protected method via the exposing wrapper
        NamedModel newInstance = original.invokeMakeNewInstance();

        // Assert: a new, non‑null instance is returned
        assertNotNull("makeNewInstance should not return null", newInstance);

        // Assert: the returned instance is a different object from the caller
        assertNotSame("makeNewInstance should return a new instance", original, newInstance);

        // Assert: the returned instance is exactly of type NamedModel (not a subclass)
        assertEquals("Returned instance should be of type NamedModel",
                NamedModel.class, newInstance.getClass());

        // (Optional) If NamedModel has a name property, verify it is in its default state.
        // This is defensive – it will simply pass if the method does not exist.
        try {
            java.lang.reflect.Method getName = NamedModel.class.getMethod("getName");
            Object nameValue = getName.invoke(newInstance);
            assertNull("Default name should be null", nameValue);
        } catch (NoSuchMethodException ignored) {
            // NamedModel does not expose a getName method – nothing to assert here.
        } catch (Exception e) {
            fail("Unexpected exception while checking default state: " + e);
        }
    }
}
