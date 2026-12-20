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

        // Assert: the returned instance should be non‑null, of the correct type,
        // and a distinct object from the original.
        assertNotNull("makeNewInstance() returned null", newInstance);
        assertThat("Returned object is not a DefineModel", newInstance, Matchers.instanceOf(DefineModel.class));
        assertNotSame("makeNewInstance() should return a new instance, not the original", original, newInstance);
    }
}
