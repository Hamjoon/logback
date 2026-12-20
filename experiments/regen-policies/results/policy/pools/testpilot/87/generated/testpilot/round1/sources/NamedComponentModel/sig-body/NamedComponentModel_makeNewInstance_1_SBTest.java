package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a baseline instance
        NamedComponentModel original = new NamedComponentModel();

        // Act: invoke the protected makeNewInstance() method
        NamedComponentModel newInstance = original.makeNewInstance();

        // Assert: a new, non‑null instance of the same concrete type is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a different object", original, newInstance);
        assertEquals("Returned instance should be of type NamedComponentModel",
                NamedComponentModel.class, newInstance.getClass());
    }
}
