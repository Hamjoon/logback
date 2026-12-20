package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_makeNewInstance_1_SBTest {

    /**
     * Subclass that exposes the protected {@code makeNewInstance()} method as public.
     */
    private static class ExposedParamModel extends ParamModel {
        public ParamModel exposeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an instance of the subclass that can call the protected method
        ExposedParamModel original = new ExposedParamModel();

        // Act: invoke the protected method via the public wrapper
        ParamModel newInstance = original.exposeMakeNewInstance();

        // Assert: a new, non‑null instance of ParamModel is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        // The new instance must be a different object from the caller
        assertNotSame("makeNewInstance() should return a new object", original, newInstance);
        // The returned object must be of type ParamModel
        assertTrue("Returned object should be an instance of ParamModel", newInstance instanceof ParamModel);
        // Its concrete class should be exactly ParamModel (not a subclass)
        assertEquals("Returned object's class should be ParamModel", ParamModel.class, newInstance.getClass());
    }
}
