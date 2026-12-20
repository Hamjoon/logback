package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a PropertyModel instance
        PropertyModel original = new PropertyModel();

        // Act: invoke the protected makeNewInstance() method
        PropertyModel newInstance = original.makeNewInstance();

        // Assert: the returned object should be non‑null
        assertNotNull("makeNewInstance() returned null", newInstance);
        // Assert: the returned object should be a PropertyModel
        assertTrue("Returned object is not a PropertyModel", newInstance instanceof PropertyModel);
        // Assert: the returned object should be a different instance from the original
        assertNotSame("makeNewInstance() returned the same instance", original, newInstance);
    }
}
