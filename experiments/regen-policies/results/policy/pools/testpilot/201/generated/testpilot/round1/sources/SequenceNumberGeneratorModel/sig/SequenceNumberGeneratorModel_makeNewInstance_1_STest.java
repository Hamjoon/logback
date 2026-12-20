package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SequenceNumberGeneratorModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class SequenceNumberGeneratorModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance of the model.
        SequenceNumberGeneratorModel original = new SequenceNumberGeneratorModel();

        // Act: invoke the protected makeNewInstance() method.
        SequenceNumberGeneratorModel newInstance = original.makeNewInstance();

        // Assert: a new, distinct instance of the same type is returned.
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a different object", original, newInstance);
        assertEquals("Returned instance should be of the same class",
                original.getClass(), newInstance.getClass());
    }
}
