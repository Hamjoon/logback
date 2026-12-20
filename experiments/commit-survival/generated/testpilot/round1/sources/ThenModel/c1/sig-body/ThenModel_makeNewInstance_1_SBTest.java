package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.ThenModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ThenModel_makeNewInstance_1_SBTest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance()} method as a public one
     * so that it can be invoked from the test.
     */
    private static class ExposedThenModel extends ThenModel {
        public ThenModel exposeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an instance of the subclass that can call the protected method
        ExposedThenModel original = new ExposedThenModel();

        // Act: invoke the protected method via the public wrapper
        ThenModel newInstance = original.exposeMakeNewInstance();

        // Assert: the returned object is not null
        assertNotNull("makeNewInstance() should not return null", newInstance);
        // Assert: the returned object is a ThenModel
        assertTrue("Returned object should be an instance of ThenModel",
                newInstance instanceof ThenModel);
        // Assert: the class of the returned object is exactly ThenModel (not a subclass)
        assertEquals("Returned object's class should be ThenModel",
                ThenModel.class, newInstance.getClass());
        // Assert: the new instance is a different object from the original
        assertNotSame("makeNewInstance() should return a new instance, not the same object",
                original, newInstance);
    }
}
