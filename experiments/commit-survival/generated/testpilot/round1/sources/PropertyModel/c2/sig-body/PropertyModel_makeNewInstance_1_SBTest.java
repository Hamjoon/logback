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

        // Assert: the returned object is not null
        assertNotNull("makeNewInstance() should not return null", newInstance);
        // Assert: the returned object is a distinct instance
        assertNotSame("makeNewInstance() should return a new instance, not the original", original, newInstance);
        // Assert: the returned object is of type PropertyModel
        assertTrue("makeNewInstance() should return an instance of PropertyModel", newInstance instanceof PropertyModel);
    }
}
