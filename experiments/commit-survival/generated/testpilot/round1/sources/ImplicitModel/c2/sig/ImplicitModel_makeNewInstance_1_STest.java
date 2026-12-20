package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImplicitModel;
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

        // Assert: verify a new, non‑null instance of the same concrete type is returned
        assertNotNull("makeNewInstance should not return null", newInstance);
        assertNotSame("makeNewInstance should return a different instance", original, newInstance);
        assertEquals("Returned instance should be of the same class as the original",
                original.getClass(), newInstance.getClass());
    }
}
