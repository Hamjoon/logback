package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class DefineModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original DefineModel instance
        DefineModel original = new DefineModel();

        // Act: invoke the protected makeNewInstance() method
        DefineModel newInstance = original.makeNewInstance();

        // Assert: the returned instance should be non‑null, a fresh object,
        // and of the exact same runtime type as DefineModel.
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a new instance, not the original", original, newInstance);
        assertEquals("Returned instance should be of type DefineModel", DefineModel.class, newInstance.getClass());

        // Additional sanity check using Hamcrest (optional but demonstrates usage)
        assertThat(newInstance, Matchers.instanceOf(DefineModel.class));
    }
}
