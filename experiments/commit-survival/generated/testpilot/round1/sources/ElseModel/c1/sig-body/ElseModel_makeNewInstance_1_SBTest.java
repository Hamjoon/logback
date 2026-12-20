package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.ElseModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElseModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original ElseModel instance
        ElseModel original = new ElseModel();

        // Act: invoke the protected makeNewInstance() method
        ElseModel newInstance = original.makeNewInstance();

        // Assert: the returned instance should be non‑null
        assertNotNull("makeNewInstance() should not return null", newInstance);
        // Assert: the returned instance should be of type ElseModel
        assertTrue("Returned object should be an instance of ElseModel",
                newInstance instanceof ElseModel);
        // Assert: the returned instance should be a different object than the original
        assertNotSame("makeNewInstance() should return a new object, not the original",
                original, newInstance);
    }
}
