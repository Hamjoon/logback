package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a PropertyModel instance and (optionally) set some state.
        PropertyModel original = new PropertyModel();

        // Act: invoke the protected makeNewInstance() method.
        PropertyModel newInstance = original.makeNewInstance();

        // Assert: a new, non‑null instance of the same concrete class is returned.
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a different object", original, newInstance);
        assertEquals("Returned object should be of type PropertyModel",
                PropertyModel.class, newInstance.getClass());
    }
}
