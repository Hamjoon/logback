package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original IfModel instance
        IfModel original = new IfModel();

        // Act: invoke the protected makeNewInstance() method
        IfModel newInstance = original.makeNewInstance();

        // Assert: the returned instance should be a fresh, non‑null IfModel
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a new object, not the original", original, newInstance);
        assertTrue("Returned object should be an instance of IfModel", newInstance instanceof IfModel);
        assertEquals("Returned object's class should be exactly IfModel", IfModel.class, newInstance.getClass());
    }
}
