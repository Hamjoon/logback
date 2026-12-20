package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a ParamModel instance (the "owner" of the protected method)
        ParamModel original = new ParamModel();

        // Act: invoke the protected makeNewInstance() method
        ParamModel newInstance = original.makeNewInstance();

        // Assert: a new, non‑null instance of the same concrete class is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertTrue("Returned object should be an instance of ParamModel",
                newInstance instanceof ParamModel);
        assertEquals("Returned object should be of the exact class ParamModel",
                ParamModel.class, newInstance.getClass());

        // The new instance must be a different object than the original
        assertNotSame("makeNewInstance() should return a distinct object", original, newInstance);
    }
}
