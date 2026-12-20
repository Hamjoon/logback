package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ImplicitModel_makeNewInstance_1_SBTest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance()} method as a public one.
     */
    private static class TestableImplicitModel extends ImplicitModel {
        public ImplicitModel callMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a testable instance of ImplicitModel
        TestableImplicitModel original = new TestableImplicitModel();

        // Act: invoke the protected method via the public wrapper
        ImplicitModel newInstance = original.callMakeNewInstance();

        // Assert: the returned object is not null
        assertNotNull("makeNewInstance() should not return null", newInstance);
        // Assert: the returned object is an instance of ImplicitModel
        assertTrue("Returned object should be an ImplicitModel",
                newInstance instanceof ImplicitModel);
        // Assert: the returned object is a different instance from the caller
        assertNotSame("makeNewInstance() should create a new instance", original, newInstance);
    }
}
