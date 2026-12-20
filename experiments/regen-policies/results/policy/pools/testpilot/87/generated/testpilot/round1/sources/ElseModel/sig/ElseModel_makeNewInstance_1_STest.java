package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElseModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an ElseModel instance
        ElseModel original = new ElseModel();

        // Act: invoke the protected makeNewInstance() method
        Model newInstance = original.makeNewInstance();

        // Assert: a new, non‑null ElseModel is returned and it is not the same object
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertTrue("Returned instance should be of type ElseModel",
                newInstance instanceof ElseModel);
        assertNotSame("Returned instance should be a new object, not the original",
                original, newInstance);
    }
}
