package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefineModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original instance of DefineModel
        DefineModel original = new DefineModel();

        // Act: invoke the protected makeNewInstance method
        DefineModel newInstance = original.makeNewInstance();

        // Assert: the returned instance should be non‑null, a different object,
        // and of the expected type.
        assertNotNull("makeNewInstance should not return null", newInstance);
        assertNotSame("makeNewInstance should return a new instance, not the original", original, newInstance);
        assertTrue("Returned object should be an instance of DefineModel", newInstance instanceof DefineModel);
    }
}
