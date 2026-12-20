package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original ParamModel instance
        ParamModel original = new ParamModel();

        // Act: invoke the protected makeNewInstance() method (accessible because we are in the same package)
        ParamModel newInstance = original.makeNewInstance();

        // Assert: the returned instance should be non‑null, a different object, and of the correct type
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a new object", original, newInstance);
        assertTrue("Returned object should be an instance of ParamModel", newInstance instanceof ParamModel);

        // Additional sanity check: calling makeNewInstance() on the new instance also yields a distinct object
        ParamModel anotherInstance = newInstance.makeNewInstance();
        assertNotNull("Subsequent makeNewInstance() should not return null", anotherInstance);
        assertNotSame("Subsequent makeNewInstance() should return a new object", newInstance, anotherInstance);
    }
}
