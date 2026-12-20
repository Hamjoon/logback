package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance of ParamModel.
        // If ParamModel is abstract, we create an anonymous subclass.
        ParamModel original;
        try {
            original = ParamModel.class.getDeclaredConstructor().newInstance();
        } catch (Exception e) {
            // Fallback to an anonymous subclass if the class cannot be instantiated directly.
            original = new ParamModel() {};
        }

        // Act: invoke the protected makeNewInstance method.
        ParamModel newInstance = original.makeNewInstance();

        // Assert: the returned instance should be non‑null, a different object,
        // and of the same runtime type as the original.
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a new object", original, newInstance);
        assertEquals("Returned instance should be of the same class",
                original.getClass(), newInstance.getClass());
    }
}
