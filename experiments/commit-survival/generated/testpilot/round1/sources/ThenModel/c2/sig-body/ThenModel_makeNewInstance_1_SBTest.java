package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThenModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original ThenModel instance
        ThenModel original = new ThenModel();

        // Act: invoke the protected makeNewInstance() method
        ThenModel newInstance = original.makeNewInstance();

        // Assert: the returned instance should be non‑null, of the correct type,
        // and a distinct object from the original.
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertTrue("Returned object should be an instance of ThenModel",
                newInstance instanceof ThenModel);
        assertNotSame("makeNewInstance() should return a new instance, not the original",
                original, newInstance);
    }
}
