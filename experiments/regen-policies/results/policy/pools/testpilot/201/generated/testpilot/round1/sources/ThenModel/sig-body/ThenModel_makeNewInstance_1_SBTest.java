package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThenModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original instance
        ThenModel original = new ThenModel();

        // Act: invoke the protected makeNewInstance() method (accessible because we are in the same package)
        ThenModel newInstance = original.makeNewInstance();

        // Assert: a new, non‑null instance of the same concrete type is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a different object", original, newInstance);
        assertEquals("Returned object should be of type ThenModel", ThenModel.class, newInstance.getClass());
    }
}
