package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original instance
        NamedComponentModel original = new NamedComponentModel();

        // Act: invoke the protected makeNewInstance method (accessible because we are in the same package)
        NamedComponentModel newInstance = original.makeNewInstance();

        // Assert: the new instance should be non‑null, a different object, and of the expected type
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a new object", original, newInstance);
        assertTrue("Returned object should be an instance of NamedComponentModel",
                newInstance instanceof NamedComponentModel);
    }
}
