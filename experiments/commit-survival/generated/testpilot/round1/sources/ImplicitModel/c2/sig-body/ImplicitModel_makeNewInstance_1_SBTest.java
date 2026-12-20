package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImplicitModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ImplicitModel_makeNewInstance_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code makeNewInstance}
     * method as a public one for testing purposes.
     */
    private static class TestableImplicitModel extends ImplicitModel {
        public ImplicitModel callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a concrete instance of the testable subclass
        TestableImplicitModel original = new TestableImplicitModel();

        // Act: invoke the protected method via the public wrapper
        ImplicitModel newInstance = original.callMakeNewInstance();

        // Assert: the returned object is a non‑null, distinct instance of ImplicitModel
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a new instance, not the original", original, newInstance);
        assertEquals("Returned instance should be of type ImplicitModel",
                ImplicitModel.class, newInstance.getClass());
    }
}
