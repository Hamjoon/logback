package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class SequenceNumberGeneratorModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original instance
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();

        // Act: invoke the protected makeNewInstance() method
        SequenceNumberGeneratorModel newInstance = original.makeNewInstance();

        // Assert: the returned instance should be non‑null
        assertNotNull("makeNewInstance() must not return null", newInstance);
        // Assert: the returned instance should be a different object
        assertNotSame("makeNewInstance() must return a new object", original, newInstance);
        // Assert: the returned instance should be of the expected type
        assertTrue("Returned object must be a SequenceNumberGeneratorModel",
                newInstance instanceof SequenceNumberGeneratorModel);
    }
}
