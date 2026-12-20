package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original ParamModel instance
        ParamModel original = new ParamModel();

        // Act: invoke the protected makeNewInstance() method
        // (accessible because this test class is in the same package)
        ParamModel newInstance = original.makeNewInstance();

        // Assert: the returned object should be a non‑null, distinct ParamModel
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertTrue("Returned object should be an instance of ParamModel",
                newInstance instanceof ParamModel);
        assertNotSame("makeNewInstance() should return a new instance, not the original",
                original, newInstance);
    }
}
