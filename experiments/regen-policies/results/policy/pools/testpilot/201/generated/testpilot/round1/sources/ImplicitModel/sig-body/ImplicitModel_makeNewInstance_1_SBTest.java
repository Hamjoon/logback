package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImplicitModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete subclass that can expose the protected method
        TestableImplicitModel model = new TestableImplicitModel();

        // Act: invoke the protected makeNewInstance() via the public wrapper
        ImplicitModel newInstance = model.callMakeNewInstance();

        // Assert: a new, non‑null instance of ImplicitModel is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a different instance", model, newInstance);
        assertEquals("Returned instance should be of type ImplicitModel",
                ImplicitModel.class, newInstance.getClass());
    }

    /**
     * Subclass of ImplicitModel that exposes the protected makeNewInstance()
     * method for testing purposes.
     */
    private static class TestableImplicitModel extends ImplicitModel {
        public ImplicitModel callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }
}
