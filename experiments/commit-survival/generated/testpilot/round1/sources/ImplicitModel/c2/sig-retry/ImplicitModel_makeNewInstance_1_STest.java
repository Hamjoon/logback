package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ImplicitModel_makeNewInstance_1_STest {

    // Concrete subclass to be able to instantiate ImplicitModel
    private static class TestImplicitModel extends ImplicitModel {
        // No additional behavior required for this test
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an instance of the concrete subclass
        TestImplicitModel original = new TestImplicitModel();

        // Act: invoke the protected makeNewInstance() method
        ImplicitModel newInstance = original.makeNewInstance();

        // Assert: verify a new, non‑null instance is returned
        assertNotNull("makeNewInstance should not return null", newInstance);
        assertNotSame("makeNewInstance should return a different instance", original, newInstance);

        // The contract of ImplicitModel.makeNewInstance() is to return a plain
        // ImplicitModel instance, not necessarily an instance of the concrete
        // subclass. Therefore we only check that the returned object is an
        // ImplicitModel (or a subclass thereof).
        assertTrue("Returned instance should be an ImplicitModel",
                newInstance instanceof ImplicitModel);
    }
}
